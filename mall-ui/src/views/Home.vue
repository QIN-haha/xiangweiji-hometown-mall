<template>
  <div v-loading="loading" class="home">
    <el-alert
      v-if="loadError"
      :title="loadError"
      type="warning"
      :closable="false"
      show-icon
      class="home-alert"
    >
      <el-button link type="primary" @click="load">重新加载</el-button>
    </el-alert>

    <section class="hero">
      <el-carousel height="440px" :interval="3600" autoplay indicator-position="none" arrow="hover">
        <el-carousel-item v-for="(banner, index) in banners" :key="banner.id">
          <div class="slide">
            <img
              :src="webpImage(banner.image) || '/images/products/hero-v2.webp'"
              :alt="banner.title"
              class="slide-img"
              :fetchpriority="index === 0 ? 'high' : 'auto'"
              decoding="async"
              @error="applyBannerFallback"
            />
            <div class="slide-mask"></div>
            <div class="slide-copy">
              <span class="eyebrow">中原风物 · 原产地直供</span>
              <h1>{{ banner.title }}</h1>
              <p>{{ banner.subtitle }}</p>
              <div class="slide-actions">
                <router-link :to="banner.link || '/products'" class="slide-btn"
                  >去看看这批好物
                  <el-icon><Right /></el-icon>
                </router-link>
                <router-link to="/regional" class="slide-btn ghost">打开寻味地图</router-link>
              </div>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </section>

    <div class="page">
      <section class="trust">
        <div class="trust-item" v-for="item in trustItems" :key="item.title">
          <span class="trust-icon">
            <el-icon :size="20"><component :is="item.icon" /></el-icon>
          </span>
          <div>
            <strong>{{ item.title }}</strong>
            <span>{{ item.desc }}</span>
          </div>
        </div>
      </section>

      <section class="cat-section">
        <router-link
          v-for="cat in categories"
          :key="cat.id"
          :to="{ path: '/products', query: { categoryId: cat.id } }"
          class="cat-pill"
        >
          <span class="cat-icon"
            ><el-icon :size="19"><component :is="categoryIcon(cat)" /></el-icon
          ></span>
          <span class="cat-name">{{ cat.name }}</span>
        </router-link>
      </section>

      <section class="block">
        <div class="section-head">
          <div>
            <h2>热销好物</h2>
            <div class="sub">家乡人自己回购最多的那一批</div>
          </div>
          <router-link to="/products?sort=sales" class="section-link">查看全部热销 →</router-link>
        </div>
        <div class="grid">
          <ProductCard v-for="item in hotProducts" :key="item.id" :product="item" />
        </div>
      </section>

      <section class="story-block">
        <div class="story-left">
          <img src="/images/products/field.webp" alt="田间" @error="applyStoryFallback" />
          <div class="story-copy">
            <span class="eyebrow-light">一亩田 · 一张餐桌</span>
            <h2>合作社直连，<br />让好东西卖出好价钱</h2>
            <p>
              乡味集把分散在县域的合作社、家庭农场和非遗工坊搬上同一张货架。每一件商品标注产地、规格与发货仓，买家买得明白，农户卖得体面。
            </p>
            <div class="story-metrics">
              <div><strong>48h</strong><span>产地直发</span></div>
              <div><strong>100%</strong><span>产地可溯</span></div>
              <div><strong>24h</strong><span>售后响应</span></div>
            </div>
            <router-link to="/apply" class="ghost-btn">成为入驻商家</router-link>
          </div>
        </div>
        <div class="story-right">
          <div class="section-head tight">
            <div>
              <h2>产地店铺</h2>
              <div class="sub">按县域精选，认准自家门口的味道</div>
            </div>
            <router-link to="/products" class="section-link">全部店铺 →</router-link>
          </div>
          <router-link
            v-for="shop in shops"
            :key="shop.id"
            :to="'/shop/' + shop.id"
            class="shop-row"
          >
            <img
              :src="webpImage(shop.logo) || '/images/products/shop.webp'"
              alt=""
              @error="applyShopFallback"
            />
            <div class="shop-row-main">
              <div class="shop-row-top">
                <strong>{{ shop.name }}</strong>
                <el-rate :model-value="Number(shop.rating)" disabled size="small" />
              </div>
              <p>{{ shop.province }}{{ shop.city }} · {{ shop.description }}</p>
              <div class="shop-row-meta">
                <span>{{ shop.productCount }} 件在售</span>
                <span>累计 {{ shop.salesCount }} 单</span>
              </div>
            </div>
            <el-icon class="shop-arrow"><ArrowRight /></el-icon>
          </router-link>
        </div>
      </section>

      <section class="block">
        <div class="section-head">
          <div>
            <h2>本月上新</h2>
            <div class="sub">当季采下、刚刚上架的新鲜货</div>
          </div>
          <router-link to="/products?sort=new" class="section-link">更多新品 →</router-link>
        </div>
        <div class="grid">
          <ProductCard v-for="item in newProducts" :key="item.id" :product="item" />
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from "vue";
import { ArrowRight, Right } from "@element-plus/icons-vue";
import ProductCard from "../components/ProductCard.vue";
import { productApi } from "../api";
import { webpImage } from "../utils/image";

