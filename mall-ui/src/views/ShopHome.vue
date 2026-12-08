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
  max-width: 1220px;
  margin: 0 auto;
  padding: 24px 24px 72px;
}

.shop-hero {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 32px 36px;
  border-radius: 22px;
  background: linear-gradient(120deg, #33473a 0%, #49634f 62%, #6b7f5e 100%);
  color: #f7f2e5;
  box-shadow: 0 20px 44px rgba(45, 61, 47, 0.24);
}

.shop-logo {
  width: 108px;
  height: 108px;
  border-radius: 20px;
  object-fit: cover;
  border: 2px solid rgba(247, 242, 229, 0.45);
}

.hero-main {
  flex: 1;
  min-width: 0;
}

.hero-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.hero-title h1 {
  font-size: 31px;
  letter-spacing: 0.06em;
}

.hero-desc {
  margin: 12px 0 16px;
  font-size: 13.5px;
  line-height: 1.8;
  color: rgba(247, 242, 229, 0.82);
  max-width: 720px;
}

.hero-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  font-size: 12.5px;
  color: rgba(247, 242, 229, 0.78);
}

.hero-meta span {
  display: flex;
  align-items: center;
  gap: 6px;
}

.hero-score {
  text-align: center;
  padding-left: 30px;
  border-left: 1px solid rgba(255, 255, 255, 0.18);
}

.hero-score strong {
  display: block;
  font-family: var(--serif);
  font-size: 40px;
  color: #f0d9a8;
}

.hero-score span {
  display: block;
  margin-top: 6px;
  font-size: 12px;
  color: rgba(247, 242, 229, 0.7);
}

.shop-info {
  display: grid;
  grid-template-columns: 2fr 0.8fr 1fr;
  gap: 18px;
  margin: 18px 0 32px;
  padding: 16px 24px;
  font-size: 12.5px;
  color: var(--ink-soft);
}

.shop-info div {
  display: flex;
  gap: 10px;
}

.shop-info span {
  color: #a39a8c;
}

.grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 30px;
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
    padding: 16px 14px 50px;
  }

  .shop-hero {
    padding: 22px 18px;
    gap: 16px;
  }

  .shop-logo {
    width: 74px;
    height: 74px;
    border-radius: 14px;
  }

  .hero-title {
    flex-wrap: wrap;
  }

  .hero-title h1 {
    font-size: 23px;
  }

  .hero-score strong {
    font-size: 30px;
  }

  .grid {
    grid-template-columns: 1fr;
    gap: 14px;
  }
}
</style>
