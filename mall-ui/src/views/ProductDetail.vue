<template>
  <div class="page" v-loading="loading">
    <div class="crumb">
      <router-link to="/">首页</router-link>
      <el-icon><ArrowRight /></el-icon>
      <router-link to="/products">全部商品</router-link>
      <el-icon><ArrowRight /></el-icon>
      <span class="current">{{ product.name }}</span>
    </div>

    <el-result
      v-if="loadError"
      :icon="loadErrorIcon"
      :title="loadErrorTitle"
      :sub-title="loadErrorSubtitle"
      class="load-error card"
    >
      <template #extra>
        <el-button type="primary" @click="load">重新加载</el-button>
        <router-link to="/products"><el-button>返回商品列表</el-button></router-link>
      </template>
    </el-result>

    <div v-else-if="product.id" class="detail-card card">
      <div class="gallery">
        <div class="main-img">
          <img
            :src="resolveImage(activeImage)"
            :alt="product.name"
            loading="eager"
            fetchpriority="high"
            @error="applyImageFallback"
          />
        </div>
        <div v-if="images.length > 1" class="thumbs" aria-label="商品图片">
          <button
            v-for="img in images"
            :key="img"
            type="button"
            :class="['thumb', { active: img === activeImage }]"
            :aria-label="'查看第 ' + (images.indexOf(img) + 1) + ' 张商品图片'"
            :aria-pressed="img === activeImage"
            @click="activeImage = img"
          >
            <img :src="resolveImage(img)" alt="" loading="lazy" @error="applyImageFallback" />
          </button>
        </div>
      </div>

      <div class="info">
        <div class="info-head">
          <span class="cat-tag">{{ product.categoryName }}</span>
          <h1>{{ product.name }}</h1>
          <p class="subtitle">{{ product.subtitle }}</p>
        </div>

        <div class="price-panel">
          <div class="price-line">
            <span class="label">乡味价</span>
            <span class="price big"><span class="unit">¥</span>{{ money(product.price) }}</span>
            <span
              v-if="product.originalPrice && Number(product.originalPrice) > Number(product.price)"
              class="origin"
            >
              ¥{{ money(product.originalPrice) }}
            </span>
            <span class="unit-text">/ {{ product.unit }}</span>
          </div>
          <div class="sales-line">
            <span>已售 {{ product.sales }} 件</span>
            <span>库存 {{ product.stock }} 件</span>
            <span>评分 {{ ratingText }}</span>
          </div>
        </div>

        <div class="attrs">
          <div class="attr-row">
            <span class="attr-label">产　　地</span>
            <span>{{ product.origin }}</span>
          </div>
          <div class="attr-row">
            <span class="attr-label">规　　格</span>
            <span>{{ product.spec }}</span>
          </div>
          <div class="attr-row">
            <span class="attr-label">发货店铺</span>
            <router-link :to="'/shop/' + product.shopId" class="shop-link"
              >{{ product.shopName }} →</router-link
            >
          </div>
        </div>

        <div class="qty-row">
          <span class="attr-label">数　　量</span>
          <el-input-number
            v-model="quantity"
            :min="1"
            :max="Math.max(1, purchaseLimit)"
            :disabled="!inStock"
          />
          <span class="stock-tip">
            {{ inStock ? "每单限购 " + purchaseLimit + " 件" : "暂时售罄" }}
          </span>
        </div>

        <div class="actions">
          <el-button
            type="primary"
            size="large"
            :icon="ShoppingCart"
            :loading="adding"
            :disabled="!inStock"
            @click="addToCart"
            >加入购物车</el-button
          >
          <el-button type="success" size="large" :disabled="!inStock" @click="buyNow"
            >立即购买</el-button
          >
          <el-button size="large" :icon="favorite ? StarFilled : Star" @click="toggleFavorite">
            {{ favorite ? "已收藏" : "收藏" }}
          </el-button>
        </div>

        <div class="promise">
          <span
            ><el-icon><CircleCheck /></el-icon> 产地直发</span
          >
          <span
            ><el-icon><Van /></el-icon> 48 小时发货</span
          >
          <span
            ><el-icon><Umbrella /></el-icon> 坏果包赔</span
          >
        </div>
      </div>
    </div>

    <div v-if="!loadError && product.id" class="detail-body">
      <div class="detail-main card">
        <el-tabs v-model="tab">
          <el-tab-pane label="商品详情" name="detail">
            <div class="desc-block">
              <h3>关于这件特产</h3>
              <p>{{ product.description }}</p>
              <div class="desc-images">
                <img
                  v-for="img in images"
                  :key="img"
                  :src="resolveImage(img)"
                  alt="商品详情图"
                  loading="lazy"
                  @error="applyImageFallback"
                />
              </div>
              <div class="spec-table">
                <div>
                  <span>商品名称</span><strong>{{ product.name }}</strong>
                </div>
                <div>
                  <span>产地</span><strong>{{ product.origin }}</strong>
                </div>
                <div>
                  <span>规格</span><strong>{{ product.spec }}</strong>
                </div>
                <div><span>储存建议</span><strong>阴凉干燥处密封保存，开封后尽快食用</strong></div>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane :label="'商品评价(' + reviewTotal + ')'" name="reviews">
            <div v-if="reviews.length" class="review-list">
              <div v-for="item in reviews" :key="item.id" class="review-item">
                <img
                  :src="resolveImage(item.avatar || '/images/avatar/default.svg')"
                  alt=""
                  loading="lazy"
                  @error="applyAvatarFallback"
                />
                <div class="review-main">
                  <div class="review-top">
                    <strong>{{ item.userName }}</strong>
                    <el-rate :model-value="item.rating" disabled size="small" />
                    <span class="review-time">{{ item.createTime }}</span>
                  </div>
                  <p>{{ item.content }}</p>
                  <div v-if="item.reply" class="reply">商家回复：{{ item.reply }}</div>
                </div>
              </div>
            </div>
            <el-empty v-else description="还没有评价，等你来做第一个" />
          </el-tab-pane>
          <el-tab-pane label="店铺信息" name="shop">
            <div v-if="shop" class="shop-detail">
              <img
                :src="resolveImage(shop.logo)"
                alt=""
                loading="lazy"
                @error="applyImageFallback"
              />
              <div>
                <h3>{{ shop.name }}</h3>
                <p>{{ shop.description }}</p>
                <div class="shop-meta">
                  <span
                    ><el-icon><Location /></el-icon> {{ shop.province }}{{ shop.city
                    }}{{ shop.address }}</span
                  >
                  <span
                    ><el-icon><Phone /></el-icon> {{ shop.contactPhone }}</span
                  >
                </div>
                <router-link :to="'/shop/' + shop.id" class="shop-link">进入店铺 →</router-link>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>

      <aside class="detail-side">
        <div class="side-head">同店推荐</div>
        <router-link
          v-for="item in related"
          :key="item.id"
          :to="'/product/' + item.id"
          class="side-product"
        >
          <img
            :src="resolveImage(item.mainImage)"
            alt=""
            loading="lazy"
            @error="applyImageFallback"
          />
          <div>
            <p>{{ item.name }}</p>
            <span class="price">¥{{ money(item.price) }}</span>
          </div>
        </router-link>
        <div v-if="!related.length" class="side-empty">暂无推荐</div>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import {
  ArrowRight,
  CircleCheck,
  ShoppingCart,
  Star,
  StarFilled,
  Umbrella,
  Van,
  Location,
  Phone,
} from "@element-plus/icons-vue";
import { cartApi, favoriteApi, productApi } from "../api";
import { webpImage } from "../utils/image";
import { useCartStore } from "../store/cart";
import { useUserStore } from "../store/user";

