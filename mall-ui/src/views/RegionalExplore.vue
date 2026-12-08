<template>
  <div class="regional-page">
    <section class="regional-hero">
      <div class="hero-orbit orbit-one"></div>
      <div class="hero-orbit orbit-two"></div>
      <div class="hero-grid">
        <div class="hero-copy">
          <span class="hero-eyebrow"><i></i> 山河寻味 · 全国风物地图</span>
          <h1>一省一味，<br /><em>去山海之间找家常。</em></h1>
          <p>
            从省会老字号到县域小馆，把每个地方最值得带走的风物与最值得坐下吃的一顿饭，收进同一张寻味地图。
          </p>
          <div class="hero-stats" aria-label="寻味地图数据概览">
            <div>
              <strong>{{ provinceCount }}<small>省级地区</small></strong>
              <span>从华北到西北</span>
            </div>
            <div>
              <strong>{{ specialtyCount }}<small>种精选风物</small></strong>
              <span>每省十种在地推荐</span>
            </div>
            <div>
              <strong>20<small>家餐厅 / 省</small></strong>
              <span>高德地图实时检索</span>
            </div>
          </div>
        </div>

        <div class="province-picker" aria-label="地区筛选">
          <div class="picker-heading">
            <div>
              <span>开始探索</span>
              <h2>今天想去哪里寻味？</h2>
            </div>
            <span class="compass"
              ><el-icon :size="22"><Position /></el-icon
            ></span>
          </div>

          <el-select
            :model-value="selectedProvinceName"
            filterable
            placeholder="搜索或选择省份"
            class="province-select"
            :disabled="catalogLoading || !provinces.length"
            @change="onProvinceChange"
          >
            <el-option-group
              v-for="group in provinceGroups"
              :key="group.region"
              :label="group.region"
            >
              <el-option
                v-for="province in group.items"
                :key="province.name"
                :label="province.name"
                :value="province.name"
              >
                <span class="option-short">{{ province.shortName }}</span>
                <span>{{ province.name }}</span>
                <span class="option-extra">{{ province.specialtyCount }} 味风物</span>
              </el-option>
            </el-option-group>
          </el-select>

          <div class="region-tabs" role="tablist" aria-label="按大区筛选">
            <button
              v-for="region in regionOptions"
              :key="region"
              type="button"
              :class="{ active: activeRegion === region }"
              :aria-selected="activeRegion === region"
              role="tab"
              @click="selectRegion(region)"
            >
              {{ region }}
            </button>
          </div>

          <div v-if="catalogLoading" class="province-rail skeleton-rail">
            <span v-for="n in 5" :key="n" class="skeleton-pill"></span>
          </div>
          <div v-else class="province-rail">
            <button
              v-for="province in railProvinces"
              :key="province.name"
              type="button"
              class="province-pill"
              :class="{ active: selectedProvinceName === province.name }"
              :aria-pressed="selectedProvinceName === province.name"
              @click="selectProvince(province.name)"
            >
              <span>{{ province.shortName }}</span>
              {{ province.name }}
            </button>
          </div>

          <p class="picker-hint">
            当前展示 {{ selectedProvinceName || "河南" }}，切换地区后，悬浮小助手也会同步上下文。
          </p>
        </div>
      </div>
    </section>

    <div class="page regional-content">
      <el-alert
        v-if="catalogError"
        :title="catalogError"
        type="warning"
        :closable="false"
        show-icon
        class="content-alert"
      >
        <template #default>
          <el-button link type="primary" @click="loadProvinces">重新加载地区目录</el-button>
        </template>
      </el-alert>

      <section v-if="currentProvince" class="province-story">
        <div class="province-seal" aria-hidden="true">{{ currentProvince.shortName }}</div>
        <div class="province-story-copy">
          <span class="province-kicker"
            >{{ currentProvince.region }} · {{ currentProvince.name }}</span
          >
          <h2>{{ currentProvince.tagline }}</h2>
          <p>{{ currentProvince.description }}</p>
        </div>
        <div class="province-counts">
          <div><strong>10</strong><span>种在地风物</span></div>
          <i></i>
          <div><strong>20</strong><span>家实时餐厅</span></div>
        </div>
      </section>

      <section class="content-section">
        <div class="section-head">
          <div>
            <span class="section-kicker">TEN LOCAL TREASURES</span>
            <h2>{{ selectedProvinceName }} · 十味乡物</h2>
            <div class="sub">按产地、吃法与使用场景整理，适合带走，也适合慢慢了解。</div>
          </div>
          <span class="section-count">{{ specialtyData.total || 10 }} 件精选</span>
        </div>

        <div v-if="specialtyLoading" class="specialty-grid">
          <div v-for="n in 10" :key="n" class="specialty-card specialty-skeleton">
            <span></span><span></span><span></span><span></span>
          </div>
        </div>
        <el-alert
          v-else-if="specialtyError"
          :title="specialtyError"
          type="warning"
          :closable="false"
          show-icon
          class="content-alert inline-alert"
        >
          <template #default>
            <el-button link type="primary" @click="loadProvince(selectedProvinceName)"
              >重新获取</el-button
            >
          </template>
        </el-alert>
        <div v-else class="specialty-grid">
          <article
            v-for="(item, index) in specialtyData.specialties"
            :key="item.id"
            class="specialty-card"
          >
            <div class="specialty-card-top">
              <span class="specialty-index">{{ String(index + 1).padStart(2, "0") }}</span>
              <span class="specialty-category">{{ item.category }}</span>
            </div>
            <div class="specialty-title">
              <span class="specialty-mark" aria-hidden="true">{{ item.name.slice(0, 1) }}</span>
              <div>
                <h3>{{ item.name }}</h3>
                <p>
                  <el-icon><Location /></el-icon>{{ item.place }}
                </p>
              </div>
            </div>
            <p class="specialty-reason">{{ item.reason }}</p>
            <div class="specialty-tags">
              <span v-for="tag in item.tags" :key="tag"># {{ tag }}</span>
            </div>
          </article>
        </div>
      </section>

      <section class="content-section restaurant-section">
        <div class="section-head restaurant-head">
          <div>
            <span class="section-kicker">LOCAL TABLES</span>
            <h2>{{ selectedProvinceName }} · 在地好店</h2>
            <div class="sub">
              由高德地图检索本省餐饮地点，评分、电话与营业时间以地图收录信息为准。
            </div>
          </div>
          <div class="restaurant-source" :class="{ offline: !restaurantData.available }">
            <span class="source-dot"></span>
            <div>
              <strong>{{ restaurantData.available ? "高德实时数据" : "地图服务降级" }}</strong>
              <small v-if="restaurantData.updatedAt">更新于 {{ restaurantData.updatedAt }}</small>
              <small v-else>等待接入</small>
            </div>
          </div>
        </div>

        <div v-if="restaurantLoading" class="restaurant-grid">
          <div v-for="n in 8" :key="n" class="restaurant-card restaurant-skeleton">
            <span class="skeleton-photo"></span>
            <div><span></span><span></span><span></span></div>
          </div>
        </div>
        <el-alert
          v-else-if="restaurantError"
          :title="restaurantError"
          type="warning"
          :closable="false"
          show-icon
          class="content-alert inline-alert"
        >
          <template #default>
            <el-button link type="primary" @click="loadRestaurantsOnly">重新获取餐厅</el-button>
          </template>
        </el-alert>
        <div v-else-if="!restaurantData.available" class="restaurant-fallback">
          <div class="fallback-icon">
            <el-icon :size="28"><MapLocation /></el-icon>
          </div>
          <div>
            <h3>餐厅实时数据暂时没有赶上</h3>
            <p>{{ restaurantData.message || "高德地图服务暂时不可用，稍后再来看看。" }}</p>
          </div>
          <el-button plain @click="loadRestaurantsOnly">刷新餐厅</el-button>
        </div>
        <div v-else class="restaurant-grid">
          <article
            v-for="(item, index) in restaurantData.restaurants"
            :key="item.id || item.name"
            class="restaurant-card"
          >
            <div class="restaurant-media">
              <span
                v-if="
                  item.photoUrl &&
                  !failedPhotos[item.id || item.name] &&
                  !loadedPhotos[photoKey(item)]
                "
                class="restaurant-shimmer"
                aria-hidden="true"
              ></span>
              <img
                v-if="item.photoUrl && !failedPhotos[item.id || item.name]"
                :key="photoKey(item) + '-' + item.photoUrl"
                :src="item.photoUrl"
                :alt="item.name + '餐厅环境'"
                :class="{ 'is-loaded': loadedPhotos[photoKey(item)] }"
                :loading="index < 4 ? 'eager' : 'lazy'"
                :fetchpriority="index < 4 ? 'high' : 'auto'"
                decoding="async"
                @load="markPhotoLoaded(item)"
                @error="markPhotoFailed(item)"
              />
              <div v-else class="restaurant-photo-fallback">
                <el-icon :size="28"><Dish /></el-icon>
                <span>{{ item.type || "本地餐饮" }}</span>
              </div>
              <span v-if="item.rating" class="restaurant-rating">
                <el-icon><StarFilled /></el-icon>{{ item.rating }}
              </span>
            </div>
            <div class="restaurant-body">
              <h3>{{ item.name }}</h3>
              <p class="restaurant-address">
                <el-icon><LocationInformation /></el-icon>
                {{ restaurantAddress(item) }}
              </p>
              <div class="restaurant-facts">
                <span v-if="item.cost">人均 ¥{{ item.cost }}</span>
                <span v-if="item.openTime"
                  ><el-icon><Clock /></el-icon>{{ item.openTime }}</span
                >
              </div>
              <div v-if="item.tags && item.tags.length" class="restaurant-tags">
                <span v-for="tag in item.tags.slice(0, 3)" :key="tag">{{ tag }}</span>
              </div>
              <div class="restaurant-actions">
                <a v-if="item.telephone" :href="'tel:' + item.telephone" class="phone-link">
                  <el-icon><Phone /></el-icon>{{ item.telephone }}
                </a>
                <span v-else class="phone-link muted-link">电话暂未收录</span>
                <a
                  v-if="item.mapUrl"
                  :href="item.mapUrl"
                  target="_blank"
                  rel="noopener noreferrer"
                  class="map-link"
                >
                  高德地图<el-icon><TopRight /></el-icon>
                </a>
              </div>
            </div>
          </article>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { regionalApi } from "../api";

