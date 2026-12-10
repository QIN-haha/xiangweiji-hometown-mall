<template>
  <div class="apply-page" v-loading="loading">
    <section class="apply-hero">
      <div class="hero-copy">
        <span class="eyebrow">MERCHANT ONBOARDING</span>
        <h1>把家乡的好东西，<br />放到更多人的餐桌上</h1>
        <p>
          乡味集面向县域合作社、家庭农场、老字号与非遗传人开放入驻。提交资料后由平台审核，通过即可开店、发布商品并处理订单。
        </p>
        <div class="hero-points">
          <span
            ><el-icon><CircleCheck /></el-icon>产地店铺认证</span
          >
          <span
            ><el-icon><CircleCheck /></el-icon>0 平台入驻费</span
          >
          <span
            ><el-icon><CircleCheck /></el-icon>订单与售后一体化</span
          >
        </div>
      </div>
      <div class="hero-image">
        <img src="/images/products/embroidered-fan.webp" alt="汴绣团扇" />
      </div>
    </section>

    <section v-if="shop && shop.status === 0" class="state-card card">
      <div class="state-icon waiting">
        <el-icon :size="28"><Clock /></el-icon>
      </div>
      <div class="state-main">
        <h2>入驻资料审核中</h2>
        <p>
          店铺「{{ shop.name }}」已于
          {{ shop.createTime }} 提交，平台将核验店铺名称、联系人与经营资质。审核通常在 1
          个工作日内完成。
        </p>
        <div class="state-meta">
          <span>经营地区：{{ shop.province }}{{ shop.city }}</span>
          <span>联系人：{{ shop.contactName }} {{ shop.contactPhone }}</span>
        </div>
      </div>
      <el-button @click="startEdit">修改资料</el-button>
    </section>

    <section v-else-if="shop && shop.status === 1" class="state-card card">
      <div class="state-icon success">
        <el-icon :size="28"><CircleCheck /></el-icon>
      </div>
      <div class="state-main">
        <h2>店铺已通过审核</h2>
        <p>「{{ shop.name }}」已正常营业，可以进入商家工作台发布商品、处理订单与查看经营数据。</p>
        <div class="state-meta">
          <span>累计订单：{{ shop.salesCount || 0 }}</span>
          <span>店铺评分：{{ Number(shop.rating || 5).toFixed(1) }}</span>
        </div>
      </div>
      <router-link to="/merchant"><el-button type="primary">进入商家后台</el-button></router-link>
    </section>

    <section v-else-if="shop && shop.status === 2" class="state-card card rejected">
      <div class="state-icon danger">
        <el-icon :size="28"><WarningFilled /></el-icon>
      </div>
      <div class="state-main">
        <h2>入驻申请未通过</h2>
        <p>驳回原因：{{ shop.rejectReason || "资料不完整，请补充经营信息后重新提交" }}</p>
      </div>
      <el-button type="primary" @click="startEdit">修改并重新提交</el-button>
    </section>

    <div v-if="showForm" class="apply-layout">
      <section class="card form-card">
        <div class="form-head">
          <div>
            <h2>{{ shop ? "修改店铺资料" : "填写入驻资料" }}</h2>
            <p>
              {{
                shop && shop.status === 2
                  ? "修改后将重新进入平台审核"
                  : "请填写真实信息，便于平台核验与买家联系"
              }}
            </p>
          </div>
          <el-tag v-if="shop" size="small" effect="plain" type="warning">资料修改</el-tag>
        </div>

        <el-form :model="form" label-position="top" class="apply-form">
          <el-form-item label="店铺名称" required>
            <el-input
              v-model="form.name"
              size="large"
              placeholder="例如：太行山珍馆"
              maxlength="30"
            />
          </el-form-item>
          <el-form-item label="店铺简介">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="3"
              maxlength="180"
              show-word-limit
              placeholder="介绍产地、主营品类与经营特色"
            />
          </el-form-item>
          <div class="form-row three">
            <el-form-item label="省" required>
              <el-input v-model="form.province" placeholder="河南省" />
            </el-form-item>
            <el-form-item label="市" required>
              <el-input v-model="form.city" placeholder="焦作市" />
            </el-form-item>
            <el-form-item label="经营地址">
              <el-input v-model="form.address" placeholder="县/镇/村或园区门牌" />
            </el-form-item>
          </div>
          <div class="form-row">
            <el-form-item label="联系人" required>
              <el-input v-model="form.contactName" placeholder="负责人姓名" />
            </el-form-item>
            <el-form-item label="联系电话" required>
              <el-input v-model="form.contactPhone" placeholder="11 位手机号" />
            </el-form-item>
          </div>
          <el-form-item label="营业执照编号">
            <el-input v-model="form.licenseNo" placeholder="统一社会信用代码，演示可留空" />
          </el-form-item>
          <div class="form-actions">
            <el-button size="large" @click="cancelEdit">{{ shop ? "返回" : "重置" }}</el-button>
            <el-button type="primary" size="large" :loading="submitting" @click="submit">
              {{ shop ? "保存并重新提交" : "提交入驻申请" }}
            </el-button>
          </div>
        </el-form>
      </section>

      <aside class="apply-side">
        <div class="card side-card">
          <h3>入驻流程</h3>
          <ol class="flow">
            <li>
              <span>01</span>
              <div>
                <strong>提交资料</strong>
                <p>填写店铺与联系人信息</p>
              </div>
            </li>
            <li>
              <span>02</span>
              <div>
                <strong>平台审核</strong>
                <p>核验资质与经营内容</p>
              </div>
            </li>
            <li>
              <span>03</span>
              <div>
                <strong>开店上架</strong>
                <p>发布商品，等待商品审核</p>
              </div>
            </li>
            <li>
              <span>04</span>
              <div>
                <strong>接单发货</strong>
                <p>处理订单与售后</p>
              </div>
            </li>
          </ol>
        </div>
        <div class="card side-card tip-card">
          <h3>入驻须知</h3>
          <p>
            店铺名称需与经营主体一致，商品须标注真实产地与规格。生鲜类商品需说明储存与发货时效。
          </p>
          <p>平台保留对虚假产地、侵权商品下架店铺的权利。</p>
        </div>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { CircleCheck, Clock, WarningFilled } from "@element-plus/icons-vue";