const route = useRoute();
const router = useRouter();
const cartStore = useCartStore();
const userStore = useUserStore();

const product = ref({});
const shop = ref(null);
const related = ref([]);
const reviews = ref([]);
const reviewTotal = ref(0);
const loading = ref(false);
const quantity = ref(1);
const tab = ref("detail");
const favorite = ref(false);
const activeImage = ref("");
const loadError = ref("");
const adding = ref(false);
let detailRequestId = 0;

const fallbackImage = "/images/product-placeholder.svg";

const images = computed(() => {
  if (!product.value.detailImages) return [product.value.mainImage || fallbackImage];
  const list = product.value.detailImages.split(",").filter(Boolean);
  return list.length ? list : [product.value.mainImage || fallbackImage];
});

const inStock = computed(() => Number(product.value.stock || 0) > 0);
const purchaseLimit = computed(() => Math.min(Number(product.value.stock || 0), 20));
const ratingText = computed(() => {
  const rating = Number(product.value.rating || 0);
  return rating > 0 ? rating.toFixed(1) : "暂无评分";
});
const loadErrorTitle = computed(() =>
  loadError.value.includes("下架") ? "商品已下架" : "商品暂时无法加载"
);
const loadErrorSubtitle = computed(() =>
  loadError.value.includes("下架")
    ? "该商品已停止销售，您可以返回商品列表看看其他家乡好物。"
    : loadError.value
);
const loadErrorIcon = computed(() => (loadError.value.includes("下架") ? "warning" : "error"));

