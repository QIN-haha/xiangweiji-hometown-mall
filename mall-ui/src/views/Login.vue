<template>
  <div class="login-page">
    <div class="visual">
      <img src="/images/products/hero-v2.webp" alt="家乡风物" />
      <div class="visual-mask"></div>
      <div class="visual-copy">
        <span class="seal">乡</span>
        <h1>乡味集</h1>
        <p class="slogan">把家乡的味道，寄给远方</p>
        <p class="desc">
          从中原粮仓到太行山间，县域合作社、家庭农场与非遗工坊在这里直接开店。
          买家认得出产地，农户卖得出好价钱。
        </p>
        <div class="visual-tags">
          <span>原产地直供</span>
          <span>合作社直连</span>
          <span>非遗工坊</span>
        </div>
      </div>
    </div>

    <div class="form-side">
      <div class="form-card">
        <router-link to="/" class="back-home">← 返回商城首页</router-link>
        <el-tabs v-model="tab" class="form-tabs">
          <el-tab-pane label="登录" name="login">
            <el-form :model="loginForm" label-position="top" @keyup.enter="doLogin">
              <el-form-item label="用户名">
                <el-input
                  v-model="loginForm.username"
                  size="large"
                  placeholder="请输入用户名"
                  :prefix-icon="User"
                />
              </el-form-item>
              <el-form-item label="密码">
                <el-input
                  v-model="loginForm.password"
                  size="large"
                  type="password"
                  show-password
                  placeholder="请输入密码"
                  :prefix-icon="Lock"
                />
              </el-form-item>
              <el-form-item label="图形验证码">
                <div class="captcha-row">
                  <el-input v-model="loginForm.captcha" size="large" placeholder="计算结果" />
                  <img
                    v-if="captchaImage"
                    :src="captchaImage"
                    class="captcha-img"
                    alt="验证码"
                    @click="loadCaptcha"
                  />
                </div>
              </el-form-item>
              <el-button
                type="primary"
                size="large"
                class="submit"
                :loading="loading"
                @click="doLogin"
              >
                登 录
              </el-button>
            </el-form>

            <div class="demo-box">
              <p>演示账号（密码均为 123456）</p>
              <div class="demo-list">
                <button type="button" @click="fillDemo('buyer')">买家 buyer</button>
                <button type="button" @click="fillDemo('merchant')">商家 merchant</button>
                <button type="button" @click="fillDemo('admin')">管理员 admin</button>
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane label="注册" name="register">
            <el-form :model="registerForm" label-position="top">
              <el-form-item label="用户名">
                <el-input
                  v-model="registerForm.username"
                  size="large"
                  placeholder="4-20 位，登录时使用"
                />
              </el-form-item>
              <el-form-item label="真实姓名">
                <el-input
                  v-model="registerForm.realName"
                  size="large"
                  placeholder="用于收货人与评价展示"
                />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input
                  v-model="registerForm.phone"
                  size="large"
                  placeholder="选填，11 位手机号"
                />
              </el-form-item>
              <el-form-item label="密码">
                <el-input
                  v-model="registerForm.password"
                  size="large"
                  type="password"
                  show-password
                  placeholder="6-20 位"
                />
              </el-form-item>
              <el-form-item label="确认密码">
                <el-input
                  v-model="confirmPassword"
                  size="large"
                  type="password"
                  show-password
                  placeholder="再次输入密码"
                />
              </el-form-item>
              <el-button
                type="primary"
                size="large"
                class="submit"
                :loading="loading"
                @click="doRegister"
              >
                注册买家账号
              </el-button>
              <p class="register-tip">注册后可在个人中心申请成为商家，经平台审核后开店。</p>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { Lock, User } from "@element-plus/icons-vue";
import { authApi } from "../api";
import { useUserStore } from "../store/user";

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();

const tab = ref("login");
const loading = ref(false);
const captchaImage = ref("");
const captchaKey = ref("");
const confirmPassword = ref("");

const loginForm = reactive({
  username: "",
  password: "",
  captcha: "",
  captchaKey: "",
});

const registerForm = reactive({
  username: "",
  password: "",
  realName: "",
  phone: "",
});

async function loadCaptcha() {
  const res = await authApi.captcha();
  captchaKey.value = res.data.key;
  captchaImage.value = res.data.image;
  loginForm.captcha = "";
}

function fillDemo(role) {
  const map = {
    buyer: { username: "buyer", password: "123456" },
    merchant: { username: "merchant", password: "123456" },
    admin: { username: "admin", password: "123456" },
  };
  loginForm.username = map[role].username;
  loginForm.password = map[role].password;
  ElMessage.info("已填入 " + role + " 账号，请输入验证码计算结果");
}

async function doLogin() {
  if (!loginForm.username || !loginForm.password || !loginForm.captcha) {
    ElMessage.warning("请填写用户名、密码和验证码");
    return;
  }
  loading.value = true;
  try {
    loginForm.captchaKey = captchaKey.value;
    const info = await userStore.login(loginForm);
    ElMessage.success("欢迎回来，" + (info.realName || info.username));
    const target = route.query.redirect;
    if (target) {
      router.push(String(target));
    } else if (info.role === "ADMIN") {
      router.push("/admin");
    } else if (info.role === "MERCHANT") {
      router.push("/merchant");
    } else {
      router.push("/");
    }
  } catch (e) {
    loadCaptcha();
  } finally {
    loading.value = false;
  }
}

