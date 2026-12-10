<template>
  <div class="page" v-loading="loading">
    <div class="crumb">
      <router-link to="/user?tab=orders">我的订单</router-link>
      <el-icon><ArrowRight /></el-icon>
      <span class="current">订单详情</span>
    </div>

    <template v-if="order.id">
      <section class="status-card card">
        <div class="status-main">
          <div>
            <span class="status-label">{{ orderStatus(order.status).label }}</span>
            <h1>{{ statusTitle }}</h1>
            <p>{{ statusHint }}</p>
          </div>
          <div class="status-actions">
            <el-button v-if="order.status === 0" type="primary" @click="pay">立即支付</el-button>
            <el-button v-if="order.status === 0" @click="cancel">取消订单</el-button>
            <el-button v-if="order.status === 2" type="success" @click="confirmReceive"
              >确认收货</el-button
            >
            <el-button v-if="[1, 2, 3].includes(order.status)" @click="refund">申请退款</el-button>
          </div>
        </div>
        <el-steps :active="stepActive" align-center finish-status="success" class="steps">
          <el-step title="提交订单" :description="order.createTime" />
          <el-step title="完成付款" :description="order.payTime || '待付款'" />
          <el-step title="商家发货" :description="order.shipTime || '待发货'" />
          <el-step title="交易完成" :description="order.finishTime || '待完成'" />
        </el-steps>
      </section>

      <div class="detail-layout">
        <div class="detail-main">
          <section class="card block">
            <div class="block-head">
              <h3>商品清单</h3>
              <router-link :to="'/shop/' + order.shopId" class="shop-link"
                >{{ order.shopName }} →</router-link
              >
            </div>
            <div v-for="item in order.items" :key="item.id" class="item-row">
              <img
                :src="item.productImage || '/images/product-placeholder.svg'"
                alt=""
                loading="lazy"
                @error="applyImageFallback"
                @click="goProduct(item.productId)"
              />
              <div class="item-info">
                <p @click="goProduct(item.productId)">{{ item.productName }}</p>
                <span>单价 ¥{{ money(item.price) }} × {{ item.quantity }}</span>
              </div>
              <strong>¥{{ money(item.subtotal) }}</strong>
            </div>
            <div class="amount-list">
              <div>
                <span>商品金额</span><strong>¥{{ money(order.totalAmount) }}</strong>
              </div>
              <div>
                <span>运费</span><strong>¥{{ money(order.freight) }}</strong>
              </div>
              <div class="amount-total">
                <span>实付金额</span><em>¥{{ money(order.payAmount) }}</em>
              </div>
            </div>
          </section>

          <section v-if="order.logistics" class="card block">
            <div class="block-head"><h3>物流信息</h3></div>
            <div class="logistics">
              <div class="logistics-icon">
                <el-icon :size="22"><Van /></el-icon>
              </div>
              <div>
                <p>{{ order.logistics.company }} · {{ order.logistics.trackingNo }}</p>
                <span>当前状态：{{ order.logistics.status }}　发货时间：{{ order.shipTime }}</span>
              </div>
            </div>
          </section>
        </div>

        <aside class="detail-side">
          <section class="card block">
            <div class="block-head"><h3>订单信息</h3></div>
            <dl class="info-list">
              <div>
                <dt>订单编号</dt>
                <dd>{{ order.orderNo }}</dd>
              </div>
              <div>
                <dt>下单时间</dt>
                <dd>{{ order.createTime }}</dd>
              </div>
              <div>
                <dt>支付时间</dt>
                <dd>{{ order.payTime || "—" }}</dd>
              </div>
              <div>
                <dt>订单备注</dt>
                <dd>{{ order.remark || "无" }}</dd>
              </div>
            </dl>
          </section>

          <section class="card block">
            <div class="block-head"><h3>收货信息</h3></div>
            <div class="receiver">
              <p>
                <strong>{{ order.receiverName }}</strong> {{ order.receiverPhone }}
              </p>
              <span>{{ order.receiverAddress }}</span>
            </div>
          </section>
        </aside>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import { ArrowRight, Van } from "@element-plus/icons-vue";
import { orderApi } from "../api";
import { orderStatus } from "../utils/dict";

const route = useRoute();
const router = useRouter();
const order = ref({});
const loading = ref(false);

const stepActive = computed(() => {
  if (order.value.status === 0) return 1;
  if (order.value.status === 1) return 2;
  if (order.value.status === 2) return 3;
  if (order.value.status === 3) return 4;
  return 1;
});

