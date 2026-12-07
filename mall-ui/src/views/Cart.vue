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
                :model-value="item.checked === 1"
                @change="(val) => toggleChecked(item, val)"
              />
              <img :src="item.mainImage" alt="" class="row-img" @click="goDetail(item)" />
              <div class="row-info">
                <p class="row-name" @click="goDetail(item)">{{ item.productName }}</p>
                <div class="row-meta">
                  <span class="tag-origin">{{ item.origin }}</span>
                  <span>{{ item.unit }}</span>
                </div>
              </div>
              <div class="row-price">¥{{ money(item.price) }}</div>
              <el-input-number
                :model-value="item.quantity"
                :min="1"
                :max="item.stock || 99"
                size="small"
                @change="(val) => changeQuantity(item, val)"
              />
              <div class="row-subtotal">¥{{ money(item.subtotal) }}</div>
              <el-button link type="danger" @click="removeItem(item)">移除</el-button>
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
            :disabled="!cartStore.checkedItems.length"
            @click="checkout"
          >
            去结算
          </el-button>
          <p class="sum-note">结算页可修改收货地址与订单备注</p>
        </aside>
      </div>

      <el-empty v-else-if="!loading" description="购物车还是空的，去逛逛家乡好物吧">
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
import { useCartStore } from "../store/cart";

const router = useRouter();
const cartStore = useCartStore();
const loading = ref(false);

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

const freightText = computed(() =>
  cartStore.checkedTotal >= 99 || cartStore.checkedTotal === 0 ? "¥0.00" : "¥8.00"
);
const payTotal = computed(() =>
  cartStore.checkedTotal >= 99 ? cartStore.checkedTotal : cartStore.checkedTotal + 8
);

function money(value) {
  return Number(value || 0).toFixed(2);
}

async function load() {
  loading.value = true;
  try {
    await cartStore.load();
  } finally {
    loading.value = false;
  }
}

async function toggleChecked(item, val) {
  await cartApi.update(item.id, { checked: val ? 1 : 0 });
  item.checked = val ? 1 : 0;
  recalc();
}

async function changeQuantity(item, quantity) {
  if (!quantity) return;
  await cartApi.update(item.id, { quantity });
  item.quantity = quantity;
  item.subtotal = Number(item.price) * quantity;
  recalc();
}

function recalc() {
  cartStore.items = [...cartStore.items];
}

async function removeItem(item) {
  await cartApi.remove(item.id);
  ElMessage.success("已移除");
  cartStore.load();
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
}

.cart-body {
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 24px;
  align-items: start;
}

.shop-group {
  margin-bottom: 18px;
  overflow: hidden;
}

.group-head {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 14px 20px;
  background: var(--paper-deep);
  font-size: 13.5px;
  border-bottom: 1px solid var(--line);
}

.group-head a {
  font-weight: 600;
  color: var(--ink);
}

.group-head a:hover {
  color: var(--wine);
}

.freight-tip {
  margin-left: auto;
  font-size: 12px;
  color: var(--green);
}

.cart-row {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  border-bottom: 1px dashed var(--line);
}

.cart-row:last-child {
  border-bottom: none;
}

.row-img {
  width: 82px;
  height: 82px;
  border-radius: 10px;
  object-fit: cover;
  cursor: pointer;
}

.row-info {
  flex: 1;
  min-width: 0;
}

.row-name {
  margin: 0 0 8px;
  font-size: 14.5px;
  cursor: pointer;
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
}

.row-price {
  width: 90px;
  font-size: 13.5px;
  color: var(--ink-soft);
}

.row-subtotal {
  width: 100px;
  text-align: right;
  font-family: var(--serif);
  font-size: 16px;
  color: var(--wine);
}

.cart-summary {
  padding: 20px;
  position: sticky;
  top: 76px;
}

.cart-summary h3 {
  font-size: 17px;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--line);
}

.sum-row {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: var(--ink-soft);
  margin-bottom: 11px;
}

.sum-row strong {
  color: var(--ink);
  font-weight: 500;
}

.sum-total {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  border-top: 1px dashed var(--line);
  margin-top: 14px;
  padding-top: 16px;
  font-size: 13px;
  color: var(--ink-soft);
}

.sum-total .price {
  font-size: 26px;
}

.checkout-btn {
  width: 100%;
  margin-top: 16px;
}

.sum-note {
  font-size: 11.5px;
  color: #a39a8c;
  text-align: center;
  margin: 10px 0 0;
}

@media (max-width: 1080px) {
  .cart-body {
    grid-template-columns: 1fr;
  }
  .row-price,
  .row-img {
    display: none;
  }
}
</style>
