<template>
  <div class="assistant-root">
    <button
      v-show="!open"
      ref="launcherRef"
      type="button"
      class="assistant-launcher"
      :class="{ dragging }"
      :style="launcherStyle"
      aria-label="拖动调整位置，点击打开乡味小助手"
      title="按住可拖动位置，点击打开助手"
      @pointerdown="startDrag"
      @pointermove="moveDrag"
      @pointerup="endDrag"
      @pointercancel="cancelDrag"
      @click="handleLauncherClick"
      @dragstart.prevent
    >
      <span class="launcher-companion">
        <i class="launcher-glow"></i>
        <PixelCompanion variant="work" />
        <span class="launcher-grip" aria-hidden="true">
          <i></i><i></i><i></i><i></i><i></i><i></i>
        </span>
      </span>
      <span class="launcher-label">
        <strong><i class="launcher-online"></i>问乡味</strong>
        <small>{{ dragging ? "松手放到这里" : "AI 寻味助手" }}</small>
      </span>
    </button>

    <transition name="assistant-pop">
      <section
        v-if="open"
        ref="panelRef"
        class="assistant-panel"
        :class="panelPlacement"
        role="dialog"
        aria-modal="true"
        aria-labelledby="assistant-title"
      >
        <header class="assistant-header">
          <div class="assistant-avatar">
            <PixelCompanion />
          </div>
          <div class="assistant-heading">
            <div class="assistant-title-row">
              <h2 id="assistant-title">乡味智能伙伴</h2>
              <span
                v-if="modeLabel"
                class="mode-badge"
                :class="{ local: modeLabel === '本地精选' }"
              >
                {{ modeLabel }}
              </span>
            </div>
            <p>地方风物、地道餐馆和半日路线，问我就行</p>
          </div>
          <button
            type="button"
            class="panel-close"
            aria-label="关闭乡味小助手"
            @click="closeAssistant"
          >
            <el-icon :size="18"><Close /></el-icon>
          </button>
        </header>

        <div class="assistant-context">
          <span
            ><el-icon><Location /></el-icon> 当前寻味地区</span
          >
          <el-select
            v-model="province"
            size="small"
            filterable
            :disabled="provinceLoading || !provinceOptions.length"
            class="assistant-province"
            aria-label="选择助手回答的地区"
          >
            <el-option
              v-for="item in provinceOptions"
              :key="item.name"
              :label="item.name"
              :value="item.name"
            />
          </el-select>
        </div>

        <div
          ref="messagesRef"
          class="assistant-messages"
          aria-live="polite"
          @scroll="handleMessagesScroll"
        >
          <div
            v-for="(message, index) in messages"
            :key="message.id || index"
            class="message-row"
            :class="message.role"
          >
            <span v-if="message.role === 'assistant'" class="message-avatar" aria-hidden="true"
              >乡</span
            >
            <div class="message-stack">
              <div class="message-bubble">
                {{ formatAnswer(message)
                }}<span v-if="message.streaming" class="stream-caret" aria-hidden="true"></span>
              </div>
              <span
                v-if="message.role === 'assistant' && message.mode"
                class="message-note"
                :class="{ local: message.mode === 'local' }"
              >
                {{ message.mode === "ai" ? "智能生成 · 仅供参考" : "本地精选回答" }}
              </span>
            </div>
          </div>

          <div v-if="waitingForFirstToken" class="message-row assistant">
            <span class="message-avatar" aria-hidden="true">乡</span>
            <div class="typing-bubble" :class="{ 'with-hint': pendingHint }" aria-label="正在思考">
              <span v-if="pendingHint" class="typing-hint">{{ pendingHint }}</span>
              <span class="typing-dots"><i></i><i></i><i></i></span>
            </div>
          </div>
        </div>

        <div class="assistant-suggestions">
          <button
            v-for="suggestion in suggestions"
            :key="suggestion"
            type="button"
            :disabled="sending"
            @click="askSuggestion(suggestion)"
          >
            {{ suggestion }}
          </button>
        </div>

        <div class="assistant-compose">
          <el-input
            ref="inputRef"
            v-model="question"
            type="textarea"
            :autosize="{ minRows: 2, maxRows: 4 }"
            maxlength="300"
            show-word-limit
            resize="none"
            placeholder="例如，河南有哪些适合送长辈的特产？"
            aria-label="输入想咨询的问题"
            @keydown.enter.exact.prevent="sendMessage"
          />
          <div class="compose-footer">
            <span>Enter 发送 · Shift + Enter 换行</span>
            <el-button
              type="primary"
              circle
              :loading="sending"
              :disabled="!question.trim()"
              aria-label="发送问题"
              @click="sendMessage"
            >
              <el-icon v-if="!sending"><Promotion /></el-icon>
            </el-button>
          </div>
        </div>
      </section>
    </transition>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from "vue";