import { merchantApi } from "../api";
import { useUserStore } from "../store/user";

const userStore = useUserStore();

const loading = ref(false);
const submitting = ref(false);
const shop = ref(null);
const showForm = ref(false);

const form = reactive({
  name: "",
  description: "",
  province: "河南省",
  city: "",
  address: "",
  contactName: "",
  contactPhone: "",
  licenseNo: "",
});

function fillForm() {
  if (!shop.value) return;
  Object.keys(form).forEach((key) => {
    form[key] = shop.value[key] || (key === "province" ? "河南省" : "");
  });
}

async function load() {
  loading.value = true;
  try {
    const res = await merchantApi.shop();
    shop.value = res.data || null;
    if (!shop.value) {
      form.contactName = userStore.profile?.realName || "";
      form.contactPhone = userStore.profile?.phone || "";
      showForm.value = true;
    } else if (shop.value.status === 2) {
      fillForm();
      showForm.value = true;
    }
    if (shop.value && shop.value.status === 1) {
      await userStore.loadProfile();
    }
  } finally {
    loading.value = false;
  }
}

function startEdit() {
  fillForm();
  showForm.value = true;
  window.scrollTo({ top: 320, behavior: "smooth" });
}

function cancelEdit() {
  if (shop.value) {
    showForm.value = false;
  } else {
    Object.assign(form, {
      name: "",
      description: "",
      province: "河南省",
      city: "",
      address: "",
      contactName: userStore.profile?.realName || "",
      contactPhone: userStore.profile?.phone || "",
      licenseNo: "",
    });
  }
}

