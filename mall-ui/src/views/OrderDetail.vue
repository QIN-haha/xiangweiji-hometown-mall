<template>
  <div class="page" v-loading="loading">
    <div class="crumb">
      <router-link to="/user?tab=orders">我的订单</router-link>
      <span>/</span>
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
import { Van } from "@element-plus/icons-vue";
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
.crumb {
  display: flex;
  gap: 8px;
  font-size: 12.5px;
  color: #a39a8c;
  margin-bottom: 16px;
}

.crumb a:hover {
  color: var(--wine);
}

.crumb .current {
  color: var(--ink);
}

.status-card {
  padding: 28px 32px 20px;
  margin-bottom: 20px;
}

.status-main {
  display: flex;
  justify-content: space-between;
  gap: 20px;
  align-items: flex-start;
}

.status-label {
  font-size: 11.5px;
  letter-spacing: 0.16em;
  color: var(--wine);
  background: rgba(124, 45, 42, 0.08);
  border-radius: 999px;
  padding: 4px 12px;
}

.status-main h1 {
  font-size: 27px;
  margin: 12px 0 8px;
}

.status-main p {
  margin: 0;
  font-size: 13px;
  color: var(--ink-soft);
}

.status-actions {
  display: flex;
  gap: 10px;
}

.steps {
  margin-top: 24px;
  border-top: 1px dashed var(--line);
  padding-top: 24px;
}

.detail-layout {
  display: grid;
  grid-template-columns: 1fr 320px;
  gap: 20px;
  align-items: start;
}

.block {
  padding: 20px 22px;
  margin-bottom: 18px;
}

.block-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--line);
  margin-bottom: 12px;
}

.block-head h3 {
  font-size: 17px;
}

.shop-link {
  font-size: 12.5px;
  color: var(--wine);
}

.item-row {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 0;
  border-bottom: 1px dashed var(--line);
}

.item-row img {
  width: 70px;
  height: 70px;
  border-radius: 9px;
  object-fit: cover;
  cursor: pointer;
}

.item-info {
  flex: 1;
}

.item-info p {
  margin: 0 0 6px;
  font-size: 14px;
  cursor: pointer;
}

.item-info p:hover {
  color: var(--wine);
}

.item-info span {
  font-size: 12px;
  color: var(--ink-soft);
}

.item-row > strong {
  font-family: var(--serif);
  color: var(--wine);
  font-size: 16px;
}

.amount-list {
  padding-top: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  align-items: flex-end;
  font-size: 12.5px;
  color: var(--ink-soft);
}

.amount-list div {
  display: flex;
  gap: 24px;
}

.amount-list strong {
  width: 90px;
  text-align: right;
  color: var(--ink);
  font-weight: 500;
}

.amount-total {
  border-top: 1px dashed var(--line);
  padding-top: 10px;
  align-items: baseline;
}

.amount-total em {
  font-style: normal;
  font-family: var(--serif);
  font-size: 24px;
  color: var(--wine);
}

.logistics {
  display: flex;
  gap: 14px;
  align-items: center;
}

.logistics-icon {
  width: 46px;
  height: 46px;
  border-radius: 50%;
  background: var(--green-soft);
  color: var(--green);
  display: grid;
  place-items: center;
}

.logistics p {
  margin: 0 0 5px;
  font-size: 13.5px;
}

.logistics span {
  font-size: 12px;
  color: var(--ink-soft);
}

.info-list {
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-list div {
  display: flex;
  gap: 10px;
  font-size: 12.5px;
}

.info-list dt {
  width: 66px;
  color: #a39a8c;
  flex-shrink: 0;
}

.info-list dd {
  margin: 0;
  color: var(--ink);
  word-break: break-all;
}

.receiver p {
  margin: 0 0 8px;
  font-size: 13.5px;
}

.receiver span {
  font-size: 12.5px;
  line-height: 1.8;
  color: var(--ink-soft);
}

@media (max-width: 1080px) {
  .detail-layout {
    grid-template-columns: 1fr;
  }
  .status-main {
    flex-direction: column;
  }
}
</style>
