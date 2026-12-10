<template>
  <div class="page user-page">
    <section class="user-banner">
      <img
        :src="userStore.profile?.avatar || '/images/avatar/default.svg'"
        alt=""
        @error="applyAvatarFallback"
      />
      <div class="banner-main">
        <h1>{{ userStore.profile?.realName || userStore.profile?.username }}</h1>
        <p>
          {{ userStore.profile?.nickname || "乡味集会员" }} ·
          {{ userStore.profile?.phone || "未绑定手机号" }}
        </p>
        <div class="banner-tags">
          <span>{{ roleInfo(userStore.profile?.role).label }}</span>
          <span>注册于 {{ formatDate(userStore.profile?.createTime) }}</span>
        </div>
      </div>
      <div class="banner-stats">
        <div>
          <strong>{{ orderTotal }}</strong><span>全部订单</span>
        </div>
        <div>
          <strong>{{ addressCount }}</strong><span>收货地址</span>
        </div>
        <div>
          <strong>{{ favorites.length }}</strong><span>收藏商品</span>
        </div>
      </div>
    </section>

    <el-tabs v-model="tab" class="user-tabs" @tab-change="onTabChange">
      <el-tab-pane label="个人资料" name="profile">
        <div class="profile-grid">
          <section class="card panel">
            <h3>基本资料</h3>
            <el-form :model="profileForm" label-width="86px">
              <el-form-item label="用户名">
                <el-input :model-value="userStore.profile?.username" disabled />
              </el-form-item>
              <el-form-item label="真实姓名">
                <el-input v-model="profileForm.realName" placeholder="收货与评价时展示" />
              </el-form-item>
              <el-form-item label="昵称">
                <el-input v-model="profileForm.nickname" placeholder="选填" />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="profileForm.phone" placeholder="11 位手机号" />
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="profileForm.email" placeholder="选填" />
              </el-form-item>
              <el-form-item label="头像地址">
                <el-input v-model="profileForm.avatar" placeholder="例如 /images/avatar/u1.svg" />
              </el-form-item>
              <el-button type="primary" :loading="savingProfile" @click="saveProfile"
                >保存资料</el-button
              >
            </el-form>
          </section>

          <section class="card panel">
            <h3>修改密码</h3>
            <el-form :model="passwordForm" label-width="86px">
              <el-form-item label="原密码">
                <el-input v-model="passwordForm.oldPassword" type="password" show-password />
              </el-form-item>
              <el-form-item label="新密码">
                <el-input
                  v-model="passwordForm.newPassword"
                  type="password"
                  show-password
                  placeholder="6-20 位"
                />
              </el-form-item>
              <el-form-item label="确认密码">
                <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
              </el-form-item>
              <el-button type="primary" :loading="savingPassword" @click="savePassword"
                >更新密码</el-button
              >
            </el-form>
            <div class="security-note">
              <el-icon><Lock /></el-icon>
              <p>演示账号密码均为 123456，首次登录后系统会自动将明文密码升级为 BCrypt 加密存储。</p>
            </div>
          </section>

          <section class="card panel wide">
            <h3>我的评价</h3>
            <div v-if="reviews.length" class="my-review-list">
              <div v-for="item in reviews" :key="item.id" class="my-review">
                <div class="review-top">
                  <el-rate :model-value="item.rating" disabled size="small" />
                  <span>{{ item.createTime }}</span>
                </div>
                <p>{{ item.content }}</p>
                <div v-if="item.reply" class="reply">商家回复：{{ item.reply }}</div>
              </div>
            </div>
            <el-empty v-else :image-size="64" description="还没有发表过评价" />
          </section>
        </div>
      </el-tab-pane>

      <el-tab-pane label="我的订单" name="orders">
        <div class="order-toolbar">
          <el-radio-group v-model="orderStatusFilter" @change="loadOrders">
            <el-radio-button value="">全部</el-radio-button>
            <el-radio-button value="0">待付款</el-radio-button>
            <el-radio-button value="1">待发货</el-radio-button>
            <el-radio-button value="2">待收货</el-radio-button>
            <el-radio-button value="3">已完成</el-radio-button>
            <el-radio-button value="5">退款中</el-radio-button>
          </el-radio-group>
          <span class="muted">共 {{ orderTotal }} 笔订单</span>
        </div>

        <div v-loading="orderLoading" class="order-list">
          <article v-for="order in orders" :key="order.id" class="order-card card">
            <header class="order-head">
              <div class="order-no">
                <span>{{ order.createTime }}</span>
                <strong>订单号 {{ order.orderNo }}</strong>
              </div>
              <el-tag :type="orderStatus(order.status).type" effect="plain" round>{{
                orderStatus(order.status).label
              }}</el-tag>
            </header>
            <div class="order-shop">
              <el-icon><Shop /></el-icon>
              <span>{{ order.shopName }}</span>
            </div>
            <div class="order-items">
              <div
                v-for="item in order.items"
                :key="item.id"
                class="order-item"
                @click="goProduct(item.productId)"
              >
                <img
                  :src="item.productImage || '/images/product-placeholder.svg'"
                  alt=""
                  loading="lazy"
                  @error="applyImageFallback"
                />
                <div class="item-text">
                  <p>{{ item.productName }}</p>
                  <span>¥{{ money(item.price) }} × {{ item.quantity }}</span>
                </div>
                <el-button
                  v-if="order.status === 3 && item.reviewed === 0"
                  link
                  type="primary"
                  @click.stop="openReview(order, item)"
                  >评价</el-button
                >
              </div>
            </div>
            <footer class="order-foot">
              <div class="order-total">
                实付 <em>¥{{ money(order.payAmount) }}</em>
                <span>（含运费 ¥{{ money(order.freight) }}）</span>
              </div>
              <div class="order-actions">
                <el-button size="small" @click="goOrder(order.id)">订单详情</el-button>
                <el-button
                  v-if="order.status === 0"
                  size="small"
                  type="primary"
                  @click="payOrder(order)"
                  >去支付</el-button
                >
                <el-button v-if="order.status === 0" size="small" @click="cancelOrder(order)"
                  >取消订单</el-button
                >
                <el-button
                  v-if="order.status === 2"
                  size="small"
                  type="success"
                  @click="confirmOrder(order)"
                  >确认收货</el-button
                >
                <el-button
                  v-if="[1, 2, 3].includes(order.status)"
                  size="small"
                  @click="refundOrder(order)"
                  >申请退款</el-button
                >
              </div>
            </footer>
          </article>
          <el-empty v-if="!orderLoading && !orders.length" description="这里还没有订单" />
          <div v-if="orderTotal > orderPageSize" class="pager">
            <el-pagination
              background
              layout="prev, pager, next"
              :total="orderTotal"
              :page-size="orderPageSize"
              :current-page="orderPage"
              @current-change="changeOrderPage"
            />
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="收货地址" name="address">
        <div class="address-head">
          <span class="muted">最多保存多个常用地址，下单时可切换</span>
          <el-button type="primary" :icon="Plus" @click="openAddress()">新增地址</el-button>
        </div>
        <div v-if="addresses.length" class="address-grid">
          <div v-for="addr in addresses" :key="addr.id" class="address-card card">
            <div class="addr-top">
              <strong>{{ addr.receiverName }}</strong>
              <span>{{ addr.phone }}</span>
              <el-tag v-if="addr.isDefault === 1" size="small" effect="plain">默认</el-tag>
            </div>
            <p>{{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.detail }}</p>
            <div class="addr-actions">
              <el-button link type="primary" @click="openAddress(addr)">编辑</el-button>
              <el-button link type="danger" @click="removeAddress(addr)">删除</el-button>
            </div>
          </div>
        </div>
        <el-empty v-else description="还没有收货地址" />
      </el-tab-pane>

      <el-tab-pane label="我的收藏" name="favorites">
        <div v-if="favorites.length" class="grid">
          <ProductCard v-for="item in favorites" :key="item.id" :product="item" />
        </div>
        <el-empty v-else description="还没有收藏，看到喜欢的就点个星标" />
      </el-tab-pane>
    </el-tabs>

    <el-dialog
      v-model="addressDialog"
      :title="addressEditingId ? '编辑收货地址' : '新增收货地址'"
      width="520px"
    >
      <el-form :model="addressForm" label-width="82px">
        <el-form-item label="收货人">
          <el-input v-model="addressForm.receiverName" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="addressForm.phone" placeholder="11 位手机号" />
        </el-form-item>
        <el-form-item label="所在地区">
          <div class="region-row">
            <el-input v-model="addressForm.province" placeholder="省" />
            <el-input v-model="addressForm.city" placeholder="市" />
            <el-input v-model="addressForm.district" placeholder="区/县" />
          </div>
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="addressForm.detail" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="addressForm.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addressDialog = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reviewDialog" title="发表商品评价" width="480px">
      <div class="review-product">
        <img
          :src="reviewForm.productImage || '/images/product-placeholder.svg'"
          alt=""
          loading="lazy"
          @error="applyImageFallback"
        />
        <span>{{ reviewForm.productName }}</span>
      </div>
      <el-form label-position="top">
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.rating" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input
            v-model="reviewForm.content"
            type="textarea"
            :rows="4"
            maxlength="200"
            show-word-limit
            placeholder="说说这件特产的口味、包装与物流体验"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import { Lock, Plus, Shop } from "@element-plus/icons-vue";
