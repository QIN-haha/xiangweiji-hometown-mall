<template>
  <div class="shop-page" v-loading="loading">
    <section v-if="shop.id" class="shop-hero">
      <img
        :src="webpImage(shop.logo) || '/images/products/shop.webp'"
        alt=""
        class="shop-logo"
        @error="applyShopFallback"
      />
      <div class="hero-main">
        <div class="hero-title">
          <h1>{{ shop.name }}</h1>
          <el-tag size="small" effect="plain" type="success">产地认证店铺</el-tag>
        </div>
        <p class="hero-desc">{{ shop.description }}</p>
        <div class="hero-meta">
          <span
            ><el-icon><Location /></el-icon>{{ shop.province }}{{ shop.city }}</span
          >
          <span
            ><el-icon><Shop /></el-icon>{{ shop.productCount }} 件在售</span
          >
          <span
            ><el-icon><Van /></el-icon>累计 {{ shop.salesCount }} 单</span
          >
          <span
            ><el-icon><Phone /></el-icon>{{ shop.contactPhone }}</span
          >
        </div>
      </div>
      <div class="hero-score">
        <strong>{{ ratingText }}</strong>
        <el-rate :model-value="Number(shop.rating || 0)" disabled size="small" />
        <span>{{ Number(shop.rating || 0) > 0 ? "店铺评分" : "暂无评分" }}</span>
      </div>
    </section>

    <div v-if="shop.id" class="shop-info card">
      <div><span>经营地址</span>{{ shop.province }}{{ shop.city }}{{ shop.address }}</div>
      <div><span>联系人</span>{{ shop.contactName }}</div>
      <div><span>营业执照</span>{{ shop.licenseNo || "已备案" }}</div>
    </div>

    <section class="shop-block">
      <div class="section-head">
        <div>
          <h2>店铺在售</h2>
          <div class="sub">由店主亲自打理，产地直发</div>
        </div>
        <span class="muted">共 {{ total }} 件</span>
      </div>
      <el-alert
        v-if="loadError"
        :title="loadError"
        type="error"
        :closable="false"
        show-icon
        class="shop-alert"
      >
        <el-button link type="primary" @click="load">重新加载</el-button>
      </el-alert>
      <div v-if="products.length" class="grid">
        <ProductCard v-for="item in products" :key="item.id" :product="item" />
      </div>
      <el-empty v-else-if="!loading && !loadError" description="店铺正在备货，稍后再来看看" />
      <div v-if="total > pageSize" class="pager">
        <el-pagination
          background
          layout="prev, pager, next"
          :total="total"
          :page-size="pageSize"
          :current-page="pageNum"
          @current-change="changePage"
        />
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from "vue";
import { useRoute } from "vue-router";
import { Location, Phone, Shop, Van } from "@element-plus/icons-vue";
import ProductCard from "../components/ProductCard.vue";
import { productApi } from "../api";
import { webpImage } from "../utils/image";

const route = useRoute();
const shop = ref({});
const products = ref([]);
const total = ref(0);
const pageNum = ref(1);
const pageSize = 12;
const loading = ref(false);
const loadError = ref("");

const ratingText = computed(() => {
  const rating = Number(shop.value.rating || 0);
  return rating > 0 ? rating.toFixed(1) : "—";
});

function applyShopFallback(event) {
  const image = event.target;
  const fallback = "/images/products/shop.webp";
  if (image.getAttribute("src") === fallback) return;
  image.src = fallback;
}

async function load() {
  loading.value = true;
  loadError.value = "";
  try {
    const [shopRes, productRes] = await Promise.allSettled([
      productApi.shopDetail(route.params.id),
      productApi.shopProducts(route.params.id, { pageNum: pageNum.value, pageSize }),
    ]);
    if (shopRes.status === "fulfilled") shop.value = shopRes.value.data || {};
    if (productRes.status === "fulfilled") {
      products.value = productRes.value.data.records || [];
      total.value = productRes.value.data.total || 0;
    } else {
      products.value = [];
      total.value = 0;
    }
    loadError.value =
      shopRes.status === "rejected" || productRes.status === "rejected"
        ? "店铺信息或商品加载失败，请稍后重试"
        : "";
  } catch (error) {
    loadError.value = error.message || "店铺加载失败，请稍后重试";
  } finally {
    loading.value = false;
  }
}

