<template>
  <div class="page">
    <div class="section-head">
      <div>
        <h2>购物车</h2>
        <div class="sub">同一店铺商品会合并为一笔订单，满 99 元免运费</div>
      </div>
      <span class="muted count">共 {{ cartStore.items.length }} 种商品</span>
    </div>

    <div v-loading="loading">
      <el-alert
        v-if="loadError"
        :title="loadError"
        type="error"
        :closable="false"
        show-icon
        class="load-alert"
      >
        <el-button link type="primary" @click="load">重新加载</el-button>
      </el-alert>

      <div v-if="groups.length" class="cart-body">
        <div class="cart-main">
          <div v-for="group in groups" :key="group.shopId" class="shop-group card">
            <div class="group-head">
              <el-icon><Shop /></el-icon>
              <router-link :to="'/shop/' + group.shopId">{{ group.shopName }}</router-link>
              <span class="freight-tip">{{
                group.amount >= 99
                  ? "已满 99 元，免运费"
                  : "还差 ¥" + (99 - group.amount).toFixed(2) + " 免运费"
              }}</span>
            </div>
            <div v-for="item in group.items" :key="item.id" class="cart-row">
              <el-checkbox
                class="row-check"
                :model-value="item.checked === 1"
                :disabled="isUnavailable(item)"
                @change="(val) => toggleChecked(item, val)"
              />
              <img
                :src="webpImage(item.mainImage) || fallbackImage"
                alt=""
                class="row-img"
                loading="lazy"
                @error="applyImageFallback"
                @click="goDetail(item)"
              />
              <div class="row-info">
                <p class="row-name" @click="goDetail(item)">{{ item.productName }}</p>
                <div class="row-meta">
                  <span class="tag-origin">{{ item.origin }}</span>
                  <span>{{ item.unit }}</span>
                  <span v-if="item.status !== 1" class="row-warning">商品已下架</span>
                  <span v-else-if="item.stock < item.quantity" class="row-warning"
                    >库存仅剩 {{ item.stock }} 件</span
                  >
                </div>
              </div>
              <div class="row-price">¥{{ money(item.price) }}</div>
              <el-input-number
                :key="item.id + '-' + item.quantity"
                class="row-qty"
                :model-value="item.quantity"
                :min="1"
                :max="Math.max(1, Math.min(item.stock || 0, 20))"
                :disabled="isUnavailable(item)"
                size="small"
                @change="(val) => changeQuantity(item, val)"
              />
              <div class="row-subtotal">¥{{ money(item.subtotal) }}</div>
              <el-button class="row-remove" link type="danger" @click="removeItem(item)"
                >移除</el-button
              >
            </div>
          </div>
        </div>

        <aside class="cart-summary card">
          <h3>结算信息</h3>
          <div class="sum-row">
            <span>已选商品</span>
            <strong>{{ cartStore.checkedItems.reduce((s, i) => s + i.quantity, 0) }} 件</strong>
          </div>
          <div class="sum-row">
            <span>商品金额</span>
            <strong>¥{{ money(cartStore.checkedTotal) }}</strong>
          </div>
          <div class="sum-row">
            <span>运费</span>
            <strong>{{ freightText }}</strong>
          </div>
          <div class="sum-total">
            <span>应付</span>
            <em class="price"><span class="unit">¥</span>{{ money(payTotal) }}</em>
          </div>
          <el-button
            type="primary"
            size="large"
            class="checkout-btn"
            :disabled="!cartStore.checkedItems.length || hasUnavailableChecked"
            @click="checkout"
          >
            去结算
          </el-button>
          <p v-if="hasUnavailableChecked" class="sum-warning">
            已选商品中有下架或缺货商品，请先移除或调整数量
          </p>
          <p v-else class="sum-note">结算页可修改收货地址与订单备注</p>
        </aside>
      </div>

      <el-empty v-else-if="!loading && !loadError" description="购物车还是空的，去逛逛家乡好物吧">
        <router-link to="/products"><el-button type="primary">去挑选商品</el-button></router-link>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { Shop } from "@element-plus/icons-vue";
import { cartApi } from "../api";
import { webpImage } from "../utils/image";
import { useCartStore } from "../store/cart";

const router = useRouter();
const cartStore = useCartStore();
const loading = ref(false);
const loadError = ref("");
const fallbackImage = "/images/product-placeholder.svg";