import ProductCard from "../components/ProductCard.vue";
import { addressApi, authApi, favoriteApi, orderApi, reviewApi } from "../api";
import { useUserStore } from "../store/user";
import { orderStatus, roleInfo } from "../utils/dict";

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();

const tab = ref(route.query.tab || "profile");
const savingProfile = ref(false);
const savingPassword = ref(false);

const profileForm = reactive({ realName: "", nickname: "", phone: "", email: "", avatar: "" });
const passwordForm = reactive({ oldPassword: "", newPassword: "", confirmPassword: "" });

const orders = ref([]);
const orderTotal = ref(0);
const orderPage = ref(1);
const orderPageSize = 5;
const orderStatusFilter = ref("");
const orderLoading = ref(false);

const addresses = ref([]);
const favorites = ref([]);
const reviews = ref([]);

const addressDialog = ref(false);
const addressEditingId = ref(null);
const addressForm = reactive({
  receiverName: "",
  phone: "",
  province: "河南省",
  city: "",
  district: "",
  detail: "",
  isDefault: 1,
});

const reviewDialog = ref(false);
const reviewForm = reactive({
  orderId: null,
  productId: null,
  productName: "",
  productImage: "",
  rating: 5,
  content: "",
});

function money(value) {
  return Number(value || 0).toFixed(2);
}

