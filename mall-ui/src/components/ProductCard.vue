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
      <div class="thumb-shade" aria-hidden="true"></div>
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
        <div class="price-group">
          <span class="price"><span class="unit">¥</span>{{ formatPrice(product.price) }}</span>
          <span class="unit-text">/ {{ product.unit }}</span>
        </div>
        <span class="go" aria-hidden="true">查看 →</span>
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
  position: relative;
  display: flex;
  flex-direction: column;
  height: 100%;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: 18px;
  overflow: hidden;
  transition:
    transform var(--dur) var(--ease-out),
    box-shadow var(--dur) var(--ease-out),
    border-color var(--dur) var(--ease-out);
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: var(--shadow-md);
  border-color: rgba(124, 45, 42, 0.26);
}

.product-card:focus-visible {
  outline: 2px solid var(--wine);
  outline-offset: 3px;
}

/* 图片区 */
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
    transform 0.6s var(--ease-out);
}

.thumb img.is-loaded {
  opacity: 1;
}

.product-card:hover .thumb img {
  transform: scale(1.06);
}

.thumb-shade {
  position: absolute;
  inset: auto 0 0 0;
  height: 40%;
  background: linear-gradient(180deg, transparent, rgba(28, 20, 14, 0.22));
  opacity: 0;
  transition: opacity var(--dur) ease;
}

.product-card:hover .thumb-shade {
  opacity: 1;
}

.flag {
  position: absolute;
  top: 11px;
  left: 11px;
  z-index: 2;
  padding: 3px 10px;
  border-radius: var(--radius-pill);
  font-size: 11.5px;
  font-weight: 600;
  color: #fff;
  letter-spacing: 0.08em;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.16);
}

.flag.hot {
  background: linear-gradient(135deg, #a23a35, var(--wine));
}

.flag.new {
  background: linear-gradient(135deg, #4d8262, var(--green));
}

/* 内容区 */
.body {
  flex: 1;
  padding: 15px 17px 17px;
  display: flex;
  flex-direction: column;
  gap: 7px;
}

.body h3 {
  font-size: 16.5px;
  line-height: 1.38;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: color var(--dur-fast) ease;
}

.product-card:hover .body h3 {
  color: var(--wine);
}

.subtitle {
  margin: 0;
  font-size: 12.5px;
  color: var(--ink-soft);
  height: 19px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-top: 2px;
}

.sales {
  font-size: 11.5px;
  color: var(--ink-faint);
  white-space: nowrap;
}

.foot {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 8px;
  margin-top: auto;
  padding-top: 11px;
  border-top: 1px dashed var(--line-soft);
}

.price-group {
  display: flex;
  align-items: baseline;
  gap: 5px;
  min-width: 0;
}

.price {
  font-size: 21px;
}

.unit-text {
  font-size: 12px;
  color: var(--ink-faint);
}

.go {
  font-size: 12px;
  color: var(--wine);
  white-space: nowrap;
  opacity: 0;
  transform: translateX(-6px);
  transition:
    opacity var(--dur) ease,
    transform var(--dur) var(--ease-out);
}

.product-card:hover .go {
  opacity: 1;
  transform: translateX(0);
}

@media (hover: none) {
  .go {
    opacity: 1;
    transform: none;
  }

  .thumb-shade {
    opacity: 0;
  }
}

@media (prefers-reduced-motion: reduce) {
  .product-card,
  .thumb img,
  .go,
  .thumb-shade {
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