const groups = computed(() => {
  const map = new Map();
  cartStore.items.forEach((item) => {
    if (!map.has(item.shopId)) {
      map.set(item.shopId, { shopId: item.shopId, shopName: item.shopName, items: [], amount: 0 });
    }
    const group = map.get(item.shopId);
    group.items.push(item);
    if (item.checked === 1) group.amount += Number(item.subtotal || 0);
  });
  return Array.from(map.values());
});

const selectedGroups = computed(() => groups.value.filter((group) => group.amount > 0));
const freight = computed(() =>
  selectedGroups.value.reduce((sum, group) => sum + (group.amount >= 99 ? 0 : 8), 0)
);
const freightText = computed(() => {
  if (!selectedGroups.value.length || freight.value === 0) return "¥0.00";
  const chargedShops = selectedGroups.value.filter((group) => group.amount < 99).length;
  return "¥" + money(freight.value) + (chargedShops > 1 ? `（${chargedShops} 家店铺）` : "");
});
const payTotal = computed(() => cartStore.checkedTotal + freight.value);
const hasUnavailableChecked = computed(() =>
  cartStore.checkedItems.some(
    (item) => item.status !== 1 || Number(item.stock || 0) < Number(item.quantity || 0)
  )
);

function money(value) {
  return Number(value || 0).toFixed(2);
}

function isUnavailable(item) {
  return item.status !== 1 || Number(item.stock || 0) <= 0;
}

function applyImageFallback(event) {
  const image = event.target;
  if (image.getAttribute("src") === fallbackImage) return;
  image.src = fallbackImage;
}

async function load() {
  loading.value = true;
  loadError.value = "";
  try {
    await cartStore.load();
  } catch (error) {
    loadError.value = error.message || "购物车加载失败，请稍后重试";
  } finally {
    loading.value = false;
  }
}

async function toggleChecked(item, val) {
  const previous = item.checked;
  try {
    await cartApi.update(item.id, { checked: val ? 1 : 0 });
    item.checked = val ? 1 : 0;
    recalc();
  } catch (error) {
    item.checked = previous;
    recalc();
  }
}

async function changeQuantity(item, quantity) {
  if (!quantity || quantity === item.quantity) return;
  try {
    await cartApi.update(item.id, { quantity });
    item.quantity = quantity;
    item.subtotal = Number(item.price) * quantity;
    recalc();
  } catch (error) {
    await load();
  }
}

function recalc() {
  cartStore.items = [...cartStore.items];
}

async function removeItem(item) {
  try {
    await cartApi.remove(item.id);
    ElMessage.success("已移除");
    await cartStore.load();
  } catch (error) {
    // 请求层已提示错误，保留当前购物车内容。
  }
}

function goDetail(item) {
  router.push("/product/" + item.productId);
}

function checkout() {
  router.push("/checkout?mode=cart");
}

onMounted(load);
</script>

<style scoped>
.count {
  font-size: 13px;
  background: var(--paper-deep);
  padding: 5px 13px;
  border-radius: var(--radius-pill);
}

/* 主体两栏 */
.cart-body {
  display: grid;
  grid-template-columns: 1fr 312px;
  gap: 24px;
  align-items: start;
}

.cart-main {
  min-width: 0;
}

/* 店铺分组 */
.shop-group {
  margin-bottom: 18px;
  overflow: hidden;
}

.group-head {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 14px 22px;
  background: linear-gradient(90deg, var(--paper-deep), var(--surface-2));
  font-size: 13.5px;
  border-bottom: 1px solid var(--line);
}

.group-head .el-icon {
  color: var(--wine);
}

.group-head a {
  font-weight: 600;
  color: var(--ink);
  font-family: var(--serif);
  font-size: 14.5px;
  transition: color var(--dur-fast) ease;
}

.group-head a:hover {
  color: var(--wine);
}

.freight-tip {
  margin-left: auto;
  display: inline-flex;
  align-items: center;
  font-size: 12px;
  color: var(--green);
  background: var(--green-soft);
  border: 1px solid var(--green-100);
  padding: 2px 10px;
  border-radius: var(--radius-pill);
}

/* 商品行 */
.cart-row {
  display: grid;
  grid-template-columns: 24px 86px minmax(0, 1fr) 88px 122px 96px 46px;
  align-items: center;
  gap: 16px;
  padding: 18px 22px;
  border-bottom: 1px dashed var(--line);
  transition: background-color var(--dur-fast) ease;
}

.cart-row:hover {
  background: var(--surface-2);
}

