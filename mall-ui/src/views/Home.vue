<template>
  <div v-loading="loading">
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
      <el-carousel
        height="430px"
        :interval="2800"
        autoplay
        indicator-position="none"
        arrow="always"
      >
        <el-carousel-item v-for="banner in banners" :key="banner.id">
          <div class="slide">
            <img
              :src="webpImage(banner.image) || '/images/products/hero.webp'"
              :alt="banner.title"
              class="slide-img"
              @error="applyBannerFallback"
            />
            <div class="slide-mask"></div>
            <div class="slide-copy">
              <span class="eyebrow">中原风物 · 原产地直供</span>
              <h1>{{ banner.title }}</h1>
              <p>{{ banner.subtitle }}</p>
              <router-link :to="banner.link || '/products'" class="slide-btn"
                >去看看这批好物 →</router-link
              >
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </section>

    <div class="page">
      <section class="trust">
        <div class="trust-item" v-for="item in trustItems" :key="item.title">
          <el-icon :size="20"><component :is="item.icon" /></el-icon>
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
            <router-link to="/apply" class="ghost-btn">成为入驻商家</router-link>
          </div>
        </div>
        <div class="story-right">
          <div class="section-head tight">
            <div>
              <h2>产地店铺</h2>
              <div class="sub">按县域精选，认准自家门口的味道</div>
            </div>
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
  const fallback = "/images/products/hero.webp";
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
.hero {
  max-width: 1220px;
  margin: 26px auto 0;
  padding: 0 24px;
}

.home-alert {
  max-width: 1172px;
  margin: 16px auto 0;
}

.hero :deep(.el-carousel) {
  border-radius: 22px;
  overflow: hidden;
  box-shadow: 0 22px 48px rgba(84, 54, 28, 0.16);
}

.hero :deep(.el-carousel__arrow) {
  background: rgba(255, 253, 247, 0.32);
  color: #fff;
  backdrop-filter: blur(4px);
}

.slide {
  position: relative;
  height: 430px;
}

.slide-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.slide-mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    90deg,
    rgba(30, 20, 14, 0.78) 0%,
    rgba(30, 20, 14, 0.45) 48%,
    rgba(30, 20, 14, 0.05) 100%
  );
}

.slide-copy {
  position: absolute;
  left: 64px;
  top: 50%;
  transform: translateY(-50%);
  max-width: 520px;
  color: #fdf8ee;
}

.eyebrow {
  display: inline-block;
  font-size: 12.5px;
  letter-spacing: 0.3em;
  color: #e8cfa4;
  border: 1px solid rgba(232, 207, 164, 0.45);
  padding: 5px 12px;
  border-radius: 999px;
}

.slide-copy h1 {
  font-size: 42px;
  line-height: 1.28;
  margin: 18px 0 12px;
  letter-spacing: 0.06em;
  text-shadow: 0 2px 18px rgba(0, 0, 0, 0.32);
}

.slide-copy p {
  margin: 0 0 26px;
  font-size: 15px;
  color: rgba(253, 248, 238, 0.95);
  line-height: 1.8;
  text-shadow: 0 1px 6px rgba(0, 0, 0, 0.55);
}

.slide-btn {
  display: inline-block;
  background: #f8f1e2;
  color: var(--wine-dark);
  font-size: 13.5px;
  padding: 11px 22px;
  border-radius: 999px;
  letter-spacing: 0.05em;
}

.slide-btn:hover {
  background: #fff;
}

.trust {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
  margin: -34px 0 34px;
  position: relative;
  z-index: 2;
  background: #fffdf8;
  border: 1px solid var(--line);
  border-radius: 16px;
  padding: 18px 22px;
  box-shadow: var(--shadow-soft);
}

