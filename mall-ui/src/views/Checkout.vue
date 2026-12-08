<template>
  <div class="page" v-loading="loading">
    <div class="section-head">
      <div>
        <h2>确认订单</h2>
        <div class="sub">核对收货信息与商品清单，提交后生成待付款订单</div>
      </div>
      <div class="checkout-steps" aria-label="结算进度">
        <div class="checkout-step is-done">
          <span class="step-dot"
            ><el-icon><Check /></el-icon
          ></span>
          <span>购物车</span>
        </div>
        <span class="step-line is-done"></span>
        <div class="checkout-step is-current" aria-current="step">
          <span class="step-dot">2</span>
          <span>确认订单</span>
        </div>
        <span class="step-line"></span>
        <div class="checkout-step">
          <span class="step-dot">3</span>
          <span>支付完成</span>
        </div>
      </div>
    </div>

    <el-alert
      v-if="loadError"
      :title="loadError"
      type="error"
      :closable="false"
      show-icon
      class="load-alert"
    >
      <el-button link type="primary" @click="load">重新加载</el-button>
      <el-button link type="primary" @click="router.push('/cart')">返回购物车</el-button>
    </el-alert>

    <div class="checkout-body">
      <div class="checkout-main">
        <section class="card block">
          <div class="block-head">
            <h3>收货地址</h3>
            <el-button link type="primary" :icon="Plus" @click="addressDialog = true"
              >新增地址</el-button
            >
          </div>
          <div v-if="addresses.length" class="address-list">
            <div
              v-for="addr in addresses"
              :key="addr.id"
              :class="['address-card', { active: selectedAddress === addr.id }]"
              role="button"
              tabindex="0"
              :aria-pressed="selectedAddress === addr.id"
              @click="selectedAddress = addr.id"
              @keydown.enter="selectedAddress = addr.id"
              @keydown.space.prevent="selectedAddress = addr.id"
            >
              <div class="addr-top">
                <strong>{{ addr.receiverName }}</strong>
                <span>{{ addr.phone }}</span>
                <el-tag v-if="addr.isDefault === 1" size="small" effect="plain">默认</el-tag>
              </div>
              <p>{{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.detail }}</p>
            </div>
          </div>
          <el-empty v-else :image-size="70" description="还没有收货地址，先添加一个">
            <el-button type="primary" @click="addressDialog = true">新增收货地址</el-button>
          </el-empty>
        </section>

        <section class="card block">
          <div class="block-head">
            <h3>商品清单</h3>
            <span class="muted">按店铺拆单，同一店铺满 99 元免运费</span>
          </div>
          <div v-for="group in groups" :key="group.shopId" class="order-group">
            <div class="group-title">
              <el-icon><Shop /></el-icon> {{ group.shopName }}
            </div>
            <div v-for="item in group.items" :key="item.productId" class="item-row">
              <img
                :src="webpImage(item.mainImage) || '/images/product-placeholder.svg'"
                alt=""
                loading="lazy"
                @error="applyImageFallback"
              />
              <div class="item-info">
                <p>{{ item.name }}</p>
                <span>{{ item.origin }} · {{ item.spec }}</span>
              </div>
              <span class="item-qty">× {{ item.quantity }}</span>
              <span class="item-price">¥{{ money(item.price * item.quantity) }}</span>
            </div>
            <div class="group-foot">
              <span>运费 {{ group.freight === 0 ? "免运费" : "¥" + money(group.freight) }}</span>
              <span
                >小计 <em>¥{{ money(group.amount + group.freight) }}</em></span
              >
            </div>
          </div>
        </section>

        <section class="card block">
          <div class="block-head">
            <h3>订单备注</h3>
          </div>
          <el-input
            v-model="remark"
            type="textarea"
            :rows="3"
            maxlength="120"
            show-word-limit
            placeholder="如有特殊要求可在此说明，例如：工作日送达、不要放快递柜"
          />
        </section>
      </div>

      <aside class="card summary">
        <h3>订单合计</h3>
        <div class="sum-row">
          <span>商品金额</span><strong>¥{{ money(subtotal) }}</strong>
        </div>
        <div class="sum-row">
          <span>运费</span><strong>¥{{ money(freightTotal) }}</strong>
        </div>
        <div class="sum-row muted-row">
          <span>共 {{ quantityTotal }} 件商品</span>
        </div>
        <div class="sum-total">
          <span>应付总额</span>
          <em class="price"><span class="unit">¥</span>{{ money(subtotal + freightTotal) }}</em>
        </div>
        <el-button
          type="primary"
          size="large"
          class="submit-btn"
          :loading="submitting"
          :disabled="!items.length || Boolean(loadError)"
          @click="submit"
        >
          提交订单
        </el-button>
        <p class="note">提交后请在订单页完成支付，未支付订单可随时取消</p>
      </aside>
    </div>

    <el-dialog v-model="addressDialog" title="新增收货地址" width="520px">
      <el-form :model="addressForm" label-width="82px">
        <el-form-item label="收货人">
          <el-input v-model="addressForm.receiverName" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="addressForm.phone" placeholder="11 位手机号" />
        </el-form-item>
        <el-form-item label="所在地区">
          <div class="region-row">
            <el-input v-model="addressForm.province" placeholder="省" />
            <el-input v-model="addressForm.city" placeholder="市" />
            <el-input v-model="addressForm.district" placeholder="区/县" />
          </div>
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input
            v-model="addressForm.detail"
            type="textarea"
            :rows="2"
            placeholder="街道、门牌号"
          />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="addressForm.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addressDialog = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">保存地址</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import { Check, Plus, Shop } from "@element-plus/icons-vue";
