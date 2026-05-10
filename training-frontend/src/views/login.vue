<template>
  <div class="login-page">
    <div class="page-overlay"></div>
    <div class="login-shell">
      <!-- 左侧展示系统定位与核心价值，让页面视觉更像企业门户 -->
      <section class="brand-panel">
        <div class="brand-badge">CORPORATE LEARNING HUB</div>
        <h1 class="brand-title">企业管理培训系统</h1>
        <p class="brand-description">
          将培训计划、学习进度、考核反馈与组织协同整合到同一个工作台，
          帮助企业以更高效的方式完成人才培养与能力提升。
        </p>

        <div class="brand-grid">
          <article class="info-card">
            <span class="info-label">培训统筹</span>
            <strong>课程、考试、数据一体化管理</strong>
          </article>
          <article class="info-card">
            <span class="info-label">组织协同</span>
            <strong>支持部门联动与学习任务追踪</strong>
          </article>
          <article class="info-card">
            <span class="info-label">运营视角</span>
            <strong>聚焦现代企业培训场景与效率体验</strong>
          </article>
        </div>
      </section>

      <!-- 右侧登录区采用悬浮卡片，兼顾聚焦感与现代感 -->
      <section class="auth-panel">
        <div class="auth-card">
          <div class="auth-header">
            <span class="auth-kicker">WELCOME BACK</span>
            <h2>登录工作台</h2>
            <p>请输入企业账号信息，继续进入培训管理后台。</p>
          </div>

          <el-form ref="loginRef" :model="loginForm" :rules="loginRules" class="login-form">
            <el-form-item prop="username">
              <el-input
                v-model="loginForm.username"
                type="text"
                size="large"
                auto-complete="off"
                placeholder="请输入账号"
              >
                <template #prefix>
                  <svg-icon icon-class="user" class="el-input__icon input-icon" />
                </template>
              </el-input>
            </el-form-item>

            <el-form-item prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                size="large"
                auto-complete="off"
                placeholder="请输入密码"
                show-password
                @keyup.enter="handleLogin"
              >
                <template #prefix>
                  <svg-icon icon-class="password" class="el-input__icon input-icon" />
                </template>
              </el-input>
            </el-form-item>

            <el-form-item v-if="captchaEnabled" prop="code" class="captcha-item">
              <el-input
                v-model="loginForm.code"
                size="large"
                auto-complete="off"
                placeholder="请输入验证码"
                @keyup.enter="handleLogin"
              >
                <template #prefix>
                  <svg-icon icon-class="validCode" class="el-input__icon input-icon" />
                </template>
              </el-input>
              <button type="button" class="captcha-box" @click="getCode" aria-label="刷新验证码">
                <img :src="codeUrl" alt="验证码" class="login-code-img" />
              </button>
            </el-form-item>

            <div class="action-row">
              <el-checkbox v-model="loginForm.rememberMe">记住密码</el-checkbox>
              <span class="action-hint">建议仅在可信设备上使用</span>
            </div>

            <el-button
              :loading="loading"
              size="large"
              type="primary"
              class="login-button"
              @click.prevent="handleLogin"
            >
              <span v-if="!loading">进入系统</span>
              <span v-else>登录中...</span>
            </el-button>
          </el-form>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { getCodeImg } from "@/api/login";
import Cookies from "js-cookie";
import { encrypt, decrypt } from "@/utils/jsencrypt";
import useUserStore from "@/store/modules/user";

const userStore = useUserStore();
const route = useRoute();
const router = useRouter();

// 使用组合式表单引用，替换旧版 proxy.$refs 写法，结构更清晰。
const loginRef = ref();

const loginForm = ref({
  username: "admin",
  password: "admin123",
  rememberMe: false,
  code: "",
  uuid: ""
});

const loginRules = {
  username: [{ required: true, trigger: "blur", message: "请输入账号" }],
  password: [{ required: true, trigger: "blur", message: "请输入密码" }],
  code: [{ required: true, trigger: "change", message: "请输入验证码" }]
};

const codeUrl = ref("");
const loading = ref(false);
const captchaEnabled = ref(true);

// 统一处理登录后的跳转地址，并保留除了 redirect 以外的其他参数。
const redirectPath = computed(() => {
  if (typeof route.query.redirect !== "string") {
    return "/";
  }
  return route.query.redirect === "/record" ? "/system/record" : route.query.redirect;
});