async function submit() {
  if (!form.name || !form.contactName || !form.contactPhone) {
    ElMessage.warning("请填写店铺名称、联系人和联系电话");
    return;
  }
  submitting.value = true;
  try {
    if (shop.value) {
      const res = await merchantApi.updateShop(form);
      shop.value = res.data;
      ElMessage.success("资料已提交，等待平台审核");
      showForm.value = false;
      await userStore.loadProfile();
    } else {
      const res = await merchantApi.apply(form);
      shop.value = res.data;
      ElMessage.success("入驻申请已提交");
      showForm.value = false;
    }
  } finally {
    submitting.value = false;
  }
}

onMounted(load);
</script>

<style scoped>
.apply-page {
  max-width: 1180px;
  margin: 0 auto;
  padding: 26px var(--gutter) 80px;
}

/* ---------- 头图 ---------- */
.apply-hero {
  position: relative;
  display: grid;
  grid-template-columns: 1.15fr 0.85fr;
  border-radius: 24px;
  overflow: hidden;
  background: linear-gradient(120deg, #2f4236 0%, #3f5a46 55%, #5a7460 100%);
  color: #f7f2e5;
  box-shadow: 0 22px 48px rgba(45, 61, 47, 0.24);
}

.apply-hero::before {
  content: "";
  position: absolute;
  inset: 0;
  pointer-events: none;
  background: radial-gradient(circle at 18% 20%, rgba(222, 166, 93, 0.2), transparent 44%);
}

.hero-copy {
  position: relative;
  z-index: 1;
  padding: 48px 48px 46px;
}

.eyebrow {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  font-size: 11px;
  letter-spacing: 0.32em;
  color: #e2cfa6;
}

.eyebrow::before {
  content: "";
  width: 26px;
  height: 1px;
  background: #e2cfa6;
}

.hero-copy h1 {
  font-size: 34px;
  line-height: 1.5;
  margin: 18px 0 16px;
  letter-spacing: 0.04em;
  color: #fffaf0;
}

.hero-copy p {
  margin: 0 0 24px;
  font-size: 13.5px;
  line-height: 1.95;
  color: rgba(247, 242, 229, 0.8);
  max-width: 520px;
}

.hero-points {
  display: flex;
  flex-wrap: wrap;
  gap: 10px 12px;
  font-size: 12.5px;
  color: rgba(247, 242, 229, 0.9);
}

.hero-points span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 5px 13px;
  border: 1px solid rgba(247, 242, 229, 0.28);
  border-radius: var(--radius-pill);
  background: rgba(247, 242, 229, 0.06);
}

.hero-points .el-icon {
  color: #e2cfa6;
}

.hero-image {
  position: relative;
  min-height: 320px;
  overflow: hidden;
}

.hero-image::after {
  content: "";
  position: absolute;
  inset: 0;
  pointer-events: none;
  background:
    linear-gradient(90deg, #3a5443 0%, rgba(58, 84, 67, 0.55) 26%, rgba(58, 84, 67, 0) 62%),
    linear-gradient(0deg, rgba(47, 66, 54, 0.35) 0%, rgba(47, 66, 54, 0) 42%);
}

.hero-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  filter: saturate(0.94) contrast(1.02) brightness(0.96);
  transition: transform 1.2s var(--ease-out);
}

.apply-hero:hover .hero-image img {
  transform: scale(1.05);
}

/* ---------- 状态卡 ---------- */
.state-card {
  margin-top: 24px;
  padding: 28px 32px;
  display: flex;
  align-items: center;
  gap: 22px;
}

.state-card.rejected {
  border-color: #e8c3bd;
  background: linear-gradient(120deg, var(--surface) 0%, #fdf3f1 100%);
}

.state-icon {
  width: 62px;
  height: 62px;
  border-radius: 18px;
  display: grid;
  place-items: center;
  flex-shrink: 0;
}

.state-icon.waiting {
  background: var(--ochre-soft);
  color: var(--ochre);
}

.state-icon.success {
  background: var(--green-soft);
  color: var(--green);
}

.state-icon.danger {
  background: #f9e6e2;
  color: var(--wine);
}

.state-main {
  flex: 1;
  min-width: 0;
}

.state-main h2 {
  font-size: 21px;
  margin-bottom: 8px;
}

.state-main p {
  margin: 0 0 10px;
  font-size: 13px;
  line-height: 1.85;
  color: var(--ink-soft);
}

.state-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 22px;
  font-size: 12px;
  color: var(--ink-faint);
}

