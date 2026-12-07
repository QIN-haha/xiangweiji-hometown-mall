<template>
  <div v-loading="loading" class="shop-page">
    <section v-if="shop" class="card head-card">
      <img
        :src="shop.logo || '/images/products/shop.jpg'"
        alt="店铺logo"
        @error="applyLogoFallback"
      />
      <div class="head-main">
        <div class="name-line">
          <h3>{{ shop.name }}</h3>
          <el-tag :type="shopStatus(shop.status).type" effect="plain" round>{{
            shopStatus(shop.status).label
          }}</el-tag>
        </div>
        <p>{{ shop.description || "还没有填写店铺简介" }}</p>
        <div class="meta">
          <span>{{ shop.province }}{{ shop.city }}</span>
          <span>评分 {{ shop.rating || "5.0" }}</span>
          <span>累计成交 {{ shop.salesCount || 0 }} 单</span>
          <span>入驻于 {{ (shop.createTime || "").slice(0, 10) }}</span>
        </div>
      </div>
    </section>

    <section v-if="shop" class="card form-card">
      <header class="form-head">
        <h3>店铺资料</h3>
        <p>修改后将即时生效，平台保留对违规信息下架的权利</p>
      </header>
      <el-form :model="form" label-width="96px" class="shop-form">
        <el-form-item label="店铺名称" required>
          <el-input v-model="form.name" maxlength="30" show-word-limit />
        </el-form-item>
        <el-form-item label="店铺简介">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            maxlength="120"
            show-word-limit
          />
        </el-form-item>
        <div class="grid">
          <el-form-item label="所在省份">
            <el-input v-model="form.province" placeholder="河南省" />
          </el-form-item>
          <el-form-item label="所在城市">
            <el-input v-model="form.city" placeholder="新乡市" />
          </el-form-item>
        </div>
        <el-form-item label="详细地址">
          <el-input v-model="form.address" placeholder="乡镇、园区或门牌号" />
        </el-form-item>
        <div class="grid">
          <el-form-item label="联系人" required>
            <el-input v-model="form.contactName" />
          </el-form-item>
          <el-form-item label="联系电话" required>
            <el-input v-model="form.contactPhone" maxlength="11" />
          </el-form-item>
        </div>
        <el-form-item label="营业执照">
          <el-input v-model="form.licenseNo" placeholder="统一社会信用代码" />
        </el-form-item>
        <div class="form-foot">
          <el-button type="primary" :loading="saving" @click="save">保存店铺资料</el-button>
        </div>
      </el-form>
    </section>

    <section v-if="!shop && !loading" class="card empty-card">
      <h3>还没有开通店铺</h3>
      <p>提交入驻资料并通过平台审核后，即可在商家工作台管理商品与订单。</p>
      <el-button type="primary" @click="$router.push('/apply')">前往提交入驻申请</el-button>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { merchantApi } from "../../api";
import { shopStatus } from "../../utils/dict";

const loading = ref(false);
const logoFallback = "/images/products/shop.jpg";

function applyLogoFallback(event) {
  const image = event.target;
  if (image.getAttribute("src") === logoFallback) return;
  image.src = logoFallback;
}
const saving = ref(false);
const shop = ref(null);

const form = reactive({
  name: "",
  description: "",
  province: "",
  city: "",
  address: "",
  contactName: "",
  contactPhone: "",
  licenseNo: "",
});

async function load() {
  loading.value = true;
  try {
    const res = await merchantApi.shop();
    shop.value = res.data;
    if (shop.value) {
      Object.keys(form).forEach((key) => {
        form[key] = shop.value[key] || "";
      });
    }
  } catch (error) {
    shop.value = null;
  } finally {
    loading.value = false;
  }
}

async function save() {
  if (!form.name.trim() || !form.contactName.trim() || !form.contactPhone.trim()) {
    ElMessage.warning("店铺名称、联系人与联系电话为必填项");
    return;
  }
  saving.value = true;
  try {
    const res = await merchantApi.updateShop({ ...form });
    shop.value = res.data;
    ElMessage.success("店铺资料已更新");
  } finally {
    saving.value = false;
  }
}

onMounted(load);
</script>

<style scoped>
.shop-page {
  display: flex;
  flex-direction: column;
  gap: 18px;
  max-width: 900px;
}

.head-card {
  display: flex;
  gap: 20px;
  padding: 22px 24px;
  align-items: center;
}

.head-card > img {
  width: 88px;
  height: 88px;
  border-radius: 16px;
  object-fit: cover;
  border: 1px solid var(--line);
}

.name-line {
  display: flex;
  align-items: center;
  gap: 12px;
}

.head-main p {
  margin: 8px 0 12px;
  font-size: 13px;
  color: var(--ink-soft);
  max-width: 620px;
}

.meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  font-size: 12.5px;
  color: var(--ink-soft);
}

.form-card {
  padding: 22px 26px 26px;
}

.form-head {
  padding-bottom: 14px;
  margin-bottom: 16px;
  border-bottom: 1px dashed var(--line);
}

.form-head h3 {
  font-size: 19px;
}

.form-head p {
  margin: 6px 0 0;
  font-size: 12.5px;
  color: var(--ink-soft);
}

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(min(100%, 280px), 1fr));
  column-gap: 24px;
}

@media (max-width: 760px) {
  .grid {
    grid-template-columns: minmax(0, 1fr);
  }
}

.form-foot {
  padding-top: 6px;
}

.empty-card {
  padding: 40px;
  text-align: center;
}

.empty-card p {
  color: var(--ink-soft);
  font-size: 13px;
  margin: 10px 0 18px;
}
</style>