function money(value) {
  return Number(value || 0).toFixed(2);
}

function resolveImage(value) {
  return webpImage(value) || fallbackImage;
}

function applyImageFallback(event) {
  const image = event.target;
  if (image.getAttribute("src") === fallbackImage) return;
  image.src = fallbackImage;
}

function applyAvatarFallback(event) {
  const image = event.target;
  const avatarFallback = "/images/avatar/default.svg";
  if (image.getAttribute("src") === avatarFallback) return;
  image.src = avatarFallback;
}

async function load() {
  const requestId = ++detailRequestId;
  loading.value = true;
  loadError.value = "";
  product.value = {};
  shop.value = null;
  related.value = [];
  reviews.value = [];
  reviewTotal.value = 0;
  try {
    const res = await productApi.detail(route.params.id);
    if (requestId !== detailRequestId) return;
    product.value = res.data;
    favorite.value = Boolean(res.data.favorite);
    activeImage.value = res.data.mainImage || fallbackImage;
    quantity.value = 1;

    const [reviewResult, shopResult, relatedResult] = await Promise.allSettled([
      productApi.reviews(route.params.id, { pageNum: 1, pageSize: 5 }),
      productApi.shopDetail(res.data.shopId),
      productApi.shopProducts(res.data.shopId, { pageNum: 1, pageSize: 4 }),
    ]);
    if (reviewResult.status === "fulfilled") {
      if (requestId !== detailRequestId) return;
      reviews.value = reviewResult.value.data.records || [];
      reviewTotal.value = reviewResult.value.data.total || 0;
    }
    if (shopResult.status === "fulfilled") {
      if (requestId !== detailRequestId) return;
      shop.value = shopResult.value.data;
    }
    if (relatedResult.status === "fulfilled") {
      if (requestId !== detailRequestId) return;
      related.value = (relatedResult.value.data.records || [])
        .filter((item) => item.id !== res.data.id)
        .slice(0, 3);
    }
  } catch (error) {
    if (requestId !== detailRequestId) return;
    loadError.value = error.message || "请检查网络连接后重试";
  } finally {
    if (requestId === detailRequestId) {
      loading.value = false;
    }
  }
}

function requireLogin() {
  if (!userStore.isLogin) {
    ElMessage.warning("请先登录");
    router.push({ path: "/login", query: { redirect: route.fullPath } });
    return false;
  }
  return true;
}