const route = useRoute();
const router = useRouter();

const provinceCount = ref(31);
const specialtyCount = ref(310);
const provinces = ref([]);
const selectedProvinceName = ref("河南");
const activeRegion = ref("华中");
const catalogLoading = ref(true);
const catalogError = ref("");
const specialtyLoading = ref(false);
const restaurantLoading = ref(false);
const specialtyError = ref("");
const restaurantError = ref("");
const specialtyData = reactive({ total: 0, specialties: [], province: null });
const restaurantData = reactive({
  available: false,
  message: "",
  status: "waiting",
  updatedAt: "",
  restaurants: [],
});
const failedPhotos = reactive({});
const loadedPhotos = reactive({});
const regionOptions = ["全国", "华北", "东北", "华东", "华中", "华南", "西南", "西北"];
let provinceRequestSequence = 0;

const provinceGroups = computed(() => {
  const groups = [];
  provinces.value.forEach((province) => {
    let group = groups.find((item) => item.region === province.region);
    if (!group) {
      group = { region: province.region, items: [] };
      groups.push(group);
    }
    group.items.push(province);
  });
  return groups;
});

const railProvinces = computed(() => {
  if (activeRegion.value === "全国") return provinces.value;
  return provinces.value.filter((province) => province.region === activeRegion.value);
});

