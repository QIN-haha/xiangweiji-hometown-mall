<template>
  <div class="order-page">
    <section class="card toolbar">
      <el-radio-group v-model="query.status" @change="reload">
        <el-radio-button :value="null">全部</el-radio-button>
        <el-radio-button :value="1">待发货</el-radio-button>
        <el-radio-button :value="2">待收货</el-radio-button>
        <el-radio-button :value="3">已完成</el-radio-button>
        <el-radio-button :value="5">退款中</el-radio-button>
      </el-radio-group>
      <div class="spacer"></div>
      <el-input
        v-model="query.keyword"
        placeholder="订单号或收货人"
        clearable
        style="width: 220px"
        @keyup.enter="reload"
      />
      <el-button type="primary" @click="reload">查询</el-button>
    </section>

    <section class="card table-card">
      <el-table v-loading="loading" :data="list" empty-text="暂无订单">
        <el-table-column label="订单信息" min-width="230">
          <template #default="{ row }">
            <div class="order-no">
              <strong>{{ row.orderNo }}</strong>
              <span>{{ row.createTime }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="商品" min-width="200">
          <template #default="{ row }">
            <div class="goods">
              <span>{{ goodsText(row) }}</span>
              <em>共 {{ goodsCount(row) }} 件</em>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="收货人" width="150">
          <template #default="{ row }">
            <p class="receiver">{{ row.receiverName }}</p>
            <span class="muted small">{{ row.receiverPhone }}</span>
          </template>
        </el-table-column>
        <el-table-column label="实付" width="110">
          <template #default="{ row }">
            <span class="price">¥{{ money(row.payAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="orderStatus(row.status).type" effect="plain" round>
              {{ orderStatus(row.status).label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button v-if="row.status === 1" link type="success" @click="openShip(row)"
              >发货</el-button
            >
            <template v-if="row.status === 5">
              <el-button link type="success" @click="approveRefund(row)">同意退款</el-button>
              <el-button link type="danger" @click="rejectRefund(row)">驳回</el-button>
            </template>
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

    <el-dialog v-model="detailVisible" title="订单详情" width="640px">
      <div v-if="current" class="detail">
        <div class="detail-row">
          <span>订单号</span>
          <strong>{{ current.orderNo }}</strong>
        </div>
        <div class="detail-row">
          <span>下单时间</span>
          <strong>{{ current.createTime }}</strong>
        </div>
        <div class="detail-row">
          <span>收货信息</span>
          <strong>{{ current.receiverName }} {{ current.receiverPhone }}</strong>
        </div>
        <div class="detail-row">
          <span>收货地址</span>
          <strong>{{ current.receiverAddress }}</strong>
        </div>
        <div class="detail-row">
          <span>买家备注</span>
          <strong>{{ current.remark || "无" }}</strong>
        </div>
        <el-table :data="current.items || []" size="small" style="margin-top: 12px">
          <el-table-column prop="productName" label="商品" min-width="160" />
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
          物流：{{ current.logistics.company }} · 运单号 {{ current.logistics.trackingNo }}
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="shipVisible" title="订单发货" width="420px">
      <el-form :model="shipForm" label-width="80px">
        <el-form-item label="物流公司">
          <el-select v-model="shipForm.company" placeholder="请选择物流公司" style="width: 100%">
            <el-option label="顺丰速运" value="顺丰速运" />
            <el-option label="中通快递" value="中通快递" />
            <el-option label="圆通速递" value="圆通速递" />
            <el-option label="京东物流" value="京东物流" />
            <el-option label="邮政 EMS" value="邮政 EMS" />
          </el-select>
        </el-form-item>
        <el-form-item label="运单号">
          <el-input v-model="shipForm.trackingNo" placeholder="请填写物流运单号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipVisible = false">取消</el-button>
        <el-button type="primary" :loading="shipping" @click="submitShip">确认发货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { merchantApi } from "../../api";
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

const shipVisible = ref(false);
const shipping = ref(false);
const shipTarget = ref(null);
const shipForm = reactive({ company: "", trackingNo: "" });

function money(value) {
  return Number(value || 0).toFixed(2);
}

function goodsText(row) {
  const items = row.items || [];
  if (!items.length) {
    return "—";
  }
  const first = items[0].productName;
  return items.length > 1 ? first + " 等 " + items.length + " 种" : first;
}

function goodsCount(row) {
  return (row.items || []).reduce((sum, item) => sum + (item.quantity || 0), 0);
}

async function load() {
  loading.value = true;
  try {
    const res = await merchantApi.orders({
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
  const res = await merchantApi.orderDetail(row.id);
  current.value = res.data;
  detailVisible.value = true;
}

function openShip(row) {
  shipTarget.value = row;
  shipForm.company = "顺丰速运";
  shipForm.trackingNo = "";
  shipVisible.value = true;
}

async function submitShip() {
  if (!shipForm.company || !shipForm.trackingNo.trim()) {
    ElMessage.warning("请填写物流公司与运单号");
    return;
  }
  shipping.value = true;
  try {
    await merchantApi.ship(shipTarget.value.id, { ...shipForm });
    ElMessage.success("发货成功");
    shipVisible.value = false;
    load();
  } finally {
    shipping.value = false;
  }
}

async function approveRefund(row) {
  await ElMessageBox.confirm("同意退款后款项将原路退回买家，确定继续吗？", "同意退款", {
    type: "warning",
  });
  await merchantApi.approveRefund(row.id);
  ElMessage.success("退款已同意");
  load();
}

async function rejectRefund(row) {
  await ElMessageBox.confirm("驳回后订单将恢复到退款前的状态，确定驳回该退款申请吗？", "驳回退款", {
    type: "warning",
  });
  await merchantApi.rejectRefund(row.id);
  ElMessage.success("退款申请已驳回");
  load();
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

.spacer {
  flex: 1;
}

.table-card {
  padding: 8px 18px 18px;
}

.order-no strong {
  display: block;
  font-size: 13px;
  color: var(--ink);
}

.order-no span {
  font-size: 12px;
  color: var(--ink-soft);
}

.goods span {
  display: block;
  font-size: 13px;
}

.goods em {
  font-style: normal;
  font-size: 12px;
  color: var(--ink-soft);
}

.receiver {
  margin: 0;
  font-size: 13px;
}

.small {
  font-size: 12px;
}

.pager {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  font-size: 13px;
}

.detail-row {
  display: flex;
  gap: 14px;
  padding: 6px 0;
  font-size: 13px;
  border-bottom: 1px dashed var(--line);
}

.detail-row span {
  width: 76px;
  color: var(--ink-soft);
  flex-shrink: 0;
}

.detail-row strong {
  font-weight: 500;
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
  margin-top: 10px;
  font-size: 12.5px;
  color: var(--green);
}
</style>
