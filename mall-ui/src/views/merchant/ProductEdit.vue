<template>
  <div v-loading="loading" class="edit-page">
    <section class="card form-card">
      <header class="form-head">
        <div>
          <h3>{{ isEdit ? "编辑商品" : "发布家乡好物" }}</h3>
          <p>商品提交后进入平台审核，审核通过即可在商城上架销售</p>
        </div>
        <el-tag
          v-if="isEdit && status !== null"
          :type="productStatus(status).type"
          effect="plain"
          round
        >
          {{ productStatus(status).label }}
        </el-tag>
      </header>

      <el-form :model="form" label-width="96px" class="edit-form">
        <div class="grid">
          <el-form-item label="商品名称" required>
            <el-input
              v-model="form.name"
              maxlength="60"
              show-word-limit
              placeholder="例如 温县铁棍山药"
            />
          </el-form-item>
          <el-form-item label="一句话卖点">
            <el-input
              v-model="form.subtitle"
              maxlength="40"
              show-word-limit
              placeholder="例如 垆土地现挖，粉糯拉丝"
            />
          </el-form-item>
          <el-form-item label="所属分类" required>
            <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
              <el-option
                v-for="item in categories"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="产地">
            <el-input v-model="form.origin" placeholder="例如 河南温县" />
          </el-form-item>
          <el-form-item label="售价" required>
            <el-input-number
              v-model="form.price"
              :min="0.01"
              :precision="2"
              :step="1"
              controls-position="right"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="划线价">
            <el-input-number
              v-model="form.originalPrice"
              :min="0"
              :precision="2"
              :step="1"
              controls-position="right"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="库存" required>
            <el-input-number
              v-model="form.stock"
              :min="0"
              :step="10"
              controls-position="right"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="计量单位">
            <el-input v-model="form.unit" placeholder="份 / 盒 / 斤" />
          </el-form-item>
          <el-form-item label="规格">
            <el-input v-model="form.spec" placeholder="例如 2.5kg 礼盒" />
          </el-form-item>
          <el-form-item label="营销标签">
            <el-checkbox v-model="form.isHot" :true-value="1" :false-value="0"
              >首页热销</el-checkbox
            >
            <el-checkbox v-model="form.isNew" :true-value="1" :false-value="0"
              >新品推荐</el-checkbox
            >
          </el-form-item>
        </div>

        <el-form-item label="主图地址">
          <el-input
            v-model="form.mainImage"
            placeholder="/images/products/xxx.jpg 或完整图片链接"
          />
        </el-form-item>

        <div class="image-picker">
          <img :src="form.mainImage || '/images/product-placeholder.svg'" alt="主图预览" />
          <div>
            <p>主图预览</p>
            <span>可从下方示例图中选择，也可以填写自己的图床地址</span>
            <div class="thumb-list">
              <img
                v-for="img in sampleImages"
                :key="img"
                :src="img"
                alt=""
                :class="{ active: form.mainImage === img }"
                @click="form.mainImage = img"
              />
            </div>
          </div>
        </div>

        <el-form-item label="商品详情">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="5"
            maxlength="500"
            show-word-limit
            placeholder="介绍原料、工艺、口感与食用方式，让买家更了解家乡味道"
          />
        </el-form-item>

        <div class="form-foot">
          <el-button @click="router.push('/merchant/products')">取消</el-button>
          <el-button type="primary" :loading="saving" @click="submit">
            {{ isEdit ? "保存修改" : "提交审核" }}
          </el-button>
        </div>
      </el-form>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { merchantApi, productApi } from "../../api";
import { productStatus } from "../../utils/dict";

const route = useRoute();
const router = useRouter();

const loading = ref(false);
const saving = ref(false);
const categories = ref([]);
const status = ref(null);

const productId = computed(() => (route.params.id ? Number(route.params.id) : null));
const isEdit = computed(() => Boolean(productId.value));

const sampleImages = [
  "/images/products/rice.jpg",
  "/images/products/green-tea.jpg",
  "/images/products/mushroom.jpg",
  "/images/products/peanut-cake.jpg",
  "/images/products/wildflower-honey.jpg",
  "/images/products/embroidered-fan.jpg",
];

const form = reactive({
  categoryId: null,
  name: "",
  subtitle: "",
  mainImage: "/images/products/rice.jpg",
  detailImages: "",
  price: 39.9,
  originalPrice: 49.9,
  stock: 100,
  unit: "份",
  origin: "",
  spec: "",
  description: "",
  isHot: 0,
  isNew: 1,
});

async function load() {
  const res = await merchantApi.categories();
  categories.value = res.data || [];
  if (!isEdit.value) {
    return;
  }
  loading.value = true;
  try {
    const detail = await productApi.detail(productId.value);
    const product = detail.data;
    status.value = product.status;
    Object.keys(form).forEach((key) => {
      if (product[key] !== undefined && product[key] !== null) {
        form[key] = product[key];
      }
    });
  } finally {
    loading.value = false;
  }
}

async function submit() {
  if (!form.name.trim()) {
    ElMessage.warning("请填写商品名称");
    return;
  }
  if (!form.categoryId) {
    ElMessage.warning("请选择商品分类");
    return;
  }
  saving.value = true;
  try {
    if (isEdit.value) {
      await merchantApi.updateProduct(productId.value, { ...form, id: productId.value });
      ElMessage.success("商品已更新");
    } else {
      await merchantApi.createProduct({ ...form });
      ElMessage.success("商品已提交审核");
    }
    router.push("/merchant/products");
  } finally {
    saving.value = false;
  }
}

onMounted(load);
</script>

<style scoped>
.form-card {
  padding: 24px 26px 28px;
  max-width: 980px;
}

.form-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding-bottom: 16px;
  margin-bottom: 18px;
  border-bottom: 1px dashed var(--line);
}

.form-head h3 {
  font-size: 20px;
}

.form-head p {
  margin: 8px 0 0;
  font-size: 13px;
  color: var(--ink-soft);
}

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(min(100%, 330px), 1fr));
  column-gap: 28px;
}

.image-picker {
  display: flex;
  gap: 18px;
  padding: 4px 0 18px 96px;
}

.image-picker > img {
  width: 150px;
  height: 150px;
  border-radius: 12px;
  object-fit: cover;
  border: 1px solid var(--line);
}

.image-picker p {
  margin: 0 0 6px;
  font-size: 13.5px;
  color: var(--ink);
}

.image-picker span {
  font-size: 12px;
  color: var(--ink-soft);
}

.thumb-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
}

.thumb-list img {
  width: 52px;
  height: 52px;
  border-radius: 8px;
  object-fit: cover;
  cursor: pointer;
  border: 2px solid transparent;
}

.thumb-list img.active {
  border-color: var(--wine);
}

.form-foot {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 10px;
  border-top: 1px dashed var(--line);
}

@media (max-width: 760px) {
  .grid {
    grid-template-columns: minmax(0, 1fr);
  }

  .image-picker {
    padding-left: 0;
  }
}
</style>