const currentProvince = computed(
  () => provinces.value.find((province) => province.name === selectedProvinceName.value) || null
);

function findProvince(name) {
  return provinces.value.find((province) => province.name === name);
}

async function loadProvinces() {
  catalogLoading.value = true;
  catalogError.value = "";
  try {
    const response = await regionalApi.provinces();
    const data = response.data || {};
    provinces.value = data.provinces || [];
    provinceCount.value = data.provinceCount || provinces.value.length;
    specialtyCount.value = data.specialtyCount || provinces.value.length * 10;
    catalogLoading.value = false;
    const queryProvince = findProvince(String(route.query.province || ""));
    const fallbackProvince = findProvince("河南") || provinces.value[0];
    const target = queryProvince || fallbackProvince;
    if (target) {
      selectedProvinceName.value = target.name;
      activeRegion.value = target.region;
      await syncProvinceQuery(target.name);
      await loadProvince(target.name);
    }
  } catch (error) {
    catalogError.value = "地区目录加载失败，请检查网络后重试。";
  } finally {
    catalogLoading.value = false;
  }
}

async function syncProvinceQuery(name) {
  if (route.name !== "regional" || String(route.query.province || "") === name) return;
  await router.replace({
    path: "/regional",
    query: { ...route.query, province: name },
  });
}

async function selectProvince(name, options = {}) {
  const province = findProvince(name);
  if (!province) return;
  selectedProvinceName.value = province.name;
  activeRegion.value = province.region;
  if (options.sync !== false) await syncProvinceQuery(province.name);
  if (options.load !== false) await loadProvince(province.name);
}

function onProvinceChange(name) {
  selectProvince(name);
}

function selectRegion(region) {
  activeRegion.value = region;
  if (region === "全国") return;
  const selected = findProvince(selectedProvinceName.value);
  if (selected && selected.region === region) return;
  const first = provinces.value.find((province) => province.region === region);
  if (first) selectProvince(first.name);
}

