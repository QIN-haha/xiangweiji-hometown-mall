<template>
  <div class="product-page">
    <section class="card toolbar">
      <el-input
        v-model="query.keyword"
        placeholder="搜索商品名称"
        clearable
        style="width: 240px"
        @keyup.enter="reload"
      />
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 150px">
        <el-option label="待审核" :value="0" />
        <el-option label="在售" :value="1" />
        <el-option label="已下架" :value="2" />
        <el-option label="已驳回" :value="3" />
      </el-select>
      <el-button type="primary" @click="reload">查询</el-button>
      <div class="spacer"></div>
      <span class="muted small">平台商品总量 {{ total }} 件</span>
    </section>

    <section class="card table-card">
      <el-table v-loading="loading" :data="list" empty-text="暂无商品">
        <el-table-column label="商品" min-width="260">
          <template #default="{ row }">
            <div class="product-cell">
              <img :src="row.mainImage || '/images/product-placeholder.svg'" alt="" />
              <div>
                <p>{{ row.name }}</p>
                <span>{{ row.origin || "产地待补充" }} · {{ row.spec || row.unit }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="所属店铺" width="160">
          <template #default="{ row }">{{ shopName(row.shopId) }}</template>
        </el-table-column>
        <el-table-column label="分类" width="110">
          <template #default="{ row }">{{ categoryName(row.categoryId) }}</template>
        </el-table-column>
        <el-table-column label="价格" width="100">
          <template #default="{ row }"
            ><span class="price">¥{{ money(row.price) }}</span></template
          >
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="productStatus(row.status).type" effect="plain" round>{{
              productStatus(row.status).label
            }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button link type="success" @click="openAudit(row, true)">通过</el-button>
              <el-button link type="danger" @click="openAudit(row, false)">驳回</el-button>
            </template>
            <el-button link type="primary" @click="preview(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <span class="muted">共 {{ total }} 件商品</span>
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

    <el-dialog v-model="previewVisible" title="商品详情" width="600px">
      <div v-if="current" class="preview">
        <img :src="current.mainImage || '/images/product-placeholder.svg'" alt="" />
        <div class="preview-info">
          <h3>{{ current.name }}</h3>
          <p class="muted">{{ current.subtitle }}</p>
          <p class="price">¥{{ money(current.price) }}</p>
          <p class="muted small">
            产地 {{ current.origin || "—" }} · 规格 {{ current.spec || "—" }} · 库存
            {{ current.stock }}
          </p>
          <p class="desc">{{ current.description || "商家未填写详情" }}</p>
        </div>
      </div>
    </el-dialog>

    <el-dialog
      v-model="auditVisible"
      :title="auditPass ? '通过商品审核' : '驳回商品审核'"
      width="440px"
    >
      <p class="audit-tip">
        {{
          auditPass
            ? "通过后商品立即在商城上架，买家可以下单购买。"
            : "请填写驳回原因，商家可修改后重新提交。"
        }}
      </p>
      <el-input
        v-if="!auditPass"
        v-model="auditReason"
        type="textarea"
        :rows="3"
        maxlength="100"
        show-word-limit
        placeholder="例如：商品主图与实际产地不符，请更换"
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
import { productStatus } from "../../utils/dict";

const loading = ref(false);
const list = ref([]);
const total = ref(0);
const shops = ref([]);
const categories = ref([]);

const query = reactive({
  keyword: "",
  status: null,
  pageNum: 1,
  pageSize: 8,
});

const previewVisible = ref(false);
const current = ref(null);

const auditVisible = ref(false);
const auditing = ref(false);
const auditPass = ref(true);
const auditTarget = ref(null);
const auditReason = ref("");

function money(value) {
  return Number(value || 0).toFixed(2);
}

function shopName(id) {
  const hit = shops.value.find((item) => item.id === id);
  return hit ? hit.name : "—";
}

function categoryName(id) {
  const hit = categories.value.find((item) => item.id === id);
  return hit ? hit.name : "未分类";
}

async function load() {
  loading.value = true;
  try {
    const res = await adminApi.products({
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

function preview(row) {
  current.value = row;
  previewVisible.value = true;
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
    await adminApi.auditProduct(auditTarget.value.id, {
      pass: auditPass.value,
      reason: auditPass.value ? "" : auditReason.value.trim(),
    });
    ElMessage.success(auditPass.value ? "商品已通过审核" : "商品已驳回");
    auditVisible.value = false;
    load();
  } finally {
    auditing.value = false;
  }
}

async function loadRefs() {
  const [shopRes, categoryRes] = await Promise.all([
    adminApi.shops({ pageNum: 1, pageSize: 100 }),
    adminApi.categories(),
  ]);
  shops.value = shopRes.data.records || [];
  categories.value = categoryRes.data || [];
}

onMounted(() => {
  loadRefs();
  load();
});
</script>

<style scoped>
.product-page {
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

.small {
  font-size: 12.5px;
}

.table-card {
  padding: 8px 18px 18px;
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.product-cell img {
  width: 50px;
  height: 50px;
  border-radius: 10px;
  object-fit: cover;
  border: 1px solid var(--line);
}

.product-cell p {
  margin: 0 0 4px;
  font-size: 13.5px;
}

.product-cell span {
  font-size: 12px;
  color: var(--ink-soft);
}

.pager {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  font-size: 13px;
}

.preview {
  display: flex;
  gap: 18px;
}

.preview > img {
  width: 180px;
  height: 180px;
  border-radius: 12px;
  object-fit: cover;
  border: 1px solid var(--line);
}

.preview-info h3 {
  font-size: 18px;
  margin-bottom: 6px;
}

.preview-info p {
  margin: 4px 0;
  font-size: 13px;
}

.preview .desc {
  margin-top: 10px;
  color: var(--ink-soft);
  line-height: 1.8;
}

.audit-tip {
  margin: 0 0 12px;
  font-size: 13px;
  color: var(--ink-soft);
}
</style>
