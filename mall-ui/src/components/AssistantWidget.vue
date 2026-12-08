<template>
  <div class="assistant-root">
    <button
      v-show="!open"
      ref="launcherRef"
      type="button"
      class="assistant-launcher"
      aria-label="打开乡味小助手"
      @click="openAssistant"
    >
      <span class="launcher-icon"
        ><el-icon :size="22"><ChatDotRound /></el-icon
      ></span>
      <span class="launcher-copy">
        <strong>问乡味</strong>
        <small>特产 · 饭店 · 路线</small>
      </span>
      <i class="launcher-pulse"></i>
    </button>

    <transition name="assistant-pop">
      <section
        v-if="open"
        ref="panelRef"
        class="assistant-panel"
        role="dialog"
        aria-modal="true"
        aria-labelledby="assistant-title"
      >
        <header class="assistant-header">
          <div class="assistant-avatar">
            <el-icon :size="22"><ChatLineRound /></el-icon>
          </div>
          <div class="assistant-heading">
            <div class="assistant-title-row">
              <h2 id="assistant-title">乡味小助手</h2>
              <span
                v-if="modeLabel"
                class="mode-badge"
                :class="{ local: modeLabel === '本地精选' }"
              >
                {{ modeLabel }}
              </span>
            </div>
            <p>聊聊地方风物、餐馆与半日路线</p>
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

        <div ref="messagesRef" class="assistant-messages" aria-live="polite">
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
              <div class="message-bubble">{{ formatAnswer(message) }}</div>
              <span
                v-if="message.role === 'assistant' && message.mode"
                class="message-note"
                :class="{ local: message.mode === 'local' }"
              >
                {{ message.mode === "ai" ? "智能生成 · 仅供参考" : "本地精选回答" }}
              </span>
            </div>
          </div>

          <div v-if="sending" class="message-row assistant">
            <span class="message-avatar" aria-hidden="true">乡</span>
            <div class="typing-bubble" aria-label="正在思考"><i></i><i></i><i></i></div>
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
let messageId = 0;
let previousBodyOverflow = "";

const modeLabel = computed(() => {
  const lastAnswer = [...messages.value]
    .reverse()
    .find((message) => message.role === "assistant" && message.mode);
  if (!lastAnswer) return "";
  return lastAnswer.mode === "ai" ? "AI 在线" : "本地精选";
});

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

async function openAssistant() {
  open.value = true;
  lockPage();
  await ensureProvinces();
  await nextTick();
  if (inputRef.value && typeof inputRef.value.focus === "function") inputRef.value.focus();
  scrollToBottom();
}

function closeAssistant() {
  open.value = false;
  unlockPage();
  nextTick(() => {
    if (launcherRef.value) launcherRef.value.focus();
  });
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
  await scrollToBottom();
  try {
    const response = await assistantApi.chat({ province: province.value, message: text });
    const data = response.data || {};
    messages.value.push(
      makeMessage("assistant", data.answer || "暂时没有拿到回答，请换个问法再试一次。", {
        mode: data.mode || "local",
      })
    );
    if (data.suggestions && data.suggestions.length) {
      suggestions.value = data.suggestions;
    } else {
      suggestions.value = defaultSuggestions(province.value);
    }
  } catch (error) {
    messages.value.push(
      makeMessage(
        "assistant",
        "刚才没有连上寻味服务。你可以稍后再问一次，或者先到寻味地图页查看十种特产和餐厅。",
        { mode: "local" }
      )
    );
  } finally {
    sending.value = false;
    await scrollToBottom();
  }
}

function askSuggestion(suggestion) {
  if (sending.value) return;
  question.value = suggestion;
  sendMessage();
}

async function scrollToBottom() {
  await nextTick();
  if (messagesRef.value) messagesRef.value.scrollTop = messagesRef.value.scrollHeight;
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
  if (event.key === "Escape" && open.value && !sending.value) closeAssistant();
}

watch(
  () => route.query.province,
  () => applyProvinceFromRoute()
);

watch(province, (name, previous) => {
  if (!name || name === previous) return;
  suggestions.value = defaultSuggestions(name);
});

onMounted(() => {
  addWelcome();
  document.addEventListener("keydown", handleKeydown);
});

onBeforeUnmount(() => {
  document.removeEventListener("keydown", handleKeydown);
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
  right: 24px;
  bottom: 26px;
  z-index: 75;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 15px 8px 8px;
  border: 1px solid rgba(255, 250, 239, 0.25);
  border-radius: 999px;
  color: #fbf6ea;
  background: linear-gradient(135deg, #34553f, #732d29);
  box-shadow: 0 12px 30px rgba(52, 43, 31, 0.3);
  font: inherit;
  cursor: pointer;
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease;
}

.assistant-launcher:hover {
  box-shadow: 0 16px 36px rgba(52, 43, 31, 0.36);
  transform: translateY(-2px);
}

.launcher-icon {
  position: relative;
  width: 38px;
  height: 38px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  color: var(--wine);
  background: #f8eedb;
}

.launcher-copy {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  line-height: 1.2;
}

.launcher-copy strong {
  font-family: var(--serif);
  font-size: 14px;
  letter-spacing: 0.08em;
}

.launcher-copy small {
  margin-top: 3px;
  color: rgba(251, 246, 234, 0.7);
  font-size: 9.5px;
}

.launcher-pulse {
  position: absolute;
  right: 6px;
  top: 6px;
  width: 7px;
  height: 7px;
  border: 1px solid rgba(255, 255, 255, 0.72);
  border-radius: 50%;
  background: #efbd63;
}

.assistant-panel {
  position: fixed;
  right: 24px;
  bottom: 96px;
  z-index: 85;
  width: min(390px, calc(100vw - 32px));
  height: min(650px, calc(100vh - 130px));
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid rgba(231, 220, 203, 0.9);
  border-radius: 22px;
  background: #fbf6ec;
  box-shadow: 0 26px 70px rgba(42, 32, 21, 0.3);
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
  width: 43px;
  height: 43px;
  display: grid;
  place-items: center;
  flex: 0 0 auto;
  border: 1px solid rgba(255, 247, 231, 0.22);
  border-radius: 14px;
  color: #f1d7a7;
  background: rgba(255, 255, 255, 0.1);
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
  gap: 4px;
  height: 36px;
  padding: 0 13px;
  border: 1px solid var(--line);
  border-radius: 5px 13px 13px 13px;
  background: #fffdf8;
}

.typing-bubble i {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: var(--ochre);
  animation: typing 1.1s ease-in-out infinite;
}

.typing-bubble i:nth-child(2) {
  animation-delay: 0.16s;
}

.typing-bubble i:nth-child(3) {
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

@media (max-width: 720px) {
  .assistant-launcher {
    right: 15px;
    bottom: 16px;
    padding: 7px;
  }

  .launcher-icon {
    width: 43px;
    height: 43px;
  }

  .launcher-copy {
    display: none;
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
  .assistant-pop-leave-active {
    transition: none;
  }

  .assistant-launcher:hover {
    transform: none;
  }

  .typing-bubble i {
    animation: none;
  }
}
</style>