async function doRegister() {
  if (!registerForm.username || !registerForm.password || !registerForm.realName) {
    ElMessage.warning("请填写用户名、姓名和密码");
    return;
  }
  if (registerForm.password !== confirmPassword.value) {
    ElMessage.warning("两次输入的密码不一致");
    return;
  }
  loading.value = true;
  try {
    await authApi.register(registerForm);
    ElMessage.success("注册成功，请登录");
    loginForm.username = registerForm.username;
    loginForm.password = registerForm.password;
    tab.value = "login";
    loadCaptcha();
  } finally {
    loading.value = false;
  }
}

onMounted(loadCaptcha);
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.06fr 1fr;
  background: var(--paper);
}

/* ---------- 左侧视觉 ---------- */
.visual {
  position: relative;
  overflow: hidden;
}

.visual img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transform: scale(1.03);
  animation: login-drift 18s ease-in-out infinite alternate;
}

@keyframes login-drift {
  from {
    transform: scale(1.03) translate3d(0, 0, 0);
  }
  to {
    transform: scale(1.09) translate3d(-1.2%, -0.8%, 0);
  }
}

.visual-mask {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(160deg, rgba(28, 22, 16, 0.7) 0%, rgba(30, 40, 30, 0.86) 100%),
    radial-gradient(circle at 24% 22%, rgba(222, 166, 93, 0.2), transparent 42%);
}

.visual-mask::after {
  content: "";
  position: absolute;
  inset: 0;
  opacity: 0.14;
  background-image: radial-gradient(rgba(255, 245, 224, 0.6) 0.55px, transparent 0.8px);
  background-size: 18px 18px;
}

.visual-copy {
  position: relative;
  z-index: 1;
  padding: 76px 66px;
  color: #fbf6ea;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  max-width: 580px;
}

.seal {
  width: 56px;
  height: 56px;
  border-radius: 15px;
  background: linear-gradient(145deg, #8f3733, var(--wine) 55%, var(--wine-dark));
  display: grid;
  place-items: center;
  font-family: var(--serif);
  font-size: 28px;
  color: #fbf3e4;
  box-shadow:
    inset 0 0 0 1px rgba(246, 231, 203, 0.45),
    0 12px 26px rgba(0, 0, 0, 0.28);
}

.visual-copy h1 {
  font-size: 48px;
  letter-spacing: 0.18em;
  margin: 24px 0 10px;
  color: #fffaf0;
}

.slogan {
  font-family: var(--serif);
  font-size: 19px;
  color: #e8cfa4;
  letter-spacing: 0.1em;
  margin: 0 0 24px;
}

.desc {
  font-size: 13.5px;
  line-height: 2.05;
  color: rgba(251, 246, 234, 0.8);
  margin: 0 0 28px;
}

.visual-tags {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.visual-tags span {
  font-size: 12px;
  border: 1px solid rgba(251, 246, 234, 0.35);
  border-radius: var(--radius-pill);
  padding: 5px 15px;
  color: rgba(251, 246, 234, 0.92);
  background: rgba(251, 246, 234, 0.06);
  backdrop-filter: blur(4px);
}

/* ---------- 右侧表单 ---------- */
.form-side {
  display: grid;
  place-items: center;
  padding: 44px 24px;
}

.form-card {
  width: 100%;
  max-width: 408px;
  position: relative;
  padding: 30px 32px 28px;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: 22px;
  box-shadow: var(--shadow-md);
}

.back-home {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12.5px;
  color: var(--ink-soft);
  position: absolute;
  top: -30px;
  left: 2px;
  transition: color var(--dur-fast) ease;
}

.back-home:hover {
  color: var(--wine);
}

.form-tabs :deep(.el-tabs__item) {
  font-size: 17px;
  font-family: var(--serif);
}

.form-tabs :deep(.el-tabs__header) {
  margin-bottom: 22px;
}

.submit {
  width: 100%;
  margin-top: 8px;
  height: 46px;
  font-size: 15px;
  letter-spacing: 0.24em;
}

.captcha-row {
  display: flex;
  gap: 10px;
  width: 100%;
}

.captcha-img {
  height: 40px;
  border-radius: 8px;
  border: 1px solid var(--line);
  cursor: pointer;
  flex-shrink: 0;
  transition: border-color var(--dur-fast) ease;
}

.captcha-img:hover {
  border-color: var(--wine);
}

.demo-box {
  margin-top: 24px;
  border-top: 1px dashed var(--line);
  padding-top: 18px;
}

.demo-box p {
  margin: 0 0 11px;
  font-size: 12px;
  color: var(--ink-soft);
}

.demo-list {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.demo-list button {
  border: 1px solid var(--line);
  background: var(--surface);
  border-radius: var(--radius-pill);
  padding: 6px 14px;
  font-size: 12px;
  color: var(--ink-soft);
  cursor: pointer;
  font-family: inherit;
  transition:
    border-color var(--dur-fast) ease,
    color var(--dur-fast) ease,
    background-color var(--dur-fast) ease,
    transform var(--dur-fast) var(--ease-out);
}

.demo-list button:hover {
  border-color: var(--wine);
  color: var(--wine);
  background: var(--wine-50);
  transform: translateY(-1px);
}

.register-tip {
  font-size: 12px;
  color: var(--ink-soft);
  line-height: 1.8;
  margin-top: 14px;
}

@media (max-width: 900px) {
  .login-page {
    grid-template-columns: 1fr;
  }

  .visual {
    display: none;
  }

  .form-side {
    padding: 56px 16px 32px;
  }

  .form-card {
    padding: 24px 20px 22px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .visual img {
    animation: none;
  }
}
</style>