const banners = ref([]);
const categories = ref([]);
const hotProducts = ref([]);
const newProducts = ref([]);
const shops = ref([]);
const loading = ref(false);
const loadError = ref("");

const categoryIcons = {
  粮油米面: "Food",
  茶叶饮品: "Coffee",
  传统糕点: "IceCream",
  肉禽熟食: "Dish",
  山珍干货: "Sunny",
  时令果蔬: "Apple",
  调味酱料: "Bowl",
  手工艺品: "Brush",
  非遗文创: "MagicStick",
  养生滋补: "FirstAidKit",
  酒水饮料: "Goblet",
  地方小吃: "Food",
};

function categoryIcon(category) {
  return categoryIcons[category.name] || category.icon || "Goods";
}

const trustItems = [
  { icon: "Location", title: "产地可溯", desc: "标注县域与发货仓" },
  { icon: "Van", title: "48 小时发货", desc: "生鲜冷链优先发出" },
  { icon: "CircleCheck", title: "坏果包赔", desc: "签收 24 小时内受理" },
  { icon: "Medal", title: "非遗工坊", desc: "手作类目资质审核" },
];

async function load() {
  loading.value = true;
  const results = await Promise.allSettled([
    productApi.banners(),
    productApi.categories(),
    productApi.hot(8),
    productApi.newList(4),
    productApi.shops(4),
  ]);
  const [bannerRes, catRes, hotRes, newRes, shopRes] = results;
  if (bannerRes.status === "fulfilled") banners.value = bannerRes.value.data || [];
  if (catRes.status === "fulfilled") categories.value = (catRes.value.data || []).slice(0, 8);
  if (hotRes.status === "fulfilled") hotProducts.value = hotRes.value.data || [];
  if (newRes.status === "fulfilled") newProducts.value = newRes.value.data || [];
  if (shopRes.status === "fulfilled") shops.value = shopRes.value.data || [];
  loadError.value = results.some((result) => result.status === "rejected")
    ? "部分首页内容加载失败，可点击重新加载"
    : "";
  loading.value = false;
}

function applyBannerFallback(event) {
  const image = event.target;
  const fallback = "/images/products/hero-v2.webp";
  if (image.getAttribute("src") === fallback) return;
  image.src = fallback;
}

function applyStoryFallback(event) {
  const image = event.target;
  const fallback = "/images/product-placeholder.svg";
  if (image.getAttribute("src") === fallback) return;
  image.src = fallback;
}

function applyShopFallback(event) {
  const image = event.target;
  const fallback = "/images/products/shop.webp";
  if (image.getAttribute("src") === fallback) return;
  image.src = fallback;
}

onMounted(load);
</script>

<style scoped>
.home {
  min-width: 0;
}

/* ---------- 首屏轮播 ---------- */
.hero {
  max-width: var(--container);
  margin: 26px auto 0;
  padding: 0 var(--gutter);
}

.home-alert {
  max-width: 1172px;
  margin: 16px auto 0;
}

.hero :deep(.el-carousel) {
  border-radius: 24px;
  overflow: hidden;
  box-shadow: var(--shadow-lg);
}

