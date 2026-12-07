<template>
  <div v-loading="loading" class="dash">
    <section class="stat-grid">
      <article v-for="item in cards" :key="item.label" class="card stat" :class="item.tone">
        <span class="stat-label">{{ item.label }}</span>
        <strong>{{ item.value }}</strong>
        <em>{{ item.hint }}</em>
      </article>
    </section>

    <section class="card block">
      <header class="block-head">
        <div>
          <h3>最近订单</h3>
          <p>按创建时间倒序，展示最近 5 笔本店订单</p>
        </div>
        <router-link to="/merchant/orders" class="more">前往订单发货 →</router-link>
      </header>
      <el-table :data="recentOrders" empty-text="本店还没有订单">
        <el-table-column prop="orderNo" label="订单号" min-width="180" />
        <el-table-column prop="receiverName" label="收货人" width="110" />
        <el-table-column label="实付金额" width="120">
          <template #default="{ row }">¥{{ money(row.payAmount) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="orderStatus(row.status).type" effect="plain" round>
              {{ orderStatus(row.status).label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" min-width="170" />
      </el-table>
    </section>

    <section class="card block tips">
      <h3>待办提醒</h3>
      <ul>
        <li>
          待发货订单 <b>{{ data.pendingShipCount || 0 }}</b> 笔，买家付款后请及时安排发出。
        </li>
        <li>
          退款申请 <b>{{ data.refundCount || 0 }}</b> 笔，处理时限建议控制在 24 小时内。
        </li>
        <li>
          在售商品 <b>{{ data.onSaleCount || 0 }}</b> 件，库存不足时请及时补货或下架。
        </li>
      </ul>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import { merchantApi } from "../../api";
import { orderStatus } from "../../utils/dict";

const loading = ref(false);
const data = ref({});

const recentOrders = computed(() => data.value.recentOrders || []);

const cards = computed(() => [
  {
    label: "商品总数",
    value: data.value.productCount || 0,
    hint: "其中在售 " + (data.value.onSaleCount || 0) + " 件",
    tone: "tone-green",
  },
  {
    label: "订单总数",
    value: data.value.orderCount || 0,
    hint: "含全部状态订单",
    tone: "tone-wine",
  },
  {
    label: "待发货",
    value: data.value.pendingShipCount || 0,
    hint: "买家已付款待处理",
    tone: "tone-ochre",
  },
  {
    label: "退款申请",
    value: data.value.refundCount || 0,
    hint: "需要商家审核",
    tone: "tone-wine",
  },
  {
    label: "累计销售额",
    value: "¥" + money(data.value.totalSales),
    hint: "含已完成订单",
    tone: "tone-green",
  },
]);

function money(value) {
  return Number(value || 0).toFixed(2);
}

async function load() {
  loading.value = true;
  try {
    const res = await merchantApi.dashboard();
    data.value = res.data || {};
  } finally {
    loading.value = false;
  }
}

onMounted(load);
</script>

<style scoped>
.dash {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(196px, 1fr));
  gap: 16px;
}

.stat {
  padding: 18px 20px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  border-top: 3px solid var(--line);
}

.stat.tone-wine {
  border-top-color: var(--wine);
}

.stat.tone-green {
  border-top-color: var(--green);
}

.stat.tone-ochre {
  border-top-color: var(--ochre);
}

.stat-label {
  font-size: 13px;
  color: var(--ink-soft);
}

.stat strong {
  font-family: var(--serif);
  font-size: 28px;
  color: var(--ink);
}

.stat em {
  font-style: normal;
  font-size: 12px;
  color: var(--ink-soft);
}

.block {
  padding: 20px 22px 24px;
}

.block-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 14px;
}

.block-head h3 {
  font-size: 19px;
}

.block-head p {
  margin: 6px 0 0;
  font-size: 12.5px;
  color: var(--ink-soft);
}

.more {
  font-size: 13px;
  color: var(--wine);
}

.tips ul {
  margin: 12px 0 0;
  padding-left: 18px;
  line-height: 2;
  font-size: 13.5px;
  color: var(--ink-soft);
}

.tips b {
  color: var(--wine);
}
</style>