.cart-row:last-child {
  border-bottom: none;
}

.row-img {
  width: 86px;
  height: 86px;
  border-radius: 12px;
  object-fit: cover;
  cursor: pointer;
  border: 1px solid var(--line-soft);
  transition:
    transform var(--dur) var(--ease-out),
    box-shadow var(--dur) ease;
}

.row-img:hover {
  transform: scale(1.04);
  box-shadow: var(--shadow-soft);
}

.row-info {
  flex: 1;
  min-width: 0;
}

.row-name {
  margin: 0 0 9px;
  font-size: 14.5px;
  font-weight: 500;
  cursor: pointer;
  transition: color var(--dur-fast) ease;
}

.row-name:hover {
  color: var(--wine);
}

.row-meta {
  display: flex;
  gap: 10px;
  font-size: 12px;
  color: var(--ink-soft);
  align-items: center;
  flex-wrap: wrap;
}

.row-price {
  font-size: 13.5px;
  color: var(--ink-soft);
  font-variant-numeric: tabular-nums;
}

.row-subtotal {
  text-align: right;
  font-family: var(--serif);
  font-size: 17px;
  font-weight: 700;
  color: var(--wine);
  font-variant-numeric: tabular-nums;
}

.row-remove {
  opacity: 0.55;
  transition: opacity var(--dur-fast) ease;
}

.cart-row:hover .row-remove {
  opacity: 1;
}

/* 结算卡 */
.cart-summary {
  padding: 22px;
  position: sticky;
  top: var(--sticky-offset);
}

.cart-summary h3 {
  position: relative;
  font-size: 17px;
  margin-bottom: 18px;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--line);
}

.cart-summary h3::after {
  content: "";
  position: absolute;
  left: 0;
  bottom: -1px;
  width: 34px;
  height: 2px;
  border-radius: 2px;
  background: var(--wine);
}

.sum-row {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: var(--ink-soft);
  margin-bottom: 12px;
}

.sum-row strong {
  color: var(--ink);
  font-weight: 500;
  font-variant-numeric: tabular-nums;
}

.sum-total {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  border-top: 1px dashed var(--line);
  margin-top: 16px;
  padding-top: 18px;
  font-size: 13px;
  color: var(--ink-soft);
}

.sum-total .price {
  font-size: 28px;
}

.checkout-btn {
  width: 100%;
  margin-top: 18px;
  height: 46px;
  font-size: 15px;
  letter-spacing: 0.2em;
}

.sum-note {
  font-size: 11.5px;
  color: var(--ink-faint);
  text-align: center;
  margin: 12px 0 0;
}

.load-alert {
  margin-bottom: 16px;
}

.row-warning {
  color: var(--wine);
  font-weight: 500;
}

.sum-warning {
  font-size: 11.5px;
  color: var(--wine);
  line-height: 1.6;
  margin: 10px 0 0;
}

/* 响应式 */
@media (max-width: 1080px) {
  .cart-body {
    grid-template-columns: 1fr;
  }

  .row-price,
  .row-img {
    display: none;
  }

  .cart-summary {
    position: static;
  }
}

@media (max-width: 720px) {
  .shop-group {
    margin-bottom: 14px;
  }

  .group-head {
    padding: 12px 14px;
    flex-wrap: wrap;
  }

  .freight-tip {
    width: max-content;
    margin-left: 26px;
  }

  .cart-row {
    grid-template-columns: 22px minmax(0, 1fr) auto;
    grid-template-areas:
      "check info remove"
      "check qty subtotal";
    gap: 10px 12px;
    padding: 14px;
  }

  .row-check {
    grid-area: check;
    align-self: start;
  }

  .row-info {
    grid-area: info;
  }

  .row-qty {
    grid-area: qty;
    width: 118px;
  }

  .row-subtotal {
    grid-area: subtotal;
  }

  .row-remove {
    grid-area: remove;
    justify-self: end;
    align-self: start;
    opacity: 1;
  }

  .row-name {
    margin-bottom: 6px;
  }
}

@media (max-width: 390px) {
  .cart-row {
    grid-template-columns: 20px minmax(0, 1fr) auto;
    gap: 8px;
    padding: 12px 10px;
  }

  .row-qty {
    width: 104px;
  }

  .row-subtotal {
    font-size: 15px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .row-img,
  .cart-summary {
    transition: none;
  }

  .row-img:hover {
    transform: none;
  }
}
</style>