function changePage(page) {
  pageNum.value = page;
  load();
}

onMounted(load);
watch(
  () => route.params.id,
  () => {
    pageNum.value = 1;
    load();
  }
);
</script>

<style scoped>
.shop-page {
  max-width: var(--container);
  margin: 0 auto;
  padding: 24px var(--gutter) 80px;
}

/* ---------- 店铺头图 ---------- */
.shop-hero {
  position: relative;
  display: flex;
  align-items: center;
  gap: 26px;
  padding: 34px 38px;
  border-radius: 24px;
  background: linear-gradient(120deg, #2f4236 0%, #45604b 58%, #6b7f5e 100%);
  color: #f7f2e5;
  box-shadow: 0 22px 48px rgba(45, 61, 47, 0.26);
  overflow: hidden;
}

.shop-hero::before {
  content: "";
  position: absolute;
  inset: 0;
  pointer-events: none;
  background: radial-gradient(circle at 86% 18%, rgba(240, 217, 168, 0.2), transparent 44%);
}

.shop-logo {
  position: relative;
  width: 112px;
  height: 112px;
  border-radius: 22px;
  object-fit: cover;
  border: 2px solid rgba(247, 242, 229, 0.45);
  box-shadow: 0 12px 26px rgba(0, 0, 0, 0.22);
  flex-shrink: 0;
}

.hero-main {
  position: relative;
  flex: 1;
  min-width: 0;
}

.hero-title {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.hero-title h1 {
  font-size: 32px;
  letter-spacing: 0.06em;
  color: #fffaf0;
}

.hero-desc {
  margin: 13px 0 17px;
  font-size: 13.5px;
  line-height: 1.85;
  color: rgba(247, 242, 229, 0.84);
  max-width: 720px;
}

.hero-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px 22px;
  font-size: 12.5px;
  color: rgba(247, 242, 229, 0.82);
}

.hero-meta span {
  display: flex;
  align-items: center;
  gap: 6px;
}

.hero-score {
  position: relative;
  text-align: center;
  padding-left: 32px;
  border-left: 1px solid rgba(255, 255, 255, 0.2);
  flex-shrink: 0;
}

.hero-score strong {
  display: block;
  font-family: var(--serif);
  font-size: 42px;
  line-height: 1.1;
  color: #f0d9a8;
}

.hero-score span {
  display: block;
  margin-top: 6px;
  font-size: 12px;
  color: rgba(247, 242, 229, 0.72);
}

/* ---------- 资质信息 ---------- */
.shop-info {
  display: grid;
  grid-template-columns: 2fr 0.8fr 1fr;
  gap: 18px;
  margin: 18px 0 36px;
  padding: 18px 26px;
  font-size: 12.5px;
  color: var(--ink-2);
}

.shop-info div {
  display: flex;
  gap: 10px;
  align-items: baseline;
}

.shop-info span {
  color: var(--ink-faint);
  flex-shrink: 0;
}

/* ---------- 在售商品 ---------- */
.shop-block {
  min-width: 0;
}

.grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 22px;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 34px;
}

.shop-alert {
  margin-bottom: 16px;
}

@media (max-width: 1080px) {
  .shop-hero {
    flex-wrap: wrap;
  }

  .hero-score {
    border-left: none;
    padding-left: 0;
    text-align: left;
  }

  .shop-info {
    grid-template-columns: 1fr;
  }

  .grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 720px) {
  .shop-page {
    padding: 16px 14px 56px;
  }

  .shop-hero {
    padding: 22px 18px;
    gap: 16px;
    border-radius: 20px;
  }

  .shop-logo {
    width: 74px;
    height: 74px;
    border-radius: 16px;
  }

  .hero-title h1 {
    font-size: 23px;
  }

  .hero-score strong {
    font-size: 30px;
  }

  .shop-info {
    padding: 14px 16px;
  }

  .grid {
    grid-template-columns: 1fr;
    gap: 14px;
  }
}
</style>