const statusTitle = computed(() => {
  const map = {
    0: "等待买家付款",
    1: "商家正在备货",
    2: "包裹已发出",
    3: "这笔交易已完成",
    4: "订单已取消",
    5: "退款申请处理中",
    6: "退款已完成",
  };
  return map[order.value.status] || "订单状态";
});

const statusHint = computed(() => {
  const map = {
    0: "请在订单有效期内完成支付，超时未支付可重新下单。",
    1: "特产将从产地打包，商家通常会在 48 小时内发出。",
    2: "收到商品后请检查包装，确认无误再确认收货。",
    3: "感谢支持家乡好物，欢迎为商品留下真实评价。",
    4: "订单已取消，商品库存已经退回店铺。",
    5: "商家正在核对退款申请，处理结果会更新在这里。",
    6: "退款已由商家处理完成。",
  };
  return map[order.value.status] || "";
});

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
  try {
    const res = await orderApi.detail(route.params.id);
    order.value = res.data || {};
  } finally {
    loading.value = false;
  }
}

function goProduct(id) {
  router.push("/product/" + id);
}

async function pay() {
  try {
    await ElMessageBox.confirm(
      "需支付 ¥" + money(order.value.payAmount) + "，确认支付？",
      "确认支付",
      { type: "warning" }
    );
    await orderApi.pay(order.value.id);
    ElMessage.success("支付成功");
    load();
  } catch (e) {}
}

async function cancel() {
  try {
    await ElMessageBox.confirm("取消后库存将退回，确认取消订单？", "取消订单", { type: "warning" });
    await orderApi.cancel(order.value.id);
    ElMessage.success("订单已取消");
    load();
  } catch (e) {}
}

async function confirmReceive() {
  try {
    await ElMessageBox.confirm("确认已经收到商品？", "确认收货", { type: "warning" });
    await orderApi.confirm(order.value.id);
    ElMessage.success("已确认收货");
    load();
  } catch (e) {}
}

async function refund() {
  try {
    await ElMessageBox.confirm("提交退款申请后由商家处理，确认提交？", "申请退款", {
      type: "warning",
    });
    await orderApi.refund(order.value.id);
    ElMessage.success("退款申请已提交");
    load();
  } catch (e) {}
}

onMounted(load);
watch(() => route.params.id, load);
</script>

<style scoped>
/* 面包屑 */
.crumb {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 18px;
  font-size: 12.5px;
  color: var(--ink-faint);
}

.crumb a {
  transition: color var(--dur-fast) ease;
}

.crumb a:hover {
  color: var(--wine);
}

.crumb .current {
  color: var(--ink);
  font-weight: 500;
}

/* ---------- 状态卡 ---------- */
.status-card {
  position: relative;
  padding: 28px 32px 26px;
  margin-bottom: 22px;
  overflow: hidden;
  background: linear-gradient(125deg, #fffdf8 0%, #fdf4e6 100%);
}

.status-card::before {
  content: "";
  position: absolute;
  right: -40px;
  top: -40px;
  width: 190px;
  height: 190px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(192, 138, 62, 0.14), transparent 70%);
  pointer-events: none;
}

.status-main {
  position: relative;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 20px;
  flex-wrap: wrap;
}

.status-label {
  display: inline-block;
  font-size: 12px;
  font-weight: 600;
  color: var(--wine);
  background: var(--wine-50);
  border: 1px solid var(--wine-100);
  padding: 3px 12px;
  border-radius: var(--radius-pill);
  letter-spacing: 0.06em;
}

.status-main h1 {
  font-size: 27px;
  margin: 14px 0 10px;
}

.status-main p {
  margin: 0;
  font-size: 13.5px;
  color: var(--ink-soft);
  max-width: 520px;
  line-height: 1.85;
}

.status-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.steps {
  position: relative;
  margin-top: 28px;
  padding-top: 24px;
  border-top: 1px dashed var(--line);
}

.steps :deep(.el-step__title) {
  font-size: 13.5px;
  font-weight: 600;
}

.steps :deep(.el-step__description) {
  font-size: 12px;
}

/* ---------- 详情布局 ---------- */
.detail-layout {
  display: grid;
  grid-template-columns: 1fr 306px;
  gap: 22px;
  align-items: start;
}

.detail-main {
  min-width: 0;
}

.detail-side {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 18px;
  position: sticky;
  top: var(--sticky-offset);
}

.block {
  padding: 22px 24px;
  margin-bottom: 18px;
}

.detail-side .block {
  margin-bottom: 0;
}