async function loadProvince(name) {
  const requestId = ++provinceRequestSequence;
  specialtyLoading.value = true;
  restaurantLoading.value = true;
  specialtyError.value = "";
  restaurantError.value = "";
  specialtyData.specialties = [];
  specialtyData.total = 0;
  restaurantData.restaurants = [];
  restaurantData.available = false;
  restaurantData.message = "";
  restaurantData.status = "loading";
  Object.keys(failedPhotos).forEach((key) => delete failedPhotos[key]);
  Object.keys(loadedPhotos).forEach((key) => delete loadedPhotos[key]);

  try {
    const [specialtyResult, restaurantResult] = await Promise.allSettled([
      regionalApi.specialties(name),
      regionalApi.restaurants(name),
    ]);
    if (requestId !== provinceRequestSequence) return;

    if (specialtyResult.status === "fulfilled") {
      const data = specialtyResult.value.data || {};
      specialtyData.province = data.province || null;
      specialtyData.total = data.total || 0;
      specialtyData.specialties = data.specialties || [];
    } else {
      specialtyError.value = "本省风物目录暂时没有加载成功，请稍后重试。";
    }

    if (restaurantResult.status === "fulfilled") {
      Object.assign(restaurantData, restaurantResult.value.data || {});
      restaurantData.restaurants = restaurantResult.value.data?.restaurants || [];
    } else {
      restaurantError.value = "餐厅数据请求失败，特产目录仍可正常浏览。";
      restaurantData.status = "error";
      restaurantData.message = restaurantError.value;
    }
  } catch (error) {
    if (requestId !== provinceRequestSequence) return;
    specialtyError.value = "本省风物目录暂时没有加载成功，请稍后重试。";
    restaurantError.value = "餐厅数据请求失败，特产目录仍可正常浏览。";
    restaurantData.status = "error";
    restaurantData.message = restaurantError.value;
  } finally {
    if (requestId === provinceRequestSequence) {
      specialtyLoading.value = false;
      restaurantLoading.value = false;
    }
  }
}

async function loadRestaurantsOnly() {
  const requestId = ++provinceRequestSequence;
  restaurantLoading.value = true;
  restaurantError.value = "";
  try {
    const response = await regionalApi.restaurants(selectedProvinceName.value);
    if (requestId !== provinceRequestSequence) return;
    Object.assign(restaurantData, response.data || {});
    restaurantData.restaurants = response.data?.restaurants || [];
  } catch (error) {
    if (requestId !== provinceRequestSequence) return;
    restaurantError.value = "餐厅数据请求失败，请稍后再试。";
  } finally {
    if (requestId === provinceRequestSequence) restaurantLoading.value = false;
  }
}

function markPhotoFailed(item) {
  failedPhotos[photoKey(item)] = true;
}

function photoKey(item) {
  return item.id || item.name;
}

function markPhotoLoaded(item) {
  loadedPhotos[photoKey(item)] = true;
}

function restaurantAddress(item) {
  return item.address || [item.city, item.district].filter(Boolean).join(" ") || "地址暂未获取";
}

watch(
  () => route.query.province,
  (name) => {
    const value = String(name || "");
    if (!value || value === selectedProvinceName.value || !findProvince(value)) return;
    selectProvince(value, { sync: false });
  }
);

onMounted(loadProvinces);
</script>

<style scoped>
.regional-page {
  padding-top: 24px;
}

.regional-hero {
  position: relative;
  max-width: 1220px;
  margin: 0 auto;
  padding: 56px 52px 48px;
  overflow: hidden;
  color: #fbf6ea;
  border-radius: 26px;
  background:
    radial-gradient(circle at 82% 12%, rgba(223, 181, 110, 0.26), transparent 31%),
    radial-gradient(circle at 8% 92%, rgba(128, 169, 132, 0.2), transparent 38%),
    linear-gradient(125deg, #253c2d 0%, #3d5035 46%, #74382f 100%);
  box-shadow: 0 24px 60px rgba(56, 43, 28, 0.18);
}

.regional-hero::before {
  content: "";
  position: absolute;
  inset: 0;
  opacity: 0.38;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.045) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.045) 1px, transparent 1px);
  background-size: 52px 52px;
  mask-image: linear-gradient(90deg, #000, transparent 92%);
}

.hero-orbit {
  position: absolute;
  border: 1px solid rgba(244, 225, 189, 0.16);
  border-radius: 50%;
  pointer-events: none;
}

.orbit-one {
  width: 480px;
  height: 480px;
  right: -180px;
  top: -220px;
}

.orbit-two {
  width: 680px;
  height: 680px;
  right: -280px;
  top: -320px;
}

.hero-grid {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: minmax(0, 1.04fr) minmax(380px, 0.96fr);
  gap: 54px;
  align-items: center;
}

.hero-eyebrow {
  display: inline-flex;
  align-items: center;
  gap: 9px;
  color: #ebd4ac;
  font-size: 12px;
  letter-spacing: 0.16em;
}

.hero-eyebrow i {
  width: 24px;
  height: 1px;
  background: #d5b479;
}

.hero-copy h1 {
  margin: 18px 0 18px;
  font-size: 44px;
  line-height: 1.3;
  letter-spacing: 0.04em;
}

.hero-copy h1 em {
  color: #e8c78f;
  font-style: normal;
}

.hero-copy > p {
  max-width: 570px;
  margin: 0;
  color: rgba(251, 246, 234, 0.76);
  font-size: 14px;
  line-height: 1.95;
}