import { useRoute } from "vue-router";
import { assistantApi, regionalApi } from "../api";
import PixelCompanion from "./PixelCompanion.vue";

const route = useRoute();
const open = ref(false);
const province = ref("河南");
const provinceOptions = ref([]);
const provinceLoading = ref(false);
const provinceLoaded = ref(false);
const question = ref("");
const sending = ref(false);
const messages = ref([]);
const suggestions = ref([]);
const panelRef = ref(null);
const launcherRef = ref(null);
const inputRef = ref(null);
const messagesRef = ref(null);
const launcherPosition = ref({ right: 22, bottom: 18 });
const dragging = ref(false);
const panelPlacement = ref({ "align-left": false, "align-top": false });
const streamingMessageId = ref(null);
const pendingHint = ref("");
let messageId = 0;
let previousBodyOverflow = "";
let dragState = null;
let suppressLauncherClick = false;
let suppressClickTimer = 0;
let streamController = null;
let streamRequestId = 0;
let streamQueue = "";
let streamPumpTimer = 0;
let autoScrollMessages = true;
const prefetchedProvinces = new Set();

const POSITION_KEY = "hometown-assistant-position-v2";

const launcherStyle = computed(() => ({
  right: `${launcherPosition.value.right}px`,
  bottom: `${launcherPosition.value.bottom}px`,
}));

const modeLabel = computed(() => {
  const lastAnswer = [...messages.value]
    .reverse()
    .find((message) => message.role === "assistant" && message.mode);
  if (!lastAnswer) return "";
  return lastAnswer.mode === "ai" ? "AI 在线" : "本地精选";
});

const waitingForFirstToken = computed(() => sending.value && streamingMessageId.value === null);

