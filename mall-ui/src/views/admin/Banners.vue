<template>
  <div class="banner-page">
    <section class="card toolbar">
      <span class="muted">首页轮播按排序值升序展示，停用后不在商城出现</span>
      <div class="spacer"></div>
      <el-button type="primary" @click="openCreate">新增轮播</el-button>
    </section>

    <section class="card table-card">
      <el-table v-loading="loading" :data="list" empty-text="暂无轮播内容">
        <el-table-column label="图片" width="180">
          <template #default="{ row }">
            <img class="banner-img" :src="row.image || '/images/products/hero-v2.jpg'" alt="" />
          </template>
        </el-table-column>
        <el-table-column label="标题与文案" min-width="240">
          <template #default="{ row }">
            <p class="banner-title">{{ row.title }}</p>
            <span class="muted small">{{ row.subtitle }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="link" label="跳转链接" min-width="150">
          <template #default="{ row }">{{ row.link || "—" }}</template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" effect="plain" round>
              {{ row.status === 1 ? "展示中" : "已停用" }}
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑轮播' : '新增轮播'" width="520px">
      <el-form :model="form" label-width="84px">
        <el-form-item label="主标题" required>
          <el-input v-model="form.title" maxlength="24" show-word-limit />
        </el-form-item>
        <el-form-item label="副标题">
          <el-input v-model="form.subtitle" maxlength="40" show-word-limit />
        </el-form-item>
        <el-form-item label="图片地址">
          <el-input v-model="form.image" placeholder="/images/products/hero-v2.jpg" />
        </el-form-item>
        <el-form-item label="跳转链接">
          <el-input v-model="form.link" placeholder="#/products?categoryId=2" />
        </el-form-item>
        <div class="row">
          <el-form-item label="排序值">
            <el-input-number v-model="form.sort" :min="1" :max="99" controls-position="right" />
          </el-form-item>
          <el-form-item label="状态">
            <el-radio-group v-model="form.status">
              <el-radio :value="1">展示</el-radio>
              <el-radio :value="0">停用</el-radio>
            </el-radio-group>
          </el-form-item>
        </div>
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
  title: "",
  subtitle: "",
  image: "/images/products/hero-v2.jpg",
  link: "",
  sort: 1,
  status: 1,
});

async function load() {
  loading.value = true;
  try {
    const res = await adminApi.banners();
    list.value = res.data || [];
  } finally {
    loading.value = false;
  }
}

function resetForm(source) {
  form.id = source ? source.id : null;
  form.title = source ? source.title : "";
  form.subtitle = source ? source.subtitle : "";
  form.image = source ? source.image : "/images/products/hero-v2.jpg";
  form.link = source ? source.link : "";
  form.sort = source ? source.sort : 1;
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
  if (!form.title.trim()) {
    ElMessage.warning("请填写轮播主标题");
    return;
  }
  saving.value = true;
  try {
    const payload = {
      title: form.title.trim(),
      subtitle: form.subtitle,
      image: form.image,
      link: form.link,
      sort: form.sort,
      status: form.status,
    };
    if (form.id) {
      await adminApi.updateBanner(form.id, payload);
      ElMessage.success("轮播已更新");
    } else {
      await adminApi.createBanner(payload);
      ElMessage.success("轮播已新增");
    }
    dialogVisible.value = false;
    load();
  } finally {
    saving.value = false;
  }
}

async function remove(row) {
  await ElMessageBox.confirm("确定删除轮播「" + row.title + "」吗？", "删除轮播", {
    type: "warning",
  });
  await adminApi.removeBanner(row.id);
  ElMessage.success("轮播已删除");
  load();
}

onMounted(load);
</script>

<style scoped>
.banner-page {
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

.banner-img {
  width: 150px;
  height: 60px;
  border-radius: 8px;
  object-fit: cover;
  border: 1px solid var(--line);
}

.banner-title {
  margin: 0 0 4px;
  font-size: 13.5px;
}

.small {
  font-size: 12px;
}

.row {
  display: flex;
  gap: 16px;
}
</style>