.hero-stats {
  display: flex;
  align-items: stretch;
  margin-top: 34px;
}

.hero-stats > div {
  min-width: 128px;
  padding: 0 22px;
  border-left: 1px solid rgba(250, 239, 219, 0.18);
}

.hero-stats > div:first-child {
  padding-left: 0;
  border-left: 0;
}

.hero-stats strong {
  display: block;
  font-family: var(--serif);
  font-size: 29px;
  font-weight: 500;
  line-height: 1.1;
}

.hero-stats small {
  margin-left: 4px;
  color: rgba(251, 246, 234, 0.7);
  font-size: 11px;
}

.hero-stats span {
  display: block;
  margin-top: 6px;
  color: rgba(251, 246, 234, 0.48);
  font-size: 10.5px;
}

.province-picker {
  padding: 25px 24px 22px;
  color: var(--ink);
  border: 1px solid rgba(255, 255, 255, 0.22);
  border-radius: 20px;
  background: rgba(255, 252, 244, 0.96);
  box-shadow: 0 18px 44px rgba(17, 27, 18, 0.25);
  backdrop-filter: blur(12px);
}

.picker-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  margin-bottom: 18px;
}

.picker-heading span {
  color: var(--wine);
  font-size: 11px;
  letter-spacing: 0.18em;
}

.picker-heading h2 {
  margin-top: 5px;
  font-size: 21px;
}

.compass {
  width: 42px;
  height: 42px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  color: var(--green) !important;
  background: var(--green-soft);
  letter-spacing: 0 !important;
}

.province-select {
  width: 100%;
}

.province-select :deep(.el-select__wrapper) {
  min-height: 43px;
  border-radius: 10px;
  box-shadow: 0 0 0 1px var(--line) inset;
  background: #fffdf8;
}

.option-short {
  display: inline-grid;
  place-items: center;
  width: 22px;
  height: 22px;
  margin-right: 7px;
  border-radius: 6px;
  color: var(--wine);
  background: rgba(124, 45, 42, 0.08);
  font-family: var(--serif);
}

.option-extra {
  float: right;
  margin-left: 18px;
  color: #a69b8c;
  font-size: 11px;
}

.region-tabs {
  display: flex;
  gap: 4px;
  margin: 15px 0 12px;
  padding: 4px;
  overflow-x: auto;
  border-radius: 10px;
  background: #f2ecdf;
}

.region-tabs button {
  flex: 1 0 auto;
  padding: 7px 9px;
  border: 0;
  border-radius: 7px;
  color: var(--ink-soft);
  background: transparent;
  font: inherit;
  font-size: 11.5px;
  cursor: pointer;
  transition:
    background 0.18s ease,
    color 0.18s ease;
}

.region-tabs button:hover {
  color: var(--wine);
}

.region-tabs button.active {
  color: var(--wine);
  background: #fffdf8;
  box-shadow: 0 2px 9px rgba(86, 55, 28, 0.08);
  font-weight: 600;
}

.province-rail {
  display: flex;
  gap: 8px;
  padding-bottom: 3px;
  overflow-x: auto;
  scrollbar-width: thin;
}

.province-pill {
  display: inline-flex;
  align-items: center;
  flex: 0 0 auto;
  gap: 6px;
  padding: 5px 11px 5px 5px;
  border: 1px solid var(--line);
  border-radius: 999px;
  color: var(--ink-soft);
  background: #fffdf8;
  font: inherit;
  font-size: 11.5px;
  cursor: pointer;
}

.province-pill > span {
  display: grid;
  place-items: center;
  width: 23px;
  height: 23px;
  border-radius: 50%;
  color: var(--green);
  background: var(--green-soft);
  font-family: var(--serif);
}

.province-pill:hover,
.province-pill.active {
  border-color: rgba(124, 45, 42, 0.36);
  color: var(--wine);
}

.province-pill.active > span {
  color: #fff8ec;
  background: var(--wine);
}

.picker-hint {
  margin: 12px 0 0;
  color: #9b9183;
  font-size: 10.5px;
  line-height: 1.6;
}

.skeleton-rail {
  height: 35px;
}

.skeleton-pill {
  width: 72px;
  height: 30px;
  flex: 0 0 auto;
  border-radius: 999px;
  background: #eee5d5;
  animation: soft-pulse 1.5s ease-in-out infinite;
}

.regional-content {
  padding-top: 28px;
}

.content-alert {
  margin-bottom: 22px;
}

.inline-alert {
  border-radius: 12px;
}

.province-story {
  display: grid;
  grid-template-columns: auto minmax(0, 1fr) auto;
  gap: 22px;
  align-items: center;
  margin-bottom: 48px;
  padding: 24px 28px;
  border: 1px solid var(--line);
  border-radius: 18px;
  background: #fffdf8;
  box-shadow: var(--shadow-soft);
}