.hero :deep(.el-carousel__arrow) {
  width: 44px;
  height: 44px;
  background: rgba(255, 253, 247, 0.22);
  color: #fff;
  border: 1px solid rgba(255, 255, 255, 0.3);
  backdrop-filter: blur(8px);
  transition:
    background-color var(--dur-fast) ease,
    transform var(--dur-fast) var(--ease-out);
}

.hero :deep(.el-carousel__arrow:hover) {
  background: rgba(255, 253, 247, 0.4);
  transform: scale(1.06);
}

.slide {
  position: relative;
  height: 440px;
  overflow: hidden;
}

.slide-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 6s var(--ease-out);
}

.hero :deep(.el-carousel__item.is-active .slide-img) {
  transform: scale(1.03);
}

.slide-mask {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(
      90deg,
      rgba(28, 19, 13, 0.88) 0%,
      rgba(28, 19, 13, 0.64) 44%,
      rgba(28, 19, 13, 0.16) 78%,
      rgba(28, 19, 13, 0.02) 100%
    ),
    linear-gradient(0deg, rgba(28, 19, 13, 0.46) 0%, transparent 44%);
}

.slide-copy {
  position: absolute;
  left: 68px;
  top: 50%;
  transform: translateY(-50%);
  max-width: 600px;
  color: #fdf8ee;
}

.eyebrow {
  display: inline-flex;
  align-items: center;
  gap: 9px;
  font-size: 12.5px;
  letter-spacing: 0.3em;
  color: #e8cfa4;
  border: 1px solid rgba(232, 207, 164, 0.45);
  padding: 5px 14px;
  border-radius: var(--radius-pill);
  background: rgba(28, 19, 13, 0.28);
  backdrop-filter: blur(4px);
}

.eyebrow::before {
  content: "";
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #e8cfa4;
}

.slide-copy h1 {
  font-size: 44px;
  line-height: 1.26;
  margin: 20px 0 14px;
  letter-spacing: 0.06em;
  color: #fffaf0;
  text-shadow: 0 2px 22px rgba(0, 0, 0, 0.34);
}

.slide-copy p {
  margin: 0 0 28px;
  font-size: 15px;
  color: rgba(253, 248, 238, 0.94);
  line-height: 1.85;
  text-shadow: 0 1px 8px rgba(0, 0, 0, 0.55);
}

.slide-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.slide-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  background: #f8f1e2;
  color: var(--wine-dark);
  font-size: 13.5px;
  font-weight: 600;
  padding: 12px 24px;
  border-radius: var(--radius-pill);
  letter-spacing: 0.05em;
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.22);
  transition:
    background-color var(--dur-fast) ease,
    transform var(--dur-fast) var(--ease-out),
    box-shadow var(--dur-fast) ease;
}

.slide-btn:hover {
  background: #fff;
  transform: translateY(-2px);
  box-shadow: 0 14px 30px rgba(0, 0, 0, 0.28);
}

.slide-btn.ghost {
  background: rgba(255, 253, 247, 0.1);
  color: #fdf8ee;
  border: 1px solid rgba(253, 248, 238, 0.45);
  box-shadow: none;
  backdrop-filter: blur(6px);
}

.slide-btn.ghost:hover {
  background: rgba(255, 253, 247, 0.2);
}

/* ---------- 信任条 ---------- */
.trust {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
  margin: -38px 0 38px;
  position: relative;
  z-index: 2;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: 18px;
  padding: 18px 22px;
  box-shadow: var(--shadow-md);
}

.trust-item {
  display: flex;
  align-items: center;
  gap: 13px;
  padding: 4px 10px;
  border-right: 1px dashed var(--line);
}

.trust-item:last-child {
  border-right: none;
}

.trust-icon {
  flex-shrink: 0;
  width: 40px;
  height: 40px;
  display: grid;
  place-items: center;
  border-radius: 12px;
  background: var(--green-soft);
  color: var(--green);
  transition:
    transform var(--dur) var(--ease-spring),
    background-color var(--dur-fast) ease,
    color var(--dur-fast) ease;
}