function applyImageFallback(event) {
  const image = event.target;
  const fallback = "/images/product-placeholder.svg";
  if (image.getAttribute("src") === fallback) return;
  image.src = fallback;
}

function applyAvatarFallback(event) {
  const image = event.target;
  const fallback = "/images/avatar/default.svg";
  if (image.getAttribute("src") === fallback) return;
  image.src = fallback;
}

function formatDate(value) {
  return value ? String(value).slice(0, 10) : "—";
}

function fillProfile() {
  const profile = userStore.profile || {};
  profileForm.realName = profile.realName || "";
  profileForm.nickname = profile.nickname || "";
  profileForm.phone = profile.phone || "";
  profileForm.email = profile.email || "";
  profileForm.avatar = profile.avatar || "";
}

async function saveProfile() {
  savingProfile.value = true;
  try {
    await authApi.updateProfile(profileForm);
    await userStore.loadProfile();
    ElMessage.success("个人资料已更新");
  } finally {
    savingProfile.value = false;
  }
}

async function savePassword() {
  if (!passwordForm.oldPassword || !passwordForm.newPassword) {
    ElMessage.warning("请填写原密码与新密码");
    return;
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.warning("两次输入的新密码不一致");
    return;
  }
  savingPassword.value = true;
  try {
    await authApi.changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword,
    });
    ElMessage.success("密码已修改，请重新登录");
    userStore.logout();
    router.push("/login");
  } finally {
    savingPassword.value = false;
  }
}

async function loadOrders() {
  orderLoading.value = true;
  try {
    const params = { pageNum: orderPage.value, pageSize: orderPageSize };
    if (orderStatusFilter.value !== "") params.status = orderStatusFilter.value;
    const res = await orderApi.page(params);
    orders.value = res.data.records || [];
    orderTotal.value = res.data.total || 0;
  } finally {
    orderLoading.value = false;
  }
}

function changeOrderPage(page) {
  orderPage.value = page;
  loadOrders();
}

async function loadAddresses() {
  const res = await addressApi.list();
  addresses.value = res.data || [];
}

async function loadFavorites() {
  const res = await favoriteApi.list();
  favorites.value = res.data || [];
}

async function loadReviews() {
  const res = await reviewApi.my({ pageNum: 1, pageSize: 5 });
  reviews.value = res.data.records || [];
}

function onTabChange(name) {
  router.replace({ path: "/user", query: { tab: name } });
  if (name === "orders") loadOrders();
  if (name === "address") loadAddresses();
  if (name === "favorites") loadFavorites();
  if (name === "profile") loadReviews();
}

function goOrder(id) {
  router.push("/order/" + id);
}