.province-seal {
  width: 64px;
  height: 64px;
  display: grid;
  place-items: center;
  border-radius: 18px;
  color: #fbf3e4;
  background: var(--wine);
  box-shadow: inset 0 0 0 1px rgba(255, 246, 228, 0.32);
  font-family: var(--serif);
  font-size: 31px;
}

.province-kicker {
  color: var(--green);
  font-size: 11px;
  letter-spacing: 0.16em;
}

.province-story-copy h2 {
  margin: 5px 0 7px;
  font-size: 23px;
}

.province-story-copy p {
  max-width: 700px;
  margin: 0;
  color: var(--ink-soft);
  font-size: 12.5px;
  line-height: 1.75;
}

.province-counts {
  display: flex;
  align-items: center;
  gap: 18px;
}

.province-counts div {
  text-align: center;
}

.province-counts strong {
  display: block;
  color: var(--wine);
  font-family: var(--serif);
  font-size: 27px;
  font-weight: 500;
}

.province-counts span {
  color: var(--ink-soft);
  font-size: 10px;
}

.province-counts i {
  width: 1px;
  height: 35px;
  background: var(--line);
}

.content-section {
  margin-bottom: 58px;
}

.section-kicker {
  display: block;
  margin: 0 0 6px 14px;
  color: var(--ochre);
  font-size: 9.5px;
  font-weight: 700;
  letter-spacing: 0.15em;
}

.section-head h2 {
  font-size: 26px;
}

.section-count {
  flex: 0 0 auto;
  padding: 6px 12px;
  border: 1px solid var(--line);
  border-radius: 999px;
  color: var(--ink-soft);
  background: #fffdf8;
  font-size: 11px;
}

.specialty-grid {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 13px;
}

.specialty-card {
  position: relative;
  min-height: 235px;
  display: flex;
  flex-direction: column;
  padding: 17px 17px 16px;
  overflow: hidden;
  border: 1px solid var(--line);
  border-radius: 15px;
  background: linear-gradient(160deg, rgba(255, 255, 255, 0.7), transparent 55%), #fffdf8;
  box-shadow: 0 5px 18px rgba(92, 64, 34, 0.045);
  transition:
    transform 0.2s ease,
    border-color 0.2s ease,
    box-shadow 0.2s ease;
}

.specialty-card::after {
  content: "乡";
  position: absolute;
  right: 8px;
  bottom: -12px;
  color: rgba(124, 45, 42, 0.035);
  font-family: var(--serif);
  font-size: 82px;
  line-height: 1;
  pointer-events: none;
}

.specialty-card:hover {
  z-index: 1;
  border-color: rgba(124, 45, 42, 0.28);
  box-shadow: 0 14px 30px rgba(90, 57, 28, 0.09);
  transform: translateY(-3px);
}

.specialty-card-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.specialty-index {
  color: #b8aa97;
  font-family: var(--serif);
  font-size: 11px;
  letter-spacing: 0.08em;
}

.specialty-category {
  padding: 2px 8px;
  border-radius: 999px;
  color: var(--green);
  background: var(--green-soft);
  font-size: 9.5px;
}

.specialty-title {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 18px 0 12px;
}

.specialty-mark {
  width: 40px;
  height: 40px;
  display: grid;
  place-items: center;
  flex: 0 0 auto;
  border: 1px solid rgba(124, 45, 42, 0.18);
  border-radius: 50%;
  color: var(--wine);
  background: rgba(124, 45, 42, 0.055);
  font-family: var(--serif);
  font-size: 18px;
}