.trust-item {
  display: flex;
  align-items: center;
  gap: 12px;
  color: var(--green);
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

.cat-section {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 44px;
}

.cat-pill {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 10px 18px 10px 10px;
  background: #fffdf8;
  border: 1px solid var(--line);
  border-radius: 999px;
  font-size: 13.5px;
  transition: all 0.18s ease;
}

.cat-pill:hover {
  border-color: rgba(124, 45, 42, 0.4);
  color: var(--wine);
  transform: translateY(-2px);
}

.cat-icon {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: var(--green-soft);
  color: var(--green);
  display: grid;
  place-items: center;
}

.block {
  margin-bottom: 50px;
}

.grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.story-block {
  display: grid;
  grid-template-columns: 1.15fr 1fr;
  gap: 28px;
  margin-bottom: 54px;
  min-width: 0;
}

.story-left {
  position: relative;
  border-radius: 20px;
  overflow: hidden;
  min-height: 420px;
  min-width: 0;
  width: 100%;
  box-shadow: var(--shadow-soft);
}

.story-left img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  position: absolute;
  inset: 0;
}

.story-left::after {
  content: "";
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(28, 34, 26, 0.15) 0%, rgba(24, 32, 24, 0.86) 100%);
}

.story-copy {
  position: relative;
  z-index: 1;
  padding: 40px 36px;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  color: #fbf6ea;
}

.eyebrow-light {
  font-size: 12px;
  letter-spacing: 0.28em;
  color: #d9c79f;
}

.story-copy h2 {
  font-size: 30px;
  line-height: 1.4;
  margin: 12px 0 16px;
}

.story-copy p {
  font-size: 13.5px;
  line-height: 1.9;
  color: rgba(251, 246, 234, 0.82);
  margin: 0 0 22px;
  max-width: 460px;
}

.ghost-btn {
  align-self: flex-start;
  border: 1px solid rgba(251, 246, 234, 0.55);
  color: #fbf6ea;
  padding: 9px 20px;
  border-radius: 999px;
  font-size: 13px;
}

.ghost-btn:hover {
  background: rgba(251, 246, 234, 0.12);
}

.story-right {
  background: #fffdf8;
  border: 1px solid var(--line);
  border-radius: 20px;
  padding: 24px 24px 12px;
  min-width: 0;
  width: 100%;
  box-shadow: var(--shadow-soft);
}

.section-head.tight {
  margin-bottom: 10px;
}

.section-head.tight h2 {
  font-size: 21px;
}

.shop-row {
  display: flex;
  gap: 14px;
  padding: 14px 0;
  border-bottom: 1px dashed var(--line);
}

.shop-row:last-child {
  border-bottom: none;
}

.shop-row img {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  object-fit: cover;
  flex-shrink: 0;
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
  color: #a39a8c;
}

.shop-row:hover strong {
  color: var(--wine);
}

@media (max-width: 1080px) {
  .grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .story-block {
    grid-template-columns: 1fr;
    gap: 18px;
  }
  .trust {
    grid-template-columns: repeat(2, 1fr);
  }
  .slide-copy {
    left: 28px;
    right: 28px;
  }
  .slide-copy h1 {
    font-size: 30px;
  }
}

@media (max-width: 720px) {
  .hero {
    margin-top: 14px;
    padding: 0 14px;
  }

  .hero :deep(.el-carousel__container) {
    height: 340px !important;
  }

  .slide {
    height: 340px;
  }

  .slide-mask {
    background: linear-gradient(
      180deg,
      rgba(28, 19, 13, 0.68) 0%,
      rgba(28, 19, 13, 0.78) 55%,
      rgba(28, 19, 13, 0.88) 100%
    );
  }

  .slide-copy {
    left: 20px;
    right: 20px;
  }

  .slide-copy h1 {
    font-size: 25px;
  }

  .slide-copy p {
    font-size: 13px;
  }

  .hero :deep(.el-carousel__arrow) {
    top: auto;
    bottom: 14px;
    width: 32px;
    height: 32px;
    margin-top: 0;
    font-size: 13px;
  }

  .trust {
    grid-template-columns: 1fr;
    margin-top: 16px;
    padding: 14px 16px;
  }

  .cat-section {
    gap: 8px;
    margin-bottom: 32px;
  }

  .cat-pill {
    padding: 8px 14px 8px 8px;
  }

  .grid {
    grid-template-columns: 1fr;
    gap: 14px;
  }

  .story-copy {
    padding: 28px 22px;
  }

  .story-copy h2 {
    font-size: 24px;
  }

  .shop-row-top {
    align-items: flex-start;
    flex-direction: column;
  }
}

@media (prefers-reduced-motion: reduce) {
  .cat-pill {
    transition: none;
  }

  .cat-pill:hover {
    transform: none;
  }
}
</style>
