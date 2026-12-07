<template>
  <router-view />
</template>

<script setup>
import { onBeforeUnmount, onMounted } from "vue";
import { useRouter } from "vue-router";
import { useCartStore } from "./store/cart";
import { useUserStore } from "./store/user";

const router = useRouter();
const userStore = useUserStore();
const cartStore = useCartStore();

function handleUnauthorized(event) {
  userStore.logout();
  cartStore.clearLocal();
  const currentPath = router.currentRoute.value.path;
  if (currentPath === "/login") return;
  router.replace({
    path: "/login",
    query: { redirect: (event.detail && event.detail.redirect) || currentPath },
  });
}

onMounted(() => {
  userStore.restore();
  window.addEventListener("mall:unauthorized", handleUnauthorized);
});

onBeforeUnmount(() => {
  window.removeEventListener("mall:unauthorized", handleUnauthorized);
});
</script>