/* ---------- 表单区 ---------- */
.apply-layout {
  display: grid;
  grid-template-columns: 1fr 312px;
  gap: 24px;
  margin-top: 26px;
  align-items: start;
}

.form-card {
  padding: 30px 32px;
}

.form-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--line-soft);
  margin-bottom: 22px;
}

.form-head h2 {
  position: relative;
  font-size: 22px;
  padding-left: 15px;
}

.form-head h2::before {
  content: "";
  position: absolute;
  left: 0;
  top: 5px;
  bottom: 4px;
  width: 4px;
  border-radius: 3px;
  background: linear-gradient(180deg, var(--wine), var(--ochre));
}

.form-head p {
  margin: 9px 0 0;
  padding-left: 15px;
  font-size: 12.5px;
  color: var(--ink-soft);
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.form-row.three {
  grid-template-columns: 0.8fr 0.8fr 1.4fr;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  border-top: 1px dashed var(--line);
  padding-top: 22px;
  margin-top: 8px;
}

.form-actions :deep(.el-button) {
  min-width: 128px;
  letter-spacing: 0.08em;
}

/* ---------- 侧栏 ---------- */
.apply-side {
  display: flex;
  flex-direction: column;
  gap: 18px;
  position: sticky;
  top: var(--sticky-offset);
}

.side-card {
  padding: 24px;
}

.side-card h3 {
  position: relative;
  font-size: 17px;
  padding-bottom: 14px;
  padding-left: 13px;
  border-bottom: 1px solid var(--line-soft);
  margin-bottom: 16px;
}

.side-card h3::before {
  content: "";
  position: absolute;
  left: 0;
  top: 4px;
  bottom: 14px;
  width: 3px;
  border-radius: 2px;
  background: linear-gradient(180deg, var(--wine), var(--ochre));
}

.flow {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.flow li {
  position: relative;
  display: flex;
  gap: 14px;
  padding: 10px 12px;
  border-radius: 12px;
  transition: background-color var(--dur-fast) ease;
}

.flow li:hover {
  background: var(--surface-2);
}

.flow li:not(:last-child)::after {
  content: "";
  position: absolute;
  left: 24px;
  top: 38px;
  bottom: -6px;
  width: 1px;
  background: var(--line);
}

.flow li > span {
  flex-shrink: 0;
  width: 26px;
  height: 26px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  background: var(--ochre-soft);
  border: 1px solid rgba(192, 138, 62, 0.28);
  color: var(--ochre-dark);
  font-family: var(--serif);
  font-size: 12px;
  font-weight: 700;
}

.flow strong {
  display: block;
  font-size: 13.5px;
}

.flow p {
  margin: 4px 0 0;
  font-size: 11.5px;
  color: var(--ink-soft);
}

.tip-card {
  background: linear-gradient(150deg, var(--surface) 0%, var(--ochre-soft) 100%);
}

.tip-card p {
  margin: 0 0 10px;
  font-size: 12px;
  line-height: 1.9;
  color: var(--ink-2);
}

.tip-card p:last-child {
  margin-bottom: 0;
}

/* ---------- 响应式 ---------- */
@media (max-width: 980px) {
  .apply-hero {
    grid-template-columns: 1fr;
  }

  .hero-image {
    display: none;
  }

  .hero-copy {
    padding: 34px 26px;
  }

  .hero-copy h1 {
    font-size: 27px;
  }

  .apply-layout {
    grid-template-columns: 1fr;
  }

  .apply-side {
    position: static;
  }

  .form-row,
  .form-row.three {
    grid-template-columns: 1fr;
    gap: 0;
  }

  .state-card {
    flex-direction: column;
    align-items: flex-start;
    padding: 22px 20px;
  }

  .form-card {
    padding: 22px 18px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .hero-image img,
  .flow li {
    transition: none;
  }

  .apply-hero:hover .hero-image img {
    transform: none;
  }
}
</style>
