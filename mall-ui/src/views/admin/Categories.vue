<template>
  <div class="category-page">
    <section class="card toolbar">
      <span class="muted">分类用于商城导航与商品归类，排序值越小越靠前</span>
      <div class="spacer"></div>
      <el-button type="primary" @click="openCreate">新增分类</el-button>
    </section>

    <section class="card table-card">
      <el-table v-loading="loading" :data="list" empty-text="暂无分类">
        <el-table-column label="排序" width="80">
          <template #default="{ row }">{{ row.sort }}</template>
        </el-table-column>
        <el-table-column label="分类名称" min-width="180">
          <template #default="{ row }">
            <span class="cat-name">
              <el-icon><component :is="row.icon || 'Grid'" /></el-icon>
              {{ row.name }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="图标组件" width="140">
          <template #default="{ row }">{{ row.icon || "—" }}</template>
        </el-table-column>
        <el-table-column label="层级" width="100">
          <template #default="{ row }">{{ row.parentId ? "二级分类" : "一级分类" }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" effect="plain" round>
              {{ row.status === 1 ? "启用" : "停用" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑分类' : '新增分类'" width="420px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="分类名称" required>
          <el-input
            v-model="form.name"
            maxlength="12"
            show-word-limit
            placeholder="例如 山珍干货"
          />
        </el-form-item>
        <el-form-item label="图标组件">
          <el-input v-model="form.icon" placeholder="Element Plus 图标名，如 Sunny" />
        </el-form-item>
        <el-form-item label="排序值">
          <el-input-number
            v-model="form.sort"
            :min="1"
            :max="99"
            controls-position="right"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { adminApi } from "../../api";

const loading = ref(false);
const saving = ref(false);
const list = ref([]);
const dialogVisible = ref(false);

const form = reactive({
  id: null,
  parentId: 0,
  name: "",
  icon: "Grid",
  sort: 10,
  status: 1,
});

async function load() {
  loading.value = true;
  try {
    const res = await adminApi.categories();
    list.value = res.data || [];
  } finally {
    loading.value = false;
  }
}

function resetForm(source) {
  form.id = source ? source.id : null;
  form.parentId = source ? source.parentId : 0;
  form.name = source ? source.name : "";
  form.icon = source ? source.icon : "Grid";
  form.sort = source ? source.sort : 10;
  form.status = source ? source.status : 1;
}

function openCreate() {
  resetForm(null);
  dialogVisible.value = true;
}

function openEdit(row) {
  resetForm(row);
  dialogVisible.value = true;
}

async function save() {
  if (!form.name.trim()) {
    ElMessage.warning("请填写分类名称");
    return;
  }
  saving.value = true;
  try {
    const payload = {
      parentId: form.parentId || 0,
      name: form.name.trim(),
      icon: form.icon,
      sort: form.sort,
      status: form.status,
    };
    if (form.id) {
      await adminApi.updateCategory(form.id, payload);
      ElMessage.success("分类已更新");
    } else {
      await adminApi.createCategory(payload);
      ElMessage.success("分类已新增");
    }
    dialogVisible.value = false;
    load();
  } finally {
    saving.value = false;
  }
}

async function remove(row) {
  await ElMessageBox.confirm(
    "确定删除分类「" + row.name + "」吗？分类下存在商品时无法删除。",
    "删除分类",
    {
      type: "warning",
    }
  );
  await adminApi.removeCategory(row.id);
  ElMessage.success("分类已删除");
  load();
}

onMounted(load);
</script>

<style scoped>
.category-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.toolbar {
  padding: 16px 18px;
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
}

.spacer {
  flex: 1;
}

.table-card {
  padding: 8px 18px 18px;
}

.cat-name {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 13.5px;
}
</style>