.specialty-title h3 {
  overflow: hidden;
  font-size: 16px;
  line-height: 1.35;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.specialty-title p {
  display: flex;
  align-items: center;
  gap: 3px;
  margin: 4px 0 0;
  color: var(--ink-soft);
  font-size: 10.5px;
}

.specialty-reason {
  position: relative;
  z-index: 1;
  flex: 1;
  margin: 0 0 14px;
  color: #665d52;
  font-size: 11.5px;
  line-height: 1.75;
}

.specialty-tags {
  position: relative;
  z-index: 1;
  display: flex;
  flex-wrap: wrap;
  gap: 5px 8px;
}

.specialty-tags span {
  color: #a17a45;
  font-size: 9.5px;
}

.specialty-skeleton {
  gap: 15px;
}

.specialty-skeleton > span {
  height: 12px;
  border-radius: 6px;
  background: #eee5d5;
  animation: soft-pulse 1.5s ease-in-out infinite;
}

.specialty-skeleton > span:nth-child(1) {
  width: 35%;
}

.specialty-skeleton > span:nth-child(2) {
  width: 68%;
  height: 24px;
  margin-top: 18px;
}

.specialty-skeleton > span:nth-child(3) {
  width: 100%;
  height: 52px;
}

.specialty-skeleton > span:nth-child(4) {
  width: 45%;
}

.restaurant-head {
  align-items: center;
}

.restaurant-source {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 9px 13px;
  border: 1px solid rgba(62, 107, 79, 0.16);
  border-radius: 11px;
  background: var(--green-soft);
}

.source-dot {
  width: 8px;
  height: 8px;
  flex: 0 0 auto;
  border-radius: 50%;
  background: var(--green);
  box-shadow: 0 0 0 4px rgba(62, 107, 79, 0.1);
}

.restaurant-source strong,
.restaurant-source small {
  display: block;
}

.restaurant-source strong {
  color: var(--green);
  font-size: 11.5px;
}

.restaurant-source small {
  margin-top: 2px;
  color: #789080;
  font-size: 9.5px;
}

.restaurant-source.offline {
  border-color: rgba(192, 138, 62, 0.22);
  background: #f7efe1;
}

.restaurant-source.offline .source-dot {
  background: var(--ochre);
  box-shadow: 0 0 0 4px rgba(192, 138, 62, 0.1);
}

.restaurant-source.offline strong {
  color: #9a6b2d;
}

.restaurant-source.offline small {
  color: #a58b66;
}

.restaurant-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.restaurant-card {
  overflow: hidden;
  border: 1px solid var(--line);
  border-radius: 15px;
  background: #fffdf8;
  box-shadow: 0 6px 20px rgba(88, 59, 31, 0.055);
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease;
}

.restaurant-card:hover {
  box-shadow: 0 15px 32px rgba(88, 59, 31, 0.1);
  transform: translateY(-3px);
}

.restaurant-media {
  position: relative;
  height: 135px;
  overflow: hidden;
  background: #ede4d5;
}

.restaurant-shimmer {
  position: absolute;
  inset: 0;
  background: linear-gradient(100deg, #ece2d2 18%, #f8f1e5 40%, #ece2d2 62%);
  background-size: 220% 100%;
  animation: restaurant-shimmer 1.6s linear infinite;
}

@keyframes restaurant-shimmer {
  from {
    background-position: 140% 0;
  }
  to {
    background-position: -40% 0;
  }
}

.restaurant-media img {
  width: 100%;
  height: 100%;
  display: block;
  object-fit: cover;
  opacity: 0;
  position: relative;
  transition:
    opacity 0.35s ease,
    transform 0.4s ease;
}

.restaurant-media img.is-loaded {
  opacity: 1;
}

.restaurant-card:hover .restaurant-media img {
  transform: scale(1.035);
}

.restaurant-photo-fallback {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: rgba(62, 107, 79, 0.62);
  background:
    radial-gradient(circle at 30% 30%, rgba(255, 255, 255, 0.7), transparent 42%),
    linear-gradient(145deg, #e6eee2, #f4ead9);
}

.restaurant-photo-fallback span {
  max-width: 80%;
  overflow: hidden;
  color: #829080;
  font-size: 10px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.restaurant-rating {
  position: absolute;
  right: 10px;
  top: 10px;
  display: flex;
  align-items: center;
  gap: 3px;
  padding: 4px 8px;
  border-radius: 999px;
  color: #fff9e9;
  background: rgba(49, 71, 51, 0.86);
  backdrop-filter: blur(4px);
  font-size: 10.5px;
}

.restaurant-rating .el-icon {
  color: #f0c56a;
}

.restaurant-body {
  padding: 14px 14px 13px;
}

.restaurant-body h3 {
  overflow: hidden;
  font-size: 16px;
  line-height: 1.4;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.restaurant-address {
  min-height: 34px;
  display: flex;
  align-items: flex-start;
  gap: 4px;
  margin: 7px 0 8px;
  color: var(--ink-soft);
  font-size: 10.5px;
  line-height: 1.55;
}

.restaurant-address .el-icon {
  margin-top: 1px;
  flex: 0 0 auto;
  color: var(--ochre);
}

.restaurant-facts {
  display: flex;
  flex-wrap: wrap;
  gap: 5px 10px;
  min-height: 18px;
  color: #7d6f5e;
  font-size: 10px;
}

.restaurant-facts span {
  display: inline-flex;
  align-items: center;
  gap: 3px;
}

.restaurant-tags {
  display: flex;
  gap: 5px;
  margin-top: 8px;
  overflow: hidden;
}

.restaurant-tags span {
  flex: 0 0 auto;
  max-width: 92px;
  padding: 2px 6px;
  overflow: hidden;
  border-radius: 4px;
  color: #8b7454;
  background: #f5eee2;
  font-size: 9px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.restaurant-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px dashed var(--line);
}

.phone-link,
.map-link {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 9.5px;
}

.phone-link {
  max-width: 48%;
  overflow: hidden;
  color: var(--ink-soft);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.muted-link {
  color: #aaa194;
}

.map-link {
  flex: 0 0 auto;
  color: var(--wine);
}

.map-link:hover {
  text-decoration: underline;
}

.restaurant-fallback {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 26px 28px;
  border: 1px dashed #d8c9b5;
  border-radius: 16px;
  background: rgba(255, 253, 248, 0.65);
}

.fallback-icon {
  width: 56px;
  height: 56px;
  display: grid;
  place-items: center;
  flex: 0 0 auto;
  border-radius: 50%;
  color: var(--green);
  background: var(--green-soft);
}

.restaurant-fallback > div:nth-child(2) {
  flex: 1;
}

.restaurant-fallback h3 {
  margin-bottom: 5px;
  font-size: 17px;
}

.restaurant-fallback p {
  margin: 0;
  color: var(--ink-soft);
  font-size: 12px;
}

.restaurant-skeleton {
  min-height: 280px;
}

.restaurant-skeleton .skeleton-photo {
  display: block;
  height: 135px;
  background: #e9dfd0;
  animation: soft-pulse 1.5s ease-in-out infinite;
}

.restaurant-skeleton > div {
  padding: 16px;
}

.restaurant-skeleton > div span {
  display: block;
  height: 10px;
  margin-bottom: 10px;
  border-radius: 5px;
  background: #eee5d5;
  animation: soft-pulse 1.5s ease-in-out infinite;
}

.restaurant-skeleton > div span:nth-child(1) {
  width: 72%;
  height: 18px;
}

.restaurant-skeleton > div span:nth-child(2) {
  width: 92%;
}

.restaurant-skeleton > div span:nth-child(3) {
  width: 48%;
}

.region-tabs button:focus-visible,
.province-pill:focus-visible,
.map-link:focus-visible,
.phone-link:focus-visible {
  outline: 2px solid var(--wine);
  outline-offset: 2px;
}

@keyframes soft-pulse {
  0%,
  100% {
    opacity: 0.62;
  }
  50% {
    opacity: 1;
  }
}

@media (max-width: 1080px) {
  .regional-hero {
    margin: 0 14px;
    padding: 40px 32px;
  }

  .hero-grid {
    grid-template-columns: 1fr;
    gap: 32px;
  }

  .hero-copy {
    max-width: 720px;
  }

  .province-picker {
    max-width: 720px;
  }

  .specialty-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .restaurant-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 720px) {
  .regional-page {
    padding-top: 12px;
  }

  .regional-hero {
    margin: 0 10px;
    padding: 28px 18px 22px;
    border-radius: 18px;
  }

  .hero-copy h1 {
    font-size: 30px;
  }

  .hero-copy > p {
    font-size: 12.5px;
  }

  .hero-stats {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    margin-top: 24px;
  }

  .hero-stats > div {
    min-width: 0;
    padding: 0 9px;
  }

  .hero-stats strong {
    font-size: 22px;
  }

  .hero-stats span {
    display: none;
  }

  .province-picker {
    padding: 20px 16px 17px;
  }

  .picker-heading h2 {
    font-size: 18px;
  }

  .compass {
    width: 36px;
    height: 36px;
  }

  .region-tabs {
    justify-content: flex-start;
  }

  .region-tabs button {
    flex: 0 0 auto;
    padding: 7px 11px;
  }

  .province-story {
    grid-template-columns: auto minmax(0, 1fr);
    gap: 14px;
    padding: 18px 16px;
  }

  .province-seal {
    width: 50px;
    height: 50px;
    border-radius: 14px;
    font-size: 24px;
  }

  .province-story-copy h2 {
    font-size: 18px;
  }

  .province-counts {
    display: none;
  }

  .section-head h2 {
    font-size: 22px;
  }

  .section-count {
    display: none;
  }

  .specialty-grid,
  .restaurant-grid {
    grid-template-columns: 1fr;
  }

  .specialty-card {
    min-height: 0;
  }

  .restaurant-media {
    height: 190px;
  }

  .restaurant-head {
    align-items: flex-start;
    flex-direction: column;
  }

  .restaurant-source {
    align-self: stretch;
  }

  .restaurant-fallback {
    align-items: flex-start;
    flex-direction: column;
    padding: 20px;
  }

  .restaurant-fallback .el-button {
    width: 100%;
  }
}

@media (prefers-reduced-motion: reduce) {
  .specialty-card,
  .restaurant-card,
  .restaurant-media img,
  .region-tabs button {
    transition: none;
  }

  .specialty-card:hover,
  .restaurant-card:hover,
  .restaurant-card:hover .restaurant-media img {
    transform: none;
  }

  .skeleton-pill,
  .specialty-skeleton > span,
  .restaurant-skeleton .skeleton-photo,
  .restaurant-skeleton > div span,
  .restaurant-shimmer {
    animation: none;
  }
}
</style>