import { addressApi, cartApi, orderApi, productApi } from "../api";
import { webpImage } from "../utils/image";
import { useCartStore } from "../store/cart";

const route = useRoute();
const router = useRouter();
const cartStore = useCartStore();

const loading = ref(false);
const submitting = ref(false);
const loadError = ref("");
const addresses = ref([]);
const selectedAddress = ref(null);
const items = ref([]);
const remark = ref("");
const addressDialog = ref(false);

const addressForm = reactive({
  receiverName: "",
  phone: "",
  province: "河南省",
  city: "",
  district: "",
  detail: "",
  isDefault: 1,
});

const isCartMode = computed(() => route.query.mode === "cart");

const groups = computed(() => {
  const map = new Map();
  items.value.forEach((item) => {
    if (!map.has(item.shopId)) {
      map.set(item.shopId, { shopId: item.shopId, shopName: item.shopName, items: [], amount: 0 });
    }
    const group = map.get(item.shopId);
    group.items.push(item);
    group.amount += Number(item.price) * item.quantity;
  });
  return Array.from(map.values()).map((group) => ({
    ...group,
    freight: group.amount >= 99 ? 0 : 8,
  }));
});

const subtotal = computed(() =>
  items.value.reduce((sum, item) => sum + Number(item.price) * item.quantity, 0)
);
const freightTotal = computed(() => groups.value.reduce((sum, group) => sum + group.freight, 0));
const quantityTotal = computed(() => items.value.reduce((sum, item) => sum + item.quantity, 0));

function money(value) {
  return Number(value || 0).toFixed(2);
}

function applyImageFallback(event) {
  const image = event.target;
  const fallback = "/images/product-placeholder.svg";
  if (image.getAttribute("src") === fallback) return;
  image.src = fallback;
}

