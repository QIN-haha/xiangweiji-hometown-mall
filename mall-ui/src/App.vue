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

const WELCOME_MIN_DURATION = 2450;
const WELCOME_EXIT_FALLBACK = 700;
let welcomeTimer = null;
let welcomeFallbackTimer = null;

function dismissWelcomeScreen() {
  const welcome = document.getElementById("mall-welcome");
  if (!welcome) return;

  const startedAt = Number(document.documentElement.dataset.welcomeStartedAt || 0);
  const elapsed = startedAt ? performance.now() - startedAt : WELCOME_MIN_DURATION;
  const delay = Math.max(0, WELCOME_MIN_DURATION - elapsed);

  welcomeTimer = window.setTimeout(() => {
    let removed = false;
    const removeWelcome = () => {
      if (removed) return;
      removed = true;
      window.clearTimeout(welcomeFallbackTimer);
      welcome.remove();
      document.documentElement.classList.remove("mall-booting");
      delete document.documentElement.dataset.welcomeStartedAt;
    };

    welcome.classList.add("is-leaving");
    document.documentElement.classList.remove("mall-booting");
    welcome.addEventListener("transitionend", removeWelcome, { once: true });
    welcomeFallbackTimer = window.setTimeout(removeWelcome, WELCOME_EXIT_FALLBACK);
  }, delay);
}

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
  dismissWelcomeScreen();
  window.addEventListener("mall:unauthorized", handleUnauthorized);
});

onBeforeUnmount(() => {
  window.clearTimeout(welcomeTimer);
  window.clearTimeout(welcomeFallbackTimer);
  window.removeEventListener("mall:unauthorized", handleUnauthorized);
});
</script>