.trust-item:hover .trust-icon {
  transform: translateY(-2px) scale(1.06);
  background: var(--green);
  color: #fff;
}

.trust-item strong {
  display: block;
  font-size: 13.5px;
  color: var(--ink);
}

.trust-item span {
  font-size: 12px;
  color: var(--ink-soft);
}

/* ---------- 分类胶囊 ---------- */
.cat-section {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 48px;
}

.cat-pill {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 8px 18px 8px 8px;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: var(--radius-pill);
  font-size: 13.5px;
  box-shadow: var(--shadow-xs);
  transition:
    transform var(--dur) var(--ease-out),
    border-color var(--dur-fast) ease,
    color var(--dur-fast) ease,
    box-shadow var(--dur) ease;
}

.cat-pill:hover {
  border-color: rgba(124, 45, 42, 0.4);
  color: var(--wine);
  transform: translateY(-3px);
  box-shadow: var(--shadow-soft);
}

.cat-icon {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: var(--green-soft);
  color: var(--green);
  display: grid;
  place-items: center;
  transition:
    background-color var(--dur-fast) ease,
    color var(--dur-fast) ease;
}

.cat-pill:hover .cat-icon {
  background: var(--wine);
  color: #fff;
}

/* ---------- 商品栅格 ---------- */
.block {
  margin-bottom: 56px;
}

.grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 22px;
}

/* ---------- 品牌故事 + 产地店铺 ---------- */
.story-block {
  display: grid;
  grid-template-columns: 1.12fr 1fr;
  gap: 28px;
  margin-bottom: 60px;
  min-width: 0;
}

.story-left {
  position: relative;
  border-radius: 22px;
  overflow: hidden;
  min-height: 440px;
  min-width: 0;
  width: 100%;
  box-shadow: var(--shadow-md);
}

.story-left img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  position: absolute;
  inset: 0;
  transition: transform 1.2s var(--ease-out);
}

.story-left:hover img {
  transform: scale(1.05);
}

.story-left::after {
  content: "";
  position: absolute;
  inset: 0;
  background: linear-gradient(
    180deg,
    rgba(28, 34, 26, 0.18) 0%,
    rgba(24, 32, 24, 0.62) 52%,
    rgba(20, 27, 20, 0.92) 100%
  );
}

.story-copy {
  position: relative;
  z-index: 1;
  padding: 42px 38px;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  color: #fbf6ea;
}

.eyebrow-light {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  letter-spacing: 0.28em;
  color: #e2cfa6;
}

.eyebrow-light::before {
  content: "";
  width: 26px;
  height: 1px;
  background: #e2cfa6;
}

.story-copy h2 {
  font-size: 31px;
  line-height: 1.42;
  margin: 14px 0 16px;
  color: #fffaf0;
}

.story-copy p {
  font-size: 13.5px;
  line-height: 1.95;
  color: rgba(251, 246, 234, 0.84);
  margin: 0 0 22px;
  max-width: 470px;
}

.story-metrics {
  display: flex;
  gap: 30px;
  margin-bottom: 24px;
  padding-top: 18px;
  border-top: 1px solid rgba(251, 246, 234, 0.2);
}

.story-metrics strong {
  display: block;
  font-family: var(--serif);
  font-size: 25px;
  color: #f0d9a8;
  line-height: 1.2;
}

.story-metrics span {
  font-size: 11.5px;
  color: rgba(251, 246, 234, 0.7);
  letter-spacing: 0.08em;
}

.ghost-btn {
  align-self: flex-start;
  border: 1px solid rgba(251, 246, 234, 0.55);
  color: #fbf6ea;
  padding: 10px 22px;
  border-radius: var(--radius-pill);
  font-size: 13px;
  transition:
    background-color var(--dur-fast) ease,
    transform var(--dur-fast) var(--ease-out);
}

.ghost-btn:hover {
  background: rgba(251, 246, 234, 0.16);
  transform: translateY(-2px);
}

.story-right {
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: 22px;
  padding: 24px 24px 10px;
  min-width: 0;
  width: 100%;
  box-shadow: var(--shadow-soft);
}

.section-head.tight {
  margin-bottom: 8px;
}

