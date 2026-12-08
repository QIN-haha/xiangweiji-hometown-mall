import { createRouter, createWebHashHistory } from "vue-router";

const routes = [
  {
    path: "/",
    component: () => import("../layouts/StoreLayout.vue"),
    children: [
      { path: "", name: "home", component: () => import("../views/Home.vue") },
      {
        path: "regional",
        name: "regional",
        component: () => import("../views/RegionalExplore.vue"),
      },
      { path: "products", name: "products", component: () => import("../views/ProductList.vue") },
      {
        path: "product/:id",
        name: "product-detail",
        component: () => import("../views/ProductDetail.vue"),
      },
      { path: "shop/:id", name: "shop-home", component: () => import("../views/ShopHome.vue") },
      {
        path: "cart",
        name: "cart",
        component: () => import("../views/Cart.vue"),
        meta: { auth: true },
      },
      {
        path: "checkout",
        name: "checkout",
        component: () => import("../views/Checkout.vue"),
        meta: { auth: true },
      },
      {
        path: "user",
        name: "user-center",
        component: () => import("../views/UserCenter.vue"),
        meta: { auth: true },
      },
      {
        path: "order/:id",
        name: "order-detail",
        component: () => import("../views/OrderDetail.vue"),
        meta: { auth: true },
      },
      {
        path: "apply",
        name: "shop-apply",
        component: () => import("../views/ShopApply.vue"),
        meta: { auth: true },
      },
    ],
  },
  { path: "/login", name: "login", component: () => import("../views/Login.vue") },
  {
    path: "/merchant",
    component: () => import("../layouts/ConsoleLayout.vue"),
    meta: { role: "MERCHANT", console: "merchant" },
    children: [
      { path: "", redirect: "/merchant/dashboard" },
      {
        path: "dashboard",
        component: () => import("../views/merchant/Dashboard.vue"),
        meta: { title: "经营概览", role: "MERCHANT" },
      },
      {
        path: "products",
        component: () => import("../views/merchant/Products.vue"),
        meta: { title: "商品管理", role: "MERCHANT" },
      },
      {
        path: "products/edit/:id?",
        component: () => import("../views/merchant/ProductEdit.vue"),
        meta: { title: "发布商品", role: "MERCHANT" },
      },
      {
        path: "orders",
        component: () => import("../views/merchant/Orders.vue"),
        meta: { title: "订单发货", role: "MERCHANT" },
      },
      {
        path: "shop",
        component: () => import("../views/merchant/ShopProfile.vue"),
        meta: { title: "店铺资料", role: "MERCHANT" },
      },
    ],
  },
  {
    path: "/admin",
    component: () => import("../layouts/ConsoleLayout.vue"),
    meta: { role: "ADMIN", console: "admin" },
    children: [
      { path: "", redirect: "/admin/dashboard" },
      {
        path: "dashboard",
        component: () => import("../views/admin/Dashboard.vue"),
        meta: { title: "平台概览", role: "ADMIN" },
      },
      {
        path: "shops",
        component: () => import("../views/admin/Shops.vue"),
        meta: { title: "店铺审核", role: "ADMIN" },
      },
      {
        path: "products",
        component: () => import("../views/admin/Products.vue"),
        meta: { title: "商品审核", role: "ADMIN" },
      },
      {
        path: "users",
        component: () => import("../views/admin/Users.vue"),
        meta: { title: "用户管理", role: "ADMIN" },
      },
      {
        path: "orders",
        component: () => import("../views/admin/Orders.vue"),
        meta: { title: "订单监管", role: "ADMIN" },
      },
      {
        path: "categories",
        component: () => import("../views/admin/Categories.vue"),
        meta: { title: "分类管理", role: "ADMIN" },
      },
      {
        path: "banners",
        component: () => import("../views/admin/Banners.vue"),
        meta: { title: "轮播与专题", role: "ADMIN" },
      },
    ],
  },
  { path: "/:pathMatch(.*)*", redirect: "/" },
];

const router = createRouter({
  history: createWebHashHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition;
    if (to.hash) return { el: to.hash };
    return { top: 0 };
  },
});

router.beforeEach((to) => {
  const token = localStorage.getItem("mall_token");
  const user = JSON.parse(localStorage.getItem("mall_user") || "null");
  if (to.meta.auth && !token) {
    return { path: "/login", query: { redirect: to.fullPath } };
  }
  if (to.meta.role) {
    if (!token) {
      return { path: "/login", query: { redirect: to.fullPath } };
    }
    if (!user || user.role !== to.meta.role) {
      return { path: "/" };
    }
  }
  return true;
});

export default router;
