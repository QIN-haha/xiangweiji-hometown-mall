<template>
  <svg
    class="pixel-companion"
    :class="{ animated }"
    viewBox="0 0 96 122"
    role="img"
    aria-label="乡味智能伙伴"
  >
    <defs>
      <linearGradient id="companion-blue" x1="16" y1="10" x2="84" y2="104">
        <stop offset="0" stop-color="#80a6ff" />
        <stop offset="0.52" stop-color="#536ef0" />
        <stop offset="1" stop-color="#3140c9" />
      </linearGradient>
      <linearGradient id="companion-rim" x1="24" y1="14" x2="72" y2="92">
        <stop offset="0" stop-color="#b9ceff" />
        <stop offset="1" stop-color="#6d87ff" />
      </linearGradient>
    </defs>

    <ellipse class="companion-shadow" cx="48" cy="114" rx="27" ry="5.5" />

    <g class="companion-body-group">
      <g class="companion-arm companion-arm-left">
        <rect x="11" y="67" width="12" height="27" rx="6" />
        <rect x="13" y="88" width="11" height="12" rx="5" class="arm-highlight" />
      </g>
      <g class="companion-arm companion-arm-right">
        <rect x="73" y="67" width="12" height="27" rx="6" />
        <rect x="72" y="88" width="11" height="12" rx="5" class="arm-highlight" />
      </g>

      <path class="companion-shoe" d="M29 101h16v9c0 3-2 5-5 5H32c-3 0-5-2-5-5v-9Z" />
      <path class="companion-shoe" d="M51 101h16v9c0 3-2 5-5 5H54c-3 0-5-2-5-5v-9Z" />

      <rect class="companion-torso" x="27" y="61" width="42" height="42" rx="10" />
      <path class="torso-shine" d="M33 67c5-3 12-4 18-3v19c-7-1-13 1-18 4V67Z" />
      <rect class="chest-screen" x="39" y="72" width="18" height="12" rx="3.5" />
      <path class="chest-code" d="m43 75 3 3-3 3M49 81h5" />

      <path
        class="companion-head"
        d="M17 45c-6-1-8-8-4-13-5-7 1-15 9-14C25 9 35 7 42 13c8-7 20-4 22 6 9-1 15 7 12 15 7 4 6 13-2 15H22c-3 0-5-1-5-4Z"
      />
      <path
        class="companion-head-rim"
        d="M24 17c2-4 7-5 10-2M50 14c4-1 8 1 9 5M74 28c3 1 4 4 3 7"
      />
      <rect class="companion-face" x="25" y="25" width="46" height="28" rx="9" />
      <g class="companion-eyes">
        <path d="m35 33 5 5-5 5" />
        <path d="M48 43h8" />
        <circle cx="63" cy="35" r="2.2" />
      </g>
      <circle class="companion-cheek" cx="27" cy="55" r="2" />
      <circle class="companion-cheek" cx="69" cy="55" r="2" />
    </g>

    <g class="companion-sparkles">
      <path d="M82 17v7M78.5 20.5h7" />
      <path d="M13 38v5M10.5 40.5h5" />
      <circle cx="84" cy="50" r="2" />
    </g>
  </svg>
</template>

<script setup>
defineProps({
  animated: {
    type: Boolean,
    default: false,
  },
});
</script>

<style scoped>
.pixel-companion {
  display: block;
  width: 100%;
  height: auto;
  overflow: visible;
  filter: drop-shadow(0 14px 16px rgba(35, 44, 118, 0.24));
}

.companion-shadow {
  fill: rgba(42, 39, 70, 0.2);
  transform-origin: center;
}

.companion-head,
.companion-torso,
.companion-arm rect:first-child,
.companion-shoe {
  fill: url(#companion-blue);
  stroke: #263190;
  stroke-width: 2.6;
  stroke-linejoin: round;
}

.companion-head {
  stroke-width: 3;
}

.companion-head-rim {
  fill: none;
  stroke: url(#companion-rim);
  stroke-width: 2.4;
  stroke-linecap: round;
  opacity: 0.9;
}

.arm-highlight {
  fill: #718bff;
  stroke: #263190;
  stroke-width: 2.4;
}

.companion-shoe {
  fill: #2f3bc0;
}

.torso-shine {
  fill: #7894ff;
  opacity: 0.52;
}

.companion-face,
.chest-screen {
  fill: #14225f;
  stroke: #99b1ff;
  stroke-width: 1.6;
}

.companion-eyes path,
.chest-code {
  fill: none;
  stroke: #81f4df;
  stroke-width: 2.5;
  stroke-linecap: square;
  stroke-linejoin: bevel;
}

.companion-eyes circle {
  fill: #81f4df;
}

.companion-cheek {
  fill: #a7b9ff;
  opacity: 0.8;
}

.companion-sparkles {
  fill: none;
  stroke: #f0c871;
  stroke-width: 2;
  stroke-linecap: round;
  opacity: 0.9;
}

.companion-sparkles circle {
  fill: #f0c871;
  stroke: none;
}

.pixel-companion.animated .companion-body-group {
  animation: companion-float 3.2s ease-in-out infinite;
  transform-origin: 50px 104px;
}

.pixel-companion.animated .companion-shadow {
  animation: companion-shadow 3.2s ease-in-out infinite;
}

.pixel-companion.animated .companion-arm-right {
  animation: companion-wave 3.2s ease-in-out infinite;
  transform-origin: 76px 70px;
}

.pixel-companion.animated .companion-eyes {
  animation: companion-blink 5.4s steps(1) infinite;
}

.pixel-companion.animated .companion-sparkles {
  animation: companion-sparkle 2.8s ease-in-out infinite;
}

@keyframes companion-float {
  0%,
  100% {
    transform: translateY(0) rotate(-0.7deg);
  }
  50% {
    transform: translateY(-4px) rotate(0.8deg);
  }
}

@keyframes companion-shadow {
  0%,
  100% {
    opacity: 0.2;
    transform: scaleX(1);
  }
  50% {
    opacity: 0.12;
    transform: scaleX(0.88);
  }
}

@keyframes companion-wave {
  0%,
  70%,
  100% {
    transform: rotate(0);
  }
  77%,
  91% {
    transform: rotate(-15deg);
  }
  84% {
    transform: rotate(6deg);
  }
}

@keyframes companion-blink {
  0%,
  47%,
  51%,
  100% {
    opacity: 1;
  }
  48%,
  50% {
    opacity: 0.25;
  }
}

@keyframes companion-sparkle {
  0%,
  100% {
    opacity: 0.35;
    transform: scale(0.93);
  }
  50% {
    opacity: 1;
    transform: scale(1.04);
  }
}

@media (prefers-reduced-motion: reduce) {
  .pixel-companion.animated .companion-body-group,
  .pixel-companion.animated .companion-shadow,
  .pixel-companion.animated .companion-arm-right,
  .pixel-companion.animated .companion-eyes,
  .pixel-companion.animated .companion-sparkles {
    animation: none;
  }
}
</style>
