<template>
  <div class="store-shell">
    <div class="notice-bar">
      <div class="notice-inner">
        <span class="notice-text">原产地直供 · 合作社直连 · 每一份特产都有来处</span>
        <div class="notice-links">
          <router-link to="/apply">商家入驻</router-link>
          <span class="sep">|</span>
          <router-link to="/merchant">商家后台</router-link>
          <span class="sep">|</span>
          <router-link to="/admin">平台管理</router-link>
        </div>
      </div>
    </div>

    <header class="site-header">
      <div class="header-inner">
        <router-link to="/" class="brand">
          <span class="brand-seal">乡</span>
          <span class="brand-text">
            <strong>乡味集</strong>
            <em>家乡特色产品交易平台</em>
          </span>
        </router-link>

        <div class="search-box">
          <el-input
            v-model="keyword"
            placeholder="搜家乡特产，如信阳毛尖"
            size="large"
            clearable
            @keyup.enter="doSearch"
          >
            <template #append>
              <el-button type="primary" @click="doSearch">搜索</el-button>
            </template>
          </el-input>
          <div class="hot-words">
            <span>热门</span>
            <button v-for="word in hotWords" :key="word" type="button" @click="searchWord(word)">
              {{ word }}
            </button>
          </div>
        </div>

        <div class="header-actions">
          <router-link to="/cart" class="cart-entry">
            <el-badge :value="cartStore.count" :hidden="cartStore.count === 0" :max="99">
              <el-icon :size="22"><ShoppingCart /></el-icon>
            </el-badge>
            <span>购物车</span>
          </router-link>
          <el-dropdown v-if="userStore.isLogin" trigger="click" @command="handleCommand">
            <div class="user-entry">
              <img :src="avatar" class="avatar" alt="" @error="applyAvatarFallback" />
              <span>{{ userStore.displayName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="user">个人中心</el-dropdown-item>
                <el-dropdown-item command="orders">我的订单</el-dropdown-item>
                <el-dropdown-item v-if="userStore.isMerchant" command="merchant"
                  >商家后台</el-dropdown-item
                >
                <el-dropdown-item v-if="userStore.isAdmin" command="admin"
                  >平台管理</el-dropdown-item
                >
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <router-link v-else to="/login" class="login-entry">登录 / 注册</router-link>
        </div>
      </div>
    </header>

    <nav class="main-nav">
      <div class="nav-inner">
        <router-link
          to="/regional"
          class="nav-item map-entry"
          :class="{ active: route.path === '/regional' }"
          :aria-current="route.path === '/regional' ? 'page' : undefined"
          >寻味地图</router-link
        >
        <router-link
          to="/products"
          class="nav-item all"
          :class="{ active: allCategoryActive }"
          :aria-current="allCategoryActive ? 'page' : undefined"
          >全部商品</router-link
        >
        <router-link
          v-for="cat in categories"
          :key="cat.id"
          :to="{ path: '/products', query: { categoryId: cat.id } }"
          class="nav-item"
          :class="{ active: isCategoryActive(cat) }"
          :aria-current="isCategoryActive(cat) ? 'page' : undefined"
        >
          {{ cat.name }}
        </router-link>
      </div>
    </nav>

    <main class="store-main">
      <router-view />
    </main>

    <footer class="site-footer">
      <div class="footer-inner">
        <div class="footer-brand">
          <span class="brand-seal small">乡</span>
          <div>
            <strong>乡味集</strong>
            <p>把家乡的好物，寄给惦记它的人。</p>
          </div>
        </div>
        <div class="footer-col">
          <h4>逛一逛</h4>
          <router-link to="/products">全部商品</router-link>
          <router-link to="/products?sort=sales">热销榜单</router-link>
          <router-link to="/products?sort=new">本月上新</router-link>
        </div>
        <div class="footer-col">
          <h4>做生意</h4>
          <router-link to="/apply">商家入驻</router-link>
          <router-link to="/merchant">商家工作台</router-link>
        </div>
        <div class="footer-col">
          <h4>关于课程设计</h4>
          <span>JAVA+WEB 应用开发实训</span>
          <span>Spring Boot 2.7 + Vue 3 + MySQL 8</span>
        </div>
      </div>
      <div class="footer-bottom">
        乡味集 · 家乡特色产品交易平台　|　课程设计演示项目，数据均为演示数据
      </div>
    </footer>
    <AssistantWidget />
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { productApi } from "../api";
import AssistantWidget from "../components/AssistantWidget.vue";
import { useCartStore } from "../store/cart";
import { useUserStore } from "../store/user";

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();
const cartStore = useCartStore();

const keyword = ref("");
const categories = ref([]);
const hotWords = ["信阳毛尖", "道口烧鸡", "铁棍山药", "土蜂蜜"];

const allCategoryActive = computed(() => route.path === "/products" && !route.query.categoryId);

function isCategoryActive(category) {
  return route.path === "/products" && String(route.query.categoryId || "") === String(category.id);
}

const avatar = computed(() => {
  const profile = userStore.profile;
  return profile && profile.avatar ? profile.avatar : "/images/avatar/default.svg";
});

function doSearch() {
  const value = keyword.value.trim();
  router.push({ path: "/products", query: value ? { keyword: value } : {} });
}

function searchWord(word) {
  keyword.value = word;
  doSearch();
}

function applyAvatarFallback(event) {
  const image = event.target;
  const fallback = "/images/avatar/default.svg";
  if (image.getAttribute("src") === fallback) return;
  image.src = fallback;
}

function handleCommand(command) {
  if (command === "logout") {
    userStore.logout();
    cartStore.clearLocal();
    router.push("/");
    return;
  }
  if (command === "user") router.push("/user");
  if (command === "orders") router.push("/user?tab=orders");
  if (command === "merchant") router.push("/merchant");
  if (command === "admin") router.push("/admin");
}

async function loadCategories() {
  try {
    const res = await productApi.categories();
    categories.value = (res.data || []).slice(0, 8);
  } catch (error) {
    categories.value = [];
  }
}

function syncKeyword() {
  keyword.value = route.query.keyword || "";
}

onMounted(async () => {
  loadCategories();
  syncKeyword();
  if (userStore.isLogin) {
    cartStore.load().catch(() => {});
  }
});

watch(() => route.query.keyword, syncKeyword);
watch(
  () => userStore.token,
  (token) => {
    if (token) cartStore.load().catch(() => {});
    else cartStore.clearLocal();
  }
);
</script>

<style scoped>
.store-shell {
  min-height: 100%;
  display: flex;
  flex-direction: column;
}

.notice-bar {
  background: var(--green);
  color: #f2f7ef;
  font-size: 12.5px;
}

.notice-inner {
  max-width: 1220px;
  margin: 0 auto;
  padding: 7px 24px;
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.notice-links a:hover {
  text-decoration: underline;
}

.sep {
  margin: 0 8px;
  opacity: 0.45;
}

.site-header {
  background: rgba(255, 253, 247, 0.92);
  backdrop-filter: blur(8px);
  border-bottom: 1px solid var(--line);
}

.header-inner {
  max-width: 1220px;
  margin: 0 auto;
  padding: 16px 24px;
  display: flex;
  align-items: center;
  gap: 32px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-seal {
  width: 46px;
  height: 46px;
  border-radius: 12px;
  background: var(--wine);
  color: #fbf3e4;
  display: grid;
  place-items: center;
  font-family: var(--serif);
  font-size: 24px;
  box-shadow: inset 0 0 0 1px rgba(246, 231, 203, 0.5);
}

.brand-seal.small {
  width: 38px;
  height: 38px;
  font-size: 20px;
  border-radius: 10px;
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.2;
}

.brand-text strong {
  font-family: var(--serif);
  font-size: 25px;
  letter-spacing: 0.12em;
  color: var(--wine-dark);
}

.brand-text em {
  font-style: normal;
  font-size: 11.5px;
  color: var(--ink-soft);
  letter-spacing: 0.16em;
  margin-top: 4px;
}

.search-box {
  flex: 1;
  max-width: 520px;
}

.hot-words {
  margin-top: 6px;
  font-size: 12px;
  color: var(--ink-soft);
  display: flex;
  gap: 12px;
}

.hot-words span {
  color: var(--ochre);
}

.hot-words button {
  padding: 0;
  border: 0;
  background: transparent;
  font: inherit;
  color: inherit;
  cursor: pointer;
}

.hot-words button:hover {
  color: var(--wine);
}

.hot-words button:focus-visible,
.cart-entry:focus-visible,
.login-entry:focus-visible,
.nav-item:focus-visible,
.brand:focus-visible {
  outline: 2px solid var(--wine);
  outline-offset: 3px;
  border-radius: 6px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 22px;
  margin-left: auto;
}

.cart-entry {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--ink-soft);
  font-size: 13px;
}

.cart-entry:hover {
  color: var(--wine);
}

.user-entry {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 13.5px;
  color: var(--ink);
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid var(--line);
}

.login-entry {
  font-size: 13.5px;
  color: var(--wine);
  border: 1px solid rgba(124, 45, 42, 0.35);
  padding: 6px 14px;
  border-radius: 999px;
}

.login-entry:hover {
  background: rgba(124, 45, 42, 0.06);
}

.main-nav {
  background: #fffdf8;
  border-bottom: 1px solid var(--line);
  position: sticky;
  top: 0;
  z-index: 30;
}

.nav-inner {
  max-width: 1220px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  gap: 4px;
  overflow-x: auto;
}

.nav-item {
  padding: 13px 16px;
  font-size: 14px;
  color: var(--ink-soft);
  white-space: nowrap;
  border-bottom: 2px solid transparent;
}

.nav-item:hover,
.nav-item.active {
  color: var(--wine);
}

.nav-item.all {
  font-weight: 600;
  color: var(--ink);
}

.nav-item.map-entry {
  color: var(--green);
  font-weight: 600;
}

.nav-item.map-entry::after {
  content: "NEW";
  margin-left: 5px;
  padding: 1px 5px;
  border-radius: 999px;
  background: var(--green-soft);
  color: var(--green);
  font-family: var(--sans);
  font-size: 8px;
  font-weight: 700;
  letter-spacing: 0.04em;
  vertical-align: 2px;
}

.store-main {
  flex: 1;
}

.site-footer {
  background: #2f3a30;
  color: #e9e4d8;
  margin-top: 40px;
}

.footer-inner {
  max-width: 1220px;
  margin: 0 auto;
  padding: 42px 24px 30px;
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1.2fr;
  gap: 24px;
}

.footer-brand {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.footer-brand strong {
  font-family: var(--serif);
  font-size: 19px;
  letter-spacing: 0.12em;
}

.footer-brand p {
  margin: 8px 0 0;
  font-size: 13px;
  color: #b9b3a4;
}

.footer-col {
  display: flex;
  flex-direction: column;
  gap: 9px;
  font-size: 13px;
  color: #c7c1b2;
}

.footer-col h4 {
  font-size: 14px;
  color: #f3eee0;
  margin-bottom: 4px;
}

.footer-col a:hover {
  color: #f3eee0;
}

.footer-bottom {
  border-top: 1px solid rgba(255, 255, 255, 0.09);
  text-align: center;
  padding: 16px;
  font-size: 12px;
  color: #9d978a;
}

@media (max-width: 1080px) {
  .header-inner {
    flex-wrap: wrap;
    gap: 16px;
  }
  .search-box {
    order: 3;
    max-width: none;
    flex-basis: 100%;
  }
  .footer-inner {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 720px) {
  .notice-bar {
    display: none;
  }

  .header-inner {
    padding: 12px 16px;
    gap: 12px;
  }

  .brand-text em {
    display: none;
  }

  .brand-text strong {
    font-size: 21px;
  }

  .brand-seal {
    width: 40px;
    height: 40px;
    font-size: 21px;
  }

  .header-actions {
    gap: 14px;
  }

  .cart-entry span,
  .user-entry > span,
  .user-entry .el-icon {
    display: none;
  }

  .nav-inner {
    padding: 0 12px;
  }

  .nav-item {
    padding: 11px 12px;
  }

  .nav-item.map-entry::after {
    display: none;
  }

  .footer-inner {
    grid-template-columns: 1fr;
    padding: 30px 20px 20px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .nav-item,
  .login-entry {
    transition: none;
  }
}
</style>
