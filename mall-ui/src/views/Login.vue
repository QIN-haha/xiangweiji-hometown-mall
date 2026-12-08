<template>
  <div class="login-page">
    <div class="visual">
      <img src="/images/products/hero.webp" alt="家乡风物" />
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
  grid-template-columns: 1.05fr 1fr;
  background: var(--paper);
}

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
}

.visual-mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(160deg, rgba(28, 22, 16, 0.62) 0%, rgba(30, 40, 30, 0.82) 100%);
}

.visual-copy {
  position: relative;
  z-index: 1;
  padding: 76px 64px;
  color: #fbf6ea;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  max-width: 560px;
}

.seal {
  width: 54px;
  height: 54px;
  border-radius: 14px;
  background: var(--wine);
  display: grid;
  place-items: center;
  font-family: var(--serif);
  font-size: 28px;
  color: #fbf3e4;
  box-shadow: inset 0 0 0 1px rgba(246, 231, 203, 0.5);
}

.visual-copy h1 {
  font-size: 46px;
  letter-spacing: 0.18em;
  margin: 22px 0 10px;
}

.slogan {
  font-family: var(--serif);
  font-size: 19px;
  color: #e8cfa4;
  letter-spacing: 0.1em;
  margin: 0 0 22px;
}

.desc {
  font-size: 13.5px;
  line-height: 2;
  color: rgba(251, 246, 234, 0.78);
  margin: 0 0 26px;
}

.visual-tags {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.visual-tags span {
  font-size: 12px;
  border: 1px solid rgba(251, 246, 234, 0.35);
  border-radius: 999px;
  padding: 5px 14px;
  color: rgba(251, 246, 234, 0.9);
}

.form-side {
  display: grid;
  place-items: center;
  padding: 40px 24px;
}

.form-card {
  width: 100%;
  max-width: 400px;
  position: relative;
}

.back-home {
  font-size: 12.5px;
  color: var(--ink-soft);
  position: absolute;
  top: -26px;
  left: 0;
}

.back-home:hover {
  color: var(--wine);
}

.form-tabs :deep(.el-tabs__item) {
  font-size: 17px;
  font-family: var(--serif);
}

.submit {
  width: 100%;
  margin-top: 6px;
  letter-spacing: 0.2em;
}

.captcha-row {
  display: flex;
  gap: 10px;
  width: 100%;
}

.captcha-img {
  height: 40px;
  border-radius: 6px;
  border: 1px solid var(--line);
  cursor: pointer;
  flex-shrink: 0;
}

.demo-box {
  margin-top: 22px;
  border-top: 1px dashed var(--line);
  padding-top: 16px;
}

.demo-box p {
  margin: 0 0 10px;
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
  background: #fffdf8;
  border-radius: 999px;
  padding: 6px 13px;
  font-size: 12px;
  color: var(--ink-soft);
  cursor: pointer;
  font-family: inherit;
}

.demo-list button:hover {
  border-color: var(--wine);
  color: var(--wine);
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
}
</style>
