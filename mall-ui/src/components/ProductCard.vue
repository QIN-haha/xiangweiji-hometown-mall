<template>
  <router-link :to="'/product/' + product.id" class="product-card">
    <div class="thumb">
      <img
        :src="webpImage(product.mainImage) || '/images/product-placeholder.svg'"
        :alt="product.name"
        loading="lazy"
        decoding="async"
        :class="{ 'is-loaded': imageLoaded }"
        @load="imageLoaded = true"
        @error="onImageError"
      />
      <span v-if="product.isNew === 1" class="flag new">新品</span>
      <span v-else-if="product.isHot === 1" class="flag hot">热销</span>
    </div>
    <div class="body">
      <h3>{{ product.name }}</h3>
      <p class="subtitle">{{ product.subtitle }}</p>
      <div class="meta">
        <span class="tag-origin">{{ product.origin }}</span>
        <span class="sales">已售 {{ product.sales }}</span>
      </div>
      <div class="foot">
        <span class="price"><span class="unit">¥</span>{{ formatPrice(product.price) }}</span>
        <span class="unit-text">/ {{ product.unit }}</span>
      </div>
    </div>
  </router-link>
</template>

<script setup>
import { ref } from "vue";
import { webpImage } from "../utils/image";

const props = defineProps({
  product: {
    type: Object,
    required: true,
  },
});

const imageLoaded = ref(false);

function formatPrice(value) {
  return Number(value || 0).toFixed(2);
}

function onImageError(event) {
  const image = event.target;
  const fallback = "/images/product-placeholder.svg";
  imageLoaded.value = true;
  if (image.getAttribute("src") === fallback) return;
  const original = props.product.mainImage;
  if (original && /\.webp(\?|$)/i.test(image.getAttribute("src"))) {
    image.src = original;
    return;
  }
  image.src = fallback;
}
</script>

<style scoped>
.product-card {
  display: flex;
  flex-direction: column;
  background: #fffdf8;
  border: 1px solid var(--line);
  border-radius: 16px;
  overflow: hidden;
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease,
    border-color 0.2s ease;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 16px 34px rgba(94, 62, 32, 0.13);
  border-color: rgba(124, 45, 42, 0.25);
}

.product-card:focus-visible {
  outline: 2px solid var(--wine);
  outline-offset: 3px;
}

.thumb {
  position: relative;
  aspect-ratio: 4 / 3;
  overflow: hidden;
  background: var(--paper-deep);
}

.thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  opacity: 0;
  transition:
    opacity 0.35s ease,
    transform 0.5s ease;
}

.thumb img.is-loaded {
  opacity: 1;
}

.product-card:hover .thumb img {
  transform: scale(1.05);
}

.flag {
  position: absolute;
  top: 10px;
  left: 10px;
  font-size: 11.5px;
  padding: 3px 9px;
  border-radius: 999px;
  color: #fff;
  letter-spacing: 0.06em;
}

.flag.hot {
  background: rgba(124, 45, 42, 0.92);
}

.flag.new {
  background: rgba(62, 107, 79, 0.92);
}

.body {
  padding: 14px 16px 16px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.body h3 {
  font-size: 16px;
  line-height: 1.35;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.subtitle {
  margin: 0;
  font-size: 12.5px;
  color: var(--ink-soft);
  height: 18px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 2px;
}

.sales {
  font-size: 11.5px;
  color: #a39a8c;
}

.foot {
  display: flex;
  align-items: baseline;
  gap: 6px;
  margin-top: 4px;
}

.price {
  font-size: 20px;
}

.unit-text {
  font-size: 12px;
  color: #a39a8c;
}

@media (prefers-reduced-motion: reduce) {
  .product-card,
  .thumb img {
    transition: none;
  }

  .product-card:hover {
    transform: none;
  }

  .product-card:hover .thumb img {
    transform: none;
  }
}
</style>
