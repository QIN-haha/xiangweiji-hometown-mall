<template>
  <div class="store-shell">
    <div class="notice-bar">
      <div class="notice-inner">
        <span class="notice-text">
          <i class="notice-dot" aria-hidden="true"></i>
          原产地直供 · 合作社直连 · 每一份特产都有来处
        </span>
        <div class="notice-links">
          <router-link to="/apply">商家入驻</router-link>
          <span class="sep">|</span>
          <router-link to="/merchant">商家后台</router-link>
          <span class="sep">|</span>
          <router-link to="/admin">平台管理</router-link>
        </div>
      </div>
    </div>

    <div class="sticky-top">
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
              <template #prefix>
                <el-icon class="search-prefix"><Search /></el-icon>
              </template>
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
                <el-icon :size="20"><ShoppingCart /></el-icon>
              </el-badge>
              <span>购物车</span>
            </router-link>
            <el-dropdown v-if="userStore.isLogin" trigger="click" @command="handleCommand">
              <div class="user-entry">
                <img :src="avatar" class="avatar" alt="" @error="applyAvatarFallback" />
                <span class="user-name">{{ userStore.displayName }}</span>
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
        <div class="nav-inner scroll-x">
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
    </div>

    <main class="store-main">
      <router-view v-slot="{ Component, route: viewRoute }">
        <transition name="page-fade" mode="out-in">
          <component :is="Component" :key="viewRoute.path" />
        </transition>
      </router-view>
    </main>

    <footer class="site-footer">
      <div class="footer-inner">
        <div class="footer-brand">
          <span class="brand-seal small">乡</span>
          <div>
            <strong>乡味集</strong>
            <p>把家乡的好物，寄给惦记它的人。</p>
            <div class="footer-badges">
              <span>产地可溯</span>
              <span>48 小时发货</span>
              <span>坏果包赔</span>
            </div>
          </div>
        </div>
        <div class="footer-col">
          <h4>逛一逛</h4>
          <router-link to="/products">全部商品</router-link>
          <router-link to="/products?sort=sales">热销榜单</router-link>
          <router-link to="/products?sort=new">本月上新</router-link>
          <router-link to="/regional">寻味地图</router-link>
        </div>
        <div class="footer-col">
          <h4>做生意</h4>
          <router-link to="/apply">商家入驻</router-link>
          <router-link to="/merchant">商家工作台</router-link>
          <router-link to="/admin">平台管理</router-link>
        </div>
        <div class="footer-col">
          <h4>关于课程设计</h4>
          <span>JAVA+WEB 应用开发实训</span>
          <span>Spring Boot 2.7 + Vue 3 + MySQL 8</span>
        </div>
      </div>
      <div class="footer-bottom">
        <span>乡味集 · 家乡特色产品交易平台</span>
        <span class="dot">·</span>
        <span>课程设计演示项目，数据均为演示数据</span>
      </div>
    </footer>

    <transition name="back-top">
      <button
        v-show="showBackTop"
        type="button"
        class="back-top"
        aria-label="回到顶部"
        @click="scrollToTop"
      >
        <el-icon :size="18"><Top /></el-icon>
      </button>
    </transition>

    <AssistantWidget />
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ArrowDown, Search, ShoppingCart, Top } from "@element-plus/icons-vue";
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
const showBackTop = ref(false);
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

function handleScroll() {
  showBackTop.value = window.scrollY > 520;
}

function scrollToTop() {
  window.scrollTo({ top: 0, behavior: "smooth" });
}

onMounted(async () => {
  loadCategories();
  syncKeyword();
  window.addEventListener("scroll", handleScroll, { passive: true });
  handleScroll();
  if (userStore.isLogin) {
    cartStore.load().catch(() => {});
  }
});

