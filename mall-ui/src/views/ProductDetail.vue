<template>
  <div class="page" v-loading="loading">
    <div class="crumb">
      <router-link to="/">首页</router-link>
      <span>/</span>
      <router-link to="/products">全部商品</router-link>
      <span>/</span>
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
.crumb {
  font-size: 12.5px;
  color: #a39a8c;
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.crumb a:hover {
  color: var(--wine);
}

.crumb .current {
  color: var(--ink);
}

.detail-card {
  display: grid;
  grid-template-columns: 460px 1fr;
  gap: 36px;
  padding: 28px;
}

.main-img {
  aspect-ratio: 1 / 1;
  border-radius: 14px;
  overflow: hidden;
  background: var(--paper-deep);
}

.main-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.thumbs {
  display: flex;
  gap: 10px;
  margin-top: 12px;
}

.thumb {
  width: 66px;
  height: 66px;
  padding: 0;
  font: inherit;
  background: var(--paper-deep);
  border-radius: 8px;
  overflow: hidden;
  border: 2px solid transparent;
  cursor: pointer;
}

.thumb:focus-visible {
  outline: 2px solid var(--wine);
  outline-offset: 2px;
}

.thumb.active {
  border-color: var(--wine);
}

.thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cat-tag {
  font-size: 11.5px;
  color: var(--green);
  background: var(--green-soft);
  padding: 3px 10px;
  border-radius: 999px;
}

.info-head h1 {
  font-size: 27px;
  margin: 12px 0 8px;
  line-height: 1.4;
}

.subtitle {
  margin: 0;
  font-size: 13.5px;
  color: var(--ink-soft);
}

.price-panel {
  margin: 20px 0;
  background: linear-gradient(120deg, #fdf3e6, #fbf6ec);
  border: 1px solid #f0e2cb;
  border-radius: 12px;
  padding: 16px 18px;
}

.price-line {
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.label {
  font-size: 12.5px;
  color: var(--ink-soft);
}

.price.big {
  font-size: 32px;
}

.origin {
  font-size: 13px;
  color: #b3a894;
  text-decoration: line-through;
}

.unit-text {
  font-size: 12.5px;
  color: #a39a8c;
}

.sales-line {
  display: flex;
  gap: 22px;
  margin-top: 10px;
  font-size: 12.5px;
  color: var(--ink-soft);
}

.attrs {
  border-top: 1px dashed var(--line);
  padding-top: 14px;
  display: flex;
  flex-direction: column;
  gap: 11px;
  font-size: 13.5px;
}

.attr-row {
  display: flex;
  gap: 16px;
  align-items: center;
}

.attr-label {
  color: #a39a8c;
  font-size: 12.5px;
  letter-spacing: 0.05em;
}

.shop-link {
  color: var(--wine);
  font-size: 13px;
}

.qty-row {
  display: flex;
  align-items: center;
  gap: 16px;
  margin: 20px 0 4px;
}

.stock-tip {
  font-size: 12px;
  color: #a39a8c;
}

.actions {
  display: flex;
  gap: 12px;
  margin: 20px 0 16px;
  flex-wrap: wrap;
}

.promise {
  display: flex;
  gap: 20px;
  font-size: 12.5px;
  color: var(--green);
  border-top: 1px dashed var(--line);
  padding-top: 14px;
}

.promise span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.detail-body {
  display: grid;
  grid-template-columns: 1fr 288px;
  gap: 24px;
  margin-top: 24px;
  align-items: start;
}

.detail-main {
  padding: 10px 26px 30px;
}

.desc-block h3 {
  font-size: 18px;
  margin: 12px 0 10px;
}

.desc-block p {
  font-size: 13.5px;
  line-height: 2;
  color: #4f483f;
  margin: 0 0 18px;
}

.desc-images {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 14px;
}

.desc-images img {
  width: 100%;
  border-radius: 12px;
  aspect-ratio: 4 / 3;
  object-fit: cover;
}

.spec-table {
  margin-top: 22px;
  border-top: 1px solid var(--line);
}

.spec-table div {
  display: grid;
  grid-template-columns: 120px 1fr;
  padding: 11px 0;
  border-bottom: 1px solid var(--line);
  font-size: 13px;
}

.spec-table span {
  color: #a39a8c;
}

.review-list {
  display: flex;
  flex-direction: column;
  gap: 18px;
  padding: 8px 0;
}

.review-item {
  display: flex;
  gap: 12px;
}

.review-item img {
  width: 38px;
  height: 38px;
  border-radius: 50%;
}

.review-main {
  flex: 1;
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
  color: #a39a8c;
}

.review-main p {
  margin: 6px 0 0;
  font-size: 13.5px;
  line-height: 1.8;
  color: #4f483f;
}

.reply {
  margin-top: 8px;
  background: var(--paper-deep);
  border-radius: 8px;
  padding: 8px 12px;
  font-size: 12.5px;
  color: var(--ink-soft);
}

.shop-detail {
  display: flex;
  gap: 18px;
  padding: 18px 0;
}

.shop-detail img {
  width: 110px;
  height: 110px;
  border-radius: 12px;
  object-fit: cover;
}

.shop-detail h3 {
  font-size: 18px;
  margin-bottom: 8px;
}

.shop-detail p {
  margin: 0 0 10px;
  font-size: 13px;
  color: var(--ink-soft);
  line-height: 1.8;
}

.shop-meta {
  display: flex;
  gap: 20px;
  font-size: 12.5px;
  color: #8a8171;
  margin-bottom: 8px;
}

.shop-meta span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.detail-side {
  background: #fffdf8;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  padding: 18px;
  position: sticky;
  top: 64px;
}

.side-head {
  font-family: var(--serif);
  font-size: 16px;
  padding-bottom: 10px;
  border-bottom: 1px solid var(--line);
  margin-bottom: 6px;
}

.side-product {
  display: flex;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px dashed var(--line);
}

.side-product:last-child {
  border-bottom: none;
}

.side-product img {
  width: 62px;
  height: 62px;
  border-radius: 8px;
  object-fit: cover;
}

.side-product p {
  margin: 2px 0 6px;
  font-size: 13px;
  line-height: 1.5;
}

.side-product:hover p {
  color: var(--wine);
}

.side-empty {
  font-size: 12.5px;
  color: #a39a8c;
  padding: 20px 0;
  text-align: center;
}

@media (max-width: 1080px) {
  .detail-card {
    grid-template-columns: 1fr;
  }
  .detail-body {
    grid-template-columns: 1fr;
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
    font-size: 27px;
  }

  .sales-line,
  .promise {
    flex-wrap: wrap;
    gap: 10px 18px;
  }

  .qty-row {
    flex-wrap: wrap;
    gap: 10px 14px;
  }

  .actions .el-button {
    flex: 1 1 140px;
    margin-left: 0;
  }

  .thumbs {
    overflow-x: auto;
    padding-bottom: 4px;
  }

  .detail-main {
    padding: 6px 16px 22px;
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
  .side-product {
    transition: none;
  }
}
</style>