const redirectQuery = computed(() => {
  return Object.keys(route.query).reduce((result, key) => {
    if (key !== "redirect") {
      result[key] = route.query[key];
    }
    return result;
  }, {});
});

async function handleLogin() {
  if (!loginRef.value) {
    return;
  }

  try {
    await loginRef.value.validate();
  } catch {
    return;
  }

  loading.value = true;

  try {
    // 勾选记住密码后，将账号与加密后的密码写入 Cookie，方便下次自动回填。
    if (loginForm.value.rememberMe) {
      Cookies.set("username", loginForm.value.username, { expires: 30 });
      Cookies.set("password", encrypt(loginForm.value.password), { expires: 30 });
      Cookies.set("rememberMe", "true", { expires: 30 });
    } else {
      Cookies.remove("username");
      Cookies.remove("password");
      Cookies.remove("rememberMe");
    }

    await userStore.login(loginForm.value);
    await router.push({
      path: redirectPath.value,
      query: redirectQuery.value
    });
  } catch {
    // 登录失败后刷新验证码，避免用户继续提交过期验证码。
    if (captchaEnabled.value) {
      getCode();
    }
  } finally {
    loading.value = false;
  }
}

// 拉取最新验证码，并同步更新 uuid 供后端校验使用。
function getCode() {
  getCodeImg().then((res) => {
    captchaEnabled.value = res.captchaEnabled === undefined ? true : res.captchaEnabled;
    if (captchaEnabled.value) {
      codeUrl.value = `data:image/gif;base64,${res.img}`;
      loginForm.value.uuid = res.uuid;
    }
  });
}

// 页面初始化时回填记住的登录信息，并修复旧代码中字符串布尔值判断不准确的问题。
function getCookie() {
  const username = Cookies.get("username");
  const password = Cookies.get("password");
  const rememberMe = Cookies.get("rememberMe");

  loginForm.value = {
    ...loginForm.value,
    username: username || loginForm.value.username,
    password: password ? decrypt(password) : loginForm.value.password,
    rememberMe: rememberMe === "true"
  };
}

getCode();
getCookie();
</script>

<style lang="scss" scoped>
.login-page {
  --page-padding: clamp(24px, 3vw, 40px);
  --shell-radius: 30px;
  --card-radius: 24px;
  --primary-color: #0f62fe;
  --primary-deep: #0a3ea8;
  --text-main: #11203b;
  --text-secondary: rgba(17, 32, 59, 0.72);
  --white-soft: rgba(255, 255, 255, 0.72);

  position: relative;
  min-height: 100vh;
  padding: var(--page-padding);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background:
    linear-gradient(135deg, rgba(6, 23, 62, 0.82), rgba(13, 84, 166, 0.55)),
    url("../assets/images/login-enterprise-2026.jpg") center/cover no-repeat;
}

.page-overlay {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(circle at 18% 20%, rgba(123, 211, 255, 0.25), transparent 34%),
    radial-gradient(circle at 78% 18%, rgba(255, 255, 255, 0.18), transparent 24%),
    linear-gradient(180deg, rgba(5, 16, 41, 0.12), rgba(5, 16, 41, 0.45));
  pointer-events: none;
}

.login-shell {
  position: relative;
  z-index: 1;
  width: min(1240px, 100%);
  min-height: min(760px, calc(100vh - 48px));
  display: grid;
  grid-template-columns: minmax(0, 1.25fr) minmax(360px, 440px);
  background: rgba(6, 17, 43, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.16);
  border-radius: var(--shell-radius);
  backdrop-filter: blur(18px);
  box-shadow: 0 30px 70px rgba(5, 18, 43, 0.32);
  overflow: hidden;
}

.brand-panel {
  padding: clamp(40px, 5vw, 72px);
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  color: #ffffff;
}

.brand-badge {
  align-self: flex-start;
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  font-size: 12px;
  letter-spacing: 0.18em;
}

.brand-title {
  max-width: 540px;
  margin: 28px 0 18px;
  font-size: clamp(38px, 5vw, 58px);
  line-height: 1.08;
  font-weight: 700;
}

.brand-description {
  max-width: 600px;
  margin: 0;
  font-size: 17px;
  line-height: 1.9;
  color: rgba(255, 255, 255, 0.86);
}

