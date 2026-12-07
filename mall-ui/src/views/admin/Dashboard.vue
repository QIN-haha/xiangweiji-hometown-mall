<template>
  <div v-loading="loading" class="dash">
    <section class="stat-grid">
      <article v-for="item in cards" :key="item.label" class="card stat" :class="item.tone">
        <span class="stat-label">{{ item.label }}</span>
        <strong>{{ item.value }}</strong>
        <em>{{ item.hint }}</em>
      </article>
    </section>

    <section class="chart-grid">
      <div class="card chart-card">
        <header class="chart-head">
          <h3>近 7 日成交额</h3>
          <span class="muted">单位：元</span>
        </header>
        <div ref="trendRef" class="chart"></div>
      </div>
      <div class="card chart-card">
        <header class="chart-head">
          <h3>分类销售额占比</h3>
          <span class="muted">按商品累计销售额估算</span>
        </header>
        <div ref="pieRef" class="chart"></div>
      </div>
    </section>

    <section class="card block">
      <header class="block-head">
        <div>
          <h3>最新订单</h3>
          <p>平台全量订单按时间倒序</p>
        </div>
        <router-link to="/admin/orders" class="more">进入订单监管 →</router-link>
      </header>
      <el-table :data="recentOrders" empty-text="暂无订单">
        <el-table-column prop="orderNo" label="订单号" min-width="180" />
        <el-table-column prop="shopName" label="店铺" width="150" />
        <el-table-column prop="buyerName" label="买家" width="110" />
        <el-table-column label="实付" width="110">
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
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from "vue";
import * as echarts from "echarts";
import { adminApi } from "../../api";
import { orderStatus } from "../../utils/dict";

const loading = ref(false);
const data = ref({});
const trendRef = ref(null);
const pieRef = ref(null);

let trendChart = null;
let pieChart = null;

const recentOrders = computed(() => data.value.recentOrders || []);

const cards = computed(() => [
  {
    label: "注册用户",
    value: data.value.userCount || 0,
    hint: "买家 " + (data.value.buyerCount || 0) + " 人",
    tone: "tone-green",
  },
  {
    label: "入驻店铺",
    value: data.value.shopCount || 0,
    hint: "待审核 " + (data.value.pendingShopCount || 0) + " 家",
    tone: "tone-wine",
  },
  {
    label: "在库商品",
    value: data.value.productCount || 0,
    hint: "待审核 " + (data.value.pendingProductCount || 0) + " 件",
    tone: "tone-ochre",
  },
  {
    label: "订单总量",
    value: data.value.orderCount || 0,
    hint: "今日新增 " + (data.value.todayOrderCount || 0) + " 笔",
    tone: "tone-green",
  },
  {
    label: "累计成交额",
    value: "¥" + money(data.value.totalSales),
    hint: "今日 ¥" + money(data.value.todaySales),
    tone: "tone-wine",
  },
]);

function money(value) {
  return Number(value || 0).toFixed(2);
}

function renderTrend() {
  if (!trendRef.value) {
    return;
  }
  trendChart = echarts.init(trendRef.value);
  const trend = data.value.salesTrend || [];
  trendChart.setOption({
    grid: { left: 46, right: 20, top: 30, bottom: 32 },
    tooltip: { trigger: "axis" },
    xAxis: {
      type: "category",
      data: trend.map((item) => item.date),
      axisLine: { lineStyle: { color: "#d9cdb8" } },
      axisLabel: { color: "#6b6257" },
    },
    yAxis: {
      type: "value",
      splitLine: { lineStyle: { color: "#efe6d6" } },
      axisLabel: { color: "#6b6257" },
    },
    series: [
      {
        type: "line",
        smooth: true,
        symbolSize: 7,
        data: trend.map((item) => item.value),
        itemStyle: { color: "#7c2d2a" },
        lineStyle: { width: 3 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: "rgba(124,45,42,0.28)" },
            { offset: 1, color: "rgba(124,45,42,0.02)" },
          ]),
        },
      },
    ],
  });
}

function renderPie() {
  if (!pieRef.value) {
    return;
  }
  pieChart = echarts.init(pieRef.value);
  pieChart.setOption({
    tooltip: { trigger: "item", formatter: "{b}：¥{c}" },
    legend: {
      orient: "vertical",
      right: 10,
      top: "center",
      textStyle: { color: "#6b6257", fontSize: 12 },
    },
    color: ["#7c2d2a", "#3e6b4f", "#c08a3e", "#9a6a52", "#6d7f5b", "#b8574f", "#8a7a5c", "#4f6f7a"],
    series: [
      {
        type: "pie",
        radius: ["42%", "68%"],
        center: ["36%", "52%"],
        itemStyle: { borderColor: "#fffdf8", borderWidth: 2 },
        label: { show: false },
        data: (data.value.categorySales || []).map((item) => ({
          name: item.name,
          value: Number(item.value || 0),
        })),
      },
    ],
  });
}

function resize() {
  if (trendChart) {
    trendChart.resize();
  }
  if (pieChart) {
    pieChart.resize();
  }
}

async function load() {
  loading.value = true;
  try {
    const res = await adminApi.dashboard();
    data.value = res.data || {};
    await nextTick();
    renderTrend();
    renderPie();
  } finally {
    loading.value = false;
  }
}

onMounted(() => {
  load();
  window.addEventListener("resize", resize);
});

onBeforeUnmount(() => {
  window.removeEventListener("resize", resize);
  if (trendChart) {
    trendChart.dispose();
  }
  if (pieChart) {
    pieChart.dispose();
  }
});
</script>

<style scoped>
.dash {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 14px;
}

.stat {
  padding: 16px 18px;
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
  font-size: 12.5px;
  color: var(--ink-soft);
}

.stat strong {
  font-family: var(--serif);
  font-size: 24px;
}

.stat em {
  font-style: normal;
  font-size: 12px;
  color: var(--ink-soft);
}

.chart-grid {
  display: grid;
  grid-template-columns: 1.35fr 1fr;
  gap: 16px;
}

.chart-card {
  padding: 18px 20px 12px;
}

.chart-head {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
}

.chart-head h3 {
  font-size: 17px;
}

.chart-head span {
  font-size: 12px;
}

.chart {
  height: 250px;
  margin-top: 6px;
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
  font-size: 18px;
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

@media (max-width: 1100px) {
  .chart-grid {
    grid-template-columns: 1fr;
  }
}
</style>