function formatAnswer(message) {
  if (message.role !== "assistant") return message.text;
  return String(message.text || "")
    .replace(/\*\*(.+?)\*\*/g, "$1")
    .replace(/`([^`]+)`/g, "$1")
    .replace(/^#{1,6}\s+/gm, "");
}

function defaultSuggestions(name) {
  return [`${name}必带的特产`, `${name}本地人爱去的饭店`, `给我一条${name}半日寻味路线`];
}

function makeMessage(role, text, extra = {}) {
  messageId += 1;
  return { id: messageId, role, text, ...extra };
}

function addWelcome() {
  messages.value = [
    makeMessage(
      "assistant",
      "我是乡味小助手。选好省份后，可以问我当地适合带走的特产、值得坐下吃的饭店，或者让我替你排一条轻松的寻味路线。",
      { mode: "local" }
    ),
  ];
  suggestions.value = defaultSuggestions(province.value);
}

function lockPage() {
  previousBodyOverflow = document.body.style.overflow;
  document.body.style.overflow = "hidden";
}

function unlockPage() {
  document.body.style.overflow = previousBodyOverflow;
}

function launcherMargin() {
  return window.innerWidth <= 720 ? 8 : 12;
}

function clampLauncherPosition(right, bottom) {
  const width = launcherRef.value?.offsetWidth || 96;
  const height = launcherRef.value?.offsetHeight || 136;
  const margin = launcherMargin();
  const maxRight = Math.max(margin, window.innerWidth - width - margin);
  const maxBottom = Math.max(margin, window.innerHeight - height - margin);
  return {
    right: Math.round(Math.min(Math.max(right, margin), maxRight)),
    bottom: Math.round(Math.min(Math.max(bottom, margin), maxBottom)),
  };
}

function restoreLauncherPosition() {
  try {
    const saved = JSON.parse(window.localStorage.getItem(POSITION_KEY) || "null");
    const initial =
      Number.isFinite(saved?.right) && Number.isFinite(saved?.bottom)
        ? { right: saved.right, bottom: saved.bottom }
        : { right: 22, bottom: 18 };
    launcherPosition.value = clampLauncherPosition(initial.right, initial.bottom);
  } catch (error) {
    launcherPosition.value = clampLauncherPosition(22, 18);
  }
}

function saveLauncherPosition() {
  try {
    window.localStorage.setItem(POSITION_KEY, JSON.stringify(launcherPosition.value));
  } catch (error) {
    // The launcher still works when browser storage is unavailable.
  }
}

function startDrag(event) {
  if (!event.isPrimary || (event.pointerType === "mouse" && event.button !== 0)) return;
  dragState = {
    pointerId: event.pointerId,
    startX: event.clientX,
    startY: event.clientY,
    startRight: launcherPosition.value.right,
    startBottom: launcherPosition.value.bottom,
    moved: false,
  };
  try {
    launcherRef.value?.setPointerCapture(event.pointerId);
  } catch (error) {
    // Pointer capture is an enhancement and is not available in every browser.
  }
}

function moveDrag(event) {
  if (!dragState || event.pointerId !== dragState.pointerId) return;
  const deltaX = event.clientX - dragState.startX;
  const deltaY = event.clientY - dragState.startY;
  if (!dragState.moved && Math.hypot(deltaX, deltaY) < 5) return;
  dragState.moved = true;
  dragging.value = true;
  event.preventDefault();
  launcherPosition.value = clampLauncherPosition(
    dragState.startRight - deltaX,
    dragState.startBottom - deltaY
  );
}

function finishDrag(event) {
  if (!dragState || event.pointerId !== dragState.pointerId) return;
  const moved = dragState.moved;
  const pointerId = dragState.pointerId;
  dragState = null;
  dragging.value = false;
  try {
    launcherRef.value?.releasePointerCapture(pointerId);
  } catch (error) {
    // Releasing an already-cancelled pointer is harmless.
  }
  if (!moved) return;
  saveLauncherPosition();
  suppressLauncherClick = true;
  window.clearTimeout(suppressClickTimer);
  suppressClickTimer = window.setTimeout(() => {
    suppressLauncherClick = false;
  }, 450);
}

function endDrag(event) {
  finishDrag(event);
}

function cancelDrag(event) {
  finishDrag(event);
}

function handleLauncherClick() {
  if (suppressLauncherClick) {
    suppressLauncherClick = false;
    window.clearTimeout(suppressClickTimer);
    return;
  }
  openAssistant();
}

function handleWindowResize() {
  launcherPosition.value = clampLauncherPosition(
    launcherPosition.value.right,
    launcherPosition.value.bottom
  );
}

function placePanelNearLauncher() {
  const rect = launcherRef.value?.getBoundingClientRect();
  if (!rect) return;
  panelPlacement.value = {
    "align-left": rect.left + rect.width / 2 < window.innerWidth / 2,
    "align-top": rect.top + rect.height / 2 < window.innerHeight / 2,
  };
}

async function openAssistant() {
  placePanelNearLauncher();
  open.value = true;
  lockPage();
  await ensureProvinces();
  prefetchRestaurants(province.value);
  await nextTick();
  if (inputRef.value && typeof inputRef.value.focus === "function") inputRef.value.focus();
  scrollToBottom(true);
}

function closeAssistant() {
  if (sending.value) stopStreaming();
  open.value = false;
  unlockPage();
  nextTick(() => {
    if (launcherRef.value) launcherRef.value.focus();
  });
}

function prefetchRestaurants(name) {
  if (!name || prefetchedProvinces.has(name)) return;
  prefetchedProvinces.add(name);
  regionalApi.restaurants(name).catch(() => {});
}

async function ensureProvinces() {
  if (provinceLoaded.value || provinceLoading.value) return;
  provinceLoading.value = true;
  try {
    const response = await regionalApi.provinces();
    provinceOptions.value = response.data?.provinces || [];
    const routeProvince = String(route.query.province || "");
    if (provinceOptions.value.some((item) => item.name === routeProvince)) {
      province.value = routeProvince;
    } else if (!provinceOptions.value.some((item) => item.name === province.value)) {
      province.value = provinceOptions.value[0]?.name || "河南";
    }
    provinceLoaded.value = true;
  } catch (error) {
    provinceOptions.value = [{ name: "河南" }];
  } finally {
    provinceLoading.value = false;
  }
}

async function sendMessage() {
  const text = question.value.trim();
  if (!text || sending.value) return;
  question.value = "";
  messages.value.push(makeMessage("user", text));
  sending.value = true;
  pendingHint.value = "";
  autoScrollMessages = true;
  streamingMessageId.value = null;
  streamQueue = "";
  await scrollToBottom(true);

  const requestId = ++streamRequestId;
  const controller = new AbortController();
  streamController = controller;
  let finalEvent = null;
  let metaSuggestions = null;
  try {
    const response = await assistantApi.streamChat(
      { province: province.value, message: text },
      controller.signal
    );
    if (!response.ok) {
      throw new Error("流式回答请求失败：HTTP " + response.status);
    }
    if (!response.body) {
      throw new Error("浏览器未收到流式回答");
    }

    await readEventStream(response.body, (eventName, data) => {
      if (requestId !== streamRequestId) return;
      if (eventName === "meta") {
        if (data?.hint) pendingHint.value = String(data.hint);
        if (Array.isArray(data?.suggestions) && data.suggestions.length) {
          metaSuggestions = data.suggestions;
        }
        return;
      }
      if (eventName === "delta") {
        ensureStreamingMessage();
        enqueueStreamText(String(data?.text || ""));
        return;
      }
      if (eventName === "done" || eventName === "fallback" || eventName === "error") {
        finalEvent = { kind: eventName, data: data || {} };
      }
    });

    if (requestId !== streamRequestId) return;
    if (!finalEvent) {
      throw new Error("流式回答提前结束");
    }

    if (finalEvent.kind === "fallback") {
      clearStreamPump();
      const message = ensureStreamingMessage();
      message.text = "";
      message.mode = finalEvent.data.mode || "local";
      enqueueStreamText(String(finalEvent.data.answer || "暂时没有拿到回答，请换个问法再试一次。"));
    }

    await waitForStreamBuffer();
    if (requestId !== streamRequestId) return;
    finishStreamMessage(finalEvent, metaSuggestions);
  } catch (error) {
    if (error?.name === "AbortError" || requestId !== streamRequestId) return;
    clearStreamPump();
    const message = ensureStreamingMessage();
    const notice =
      "刚才没有连上寻味服务。你可以稍后再问一次，或者先到寻味地图页查看十种特产和餐厅。";
    if (message.text.trim()) {
      message.text += "\n\n（" + notice + "）";
      message.mode = "ai";
    } else {
      message.text = notice;
      message.mode = "local";
    }
    suggestions.value = defaultSuggestions(province.value);
  } finally {
    if (requestId === streamRequestId) {
      const message = currentStreamingMessage();
      if (message) message.streaming = false;
      sending.value = false;
      pendingHint.value = "";
      streamingMessageId.value = null;
      streamController = null;
      scrollToBottom(true);
    }
  }
}

function ensureStreamingMessage() {
  const current = currentStreamingMessage();
  if (current) return current;
  const message = makeMessage("assistant", "", { mode: "", streaming: true });
  messages.value.push(message);
  streamingMessageId.value = message.id;
  scrollToBottom(true);
  return message;
}

function currentStreamingMessage() {
  if (streamingMessageId.value === null) return null;
  return messages.value.find((message) => message.id === streamingMessageId.value) || null;
}

function enqueueStreamText(text) {
  if (!text) return;
  streamQueue += text;
  if (!streamPumpTimer) pumpStreamText();
}

function pumpStreamText() {
  streamPumpTimer = 0;
  if (!streamQueue) return;
  const message = currentStreamingMessage();
  if (!message) {
    streamQueue = "";
    return;
  }
  const queueLength = streamQueue.length;
  const take = queueLength > 120 ? 12 : queueLength > 48 ? 6 : queueLength > 16 ? 3 : 2;
  message.text += streamQueue.slice(0, take);
  streamQueue = streamQueue.slice(take);
  if (autoScrollMessages) scrollToBottom(false);
  streamPumpTimer = window.setTimeout(pumpStreamText, take >= 6 ? 16 : 24);
}

function waitForStreamBuffer() {
  if (!streamQueue && !streamPumpTimer) return Promise.resolve();
  return new Promise((resolve) => {
    const check = () => {
      if (!streamQueue && !streamPumpTimer) resolve();
      else window.setTimeout(check, 24);
    };
    check();
  });
}

function clearStreamPump() {
  window.clearTimeout(streamPumpTimer);
  streamPumpTimer = 0;
  streamQueue = "";
}

function finishStreamMessage(finalEvent, metaSuggestions) {
  const message = ensureStreamingMessage();
  if (finalEvent.kind === "done") {
    const answer = String(finalEvent.data.answer || "").trim();
    if (answer) message.text = answer;
    message.mode = finalEvent.data.mode || "ai";
  } else if (finalEvent.kind === "error") {
    const notice = finalEvent.data.message || "流式回答连接中断，请稍后重试";
    message.text = message.text.trim() ? message.text + "\n\n（" + notice + "）" : notice;
    message.mode = "local";
  }
  const nextSuggestions = finalEvent.data.suggestions || metaSuggestions;
  suggestions.value =
    Array.isArray(nextSuggestions) && nextSuggestions.length
      ? nextSuggestions
      : defaultSuggestions(province.value);
}

function stopStreaming() {
  streamRequestId += 1;
  if (streamController) streamController.abort();
  streamController = null;
  clearStreamPump();
  const message = currentStreamingMessage();
  if (message) message.streaming = false;
  sending.value = false;
  streamingMessageId.value = null;
}

async function readEventStream(stream, onEvent) {
  const reader = stream.getReader();
  const decoder = new TextDecoder("utf-8");
  let buffer = "";
  while (true) {
    const { done, value } = await reader.read();
    if (done) break;
    buffer += decoder.decode(value, { stream: true });
    buffer = buffer.replace(/\r\n/g, "\n");
    let boundary = buffer.indexOf("\n\n");
    while (boundary >= 0) {
      const block = buffer.slice(0, boundary);
      buffer = buffer.slice(boundary + 2);
      dispatchEventBlock(block, onEvent);
      boundary = buffer.indexOf("\n\n");
    }
  }
  buffer += decoder.decode();
  if (buffer.trim()) dispatchEventBlock(buffer, onEvent);
}

function dispatchEventBlock(block, onEvent) {
  let eventName = "message";
  const dataLines = [];
  for (const line of block.split("\n")) {
    if (line.startsWith("event:")) eventName = line.slice(6).trim();
    else if (line.startsWith("data:")) dataLines.push(line.slice(5).trimStart());
  }
  if (!dataLines.length) return;
  const raw = dataLines.join("\n");
  let data = raw;
  try {
    data = JSON.parse(raw);
  } catch (error) {
    // Plain-text events still flow through the same renderer.
  }
  onEvent(eventName, data);
}

function askSuggestion(suggestion) {
  if (sending.value) return;
  question.value = suggestion;
  sendMessage();
}

async function scrollToBottom(force = false) {
  await nextTick();
  if (messagesRef.value && (force || autoScrollMessages)) {
    messagesRef.value.scrollTop = messagesRef.value.scrollHeight;
  }
}

function handleMessagesScroll() {
  const element = messagesRef.value;
  if (!element) return;
  autoScrollMessages = element.scrollHeight - element.scrollTop - element.clientHeight < 48;
}

function applyProvinceFromRoute() {
  const routeProvince = String(route.query.province || "");
  if (!routeProvince) return;
  if (
    provinceOptions.value.length &&
    !provinceOptions.value.some((item) => item.name === routeProvince)
  ) {
    return;
  }
  province.value = routeProvince;
  suggestions.value = defaultSuggestions(routeProvince);
}

function handleKeydown(event) {
  if (event.key === "Escape" && open.value) closeAssistant();
}

watch(
  () => route.query.province,
  () => applyProvinceFromRoute()
);

watch(province, (name, previous) => {
  if (!name || name === previous) return;
  suggestions.value = defaultSuggestions(name);
  if (open.value) prefetchRestaurants(name);
});

onMounted(() => {
  addWelcome();
  restoreLauncherPosition();
  document.addEventListener("keydown", handleKeydown);
  window.addEventListener("resize", handleWindowResize);
});

onBeforeUnmount(() => {
  if (sending.value) stopStreaming();
  window.clearTimeout(suppressClickTimer);
  document.removeEventListener("keydown", handleKeydown);
  window.removeEventListener("resize", handleWindowResize);
  if (open.value) unlockPage();
});
</script>

<style scoped>
.assistant-root {
  position: relative;
  z-index: 80;
}

.assistant-launcher {
  position: fixed;
  z-index: 75;
  width: 98px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1px;
  padding: 0;
  border: 0;
  color: inherit;
  background: transparent;
  font: inherit;
  cursor: grab;
  touch-action: none;
  user-select: none;
  -webkit-tap-highlight-color: transparent;
}

.assistant-launcher:active,
.assistant-launcher.dragging {
  cursor: grabbing;
}

.launcher-companion {
  position: relative;
  width: 94px;
  flex: 0 0 auto;
  transform-origin: 50% 100%;
  transition: transform 0.22s ease;
}

.launcher-companion :deep(.pixel-companion) {
  position: relative;
  z-index: 1;
}

.launcher-glow {
  position: absolute;
  left: 50%;
  top: 54%;
  width: 76px;
  height: 76px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(94, 125, 255, 0.3), transparent 68%);
  transform: translate(-50%, -50%);
  animation: companion-glow 3.6s ease-in-out infinite;
}

.launcher-grip {
  position: absolute;
  top: 9px;
  right: -2px;
  z-index: 2;
  width: 16px;
  height: 20px;
  display: grid;
  grid-template-columns: repeat(2, 2px);
  grid-auto-rows: 2px;
  place-content: center;
  gap: 2px;
  border: 1px solid rgba(196, 211, 255, 0.35);
  border-radius: 999px;
  background: rgba(29, 39, 91, 0.84);
  box-shadow: 0 3px 8px rgba(27, 35, 84, 0.2);
  opacity: 0;
  transition: opacity 0.18s ease;
}

.launcher-grip i {
  width: 2px;
  height: 2px;
  border-radius: 50%;
  background: #e9eeff;
}

.assistant-launcher:hover .launcher-companion,
.assistant-launcher:focus-visible .launcher-companion {
  transform: translateY(-3px) scale(1.02);
}

.assistant-launcher:hover .launcher-grip,
.assistant-launcher:focus-visible .launcher-grip {
  opacity: 0.8;
}

.assistant-launcher.dragging .launcher-companion {
  transform: scale(0.94);
}

.launcher-label {
  position: relative;
  z-index: 2;
  min-width: 88px;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 5px 10px 4px;
  border: 1px solid rgba(164, 186, 255, 0.3);
  border-radius: 11px;
  color: #fff8e8;
  background: linear-gradient(145deg, rgba(48, 63, 132, 0.98), rgba(26, 33, 76, 0.98));
  box-shadow:
    0 9px 22px rgba(27, 33, 79, 0.26),
    inset 0 1px 0 rgba(255, 255, 255, 0.11);
  white-space: nowrap;
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease;
}

.launcher-label strong {
  display: flex;
  align-items: center;
  gap: 5px;
  font-family: var(--serif);
  font-size: 12.5px;
  font-weight: 700;
  line-height: 1.15;
  letter-spacing: 0.1em;
}

.launcher-label small {
  margin-top: 2px;
  color: rgba(242, 238, 228, 0.62);
  font-size: 7.5px;
  line-height: 1.2;
  letter-spacing: 0.06em;
}

.launcher-online {
  width: 5px;
  height: 5px;
  flex: 0 0 auto;
  border-radius: 50%;
  background: #61c787;
  box-shadow: 0 0 0 3px rgba(97, 199, 135, 0.14);
}

.assistant-launcher:hover .launcher-label {
  box-shadow:
    0 12px 26px rgba(27, 33, 79, 0.32),
    inset 0 1px 0 rgba(255, 255, 255, 0.15);
  transform: translateY(-1px);
}

.assistant-launcher.dragging .launcher-label {
  transform: translateY(1px);
}

.assistant-launcher.dragging .launcher-label small {
  color: rgba(203, 235, 213, 0.88);
}

.assistant-panel {
  position: fixed;
  right: 24px;
  bottom: 24px;
  z-index: 85;
  width: min(390px, calc(100vw - 32px));
  height: min(680px, calc(100vh - 48px));
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid rgba(231, 220, 203, 0.9);
  border-radius: 22px;
  background: #fbf6ec;
  box-shadow: 0 26px 70px rgba(42, 32, 21, 0.3);
}

@media (min-width: 721px) {
  .assistant-panel.align-left {
    left: 24px;
    right: auto;
  }

  .assistant-panel.align-top {
    top: 24px;
    bottom: auto;
  }
}

.assistant-header {
  position: relative;
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 18px 17px 16px;
  overflow: hidden;
  color: #fbf6ea;
  background:
    radial-gradient(circle at 92% 0%, rgba(229, 191, 125, 0.25), transparent 42%),
    linear-gradient(130deg, #34513d, #6f332e);
}

.assistant-header::after {
  content: "味";
  position: absolute;
  right: 15px;
  bottom: -28px;
  color: rgba(255, 250, 239, 0.055);
  font-family: var(--serif);
  font-size: 94px;
  line-height: 1;
  pointer-events: none;
}

.assistant-avatar {
  position: relative;
  z-index: 1;
  width: 48px;
  height: 53px;
  display: grid;
  place-items: center;
  flex: 0 0 auto;
  border: 1px solid rgba(255, 247, 231, 0.22);
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.1);
}

.assistant-avatar :deep(.pixel-companion) {
  width: 39px;
  filter: drop-shadow(0 5px 8px rgba(17, 25, 69, 0.25));
}

.assistant-heading {
  position: relative;
  z-index: 1;
  min-width: 0;
  flex: 1;
}

.assistant-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.assistant-title-row h2 {
  font-size: 18px;
  letter-spacing: 0.06em;
}

.mode-badge {
  padding: 2px 7px;
  border: 1px solid rgba(235, 214, 173, 0.26);
  border-radius: 999px;
  color: #f0d39e;
  font-size: 8.5px;
}

.mode-badge.local {
  color: rgba(251, 246, 234, 0.8);
  border-color: rgba(255, 255, 255, 0.2);
}

.assistant-heading p {
  margin: 4px 0 0;
  color: rgba(251, 246, 234, 0.66);
  font-size: 10.5px;
}

.panel-close {
  position: relative;
  z-index: 2;
  width: 31px;
  height: 31px;
  display: grid;
  place-items: center;
  flex: 0 0 auto;
  border: 0;
  border-radius: 50%;
  color: rgba(251, 246, 234, 0.82);
  background: rgba(255, 255, 255, 0.09);
  cursor: pointer;
}

.panel-close:hover {
  background: rgba(255, 255, 255, 0.16);
}

.assistant-context {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 10px 16px;
  border-bottom: 1px solid var(--line);
  background: #fffdf8;
}

.assistant-context > span {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: var(--ink-soft);
  font-size: 10.5px;
  white-space: nowrap;
}

.assistant-province {
  width: 116px;
}

.assistant-province :deep(.el-select__wrapper) {
  min-height: 30px;
  box-shadow: 0 0 0 1px var(--line) inset;
  background: #fbf7ee;
}

.assistant-messages {
  flex: 1;
  min-height: 0;
  padding: 19px 16px 10px;
  overflow-y: auto;
  scrollbar-width: thin;
  background:
    radial-gradient(circle at 20% 10%, rgba(192, 138, 62, 0.05), transparent 32%), #fbf6ec;
}

.message-row {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 14px;
}

.message-row.user {
  justify-content: flex-end;
}

.message-avatar {
  width: 28px;
  height: 28px;
  display: grid;
  place-items: center;
  flex: 0 0 auto;
  border-radius: 9px;
  color: #fbf3e4;
  background: var(--wine);
  font-family: var(--serif);
  font-size: 13px;
}

.message-stack {
  max-width: calc(100% - 38px);
}

.message-row.user .message-stack {
  max-width: 83%;
}

.message-bubble {
  padding: 10px 12px;
  border: 1px solid var(--line);
  border-radius: 5px 13px 13px 13px;
  color: #443e37;
  background: #fffdf8;
  box-shadow: 0 4px 12px rgba(78, 53, 28, 0.045);
  font-size: 12px;
  line-height: 1.75;
  white-space: pre-wrap;
  word-break: break-word;
}

.stream-caret {
  display: inline-block;
  width: 1.5px;
  height: 1em;
  margin-left: 2px;
  border-radius: 1px;
  background: var(--wine);
  vertical-align: -0.12em;
  animation: stream-caret 0.9s steps(2, end) infinite;
}

.message-row.user .message-bubble {
  color: #fff9ed;
  border-color: var(--wine);
  border-radius: 13px 5px 13px 13px;
  background: var(--wine);
  box-shadow: 0 5px 14px rgba(124, 45, 42, 0.15);
}

.message-note {
  display: block;
  margin: 4px 2px 0;
  color: #a18a66;
  font-size: 8.5px;
}

.message-note.local {
  color: #9c958a;
}

.typing-bubble {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  min-height: 36px;
  padding: 7px 13px;
  border: 1px solid var(--line);
  border-radius: 5px 13px 13px 13px;
  background: #fffdf8;
}

.typing-hint {
  color: #8d8375;
  font-size: 12px;
  line-height: 1.5;
  letter-spacing: 0.2px;
}

.typing-dots {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  height: 12px;
}

.typing-dots i {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: var(--ochre);
  animation: typing 1.1s ease-in-out infinite;
}

.typing-dots i:nth-child(2) {
  animation-delay: 0.16s;
}

.typing-dots i:nth-child(3) {
  animation-delay: 0.32s;
}

.assistant-suggestions {
  display: flex;
  gap: 6px;
  padding: 8px 16px 9px;
  overflow-x: auto;
  background: #fbf6ec;
  scrollbar-width: none;
}

.assistant-suggestions::-webkit-scrollbar {
  display: none;
}

.assistant-suggestions button {
  flex: 0 0 auto;
  max-width: 170px;
  padding: 6px 10px;
  overflow: hidden;
  border: 1px solid #dfd2c0;
  border-radius: 999px;
  color: #756655;
  background: #fffdf8;
  font: inherit;
  font-size: 9.5px;
  text-overflow: ellipsis;
  white-space: nowrap;
  cursor: pointer;
}

.assistant-suggestions button:hover:not(:disabled) {
  color: var(--wine);
  border-color: rgba(124, 45, 42, 0.34);
}

.assistant-suggestions button:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.assistant-compose {
  padding: 10px 14px 12px;
  border-top: 1px solid var(--line);
  background: #fffdf8;
}

.assistant-compose :deep(.el-textarea__inner) {
  padding: 9px 10px 23px;
  border-radius: 10px;
  box-shadow: 0 0 0 1px var(--line) inset;
  color: var(--ink);
  background: #fbf8f1;
  font-family: var(--sans);
  font-size: 11.5px;
  line-height: 1.6;
}

.assistant-compose :deep(.el-input__count) {
  right: 8px;
  bottom: 5px;
  color: #b0a696;
  background: transparent;
  font-size: 8.5px;
}

.compose-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-top: 7px;
}

.compose-footer > span {
  color: #aaa092;
  font-size: 8.5px;
}

.compose-footer .el-button {
  width: 30px;
  height: 30px;
}

.assistant-pop-enter-active,
.assistant-pop-leave-active {
  transition:
    opacity 0.19s ease,
    transform 0.19s ease;
}

.assistant-pop-enter-from,
.assistant-pop-leave-to {
  opacity: 0;
  transform: translateY(10px) scale(0.98);
}

.assistant-launcher:focus-visible,
.panel-close:focus-visible,
.assistant-suggestions button:focus-visible {
  outline: 2px solid #f0d39e;
  outline-offset: 3px;
}

@keyframes typing {
  0%,
  70%,
  100% {
    opacity: 0.34;
    transform: translateY(0);
  }
  35% {
    opacity: 1;
    transform: translateY(-3px);
  }
}

@keyframes stream-caret {
  0%,
  48% {
    opacity: 1;
  }
  49%,
  100% {
    opacity: 0.15;
  }
}

@keyframes companion-glow {
  0%,
  100% {
    opacity: 0.55;
    transform: translate(-50%, -50%) scale(0.92);
  }
  50% {
    opacity: 1;
    transform: translate(-50%, -50%) scale(1.08);
  }
}

@media (max-width: 720px) {
  .assistant-launcher {
    width: 88px;
  }

  .launcher-companion {
    width: 84px;
  }

  .launcher-label {
    min-width: 80px;
    padding: 4px 8px 3px;
    border-radius: 10px;
  }

  .launcher-label strong {
    font-size: 11.5px;
  }

  .launcher-label small {
    font-size: 7px;
  }

  .launcher-grip {
    opacity: 0.45;
  }

  .launcher-glow {
    width: 64px;
    height: 64px;
  }

  .assistant-panel {
    inset: 0;
    width: 100%;
    height: 100%;
    max-height: none;
    border: 0;
    border-radius: 0;
  }

  .assistant-header {
    padding-top: max(17px, env(safe-area-inset-top));
  }

  .assistant-compose {
    padding-bottom: max(12px, env(safe-area-inset-bottom));
  }

  .assistant-messages {
    padding-left: 13px;
    padding-right: 13px;
  }

  .assistant-suggestions {
    padding-left: 13px;
    padding-right: 13px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .assistant-launcher,
  .assistant-pop-enter-active,
  .assistant-pop-leave-active,
  .launcher-label,
  .launcher-grip,
  .launcher-companion {
    transition: none;
  }

  .assistant-launcher:hover,
  .assistant-launcher:hover .launcher-label,
  .assistant-launcher:hover .launcher-companion {
    transform: none;
  }

  .typing-bubble i,
  .stream-caret,
  .launcher-glow {
    animation: none;
  }
}
</style>
