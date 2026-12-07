<template>
  <div class="shop-page">
    <section class="card toolbar">
      <el-input
        v-model="query.keyword"
        placeholder="搜索店铺名称"
        clearable
        style="width: 220px"
        @keyup.enter="reload"
      />
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 150px">
        <el-option label="待审核" :value="0" />
        <el-option label="正常营业" :value="1" />
        <el-option label="已驳回" :value="2" />
        <el-option label="已停用" :value="3" />
      </el-select>
      <el-button type="primary" @click="reload">查询</el-button>
    </section>

    <section class="card table-card">
      <el-table v-loading="loading" :data="list" empty-text="暂无店铺">
        <el-table-column label="店铺" min-width="260">
          <template #default="{ row }">
            <div class="shop-cell">
              <img :src="row.logo || '/images/products/shop.jpg'" alt="" />
              <div>
                <p>{{ row.name }}</p>
                <span>{{ row.province }}{{ row.city }} · {{ row.contactName }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="经营数据" width="150">
          <template #default="{ row }">
            <span class="muted small">商品 {{ row.productCount || 0 }} 件</span>
            <br />
            <span class="muted small">订单 {{ row.orderCount || 0 }} 笔</span>
          </template>
        </el-table-column>
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tooltip
              :content="row.rejectReason || ''"
              :disabled="!row.rejectReason"
              placement="top"
            >
              <el-tag :type="shopStatus(row.status).type" effect="plain" round>{{
                shopStatus(row.status).label
              }}</el-tag>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="申请时间" width="160">
          <template #default="{ row }">{{ (row.createTime || "").slice(0, 16) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <template v-if="row.status === 0">
              <el-button link type="success" @click="openAudit(row, true)">通过</el-button>
              <el-button link type="danger" @click="openAudit(row, false)">驳回</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <span class="muted">共 {{ total }} 家店铺</span>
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

    <el-dialog v-model="detailVisible" title="店铺入驻资料" width="560px">
      <div v-if="current" class="detail">
        <div class="detail-row">
          <span>店铺名称</span><strong>{{ current.name }}</strong>
        </div>
        <div class="detail-row">
          <span>负责人</span><strong>{{ current.ownerName || current.contactName }}</strong>
        </div>
        <div class="detail-row">
          <span>联系电话</span><strong>{{ current.contactPhone }}</strong>
        </div>
        <div class="detail-row">
          <span>所在地区</span><strong>{{ current.province }}{{ current.city }}</strong>
        </div>
        <div class="detail-row">
          <span>详细地址</span><strong>{{ current.address }}</strong>
        </div>
        <div class="detail-row">
          <span>营业执照</span><strong>{{ current.licenseNo || "未填写" }}</strong>
        </div>
        <div class="detail-row">
          <span>店铺简介</span><strong>{{ current.description || "未填写" }}</strong>
        </div>
        <div v-if="current.rejectReason" class="detail-row">
          <span>驳回原因</span><strong>{{ current.rejectReason }}</strong>
        </div>
      </div>
    </el-dialog>

    <el-dialog
      v-model="auditVisible"
      :title="auditPass ? '通过入驻审核' : '驳回入驻申请'"
      width="440px"
    >
      <p class="audit-tip">
        {{
          auditPass
            ? "通过后该商家可在工作台发布商品。"
            : "请填写驳回原因，商家可修改资料后重新提交。"
        }}
      </p>
      <el-input
        v-if="!auditPass"
        v-model="auditReason"
        type="textarea"
        :rows="3"
        maxlength="100"
        show-word-limit
        placeholder="例如：营业执照信息不清晰，请重新上传"
      />
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button
          :type="auditPass ? 'success' : 'danger'"
          :loading="auditing"
          @click="submitAudit"
        >
          {{ auditPass ? "确认通过" : "确认驳回" }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { adminApi } from "../../api";
import { shopStatus } from "../../utils/dict";

const loading = ref(false);
const list = ref([]);
const total = ref(0);

const query = reactive({
  keyword: "",
  status: null,
  pageNum: 1,
  pageSize: 8,
});

const detailVisible = ref(false);
const current = ref(null);

const auditVisible = ref(false);
const auditing = ref(false);
const auditPass = ref(true);
const auditTarget = ref(null);
const auditReason = ref("");

async function load() {
  loading.value = true;
  try {
    const res = await adminApi.shops({
      keyword: query.keyword || undefined,
      status: query.status === null ? undefined : query.status,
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

function openDetail(row) {
  current.value = row;
  detailVisible.value = true;
}

function openAudit(row, pass) {
  auditTarget.value = row;
  auditPass.value = pass;
  auditReason.value = "";
  auditVisible.value = true;
}

async function submitAudit() {
  if (!auditPass.value && !auditReason.value.trim()) {
    ElMessage.warning("请填写驳回原因");
    return;
  }
  auditing.value = true;
  try {
    await adminApi.auditShop(auditTarget.value.id, {
      pass: auditPass.value,
      reason: auditPass.value ? "" : auditReason.value.trim(),
    });
    ElMessage.success(auditPass.value ? "已通过入驻审核" : "已驳回入驻申请");
    auditVisible.value = false;
    load();
  } finally {
    auditing.value = false;
  }
}

onMounted(load);
</script>

<style scoped>
.shop-page {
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

.shop-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.shop-cell img {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  object-fit: cover;
  border: 1px solid var(--line);
}

.shop-cell p {
  margin: 0 0 4px;
  font-size: 13.5px;
}

.shop-cell span {
  font-size: 12px;
  color: var(--ink-soft);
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
  padding: 7px 0;
  font-size: 13px;
  border-bottom: 1px dashed var(--line);
}

.detail-row span {
  width: 84px;
  flex-shrink: 0;
  color: var(--ink-soft);
}

.detail-row strong {
  font-weight: 500;
}

.audit-tip {
  margin: 0 0 12px;
  font-size: 13px;
  color: var(--ink-soft);
}
</style>