onBeforeUnmount(() => {
  window.removeEventListener("scroll", handleScroll);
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

/* ---------- 顶部公告条 ---------- */
.notice-bar {
  position: relative;
  background: linear-gradient(90deg, #35593f 0%, #3e6b4f 46%, #4b7a5c 100%);
  color: #f2f7ef;
  font-size: 12.5px;
  overflow: hidden;
}

.notice-bar::after {
  content: "";
  position: absolute;
  inset: 0;
  pointer-events: none;
  background: radial-gradient(circle at 82% 50%, rgba(240, 217, 168, 0.16), transparent 52%);
}

.notice-inner {
  position: relative;
  z-index: 1;
  max-width: var(--container);
  margin: 0 auto;
  padding: 7px var(--gutter);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.notice-text {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  letter-spacing: 0.04em;
}

.notice-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #f0d9a8;
  box-shadow: 0 0 0 3px rgba(240, 217, 168, 0.22);
  animation: notice-pulse 2.4s ease-in-out infinite;
}

@keyframes notice-pulse {
  0%,
  100% {
    opacity: 1;
    transform: scale(1);
  }
  50% {
    opacity: 0.55;
    transform: scale(0.82);
  }
}

.notice-links {
  display: flex;
  align-items: center;
  white-space: nowrap;
}

.notice-links a {
  opacity: 0.9;
  transition: opacity var(--dur-fast) ease;
}

.notice-links a:hover {
  opacity: 1;
  text-decoration: underline;
  text-underline-offset: 3px;
}

.sep {
  margin: 0 9px;
  opacity: 0.4;
}

/* ---------- 页头 ---------- */
.sticky-top {
  position: sticky;
  top: 0;
  z-index: 40;
}

.site-header {
  background: rgba(255, 253, 247, 0.9);
  backdrop-filter: saturate(1.4) blur(14px);
  -webkit-backdrop-filter: saturate(1.4) blur(14px);
  border-bottom: 1px solid var(--line-soft);
}

.header-inner {
  max-width: var(--container);
  margin: 0 auto;
  padding: 15px var(--gutter);
  display: flex;
  align-items: center;
  gap: 32px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.brand-seal {
  position: relative;
  width: 46px;
  height: 46px;
  border-radius: 13px;
  background: linear-gradient(145deg, #8f3733 0%, var(--wine) 52%, var(--wine-dark) 100%);
  color: #fbf3e4;
  display: grid;
  place-items: center;
  font-family: var(--serif);
  font-size: 24px;
  box-shadow:
    inset 0 0 0 1px rgba(246, 231, 203, 0.45),
    0 8px 18px rgba(124, 45, 42, 0.24);
  transition: transform var(--dur) var(--ease-spring);
}

.brand:hover .brand-seal {
  transform: rotate(-4deg) scale(1.05);
}

.brand-seal.small {
  width: 38px;
  height: 38px;
  font-size: 20px;
  border-radius: 11px;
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

/* 搜索 */
.search-box {
  flex: 1;
  max-width: 540px;
  min-width: 0;
}

.search-box :deep(.el-input__wrapper) {
  border-radius: var(--radius-pill) 0 0 var(--radius-pill);
  padding-left: 16px;
}

.search-box :deep(.el-input-group__append) {
  border-radius: 0 var(--radius-pill) var(--radius-pill) 0;
  padding: 0;
}

.search-box :deep(.el-input-group__append .el-button) {
  border-radius: 0 var(--radius-pill) var(--radius-pill) 0;
  padding: 0 24px;
  height: 100%;
  margin: 0;
  letter-spacing: 0.12em;
  background: linear-gradient(135deg, #8f3733, var(--wine) 55%, var(--wine-dark));
  border-color: var(--wine);
  color: #fff;
  box-shadow: none;
}

.search-box :deep(.el-input-group__append .el-button:hover) {
  background: linear-gradient(135deg, #9c3d39, #8a3330 55%, var(--wine-dark));
  border-color: var(--wine-dark);
  color: #fff;
}

.search-prefix {
  color: var(--ink-faint);
}

.hot-words {
  margin-top: 7px;
  padding-left: 6px;
  font-size: 12px;
  color: var(--ink-soft);
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.hot-words > span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--ochre-dark);
  font-weight: 600;
}

.hot-words > span::before {
  content: "";
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: var(--ochre);
}

.hot-words button {
  padding: 1px 0;
  border: 0;
  background: transparent;
  font: inherit;
  color: inherit;
  cursor: pointer;
  border-bottom: 1px solid transparent;
  transition:
    color var(--dur-fast) ease,
    border-color var(--dur-fast) ease;
}

.hot-words button:hover {
  color: var(--wine);
  border-bottom-color: rgba(124, 45, 42, 0.35);
}

.hot-words button:focus-visible,
.cart-entry:focus-visible,
.login-entry:focus-visible,
.nav-item:focus-visible,
.brand:focus-visible,
.user-entry:focus-visible,
.back-top:focus-visible {
  outline: 2px solid var(--wine);
  outline-offset: 3px;
  border-radius: 8px;
}

/* 右侧操作区 */
.header-actions {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-left: auto;
  flex-shrink: 0;
}

.cart-entry {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 8px 15px;
  border-radius: var(--radius-pill);
  border: 1px solid var(--line);
  background: var(--surface);
  color: var(--ink-2);
  font-size: 13px;
  transition:
    color var(--dur-fast) ease,
    border-color var(--dur-fast) ease,
    background-color var(--dur-fast) ease,
    box-shadow var(--dur-fast) ease;
}

.cart-entry:hover {
  color: var(--wine);
  border-color: rgba(124, 45, 42, 0.35);
  background: var(--wine-50);
  box-shadow: var(--shadow-xs);
}

.cart-entry :deep(.el-badge__content) {
  border: 2px solid var(--surface);
  font-weight: 600;
}

.user-entry {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 4px 12px 4px 4px;
  border-radius: var(--radius-pill);
  border: 1px solid var(--line);
  background: var(--surface);
  cursor: pointer;
  font-size: 13.5px;
  color: var(--ink);
  transition:
    border-color var(--dur-fast) ease,
    box-shadow var(--dur-fast) ease;
}

.user-entry:hover {
  border-color: rgba(124, 45, 42, 0.35);
  box-shadow: var(--shadow-xs);
}

.user-name {
  max-width: 96px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid var(--line);
}

.login-entry {
  display: inline-flex;
  align-items: center;
  font-size: 13.5px;
  font-weight: 500;
  color: #fff;
  background: linear-gradient(135deg, #8f3733, var(--wine) 55%, var(--wine-dark));
  padding: 8px 18px;
  border-radius: var(--radius-pill);
  box-shadow: 0 6px 16px rgba(124, 45, 42, 0.22);
  transition:
    transform var(--dur-fast) var(--ease-out),
    box-shadow var(--dur-fast) ease;
}

.login-entry:hover {
  transform: translateY(-1px);
  box-shadow: 0 10px 22px rgba(124, 45, 42, 0.3);
}

/* ---------- 主导航 ---------- */
.main-nav {
  background: rgba(255, 253, 248, 0.94);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-bottom: 1px solid var(--line);
}

.nav-inner {
  max-width: var(--container);
  margin: 0 auto;
  padding: 0 var(--gutter);
  display: flex;
  gap: 2px;
}

.nav-item {
  position: relative;
  padding: 13px 16px;
  font-size: 14px;
  color: var(--ink-soft);
  white-space: nowrap;
  transition: color var(--dur-fast) ease;
}

.nav-item::after {
  content: "";
  position: absolute;
  left: 16px;
  right: 16px;
  bottom: 0;
  height: 3px;
  border-radius: 3px 3px 0 0;
  background: linear-gradient(90deg, var(--wine), var(--ochre));
  transform: scaleX(0);
  transform-origin: center;
  transition: transform var(--dur) var(--ease-out);
}

.nav-item:hover {
  color: var(--wine);
}

.nav-item:hover::after,
.nav-item.active::after {
  transform: scaleX(1);
}

.nav-item.active {
  color: var(--wine);
  font-weight: 600;
}

.nav-item.all {
  font-weight: 600;
  color: var(--ink);
}

.nav-item.all.active {
  color: var(--wine);
}

.nav-item.map-entry {
  color: var(--green);
  font-weight: 600;
}

.nav-item.map-entry::after {
  background: linear-gradient(90deg, var(--green), #6b9478);
}

.nav-item.map-entry.active {
  color: var(--green-dark);
}

.nav-item.map-entry::before {
  content: "NEW";
  margin-right: 5px;
  padding: 1px 6px;
  border-radius: var(--radius-pill);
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
  min-width: 0;
}

/* ---------- 页脚 ---------- */
.site-footer {
  position: relative;
  margin-top: 48px;
  background: linear-gradient(180deg, #2f3d33 0%, #263228 100%);
  color: #e9e4d8;
  overflow: hidden;
}

.site-footer::before {
  content: "";
  position: absolute;
  inset: 0;
  pointer-events: none;
  background: radial-gradient(circle at 12% 0%, rgba(192, 138, 62, 0.16), transparent 46%);
}

.footer-inner {
  position: relative;
  z-index: 1;
  max-width: var(--container);
  margin: 0 auto;
  padding: 46px var(--gutter) 30px;
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1.3fr;
  gap: 28px;
}

.footer-brand {
  display: flex;
  gap: 14px;
  align-items: flex-start;
}

.footer-brand strong {
  display: block;
  font-family: var(--serif);
  font-size: 20px;
  letter-spacing: 0.14em;
  color: #faf6ea;
}

.footer-brand p {
  margin: 9px 0 0;
  font-size: 13px;
  color: #b9b3a4;
}

.footer-badges {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 14px;
}

.footer-badges span {
  padding: 3px 10px;
  border: 1px solid rgba(233, 228, 216, 0.22);
  border-radius: var(--radius-pill);
  font-size: 11.5px;
  color: #cfc9b9;
}

.footer-col {
  display: flex;
  flex-direction: column;
  gap: 10px;
  font-size: 13px;
  color: #c7c1b2;
}

.footer-col h4 {
  position: relative;
  font-size: 14px;
  color: #f3eee0;
  margin-bottom: 4px;
  padding-bottom: 9px;
}

.footer-col h4::after {
  content: "";
  position: absolute;
  left: 0;
  bottom: 0;
  width: 22px;
  height: 2px;
  border-radius: 2px;
  background: var(--ochre);
}

.footer-col a {
  width: max-content;
  transition:
    color var(--dur-fast) ease,
    transform var(--dur-fast) var(--ease-out);
}

.footer-col a:hover {
  color: #f3eee0;
  transform: translateX(3px);
}

.footer-bottom {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: 6px 10px;
  border-top: 1px solid rgba(255, 255, 255, 0.09);
  padding: 16px var(--gutter);
  font-size: 12px;
  color: #9d978a;
}

.footer-bottom .dot {
  opacity: 0.5;
}

/* ---------- 回到顶部（放左下角，避开右下角 AI 助手） ---------- */
.back-top {
  position: fixed;
  left: 26px;
  bottom: 34px;
  z-index: 60;
  width: 42px;
  height: 42px;
  display: grid;
  place-items: center;
  border: 1px solid var(--line);
  border-radius: 50%;
  background: var(--surface);
  color: var(--wine);
  box-shadow: var(--shadow-md);
  cursor: pointer;
  transition:
    transform var(--dur) var(--ease-spring),
    background-color var(--dur-fast) ease,
    color var(--dur-fast) ease;
}

.back-top:hover {
  transform: translateY(-3px);
  background: var(--wine);
  color: #fff;
}

.back-top-enter-active,
.back-top-leave-active {
  transition:
    opacity var(--dur) ease,
    transform var(--dur) var(--ease-out);
}

.back-top-enter-from,
.back-top-leave-to {
  opacity: 0;
  transform: translateY(12px) scale(0.9);
}

/* ---------- 响应式 ---------- */
@media (max-width: 1080px) {
  .header-inner {
    flex-wrap: wrap;
    gap: 14px 16px;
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
    padding: 11px 14px;
    gap: 10px 12px;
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
    border-radius: 11px;
  }

  .header-actions {
    gap: 8px;
  }

  .cart-entry {
    padding: 7px 10px;
  }

  .cart-entry span,
  .user-entry .user-name,
  .user-entry .el-icon {
    display: none;
  }

  .user-entry {
    padding: 3px;
    border: none;
    background: transparent;
  }

  .login-entry {
    padding: 7px 14px;
    font-size: 13px;
  }

  .hot-words {
    display: none;
  }

  .search-box :deep(.el-input-group__append .el-button) {
    padding: 0 16px;
  }

  .nav-inner {
    padding: 0 10px;
  }

  .nav-item {
    padding: 11px 12px;
  }

  .nav-item::after {
    left: 12px;
    right: 12px;
  }

  .nav-item.map-entry::before {
    display: none;
  }

  .footer-inner {
    grid-template-columns: 1fr;
    padding: 32px 20px 22px;
    gap: 24px;
  }

  .back-top {
    left: 14px;
    bottom: 22px;
    width: 38px;
    height: 38px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .notice-dot,
  .brand:hover .brand-seal {
    animation: none;
    transform: none;
  }
}
</style>