async function load() {
  loading.value = true;
  loadError.value = "";
  if (!isCartMode.value && !route.query.productId) {
    items.value = [];
    loadError.value = "结算商品信息已失效，请返回购物车或商品详情重新选择";
    loading.value = false;
    return;
  }
  try {
    const addressRes = await addressApi.list();
    addresses.value = addressRes.data || [];
    const defaultAddr = addresses.value.find((item) => item.isDefault === 1) || addresses.value[0];
    selectedAddress.value = defaultAddr ? defaultAddr.id : null;

    if (isCartMode.value) {
      const cartRes = await cartApi.list();
      const checkedItems = (cartRes.data || []).filter((item) => item.checked === 1);
      const unavailable = checkedItems.some(
        (item) => item.status !== 1 || Number(item.stock || 0) < Number(item.quantity || 0)
      );
      if (unavailable) {
        items.value = [];
        loadError.value = "已选商品中有下架或缺货商品，请返回购物车调整";
        return;
      }
      items.value = checkedItems.map((item) => ({
        productId: item.productId,
        name: item.productName,
        mainImage: item.mainImage,
        price: item.price,
        quantity: item.quantity,
        shopId: item.shopId,
        shopName: item.shopName,
        origin: item.origin,
        spec: "商城在售规格",
      }));
    } else {
      const productRes = await productApi.detail(route.query.productId);
      const product = productRes.data;
      const quantity = Number(route.query.quantity || 1);
      if (quantity < 1 || quantity > Math.min(Number(product.stock || 0), 20)) {
        items.value = [];
        loadError.value = "购买数量超出库存或每单限购数量，请返回商品页调整";
        return;
      }
      items.value = [
        {
          productId: product.id,
          name: product.name,
          mainImage: product.mainImage,
          price: product.price,
          quantity,
          shopId: product.shopId,
          shopName: product.shopName,
          origin: product.origin,
          spec: product.spec,
        },
      ];
    }
  } catch (error) {
    items.value = [];
    loadError.value = error.message || "结算信息加载失败，请稍后重试";
  } finally {
    loading.value = false;
  }
}

async function saveAddress() {
  if (!addressForm.receiverName || !addressForm.phone || !addressForm.city || !addressForm.detail) {
    ElMessage.warning("请填写完整的收货信息");
    return;
  }
  const res = await addressApi.save(addressForm);
  ElMessage.success("地址已保存");
  addressDialog.value = false;
  selectedAddress.value = res.data.id;
  const addressRes = await addressApi.list();
  addresses.value = addressRes.data || [];
}

async function submit() {
  if (!selectedAddress.value) {
    ElMessage.warning("请先选择收货地址");
    return;
  }
  submitting.value = true;
  try {
    const payload = {
      addressId: selectedAddress.value,
      remark: remark.value,
      fromCart: isCartMode.value,
      items: isCartMode.value
        ? []
        : items.value.map((item) => ({ productId: item.productId, quantity: item.quantity })),
    };
    const res = await orderApi.create(payload);
    const orderIds = res.data || [];
    if (isCartMode.value) cartStore.load();
    try {
      await ElMessageBox.confirm(
        "已生成 " +
          orderIds.length +
          " 笔订单，合计 ¥" +
          money(subtotal.value + freightTotal.value) +
          "，是否立即支付？",
        "订单已创建",
        { confirmButtonText: "立即支付", cancelButtonText: "稍后支付", type: "success" }
      );
      for (const id of orderIds) {
        await orderApi.pay(id);
      }
      ElMessage.success("支付成功，商家将尽快发货");
      router.push("/user?tab=orders");
    } catch (e) {
      router.push("/user?tab=orders");
    }
  } finally {
    submitting.value = false;
  }
}

onMounted(load);
</script>

<style scoped>
.checkout-steps {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 9px 13px;
  border: 1px solid var(--line);
  border-radius: 999px;
  background: rgba(255, 253, 248, 0.82);
  color: var(--ink-soft);
  font-size: 12.5px;
  white-space: nowrap;
}

.checkout-step {
  display: inline-flex;
  align-items: center;
  gap: 7px;
}

.step-dot {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 22px;
  height: 22px;
  border: 1px solid var(--line);
  border-radius: 50%;
  font-size: 11px;
  line-height: 1;
  background: #fffdf8;
}

.checkout-step.is-done,
.checkout-step.is-current {
  color: var(--wine);
  font-weight: 600;
}

.checkout-step.is-done .step-dot {
  border-color: var(--green);
  background: var(--green);
  color: #fff;
}

.checkout-step.is-current .step-dot {
  border-color: var(--wine);
  background: var(--wine);
  color: #fff;
}

.step-line {
  width: 28px;
  height: 1px;
  background: var(--line);
}

.step-line.is-done {
  background: var(--green);
}

.checkout-body {
  display: grid;
  grid-template-columns: 1fr 296px;
  gap: 24px;
  align-items: start;
}

