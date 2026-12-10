<template>
  <div class="page list-page">
    <div class="crumb">
      <router-link to="/">首页</router-link>
      <el-icon><ArrowRight /></el-icon>
      <span class="current">{{ currentTitle }}</span>
    </div>

    <div class="layout">
      <aside class="side card">
        <h3>
          <el-icon><Menu /></el-icon>
          商品分类
        </h3>
        <ul class="cat-list">
          <li>
            <button
              type="button"
              :class="['cat-btn', { active: !query.categoryId }]"
              @click="selectCategory(null)"
            >
              <span>全部分类</span>
            </button>
          </li>
          <li v-for="cat in categories" :key="cat.id">
            <button
              type="button"
              :class="['cat-btn', { active: String(query.categoryId) === String(cat.id) }]"
              @click="selectCategory(cat.id)"
            >
              <span>{{ cat.name }}</span>
              <span v-if="cat.children && cat.children.length" class="cat-count">{{
                cat.children.length
              }}</span>
            </button>
          </li>
        </ul>
        <div class="side-tip">
          <strong>
            <el-icon><Van /></el-icon>
            产地直发
          </strong>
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
            <span class="result-count"
              >共 <b>{{ total }}</b> 件商品</span
            >
          </div>
        </div>

        <div v-loading="loading" class="grid-wrap">
          <el-alert
            v-if="loadError"
            :title="loadError"
            type="error"
            :closable="false"
            show-icon
            class="list-alert"
          >
            <el-button link type="primary" @click="load">重新加载</el-button>
          </el-alert>
          <div v-if="products.length" class="grid">
            <ProductCard v-for="item in products" :key="item.id" :product="item" />
          </div>
          <el-empty
            v-else-if="!loading && !loadError"
            description="没有找到符合条件的商品，换个关键词试试"
          >
            <el-button type="primary" @click="resetFilters">查看全部商品</el-button>
          </el-empty>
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
import { ArrowRight, Menu, Van } from "@element-plus/icons-vue";
import ProductCard from "../components/ProductCard.vue";
import { productApi } from "../api";

const route = useRoute();
const router = useRouter();