function goProduct(id) {
  router.push("/product/" + id);
}

async function payOrder(order) {
  try {
    await ElMessageBox.confirm(
      "需支付 ¥" + money(order.payAmount) + "，确认使用演示支付完成付款？",
      "确认支付",
      { type: "warning" }
    );
    await orderApi.pay(order.id);
    ElMessage.success("支付成功");
    loadOrders();
  } catch (e) {}
}

async function cancelOrder(order) {
  try {
    await ElMessageBox.confirm("取消后库存将退回，确认取消这笔订单？", "取消订单", {
      type: "warning",
    });
    await orderApi.cancel(order.id);
    ElMessage.success("订单已取消");
    loadOrders();
  } catch (e) {}
}

async function confirmOrder(order) {
  try {
    await ElMessageBox.confirm("确认已经收到商品？确认后订单完成，可发表评价。", "确认收货", {
      type: "warning",
    });
    await orderApi.confirm(order.id);
    ElMessage.success("已确认收货");
    loadOrders();
  } catch (e) {}
}

async function refundOrder(order) {
  try {
    await ElMessageBox.confirm("提交退款申请后由商家处理，确认提交？", "申请退款", {
      type: "warning",
    });
    await orderApi.refund(order.id);
    ElMessage.success("退款申请已提交");
    loadOrders();
  } catch (e) {}
}

function openAddress(addr) {
  addressEditingId.value = addr ? addr.id : null;
  Object.assign(addressForm, {
    receiverName: addr?.receiverName || "",
    phone: addr?.phone || "",
    province: addr?.province || "河南省",
    city: addr?.city || "",
    district: addr?.district || "",
    detail: addr?.detail || "",
    isDefault: addr?.isDefault ?? 1,
  });
  addressDialog.value = true;
}

async function saveAddress() {
  if (!addressForm.receiverName || !addressForm.phone || !addressForm.city || !addressForm.detail) {
    ElMessage.warning("请填写完整的收货信息");
    return;
  }
  if (addressEditingId.value) {
    await addressApi.update(addressEditingId.value, addressForm);
  } else {
    await addressApi.save(addressForm);
  }
  ElMessage.success("地址已保存");
  addressDialog.value = false;
  loadAddresses();
}

async function removeAddress(addr) {
  try {
    await ElMessageBox.confirm("确认删除「" + addr.receiverName + "」的收货地址？", "删除地址", {
      type: "warning",
    });
    await addressApi.remove(addr.id);
    ElMessage.success("地址已删除");
    loadAddresses();
  } catch (e) {}
}

function openReview(order, item) {
  reviewForm.orderId = order.id;
  reviewForm.productId = item.productId;
  reviewForm.productName = item.productName;
  reviewForm.productImage = item.productImage;
  reviewForm.rating = 5;
  reviewForm.content = "";
  reviewDialog.value = true;
}

async function submitReview() {
  if (!reviewForm.content.trim()) {
    ElMessage.warning("请填写评价内容");
    return;
  }
  await reviewApi.create({
    orderId: reviewForm.orderId,
    productId: reviewForm.productId,
    rating: reviewForm.rating,
    content: reviewForm.content,
  });
  ElMessage.success("评价已提交");
  reviewDialog.value = false;
  loadOrders();
  loadReviews();
}

watch(
  () => route.query.tab,
  (value) => {
    if (value && value !== tab.value) tab.value = value;
  }
);

onMounted(async () => {
  if (!userStore.profile) await userStore.loadProfile();
  fillProfile();
  await Promise.all([loadOrders(), loadAddresses(), loadFavorites(), loadReviews()]);
});
</script>

<style scoped>
.user-page {
  padding-top: 24px;
}

/* ---------- 用户横幅 ---------- */
.user-banner {
  position: relative;
  display: flex;
  align-items: center;
  gap: 26px;
  padding: 30px 36px;
  border-radius: 22px;
  background: linear-gradient(120deg, #5f211f 0%, #7c2d2a 52%, #9a4b3f 100%);
  color: #fbf4e6;
  box-shadow: 0 20px 44px rgba(97, 34, 30, 0.26);
  overflow: hidden;
}

.user-banner::before {
  content: "";
  position: absolute;
  inset: 0;
  pointer-events: none;
  background: radial-gradient(circle at 84% 16%, rgba(240, 217, 168, 0.24), transparent 44%);
}

.user-banner::after {
  content: "";
  position: absolute;
  inset: 0;
  pointer-events: none;
  opacity: 0.12;
  background-image: radial-gradient(rgba(255, 245, 224, 0.6) 0.55px, transparent 0.8px);
  background-size: 18px 18px;
}

.user-banner > * {
  position: relative;
  z-index: 1;
}

.user-banner > img {
  width: 86px;
  height: 86px;
  border-radius: 50%;
  border: 2px solid rgba(251, 244, 230, 0.55);
  object-fit: cover;
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.24);
  flex-shrink: 0;
}

