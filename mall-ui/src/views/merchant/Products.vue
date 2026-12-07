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
      <el-button type="success" @click="goEdit()">发布商品</el-button>
    </section>

    <section class="card table-card">
      <el-table v-loading="loading" :data="list" empty-text="暂无商品，先去发布一件家乡好物吧">
        <el-table-column label="商品" min-width="280">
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
        <el-table-column label="分类" width="120">
          <template #default="{ row }">{{ categoryName(row.categoryId) }}</template>
        </el-table-column>
        <el-table-column label="价格" width="110">
          <template #default="{ row }">
            <span class="price">¥{{ money(row.price) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="90" />
        <el-table-column prop="sales" label="销量" width="90" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tooltip
              :content="row.rejectReason || ''"
              :disabled="!row.rejectReason"
              placement="top"
            >
              <el-tag :type="productStatus(row.status).type" effect="plain" round>
                {{ productStatus(row.status).label }}
              </el-tag>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="goEdit(row.id)">编辑</el-button>
            <el-button v-if="row.status === 1" link type="info" @click="changeStatus(row, 2)"
              >下架</el-button
            >
            <el-button v-if="row.status === 2" link type="success" @click="changeStatus(row, 1)"
              >上架</el-button
            >
            <el-button link type="danger" @click="remove(row)">删除</el-button>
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
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import { merchantApi } from "../../api";
import { productStatus } from "../../utils/dict";

const router = useRouter();

const loading = ref(false);
const list = ref([]);
const total = ref(0);
const categories = ref([]);

const query = reactive({
  keyword: "",
  status: null,
  pageNum: 1,
  pageSize: 8,
});

function money(value) {
  return Number(value || 0).toFixed(2);
}

function categoryName(id) {
  const hit = categories.value.find((item) => item.id === id);
  return hit ? hit.name : "未分类";
}

async function load() {
  loading.value = true;
  try {
    const res = await merchantApi.products({
      ...query,
      status: query.status === null ? undefined : query.status,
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

function goEdit(id) {
  router.push(id ? "/merchant/products/edit/" + id : "/merchant/products/edit");
}

async function changeStatus(row, status) {
  await merchantApi.changeStatus(row.id, status);
  ElMessage.success(status === 1 ? "商品已重新上架" : "商品已下架");
  load();
}

async function remove(row) {
  await ElMessageBox.confirm(
    "删除后商品将从店铺移除，确定删除「" + row.name + "」吗？",
    "删除商品",
    {
      type: "warning",
      confirmButtonText: "确认删除",
    }
  );
  await merchantApi.removeProduct(row.id);
  ElMessage.success("商品已删除");
  if (list.value.length === 1 && query.pageNum > 1) {
    query.pageNum -= 1;
  }
  load();
}

onMounted(async () => {
  const res = await merchantApi.categories();
  categories.value = res.data || [];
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

.table-card {
  padding: 8px 18px 18px;
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.product-cell img {
  width: 52px;
  height: 52px;
  border-radius: 10px;
  object-fit: cover;
  border: 1px solid var(--line);
}

.product-cell p {
  margin: 0 0 4px;
  font-size: 13.8px;
  color: var(--ink);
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
</style>