async function addToCart() {
  if (!requireLogin()) return;
  if (!inStock.value) {
    ElMessage.warning("该商品暂时售罄");
    return;
  }
  adding.value = true;
  try {
    await cartApi.add({ productId: product.value.id, quantity: quantity.value });
    ElMessage.success("已加入购物车");
    await cartStore.load();
  } finally {
    adding.value = false;
  }
}

function buyNow() {
  if (!requireLogin()) return;
  if (!inStock.value) {
    ElMessage.warning("该商品暂时售罄");
    return;
  }
  router.push({
    path: "/checkout",
    query: { mode: "direct", productId: product.value.id, quantity: quantity.value },
  });
}

async function toggleFavorite() {
  if (!requireLogin()) return;
  if (favorite.value) {
    await favoriteApi.remove(product.value.id);
    favorite.value = false;
    ElMessage.success("已取消收藏");
  } else {
    await favoriteApi.add(product.value.id);
    favorite.value = true;
    ElMessage.success("已收藏");
  }
}

onMounted(load);
watch(() => route.params.id, load);
</script>
<style scoped>
/* 面包屑 */
.crumb {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 18px;
  font-size: 12.5px;
  color: var(--ink-faint);
}

.crumb .el-icon {
  font-size: 12px;
  opacity: 0.6;
}

.crumb a {
  transition: color var(--dur-fast) ease;
}

.crumb a:hover {
  color: var(--wine);
}

.crumb .current {
  color: var(--ink);
  font-weight: 500;
}

/* ---------- 主信息卡 ---------- */
.detail-card {
  display: grid;
  grid-template-columns: 470px 1fr;
  gap: 40px;
  padding: 30px;
}

.gallery {
  min-width: 0;
}

.main-img {
  position: relative;
  aspect-ratio: 1 / 1;
  border-radius: 18px;
  overflow: hidden;
  background: var(--paper-deep);
  box-shadow: var(--shadow-soft);
}

.main-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.7s var(--ease-out);
}

.main-img:hover img {
  transform: scale(1.04);
}

.thumbs {
  display: flex;
  gap: 10px;
  margin-top: 14px;
}

.thumb {
  width: 68px;
  height: 68px;
  padding: 0;
  font: inherit;
  background: var(--paper-deep);
  border-radius: 10px;
  overflow: hidden;
  border: 2px solid transparent;
  cursor: pointer;
  transition:
    border-color var(--dur-fast) ease,
    transform var(--dur-fast) var(--ease-out),
    box-shadow var(--dur-fast) ease;
}

.thumb:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-soft);
}

.thumb:focus-visible {
  outline: 2px solid var(--wine);
  outline-offset: 2px;
}

.thumb.active {
  border-color: var(--wine);
  box-shadow: 0 6px 14px rgba(124, 45, 42, 0.18);
}

.thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 右侧信息 */
.info {
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.cat-tag {
  display: inline-flex;
  align-items: center;
  font-size: 11.5px;
  color: var(--green);
  background: var(--green-soft);
  border: 1px solid var(--green-100);
  padding: 3px 11px;
  border-radius: var(--radius-pill);
}

.info-head h1 {
  font-size: 28px;
  margin: 13px 0 9px;
  line-height: 1.4;
}

.subtitle {
  margin: 0;
  font-size: 13.5px;
  color: var(--ink-soft);
  line-height: 1.75;
}

/* 价格面板 */
.price-panel {
  margin: 22px 0;
  position: relative;
  background: linear-gradient(120deg, #fdf1df 0%, #fbf3e4 60%, #fdf8ee 100%);
  border: 1px solid #f0e2cb;
  border-radius: 16px;
  padding: 18px 20px;
  overflow: hidden;
}

.price-panel::before {
  content: "";
  position: absolute;
  right: -30px;
  top: -30px;
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(192, 138, 62, 0.16), transparent 70%);
  pointer-events: none;
}

.price-line {
  position: relative;
  display: flex;
  align-items: baseline;
  gap: 10px;
  flex-wrap: wrap;
}

.label {
  font-size: 12.5px;
  color: var(--ink-soft);
  background: rgba(124, 45, 42, 0.08);
  color: var(--wine);
  padding: 2px 9px;
  border-radius: var(--radius-pill);
  align-self: center;
}

.price.big {
  font-size: 34px;
  line-height: 1.1;
}

.origin {
  font-size: 13px;
  color: #b3a894;
  text-decoration: line-through;
}

.unit-text {
  font-size: 12.5px;
  color: var(--ink-faint);
}

.sales-line {
  position: relative;
  display: flex;
  gap: 22px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed rgba(192, 138, 62, 0.3);
  font-size: 12.5px;
  color: var(--ink-soft);
}

/* 属性行 */
.attrs {
  border-top: 1px dashed var(--line);
  padding-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  font-size: 13.5px;
}

.attr-row {
  display: flex;
  gap: 16px;
  align-items: center;
}

.attr-label {
  color: var(--ink-faint);
  font-size: 12.5px;
  letter-spacing: 0.05em;
  flex-shrink: 0;
}

.shop-link {
  color: var(--wine);
  font-size: 13px;
  font-weight: 500;
  transition: transform var(--dur-fast) var(--ease-out);
  display: inline-block;
}

.shop-link:hover {
  transform: translateX(3px);
}

.qty-row {
  display: flex;
  align-items: center;
  gap: 16px;
  margin: 22px 0 4px;
}

.stock-tip {
  font-size: 12px;
  color: var(--ink-faint);
}

/* 购买按钮 */
.actions {
  display: flex;
  gap: 12px;
  margin: 22px 0 18px;
  flex-wrap: wrap;
}

.actions :deep(.el-button) {
  min-width: 132px;
  font-weight: 600;
  letter-spacing: 0.06em;
}

.promise {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
  font-size: 12.5px;
  color: var(--green);
  border-top: 1px dashed var(--line);
  padding-top: 16px;
  margin-top: auto;
}

.promise span {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

/* ---------- 下半部分 ---------- */
.detail-body {
  display: grid;
  grid-template-columns: 1fr 292px;
  gap: 24px;
  margin-top: 26px;
  align-items: start;
}

.detail-main {
  padding: 8px 28px 32px;
}

.detail-main :deep(.el-tabs__header) {
  margin-bottom: 18px;
}

.desc-block h3 {
  font-size: 18px;
  margin: 12px 0 12px;
}

.desc-block p {
  font-size: 13.5px;
  line-height: 2.05;
  color: #4f483f;
  margin: 0 0 20px;
}

.desc-images {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 14px;
}

.desc-images img {
  width: 100%;
  border-radius: 14px;
  aspect-ratio: 4 / 3;
  object-fit: cover;
  box-shadow: var(--shadow-xs);
}

.spec-table {
  margin-top: 24px;
  border-top: 1px solid var(--line);
  border-radius: 0 0 var(--radius-sm) var(--radius-sm);
  overflow: hidden;
}

.spec-table div {
  display: grid;
  grid-template-columns: 120px 1fr;
  padding: 12px 14px;
  border-bottom: 1px solid var(--line-soft);
  font-size: 13px;
}

.spec-table div:nth-child(odd) {
  background: var(--surface-2);
}

.spec-table span {
  color: var(--ink-faint);
}

/* 评价 */
.review-list {
  display: flex;
  flex-direction: column;
  gap: 18px;
  padding: 8px 0;
}

.review-item {
  display: flex;
  gap: 13px;
  padding-bottom: 18px;
  border-bottom: 1px dashed var(--line-soft);
}

.review-item:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.review-item img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  flex-shrink: 0;
  border: 1px solid var(--line);
}

.review-main {
  flex: 1;
  min-width: 0;
}

.review-top {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
}

.review-time {
  margin-left: auto;
  font-size: 11.5px;
  color: var(--ink-faint);
}

.review-main p {
  margin: 7px 0 0;
  font-size: 13.5px;
  line-height: 1.85;
  color: #4f483f;
}

.reply {
  margin-top: 9px;
  background: var(--paper-deep);
  border-left: 3px solid var(--ochre);
  border-radius: 0 8px 8px 0;
  padding: 9px 13px;
  font-size: 12.5px;
  color: var(--ink-soft);
}

/* 店铺信息 */
.shop-detail {
  display: flex;
  gap: 20px;
  padding: 18px 0;
}

.shop-detail img {
  width: 112px;
  height: 112px;
  border-radius: 16px;
  object-fit: cover;
  border: 1px solid var(--line);
}

.shop-detail h3 {
  font-size: 18px;
  margin-bottom: 8px;
}

.shop-detail p {
  margin: 0 0 11px;
  font-size: 13px;
  color: var(--ink-soft);
  line-height: 1.85;
}

.shop-meta {
  display: flex;
  gap: 20px;
  font-size: 12.5px;
  color: #8a8171;
  margin-bottom: 10px;
}

.shop-meta span {
  display: flex;
  align-items: center;
  gap: 5px;
}

/* 同店推荐 */
.detail-side {
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: var(--radius);
  padding: 18px;
  position: sticky;
  top: var(--sticky-offset);
  box-shadow: var(--shadow-soft);
}

.side-head {
  position: relative;
  font-family: var(--serif);
  font-size: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--line);
  margin-bottom: 6px;
}