.brand-grid {
  margin-top: 48px;
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.info-card {
  min-height: 128px;
  padding: 22px 20px;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.14);
  backdrop-filter: blur(10px);

  strong {
    display: block;
    font-size: 18px;
    line-height: 1.6;
    font-weight: 600;
  }
}

.info-label {
  display: inline-block;
  margin-bottom: 14px;
  font-size: 12px;
  letter-spacing: 0.14em;
  color: rgba(255, 255, 255, 0.68);
}

.auth-panel {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: clamp(24px, 3vw, 36px);
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.92), rgba(247, 250, 255, 0.96));
}

.auth-card {
  width: 100%;
  padding: 34px 32px 32px;
  border-radius: var(--card-radius);
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(15, 98, 254, 0.08);
  box-shadow: 0 24px 48px rgba(19, 53, 104, 0.14);
}

.auth-header {
  margin-bottom: 28px;

  h2 {
    margin: 10px 0 10px;
    font-size: 30px;
    color: var(--text-main);
  }

  p {
    margin: 0;
    font-size: 14px;
    line-height: 1.8;
    color: var(--text-secondary);
  }
}

.auth-kicker {
  display: inline-flex;
  align-items: center;
  padding: 6px 10px;
  border-radius: 999px;
  background: rgba(15, 98, 254, 0.08);
  color: var(--primary-deep);
  font-size: 12px;
  letter-spacing: 0.16em;
  font-weight: 600;
}

.login-form {
  :deep(.el-form-item) {
    margin-bottom: 20px;
  }

  :deep(.el-input__wrapper) {
    min-height: 52px;
    border-radius: 16px;
    box-shadow: 0 0 0 1px rgba(15, 98, 254, 0.08) inset;
    transition: box-shadow 0.2s ease, transform 0.2s ease;
  }

  :deep(.el-input__wrapper.is-focus) {
    box-shadow: 0 0 0 1px rgba(15, 98, 254, 0.45) inset, 0 12px 24px rgba(15, 98, 254, 0.08);
    transform: translateY(-1px);
  }

  :deep(.el-input__inner) {
    font-size: 15px;
  }
}

.input-icon {
  width: 16px;
  height: 16px;
  color: #7e8ca6;
}

.captcha-item {
  :deep(.el-form-item__content) {
    display: grid;
    grid-template-columns: minmax(0, 1fr) 118px;
    gap: 12px;
    align-items: stretch;
  }
}

.captcha-box {
  padding: 0;
  border: none;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  background: linear-gradient(135deg, rgba(235, 242, 255, 0.9), rgba(223, 239, 255, 0.9));
  box-shadow: inset 0 0 0 1px rgba(15, 98, 254, 0.08);
}

.login-code-img {
  display: block;
  width: 100%;
  height: 52px;
  object-fit: cover;
}

.action-row {
  margin: -4px 0 22px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  color: var(--text-secondary);
  font-size: 13px;
}

.action-hint {
  color: rgba(17, 32, 59, 0.58);
}

.login-button {
  width: 100%;
  min-height: 52px;
  border: none;
  border-radius: 16px;
  background: linear-gradient(135deg, var(--primary-color), var(--primary-deep));
  box-shadow: 0 18px 34px rgba(15, 98, 254, 0.24);
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.04em;
}

.login-button:hover,
.login-button:focus {
  background: linear-gradient(135deg, #2d79ff, #0b48bf);
}

@media (max-width: 1080px) {
  .login-shell {
    grid-template-columns: 1fr;
  }

  .brand-panel {
    min-height: 380px;
  }

  .brand-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .login-page {
    padding: 16px;
  }

  .login-shell {
    min-height: auto;
  }

  .brand-panel {
    padding: 28px 24px 20px;
  }

  .brand-title {
    margin-top: 20px;
    font-size: 34px;
  }

  .brand-description {
    font-size: 15px;
    line-height: 1.8;
  }

  .auth-panel {
    padding: 18px;
  }

  .auth-card {
    padding: 26px 20px 22px;
  }

  .auth-header h2 {
    font-size: 25px;
  }

  .captcha-item {
    :deep(.el-form-item__content) {
      grid-template-columns: 1fr;
    }
  }

  .action-row {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