.load-alert {
  margin-bottom: 18px;
}

.block {
  padding: 20px 22px;
  margin-bottom: 18px;
}

.block-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.block-head h3 {
  font-size: 17px;
}

.address-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.address-card {
  border: 1px solid var(--line);
  border-radius: 10px;
  padding: 13px 15px;
  cursor: pointer;
  transition: all 0.18s ease;
  background: #fffdf8;
}

.address-card:hover {
  border-color: rgba(124, 45, 42, 0.35);
}

.address-card:focus-visible {
  outline: 2px solid var(--wine);
  outline-offset: 2px;
}

.address-card.active {
  border-color: var(--wine);
  background: rgba(124, 45, 42, 0.04);
  box-shadow: 0 0 0 1px rgba(124, 45, 42, 0.15);
}

.addr-top {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13.5px;
}

.addr-top span {
  color: var(--ink-soft);
}

.address-card p {
  margin: 8px 0 0;
  font-size: 12.5px;
  color: var(--ink-soft);
  line-height: 1.7;
}

.order-group {
  border: 1px solid var(--line);
  border-radius: 10px;
  margin-bottom: 12px;
  overflow: hidden;
}

.group-title {
  display: flex;
  align-items: center;
  gap: 7px;
  padding: 10px 16px;
  background: var(--paper-deep);
  font-size: 13px;
  font-weight: 600;
}

.item-row {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  border-bottom: 1px dashed var(--line);
}

.item-row img {
  width: 66px;
  height: 66px;
  border-radius: 8px;
  object-fit: cover;
}

.item-info {
  flex: 1;
}

.item-info p {
  margin: 0 0 6px;
  font-size: 14px;
}

.item-info span {
  font-size: 12px;
  color: var(--ink-soft);
}

.item-qty {
  font-size: 13px;
  color: var(--ink-soft);
  width: 60px;
}

.item-price {
  font-family: var(--serif);
  color: var(--wine);
  font-size: 15px;
}

.group-foot {
  display: flex;
  justify-content: flex-end;
  gap: 22px;
  padding: 10px 16px;
  font-size: 12.5px;
  color: var(--ink-soft);
}

.group-foot em {
  font-style: normal;
  color: var(--wine);
  font-size: 14px;
}

.summary {
  padding: 20px;
  position: sticky;
  top: 76px;
}

.summary h3 {
  font-size: 17px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--line);
  margin-bottom: 16px;
}

.sum-row {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: var(--ink-soft);
  margin-bottom: 10px;
}

.sum-row strong {
  color: var(--ink);
  font-weight: 500;
}

.muted-row {
  padding-top: 6px;
  border-top: 1px dashed var(--line);
}

.sum-total {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-top: 12px;
  padding-top: 14px;
  border-top: 1px solid var(--line);
  font-size: 13px;
}

.sum-total .price {
  font-size: 26px;
}

.submit-btn {
  width: 100%;
  margin-top: 18px;
}

.note {
  font-size: 11.5px;
  color: #a39a8c;
  text-align: center;
  margin: 10px 0 0;
  line-height: 1.6;
}

.region-row {
  display: flex;
  gap: 8px;
}

@media (max-width: 1080px) {
  .checkout-body {
    grid-template-columns: 1fr;
  }
  .address-list {
    grid-template-columns: 1fr;
  }
  .checkout-steps {
    display: none;
  }
  .summary {
    position: static;
  }
}

@media (max-width: 720px) {
  .block {
    padding: 16px 14px;
  }

  .block-head {
    align-items: flex-start;
    gap: 8px;
  }

  .item-row {
    flex-wrap: wrap;
    gap: 10px 12px;
    padding: 12px;
  }

  .item-row img {
    width: 56px;
    height: 56px;
  }

  .item-info {
    flex: 1 1 calc(100% - 68px);
  }

  .item-qty {
    width: auto;
    margin-left: 68px;
  }

  .group-foot {
    flex-wrap: wrap;
    gap: 8px 18px;
    padding: 10px 12px;
  }

  .region-row {
    flex-direction: column;
  }
}
</style>