.side-head::after {
  content: "";
  position: absolute;
  left: 0;
  bottom: -1px;
  width: 30px;
  height: 2px;
  border-radius: 2px;
  background: var(--wine);
}

.side-product {
  display: flex;
  gap: 11px;
  padding: 11px 8px;
  margin: 0 -8px;
  border-bottom: 1px dashed var(--line);
  border-radius: 10px;
  transition: background-color var(--dur-fast) ease;
}

.side-product:last-child {
  border-bottom: none;
}

.side-product:hover {
  background: var(--wine-50);
}

.side-product img {
  width: 64px;
  height: 64px;
  border-radius: 10px;
  object-fit: cover;
  flex-shrink: 0;
}

.side-product p {
  margin: 2px 0 7px;
  font-size: 13px;
  line-height: 1.5;
  transition: color var(--dur-fast) ease;
}

.side-product .price {
  font-size: 15px;
}

.side-product:hover p {
  color: var(--wine);
}

.side-empty {
  font-size: 12.5px;
  color: var(--ink-faint);
  padding: 22px 0;
  text-align: center;
}

.load-error {
  padding: 20px;
}

/* 响应式 */
@media (max-width: 1080px) {
  .detail-card {
    grid-template-columns: 1fr;
    gap: 26px;
  }

  .detail-body {
    grid-template-columns: 1fr;
  }

  .detail-side {
    position: static;
  }
}

@media (max-width: 720px) {
  .detail-card {
    gap: 20px;
    padding: 16px;
  }

  .info-head h1 {
    font-size: 22px;
  }

  .price.big {
    font-size: 28px;
  }

  .sales-line,
  .promise {
    flex-wrap: wrap;
    gap: 8px 18px;
  }

  .qty-row {
    flex-wrap: wrap;
    gap: 10px 14px;
  }

  .actions :deep(.el-button) {
    flex: 1 1 130px;
    margin-left: 0;
    min-width: 0;
  }

  .thumbs {
    overflow-x: auto;
    padding-bottom: 4px;
  }

  .detail-main {
    padding: 6px 16px 24px;
  }

  .desc-images {
    grid-template-columns: 1fr;
  }

  .shop-detail {
    flex-direction: column;
  }

  .shop-meta {
    flex-direction: column;
    gap: 6px;
  }

  .spec-table div {
    grid-template-columns: 92px 1fr;
  }
}

@media (prefers-reduced-motion: reduce) {
  .thumb,
  .side-product,
  .main-img img,
  .shop-link {
    transition: none;
  }

  .main-img:hover img,
  .thumb:hover,
  .shop-link:hover {
    transform: none;
  }
}
</style>