.banner-main {
  flex: 1;
  min-width: 0;
}

.banner-main h1 {
  font-size: 28px;
  letter-spacing: 0.06em;
  color: #fffaf0;
}

.banner-main p {
  margin: 9px 0 12px;
  font-size: 13px;
  color: rgba(251, 244, 230, 0.8);
}

.banner-tags {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.banner-tags span {
  font-size: 11.5px;
  border: 1px solid rgba(251, 244, 230, 0.35);
  border-radius: var(--radius-pill);
  padding: 3px 11px;
  background: rgba(251, 244, 230, 0.08);
}

.banner-stats {
  display: flex;
  gap: 34px;
  padding-left: 30px;
  border-left: 1px solid rgba(255, 255, 255, 0.2);
  flex-shrink: 0;
}

.banner-stats div {
  text-align: center;
}

.banner-stats strong {
  display: block;
  font-family: var(--serif);
  font-size: 28px;
  color: #f0d9a8;
  line-height: 1.2;
  font-variant-numeric: tabular-nums;
}

.banner-stats span {
  font-size: 11.5px;
  color: rgba(251, 244, 230, 0.74);
}

/* ---------- Tabs ---------- */
.user-tabs {
  margin-top: 20px;
}

.user-tabs :deep(.el-tabs__item) {
  font-size: 15px;
}

/* ---------- 个人资料 ---------- */
.profile-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.panel {
  padding: 26px;
}

.panel.wide {
  grid-column: 1 / -1;
}

.panel h3 {
  position: relative;
  font-size: 18px;
  margin-bottom: 20px;
  padding-bottom: 13px;
  padding-left: 13px;
  border-bottom: 1px solid var(--line-soft);
}

.panel h3::before {
  content: "";
  position: absolute;
  left: 0;
  top: 4px;
  bottom: 13px;
  width: 3px;
  border-radius: 2px;
  background: linear-gradient(180deg, var(--wine), var(--ochre));
}

.security-note {
  margin-top: 20px;
  display: flex;
  gap: 11px;
  background: var(--paper-deep);
  border-left: 3px solid var(--ochre);
  border-radius: 0 10px 10px 0;
  padding: 13px 15px;
  color: var(--ink-soft);
}

.security-note .el-icon {
  flex-shrink: 0;
  margin-top: 2px;
  color: var(--ochre-dark);
}

.security-note p {
  margin: 0;
  font-size: 12px;
  line-height: 1.8;
}

.my-review-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 14px;
}

.my-review {
  border: 1px solid var(--line);
  border-radius: 14px;
  padding: 15px 17px;
  background: var(--surface);
  transition:
    border-color var(--dur-fast) ease,
    box-shadow var(--dur-fast) ease;
}

.my-review:hover {
  border-color: rgba(124, 45, 42, 0.3);
  box-shadow: var(--shadow-soft);
}

.review-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 11.5px;
  color: var(--ink-faint);
}

.my-review p {
  margin: 10px 0 0;
  font-size: 13px;
  line-height: 1.85;
}

.reply {
  margin-top: 10px;
  background: var(--paper-deep);
  border-left: 3px solid var(--ochre);
  border-radius: 0 8px 8px 0;
  padding: 9px 12px;
  font-size: 12px;
  color: var(--ink-soft);
}

/* ---------- 订单 ---------- */
.order-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 18px;
  flex-wrap: wrap;
}

.order-toolbar .muted {
  font-size: 12.5px;
}

.order-list {
  min-height: 200px;
}

.order-card {
  margin-bottom: 18px;
  overflow: hidden;
  transition:
    box-shadow var(--dur) ease,
    border-color var(--dur-fast) ease;
}

.order-card:hover {
  box-shadow: var(--shadow-md);
  border-color: rgba(124, 45, 42, 0.22);
}

.order-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 22px;
  background: linear-gradient(90deg, var(--paper-deep), var(--surface-2));
  border-bottom: 1px solid var(--line-soft);
}

.order-no {
  display: flex;
  gap: 16px;
  align-items: center;
  font-size: 12px;
  color: #8f8678;
  flex-wrap: wrap;
}

