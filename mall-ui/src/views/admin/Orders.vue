<template>
  <div class="order-page">
    <section class="card toolbar">
      <el-select
        v-model="query.status"
        placeholder="全部状态"
        clearable
        style="width: 150px"
        @change="reload"
      >
        <el-option label="待付款" :value="0" />
        <el-option label="待发货" :value="1" />
        <el-option label="待收货" :value="2" />
        <el-option label="已完成" :value="3" />
        <el-option label="已取消" :value="4" />
        <el-option label="退款中" :value="5" />
        <el-option label="已退款" :value="6" />
      </el-select>
      <el-input
        v-model="query.keyword"
        placeholder="订单号 / 收货人"
        clearable
        style="width: 230px"
        @keyup.enter="reload"
      />
      <el-button type="primary" @click="reload">查询</el-button>
    </section>

    <section class="card table-card">
      <el-table v-loading="loading" :data="list" empty-text="暂无订单">
        <el-table-column prop="orderNo" label="订单号" min-width="180" />
        <el-table-column prop="shopName" label="店铺" width="150" />
        <el-table-column prop="buyerName" label="买家" width="110" />
        <el-table-column label="实付" width="110">
          <template #default="{ row }"
            ><span class="price">¥{{ money(row.payAmount) }}</span></template
          >
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="orderStatus(row.status).type" effect="plain" round>{{
              orderStatus(row.status).label
            }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" min-width="165" />
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <span class="muted">共 {{ total }} 笔订单</span>
        <el-pagination
          v-model:current-page="query.pageNum"
          :page-size="query.pageSize"
          :total="total"
          background
          layout="prev, pager, next"
          @current-change="load"
        />
      </div>
    </section>

    <el-dialog v-model="detailVisible" title="订单详情" width="660px">
      <div v-if="current" class="detail">
        <div class="detail-grid">
          <div class="detail-row">
            <span>订单号</span><strong>{{ current.orderNo }}</strong>
          </div>
          <div class="detail-row">
            <span>状态</span><strong>{{ orderStatus(current.status).label }}</strong>
          </div>
          <div class="detail-row">
            <span>店铺</span><strong>{{ current.shopName }}</strong>
          </div>
          <div class="detail-row">
            <span>买家</span><strong>{{ current.buyerName }}</strong>
          </div>
          <div class="detail-row">
            <span>下单时间</span><strong>{{ current.createTime }}</strong>
          </div>
          <div class="detail-row">
            <span>支付时间</span><strong>{{ current.payTime || "未支付" }}</strong>
          </div>
        </div>
        <div class="detail-row full">
          <span>收货信息</span
          ><strong
            >{{ current.receiverName }} {{ current.receiverPhone }}
            {{ current.receiverAddress }}</strong
          >
        </div>
        <el-table :data="current.items || []" size="small" style="margin-top: 12px">
          <el-table-column prop="productName" label="商品" min-width="180" />
          <el-table-column label="单价" width="90">
            <template #default="{ row }">¥{{ money(row.price) }}</template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="70" />
          <el-table-column label="小计" width="100">
            <template #default="{ row }">¥{{ money(row.subtotal) }}</template>
          </el-table-column>
        </el-table>
        <div class="detail-total">
          实付金额 <span class="price">¥{{ money(current.payAmount) }}</span>
        </div>
        <div v-if="current.logistics" class="detail-logistics">
          物流：{{ current.logistics.company }} · {{ current.logistics.trackingNo }}
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";
import { adminApi } from "../../api";
import { orderStatus } from "../../utils/dict";

const loading = ref(false);
const list = ref([]);
const total = ref(0);

const query = reactive({
  status: null,
  keyword: "",
  pageNum: 1,
  pageSize: 8,
});

const detailVisible = ref(false);
const current = ref(null);

function money(value) {
  return Number(value || 0).toFixed(2);
}

async function load() {
  loading.value = true;
  try {
    const res = await adminApi.orders({
      status: query.status === null ? undefined : query.status,
      keyword: query.keyword || undefined,
      pageNum: query.pageNum,
      pageSize: query.pageSize,
    });
    list.value = res.data.records || [];
    total.value = res.data.total || 0;
  } finally {
    loading.value = false;
  }
}

function reload() {
  query.pageNum = 1;
  load();
}

async function openDetail(row) {
  const res = await adminApi.orderDetail(row.id);
  current.value = res.data;
  detailVisible.value = true;
}

onMounted(load);
</script>

<style scoped>
.order-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.toolbar {
  padding: 16px 18px;
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.table-card {
  padding: 8px 18px 18px;
}

.pager {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  font-size: 13px;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  column-gap: 24px;
}

.detail-row {
  display: flex;
  gap: 12px;
  padding: 6px 0;
  font-size: 13px;
  border-bottom: 1px dashed var(--line);
}

.detail-row span {
  width: 70px;
  flex-shrink: 0;
  color: var(--ink-soft);
}

.detail-row strong {
  font-weight: 500;
}

.detail-row.full {
  margin-top: 6px;
}

.detail-total {
  margin-top: 14px;
  text-align: right;
  font-size: 13px;
}

.detail-total .price {
  font-size: 19px;
  margin-left: 6px;
}

.detail-logistics {
  margin-top: 8px;
  font-size: 12.5px;
  color: var(--green);
}
</style>
