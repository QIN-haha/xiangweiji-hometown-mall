<template>
  <span
    class="pixel-companion"
    :class="[variant, { animated }]"
    role="img"
    aria-label="乡味智能伙伴"
  >
    <span class="companion-sprite" aria-hidden="true"></span>
  </span>
</template>

<script setup>
defineProps({
  variant: {
    type: String,
    default: "idle",
    validator: (value) => ["idle", "work"].includes(value),
  },
  animated: {
    type: Boolean,
    default: true,
  },
});
</script>

<style scoped>
.pixel-companion {
  display: block;
  aspect-ratio: 192 / 208;
  overflow: hidden;
  filter: drop-shadow(0 10px 12px rgba(24, 34, 94, 0.22));
}

.companion-sprite {
  display: block;
  width: 800%;
  height: 100%;
  background-repeat: no-repeat;
  background-size: 100% 100%;
  transform: translateX(0);
  will-change: transform;
}

.pixel-companion.idle .companion-sprite {
  background-image: url("/images/assistant/codex-companion-idle.webp");
}

.pixel-companion.work .companion-sprite {
  width: 600%;
  background-image: url("/images/assistant/codex-companion-work.webp");
}

.pixel-companion.animated.idle .companion-sprite {
  animation: companion-idle 1.28s steps(8, end) infinite;
}

.pixel-companion.animated.work .companion-sprite {
  animation: companion-work 1.14s steps(6, end) infinite;
}

@keyframes companion-idle {
  to {
    transform: translateX(-100%);
  }
}

@keyframes companion-work {
  to {
    transform: translateX(-100%);
  }
}

@media (prefers-reduced-motion: reduce) {
  .pixel-companion.animated .companion-sprite {
    animation: none;
    transform: translateX(0);
  }
}
</style>