.order-no strong {
  color: var(--ink);
  font-size: 12.5px;
  font-weight: 600;
  font-variant-numeric: tabular-nums;
}

.order-shop {
  display: flex;
  align-items: center;
  gap: 7px;
  padding: 13px 22px 0;
  font-size: 13px;
  font-weight: 600;
}

.order-shop .el-icon {
  color: var(--wine);
}

.order-items {
  padding: 6px 22px 10px;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 11px 10px;
  margin: 0 -10px;
  border-bottom: 1px dashed var(--line);
  border-radius: 12px;
  cursor: pointer;
  transition: background-color var(--dur-fast) ease;
}

.order-item:hover {
  background: var(--surface-2);
}

.order-item:last-child {
  border-bottom: none;
}

.order-item img {
  width: 66px;
  height: 66px;
  border-radius: 10px;
  object-fit: cover;
  border: 1px solid var(--line-soft);
  flex-shrink: 0;
}

.item-text {
  flex: 1;
  min-width: 0;
}

.item-text p {
  margin: 0 0 7px;
  font-size: 13.5px;
  font-weight: 500;
  transition: color var(--dur-fast) ease;
}

.order-item:hover .item-text p {
  color: var(--wine);
}

.item-text span {
  font-size: 12px;
  color: var(--ink-soft);
  font-variant-numeric: tabular-nums;
}

.order-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  padding: 14px 22px;
  border-top: 1px solid var(--line);
  background: var(--surface-2);
}

.order-total {
  font-size: 12.5px;
  color: var(--ink-soft);
}

.order-total em {
  font-style: normal;
  font-family: var(--serif);
  font-size: 21px;
  font-weight: 700;
  color: var(--wine);
  margin: 0 3px;
  font-variant-numeric: tabular-nums;
}

.order-total span {
  font-size: 11.5px;
  color: var(--ink-faint);
}

.order-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

/* ---------- 地址 ---------- */
.address-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 18px;
  flex-wrap: wrap;
}

.address-head .muted {
  font-size: 12.5px;
}

.address-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.address-card {
  padding: 20px;
  transition:
    transform var(--dur) var(--ease-out),
    box-shadow var(--dur) ease,
    border-color var(--dur-fast) ease;
}

.address-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-md);
  border-color: rgba(124, 45, 42, 0.25);
}

.addr-top {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13.5px;
  flex-wrap: wrap;
}

.addr-top strong {
  font-size: 14.5px;
}

.addr-top span {
  color: var(--ink-soft);
  font-variant-numeric: tabular-nums;
}

.address-card p {
  margin: 11px 0 13px;
  font-size: 12.5px;
  line-height: 1.8;
  color: var(--ink-soft);
  min-height: 45px;
}

.addr-actions {
  border-top: 1px dashed var(--line);
  padding-top: 9px;
  display: flex;
  justify-content: flex-end;
}

/* ---------- 收藏 ---------- */
.grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 22px;
}

.region-row {
  display: flex;
  gap: 8px;
}

.review-product {
  display: flex;
  align-items: center;
  gap: 13px;
  background: var(--paper-deep);
  border-radius: 12px;
  padding: 11px 15px;
  margin-bottom: 18px;
  font-size: 13.5px;
}

.review-product img {
  width: 50px;
  height: 50px;
  border-radius: 10px;
  object-fit: cover;
}

/* 响应式 */
@media (max-width: 1080px) {
  .user-banner {
    flex-wrap: wrap;
  }

  .banner-stats {
    border-left: none;
    padding-left: 0;
    gap: 26px;
  }

  .profile-grid,
  .my-review-list,
  .address-grid {
    grid-template-columns: 1fr;
  }

  .grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .order-foot {
    flex-direction: column;
    gap: 12px;
    align-items: flex-start;
  }
}

@media (max-width: 720px) {
  .user-banner {
    padding: 22px 18px;
    gap: 16px;
    border-radius: 20px;
  }

  .user-banner > img {
    width: 68px;
    height: 68px;
  }

  .banner-main h1 {
    font-size: 23px;
  }

  .panel {
    padding: 18px 16px;
  }

  .order-head,
  .order-shop,
  .order-items,
  .order-foot {
    padding-left: 14px;
    padding-right: 14px;
  }

  .order-item img {
    width: 56px;
    height: 56px;
  }

  .grid {
    grid-template-columns: 1fr;
    gap: 14px;
  }

  .region-row {
    flex-direction: column;
  }
}
</style>
