<template>
  <div class="page list-page">
    <div class="crumb">
      <router-link to="/">首页</router-link>
      <span>/</span>
      <span class="current">{{ currentTitle }}</span>
    </div>

    <div class="layout">
      <aside class="side">
        <h3>商品分类</h3>
        <ul class="cat-list">
          <li :class="{ active: !query.categoryId }" @click="selectCategory(null)">全部分类</li>
          <li
            v-for="cat in categories"
            :key="cat.id"
            :class="{ active: String(query.categoryId) === String(cat.id) }"
            @click="selectCategory(cat.id)"
          >
            {{ cat.name }}
            <span v-if="cat.children && cat.children.length">{{ cat.children.length }}</span>
          </li>
        </ul>
        <div class="side-tip">
          <strong>产地直发</strong>
          <p>下单后由县域合作社或工坊直接打包发出，多数订单 48 小时内揽收。</p>
        </div>
      </aside>

      <section class="content">
        <div class="toolbar card">
          <div class="sort-group">
            <button
              v-for="item in sorts"
              :key="item.value"
              :class="['sort-btn', { active: query.sort === item.value }]"
              @click="changeSort(item.value)"
            >
              {{ item.label }}
            </button>
          </div>
          <div class="toolbar-right">
            <span class="result-count">共 {{ total }} 件商品</span>
          </div>
        </div>

        <div v-loading="loading" class="grid-wrap">
          <div v-if="products.length" class="grid">
            <ProductCard v-for="item in products" :key="item.id" :product="item" />
          </div>
          <el-empty v-else-if="!loading" description="没有找到符合条件的商品，换个关键词试试" />
        </div>

        <div class="pager" v-if="total > pageSize">
          <el-pagination
            background
            layout="prev, pager, next, jumper"
            :total="total"
            :page-size="pageSize"
            :current-page="pageNum"
            @current-change="changePage"
          />
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import ProductCard from "../components/ProductCard.vue";
import { productApi } from "../api";

const route = useRoute();
const router = useRouter();

const categories = ref([]);
const products = ref([]);
const total = ref(0);
const loading = ref(false);
const pageSize = 12;

const sorts = [
  { label: "综合排序", value: "default" },
  { label: "销量优先", value: "sales" },
  { label: "价格从低到高", value: "priceAsc" },
  { label: "价格从高到低", value: "priceDesc" },
  { label: "最新上架", value: "new" },
];

const query = reactive({
  keyword: "",
  categoryId: "",
  sort: "default",
  shopId: "",
  pageNum: 1,
});

const pageNum = computed(() => Number(route.query.pageNum || 1));

const currentTitle = computed(() => {
  if (query.keyword) return "搜索「" + query.keyword + "」";
  const cat = categories.value.find((item) => String(item.id) === String(query.categoryId));
  return cat ? cat.name : "全部商品";
});

function syncFromRoute() {
  query.keyword = route.query.keyword || "";
  query.categoryId = route.query.categoryId || "";
  query.sort = route.query.sort || "default";
  query.shopId = route.query.shopId || "";
}

async function load() {
  loading.value = true;
  try {
    const res = await productApi.page({
      keyword: query.keyword || undefined,
      categoryId: query.categoryId || undefined,
      shopId: query.shopId || undefined,
      sort: query.sort,
      pageNum: pageNum.value,
      pageSize,
    });
    products.value = res.data.records || [];
    total.value = res.data.total || 0;
  } finally {
    loading.value = false;
  }
}

function updateRoute(patch) {
  const next = { ...route.query, ...patch, pageNum: 1 };
  Object.keys(next).forEach((key) => {
    if (next[key] === "" || next[key] === null || next[key] === undefined) delete next[key];
  });
  router.push({ path: "/products", query: next });
}

function selectCategory(id) {
  updateRoute({ categoryId: id || undefined });
}

function changeSort(value) {
  updateRoute({ sort: value });
}

function changePage(page) {
  router.push({ path: "/products", query: { ...route.query, pageNum: page } });
}

onMounted(async () => {
  const catRes = await productApi.categories();
  categories.value = catRes.data || [];
  syncFromRoute();
  load();
});

watch(
  () => route.query,
  () => {
    syncFromRoute();
    load();
  }
);
</script>

<style scoped>
.list-page {
  padding-top: 18px;
}

.crumb {
  font-size: 12.5px;
  color: #a39a8c;
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.crumb a:hover {
  color: var(--wine);
}

.crumb .current {
  color: var(--ink);
}

.layout {
  display: grid;
  grid-template-columns: 210px 1fr;
  gap: 24px;
  align-items: start;
}

.side {
  background: #fffdf8;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  padding: 20px 18px;
  position: sticky;
  top: 64px;
}

.side h3 {
  font-size: 16px;
  margin-bottom: 12px;
}

.cat-list {
  list-style: none;
  padding: 0;
  margin: 0 0 18px;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.cat-list li {
  display: flex;
  justify-content: space-between;
  padding: 9px 12px;
  border-radius: 8px;
  font-size: 13.5px;
  color: var(--ink-soft);
  cursor: pointer;
}

.cat-list li:hover {
  background: var(--paper-deep);
  color: var(--ink);
}

.cat-list li.active {
  background: rgba(124, 45, 42, 0.08);
  color: var(--wine);
  font-weight: 600;
}

.cat-list li span {
  font-size: 11px;
  color: #b5ac9d;
}

.side-tip {
  border-top: 1px dashed var(--line);
  padding-top: 16px;
}

.side-tip strong {
  font-size: 13px;
  color: var(--green);
}

.side-tip p {
  margin: 6px 0 0;
  font-size: 12px;
  color: var(--ink-soft);
  line-height: 1.75;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 14px;
  margin-bottom: 20px;
}

.sort-group {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
}

.sort-btn {
  border: none;
  background: transparent;
  font-size: 13px;
  color: var(--ink-soft);
  padding: 8px 14px;
  border-radius: 8px;
  cursor: pointer;
  font-family: inherit;
}

.sort-btn:hover {
  color: var(--wine);
}

.sort-btn.active {
  background: var(--wine);
  color: #fff;
}

.result-count {
  font-size: 12.5px;
  color: #a39a8c;
}

.grid-wrap {
  min-height: 320px;
}

.grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

@media (max-width: 1080px) {
  .layout {
    grid-template-columns: 1fr;
  }
  .side {
    position: static;
  }
  .cat-list {
    flex-direction: row;
    flex-wrap: wrap;
  }
  .grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