.block-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 13px;
  border-bottom: 1px solid var(--line-soft);
}

.block-head h3 {
  position: relative;
  font-size: 17px;
  padding-left: 13px;
}

.block-head h3::before {
  content: "";
  position: absolute;
  left: 0;
  top: 4px;
  bottom: 3px;
  width: 3px;
  border-radius: 2px;
  background: linear-gradient(180deg, var(--wine), var(--ochre));
}

.shop-link {
  font-size: 13px;
  color: var(--wine);
  font-weight: 500;
  transition: transform var(--dur-fast) var(--ease-out);
  display: inline-block;
}

.shop-link:hover {
  transform: translateX(3px);
}

/* 商品行 */
.item-row {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 14px 10px;
  margin: 0 -10px;
  border-bottom: 1px dashed var(--line);
  border-radius: 12px;
  transition: background-color var(--dur-fast) ease;
}

.item-row:hover {
  background: var(--surface-2);
}

.item-row:last-of-type {
  border-bottom: none;
}

.item-row img {
  width: 70px;
  height: 70px;
  border-radius: 12px;
  object-fit: cover;
  cursor: pointer;
  border: 1px solid var(--line-soft);
  flex-shrink: 0;
  transition: transform var(--dur) var(--ease-out);
}

.item-row img:hover {
  transform: scale(1.05);
}

.item-info {
  flex: 1;
  min-width: 0;
}

.item-info p {
  margin: 0 0 7px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: color var(--dur-fast) ease;
}

.item-info p:hover {
  color: var(--wine);
}

.item-info span {
  font-size: 12.5px;
  color: var(--ink-soft);
}

.item-row strong {
  font-family: var(--serif);
  font-size: 16px;
  font-weight: 700;
  color: var(--wine);
  font-variant-numeric: tabular-nums;
}

/* 金额明细 */
.amount-list {
  margin-top: 16px;
  padding: 14px 18px;
  background: var(--surface-2);
  border: 1px solid var(--line-soft);
  border-radius: 12px;
}

.amount-list > div {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  font-size: 13px;
  color: var(--ink-soft);
  padding: 5px 0;
}

.amount-list strong {
  color: var(--ink);
  font-weight: 500;
  font-variant-numeric: tabular-nums;
}

.amount-list .amount-total {
  margin-top: 8px;
  padding-top: 12px;
  border-top: 1px dashed var(--line-strong);
  font-size: 13.5px;
  color: var(--ink);
}

.amount-list .amount-total em {
  font-style: normal;
  font-family: var(--serif);
  font-size: 26px;
  font-weight: 700;
  color: var(--wine);
  font-variant-numeric: tabular-nums;
}

/* 物流 */
.logistics {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 6px 2px;
}

.logistics-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: grid;
  place-items: center;
  background: var(--green-soft);
  color: var(--green);
  flex-shrink: 0;
}

.logistics p {
  margin: 0 0 7px;
  font-size: 14px;
  font-weight: 600;
}

.logistics span {
  font-size: 12.5px;
  color: var(--ink-soft);
  line-height: 1.75;
}

/* 信息列表 */
.info-list {
  margin: 0;
}

.info-list > div {
  display: flex;
  justify-content: space-between;
  gap: 14px;
  padding: 10px 0;
  border-bottom: 1px dashed var(--line-soft);
  font-size: 13px;
}

.info-list > div:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.info-list dt {
  color: var(--ink-faint);
  flex-shrink: 0;
}

.info-list dd {
  margin: 0;
  text-align: right;
  color: var(--ink);
  word-break: break-all;
}

.receiver p {
  margin: 0 0 8px;
  font-size: 14px;
}

.receiver p strong {
  font-size: 15px;
  margin-right: 8px;
}

.receiver span {
  font-size: 13px;
  color: var(--ink-soft);
  line-height: 1.8;
}

/* 响应式 */
@media (max-width: 1080px) {
  .detail-layout {
    grid-template-columns: 1fr;
  }

  .detail-side {
    position: static;
  }
}

@media (max-width: 720px) {
  .status-card {
    padding: 20px 16px;
  }

  .status-main h1 {
    font-size: 22px;
  }

  .block {
    padding: 16px 14px;
  }

  .steps :deep(.el-step__description) {
    display: none;
  }

  .item-row img {
    width: 58px;
    height: 58px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .item-row img,
  .shop-link {
    transition: none;
  }

  .item-row img:hover,
  .shop-link:hover {
    transform: none;
  }
}
</style>
