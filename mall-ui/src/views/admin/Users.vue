<template>
  <div class="user-page">
    <section class="card toolbar">
      <el-input
        v-model="query.keyword"
        placeholder="用户名 / 姓名 / 手机号"
        clearable
        style="width: 240px"
        @keyup.enter="reload"
      />
      <el-select v-model="query.role" placeholder="全部角色" clearable style="width: 140px">
        <el-option label="买家" value="BUYER" />
        <el-option label="商家" value="MERCHANT" />
        <el-option label="管理员" value="ADMIN" />
      </el-select>
      <el-button type="primary" @click="reload">查询</el-button>
    </section>

    <section class="card table-card">
      <el-table v-loading="loading" :data="list" empty-text="暂无用户">
        <el-table-column label="用户" min-width="220">
          <template #default="{ row }">
            <div class="user-cell">
              <img :src="row.avatar || '/images/avatar/default.svg'" alt="" />
              <div>
                <p>{{ row.realName || row.nickname || row.username }}</p>
                <span>@{{ row.username }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="roleInfo(row.role).type" effect="plain" round>{{
              roleInfo(row.role).label
            }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="160">
          <template #default="{ row }">{{ (row.createTime || "").slice(0, 16) }}</template>
        </el-table-column>
        <el-table-column label="账号状态" width="130" fixed="right">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 1"
              :disabled="row.role === 'ADMIN'"
              active-text="正常"
              inactive-text="停用"
              inline-prompt
              @change="(value) => toggleStatus(row, value)"
            />
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <span class="muted">共 {{ total }} 位用户</span>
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
import { ElMessage, ElMessageBox } from "element-plus";
import { adminApi } from "../../api";
import { roleInfo } from "../../utils/dict";

const loading = ref(false);
const list = ref([]);
const total = ref(0);

const query = reactive({
  keyword: "",
  role: "",
  pageNum: 1,
  pageSize: 10,
});

async function load() {
  loading.value = true;
  try {
    const res = await adminApi.users({
      keyword: query.keyword || undefined,
      role: query.role || undefined,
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

async function toggleStatus(row, enabled) {
  const action = enabled ? "恢复" : "停用";
  await ElMessageBox.confirm(
    "确定" + action + "用户「" + (row.realName || row.username) + "」的账号吗？",
    action + "账号",
    {
      type: "warning",
    }
  );
  await adminApi.userStatus(row.id, enabled ? 1 : 0);
  ElMessage.success("账号已" + action);
  load();
}

onMounted(load);
</script>

<style scoped>
.user-page {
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

.user-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-cell img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid var(--line);
}

.user-cell p {
  margin: 0 0 3px;
  font-size: 13.5px;
}

.user-cell span {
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