.section-head.tight h2 {
  font-size: 21px;
}

.shop-row {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 10px;
  margin: 0 -10px;
  border-bottom: 1px dashed var(--line);
  border-radius: 12px;
  transition: background-color var(--dur-fast) ease;
}

.shop-row:last-child {
  border-bottom: none;
}

.shop-row:hover {
  background: var(--wine-50);
}

.shop-row img {
  width: 64px;
  height: 64px;
  border-radius: 14px;
  object-fit: cover;
  flex-shrink: 0;
  border: 1px solid var(--line-soft);
}

.shop-row-main {
  min-width: 0;
  flex: 1;
}

.shop-row-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.shop-row-top strong {
  font-family: var(--serif);
  font-size: 15.5px;
  transition: color var(--dur-fast) ease;
}

.shop-row-main p {
  margin: 5px 0 6px;
  font-size: 12.5px;
  color: var(--ink-soft);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.shop-row-meta {
  display: flex;
  gap: 14px;
  font-size: 11.5px;
  color: var(--ink-faint);
}

.shop-row:hover strong {
  color: var(--wine);
}

.shop-arrow {
  flex-shrink: 0;
  color: var(--ink-faint);
  opacity: 0;
  transform: translateX(-6px);
  transition:
    opacity var(--dur-fast) ease,
    transform var(--dur-fast) var(--ease-out),
    color var(--dur-fast) ease;
}

.shop-row:hover .shop-arrow {
  opacity: 1;
  transform: translateX(0);
  color: var(--wine);
}

/* ---------- 响应式 ---------- */
@media (max-width: 1080px) {
  .grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .story-block {
    grid-template-columns: 1fr;
    gap: 20px;
  }

  .trust {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .trust-item {
    border-right: none;
  }

  .slide-copy {
    left: 32px;
    right: 32px;
  }

  .slide-copy h1 {
    font-size: 32px;
  }
}

@media (max-width: 720px) {
  .hero {
    margin-top: 14px;
    padding: 0 14px;
  }

  .hero :deep(.el-carousel__container) {
    height: 360px !important;
  }

  .slide {
    height: 360px;
  }

  .slide-mask {
    background: linear-gradient(
      180deg,
      rgba(28, 19, 13, 0.66) 0%,
      rgba(28, 19, 13, 0.78) 55%,
      rgba(28, 19, 13, 0.9) 100%
    );
  }

  .slide-copy {
    left: 22px;
    right: 22px;
  }

  .slide-copy h1 {
    font-size: 26px;
    margin: 16px 0 10px;
  }

  .slide-copy p {
    font-size: 13px;
    margin-bottom: 20px;
  }

  .slide-btn {
    padding: 10px 18px;
    font-size: 13px;
  }

  .slide-btn.ghost {
    display: none;
  }

  .hero :deep(.el-carousel__arrow) {
    top: auto;
    bottom: 14px;
    width: 34px;
    height: 34px;
    margin-top: 0;
    font-size: 13px;
  }

  .trust {
    grid-template-columns: 1fr;
    margin-top: 16px;
    padding: 14px 16px;
    gap: 10px;
  }

  .cat-section {
    gap: 8px;
    margin-bottom: 34px;
  }

  .cat-pill {
    padding: 6px 14px 6px 6px;
    font-size: 13px;
  }

  .cat-icon {
    width: 30px;
    height: 30px;
  }

  .grid {
    grid-template-columns: 1fr;
    gap: 14px;
  }

  .story-left {
    min-height: 380px;
  }

  .story-copy {
    padding: 28px 22px;
  }

  .story-copy h2 {
    font-size: 24px;
  }

  .story-metrics {
    gap: 20px;
  }

  .shop-row-top {
    align-items: flex-start;
    flex-direction: column;
  }

  .shop-arrow {
    display: none;
  }
}

@media (prefers-reduced-motion: reduce) {
  .cat-pill,
  .trust-icon,
  .slide-img,
  .story-left img {
    transition: none;
  }

  .cat-pill:hover,
  .trust-item:hover .trust-icon,
  .story-left:hover img {
    transform: none;
  }
}
</style>