const categories = ref([]);
const products = ref([]);
const total = ref(0);
const loading = ref(false);
const loadError = ref("");
const pageSize = 12;
let listRequestId = 0;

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
  const requestId = ++listRequestId;
  loading.value = true;
  loadError.value = "";
  try {
    const res = await productApi.page({
      keyword: query.keyword || undefined,
      categoryId: query.categoryId || undefined,
      shopId: query.shopId || undefined,
      sort: query.sort,
      pageNum: pageNum.value,
      pageSize,
    });
    if (requestId !== listRequestId) return;
    products.value = res.data.records || [];
    total.value = res.data.total || 0;
  } catch (error) {
    if (requestId !== listRequestId) return;
    products.value = [];
    total.value = 0;
    loadError.value = error.message || "商品列表加载失败，请稍后重试";
  } finally {
    if (requestId === listRequestId) {
      loading.value = false;
    }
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

function resetFilters() {
  router.push({ path: "/products" });
}

onMounted(async () => {
  try {
    const catRes = await productApi.categories();
    categories.value = catRes.data || [];
  } catch (error) {
    categories.value = [];
  }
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

/* 面包屑 */
.crumb {
  display: flex;
  align-items: center;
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

/* 主体两栏 */
.layout {
  display: grid;
  grid-template-columns: 216px 1fr;
  gap: 24px;
  align-items: start;
}

/* 侧栏 */
.side {
  padding: 20px 16px;
  position: sticky;
  top: var(--sticky-offset);
}

.side h3 {
  display: flex;
  align-items: center;
  gap: 7px;
  font-size: 16px;
  margin-bottom: 14px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--line-soft);
}

.side h3 .el-icon {
  color: var(--wine);
}

.cat-list {
  list-style: none;
  padding: 0;
  margin: 0 0 18px;
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.cat-btn {
  position: relative;
  display: flex;
  width: 100%;
  justify-content: space-between;
  align-items: center;
  padding: 9px 12px 9px 14px;
  border: 0;
  border-radius: 9px;
  background: transparent;
  font: inherit;
  font-size: 13.5px;
  color: var(--ink-soft);
  text-align: left;
  cursor: pointer;
  transition:
    background-color var(--dur-fast) ease,
    color var(--dur-fast) ease,
    padding-left var(--dur-fast) var(--ease-out);
}

.cat-btn::before {
  content: "";
  position: absolute;
  left: 4px;
  top: 50%;
  width: 3px;
  height: 0;
  border-radius: 2px;
  background: var(--wine);
  transform: translateY(-50%);
  transition: height var(--dur-fast) var(--ease-out);
}

.cat-btn:hover {
  background: var(--paper-deep);
  color: var(--ink);
}

.cat-btn.active {
  background: var(--wine-50);
  color: var(--wine);
  font-weight: 600;
  padding-left: 17px;
}

.cat-btn.active::before {
  height: 16px;
}

.cat-btn:focus-visible,
.sort-btn:focus-visible {
  outline: 2px solid var(--wine);
  outline-offset: 2px;
}

.cat-count {
  font-size: 11px;
  color: var(--ink-faint);
  background: var(--paper-deep);
  padding: 1px 7px;
  border-radius: var(--radius-pill);
}

.cat-btn.active .cat-count {
  background: var(--wine-100);
  color: var(--wine);
}

.side-tip {
  border-top: 1px dashed var(--line);
  padding-top: 16px;
}

.side-tip strong {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--green);
}

.side-tip p {
  margin: 7px 0 0;
  font-size: 12px;
  color: var(--ink-soft);
  line-height: 1.8;
}

/* 工具栏 */
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  padding: 9px 14px;
  margin-bottom: 20px;
}

.sort-group {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
}

.sort-btn {
  border: 1px solid transparent;
  background: transparent;
  font-size: 13px;
  color: var(--ink-soft);
  padding: 7px 15px;
  border-radius: var(--radius-pill);
  cursor: pointer;
  font-family: inherit;
  transition:
    color var(--dur-fast) ease,
    background-color var(--dur-fast) ease,
    border-color var(--dur-fast) ease,
    box-shadow var(--dur-fast) ease;
}

.sort-btn:hover {
  color: var(--wine);
  background: var(--wine-50);
}

.sort-btn.active {
  background: var(--wine);
  color: #fff;
  box-shadow: 0 6px 14px rgba(124, 45, 42, 0.22);
}

.result-count {
  font-size: 12.5px;
  color: var(--ink-faint);
  white-space: nowrap;
}

.result-count b {
  color: var(--wine);
  font-family: var(--serif);
  font-size: 15px;
  font-weight: 700;
  margin: 0 2px;
}

.grid-wrap {
  min-height: 320px;
}

.list-alert {
  margin-bottom: 16px;
}

.grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 22px;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 36px;
}

/* 响应式 */
@media (max-width: 1080px) {
  .layout {
    grid-template-columns: 1fr;
  }

  .side {
    position: static;
  }

  .side h3 {
    display: none;
  }

  .cat-list {
    flex-direction: row;
    flex-wrap: wrap;
    margin-bottom: 0;
  }

  .side-tip {
    display: none;
  }

  .grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 720px) {
  .side {
    padding: 12px;
  }

  .cat-list {
    gap: 6px;
  }

  .cat-list li {
    flex: 0 0 auto;
  }

  .cat-btn {
    width: auto;
    gap: 8px;
    padding: 7px 12px;
    border: 1px solid var(--line);
    border-radius: var(--radius-pill);
  }

  .cat-btn.active {
    padding-left: 12px;
    border-color: var(--wine);
  }

  .cat-btn::before {
    display: none;
  }

  .toolbar {
    align-items: flex-start;
    flex-direction: column;
    gap: 8px;
  }

  .sort-group {
    gap: 4px;
  }

  .sort-btn {
    padding: 6px 11px;
    font-size: 12.5px;
  }

  .grid {
    grid-template-columns: 1fr;
    gap: 14px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .cat-btn,
  .sort-btn {
    transition: none;
  }
}
</style>
