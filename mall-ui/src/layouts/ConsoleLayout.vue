<template>
  <div class="console">
    <aside class="sidebar">
      <div class="side-brand">
        <span class="seal">乡</span>
        <div>
          <strong>乡味集</strong>
          <em>{{ isAdminConsole ? "平台管理后台" : "商家工作台" }}</em>
        </div>
      </div>

      <div class="side-role">
        <img :src="avatar" alt="" @error="applyAvatarFallback" />
        <div>
          <p>{{ userStore.displayName }}</p>
          <span>{{ isAdminConsole ? "平台管理员" : "入驻商家" }}</span>
        </div>
      </div>

      <nav class="side-nav">
        <router-link v-for="item in menus" :key="item.path" :to="item.path" class="side-item">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </router-link>
      </nav>

      <div class="side-foot">
        <router-link to="/" class="back-link">← 返回商城首页</router-link>
        <a class="back-link" @click="logout">退出登录</a>
      </div>
    </aside>

    <div class="console-main">
      <header class="console-head">
        <div>
          <h1>{{ pageTitle }}</h1>
          <p>{{ pageHint }}</p>
        </div>
        <div class="head-right">
          <span class="today">{{ today }}</span>
          <el-tag v-if="isAdminConsole" type="danger" effect="plain" round>ADMIN</el-tag>
          <el-tag v-else type="success" effect="plain" round>MERCHANT</el-tag>
        </div>
      </header>
      <div class="console-body">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import dayjs from "dayjs";
import "dayjs/locale/zh-cn";
import { useUserStore } from "../store/user";

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();

const isAdminConsole = computed(() => route.path.startsWith("/admin"));

const merchantMenus = [
  { path: "/merchant/dashboard", label: "经营概览", icon: "DataLine" },
  { path: "/merchant/products", label: "商品管理", icon: "Goods" },
  { path: "/merchant/products/edit", label: "发布商品", icon: "Plus" },
  { path: "/merchant/orders", label: "订单发货", icon: "Van" },
  { path: "/merchant/shop", label: "店铺资料", icon: "Shop" },
];

const adminMenus = [
  { path: "/admin/dashboard", label: "平台概览", icon: "DataAnalysis" },
  { path: "/admin/shops", label: "店铺审核", icon: "OfficeBuilding" },
  { path: "/admin/products", label: "商品审核", icon: "Checked" },
  { path: "/admin/users", label: "用户管理", icon: "User" },
  { path: "/admin/orders", label: "订单监管", icon: "Tickets" },
  { path: "/admin/categories", label: "分类管理", icon: "Grid" },
  { path: "/admin/banners", label: "轮播与专题", icon: "Picture" },
];

const menus = computed(() => (isAdminConsole.value ? adminMenus : merchantMenus));
const pageTitle = computed(() => {
  if (route.path.startsWith("/merchant/products/edit")) {
    return route.params.id ? "编辑商品" : "发布商品";
  }
  return route.meta.title || "工作台";
});

dayjs.locale("zh-cn");
const today = dayjs().format("YYYY年M月D日 dddd");

const pageHint = computed(() =>
  isAdminConsole.value
    ? "审核入驻与商品、维护分类与首页运营内容、掌握平台交易全貌"
    : "发布家乡好物、处理订单与售后、跟进店铺经营数据"
);

const avatar = computed(() => {
  const profile = userStore.profile;
  return profile && profile.avatar ? profile.avatar : "/images/avatar/default.svg";
});

function applyAvatarFallback(event) {
  const image = event.target;
  const fallback = "/images/avatar/default.svg";
  if (image.getAttribute("src") === fallback) return;
  image.src = fallback;
}

function logout() {
  userStore.logout();
  router.push("/login");
}
</script>

<style scoped>
.console {
  display: flex;
  min-height: 100vh;
  background: var(--paper);
}

.sidebar {
  width: 236px;
  flex-shrink: 0;
  background: linear-gradient(180deg, #33473a 0%, #2a3a30 100%);
  color: #e8e3d5;
  display: flex;
  flex-direction: column;
  padding: 22px 16px;
  position: sticky;
  top: 0;
  height: 100vh;
}

.side-brand {
  display: flex;
  gap: 10px;
  align-items: center;
  padding: 0 6px 18px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.seal {
  width: 38px;
  height: 38px;
  border-radius: 10px;
  background: var(--wine);
  display: grid;
  place-items: center;
  font-family: var(--serif);
  font-size: 20px;
  color: #fbf3e4;
}

.side-brand strong {
  display: block;
  font-family: var(--serif);
  font-size: 18px;
  letter-spacing: 0.14em;
  color: #faf6ea;
}

.side-brand em {
  font-style: normal;
  font-size: 11px;
  color: #b3bcae;
  letter-spacing: 0.08em;
}

.side-role {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 16px 6px;
}

.side-role img {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 1px solid rgba(255, 255, 255, 0.25);
}

.side-role p {
  margin: 0;
  font-size: 13.5px;
  color: #f4efe2;
}

.side-role span {
  font-size: 11.5px;
  color: #a9b4a5;
}

.side-nav {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-top: 8px;
  flex: 1;
}

.side-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 11px 14px;
  border-radius: 10px;
  font-size: 13.8px;
  color: #cdd6c9;
  transition: all 0.18s ease;
}

.side-item:hover {
  background: rgba(255, 255, 255, 0.07);
  color: #fff;
}

.side-item.router-link-active {
  background: #f7f2e6;
  color: var(--wine);
  font-weight: 600;
}

.side-foot {
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  padding-top: 14px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.back-link {
  font-size: 12.5px;
  color: #a9b4a5;
  cursor: pointer;
}

.back-link:hover {
  color: #fff;
}

.console-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.console-head {
  padding: 24px 32px 18px;
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  border-bottom: 1px solid var(--line);
  background: rgba(255, 253, 247, 0.7);
}

.console-head h1 {
  font-size: 25px;
}

.console-head p {
  margin: 8px 0 0;
  font-size: 13px;
  color: var(--ink-soft);
}

.head-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.today {
  font-size: 12.5px;
  color: var(--ink-soft);
}

.console-body {
  padding: 24px 32px 48px;
  flex: 1;
}

@media (max-width: 1000px) {
  .sidebar {
    width: 78px;
    padding: 18px 8px;
  }
  .side-brand div,
  .side-role div,
  .side-item span,
  .side-foot {
    display: none;
  }
  .side-item {
    justify-content: center;
  }
  .console-head,
  .console-body {
    padding-left: 18px;
    padding-right: 18px;
  }
}

@media (max-width: 520px) {
  .console-head,
  .console-body {
    padding-left: 12px;
    padding-right: 12px;
  }

  .console-head h1 {
    font-size: 21px;
  }

  .head-right .today {
    display: none;
  }
}
</style>
