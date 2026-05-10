<template>
  <div class="register-page">
    <div class="page-overlay"></div>
    <div class="register-shell">
      <!-- 左侧延续登录页的品牌叙事，保持访客入口体验统一 -->
      <section class="brand-panel">
        <div class="brand-badge">CORPORATE LEARNING HUB</div>
        <h1 class="brand-title">企业管理培训系统</h1>
        <p class="brand-description">
          为企业培训、课程报名、签到管理、成绩考核和组织协同提供统一入口，
          让培训运营从信息分散走向标准化、可追踪和可复盘。
        </p>

        <div class="brand-grid">
          <article class="info-card">
            <span class="info-label">培训流程</span>
            <strong>覆盖报名、签到、审核与成绩闭环</strong>
          </article>
          <article class="info-card">
            <span class="info-label">组织协同</span>
            <strong>支持培训任务下发与员工学习跟进</strong>
          </article>
          <article class="info-card">
            <span class="info-label">体验升级</span>
            <strong>保持与登录页一致的现代化企业视觉</strong>
          </article>
        </div>
      </section>

      <!-- 右侧注册区使用独立卡片，方便与登录页形成统一但不重复的入口体验 -->
      <section class="auth-panel">
        <div class="auth-card">
          <div class="auth-header">
            <span class="auth-kicker">CREATE ACCOUNT</span>
            <h2>注册企业账号</h2>
            <p>填写基础信息后即可创建账号，完成后可直接返回登录页继续进入系统。</p>
          </div>

          <el-form ref="registerRef" :model="registerForm" :rules="registerRules" class="register-form">
            <el-form-item prop="username">
              <el-input
                v-model="registerForm.username"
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
                v-model="registerForm.password"
                type="password"
                size="large"
                auto-complete="off"
                placeholder="请输入密码"
                show-password
                @keyup.enter="handleRegister"
              >
                <template #prefix>
                  <svg-icon icon-class="password" class="el-input__icon input-icon" />
                </template>
              </el-input>
            </el-form-item>

            <el-form-item prop="confirmPassword">
              <el-input
                v-model="registerForm.confirmPassword"
                type="password"
                size="large"
                auto-complete="off"
                placeholder="请再次输入密码"
                show-password
                @keyup.enter="handleRegister"
              >
                <template #prefix>
                  <svg-icon icon-class="password" class="el-input__icon input-icon" />
                </template>
              </el-input>
            </el-form-item>

            <el-form-item v-if="captchaEnabled" prop="code" class="captcha-item">
              <el-input
                v-model="registerForm.code"
                size="large"
                auto-complete="off"
                placeholder="请输入验证码"
                @keyup.enter="handleRegister"
              >
                <template #prefix>
                  <svg-icon icon-class="validCode" class="el-input__icon input-icon" />
                </template>
              </el-input>
              <button type="button" class="captcha-box" @click="getCode" aria-label="刷新验证码">
                <img :src="codeUrl" alt="验证码" class="register-code-img" />
              </button>
            </el-form-item>

            <el-button
              :loading="loading"
              size="large"
              type="primary"
              class="register-button"
              @click.prevent="handleRegister"
            >
              <span v-if="!loading">完成注册</span>
              <span v-else>注册中...</span>
            </el-button>

            <div class="footer-link">
              <span>已有企业账号？</span>
              <router-link class="link-type" to="/login">返回登录</router-link>
            </div>
          </el-form>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ElMessageBox } from "element-plus";
import { getCodeImg, register } from "@/api/login";

const router = useRouter();

// 使用组合式表单引用，便于后续统一维护注册页逻辑。
const registerRef = ref();

const registerForm = ref({
  username: "",
  password: "",
  confirmPassword: "",
  code: "",
  uuid: ""
});

function equalToPassword(rule, value, callback) {
  if (registerForm.value.password !== value) {
    callback(new Error("两次输入的密码不一致"));
    return;
  }
  callback();
}

const registerRules = {
  username: [
    { required: true, trigger: "blur", message: "请输入账号" },
    { min: 2, max: 20, message: "账号长度需在 2 到 20 个字符之间", trigger: "blur" }
  ],
  password: [
    { required: true, trigger: "blur", message: "请输入密码" },
    { min: 5, max: 20, message: "密码长度需在 5 到 20 个字符之间", trigger: "blur" },
    { pattern: /^[^<>"'|\\]+$/, message: "密码不能包含非法字符 < > \" ' \\ |", trigger: "blur" }
  ],
  confirmPassword: [
    { required: true, trigger: "blur", message: "请再次输入密码" },
    { required: true, validator: equalToPassword, trigger: "blur" }
  ],
  code: [{ required: true, trigger: "change", message: "请输入验证码" }]
};

const codeUrl = ref("");
const loading = ref(false);
const captchaEnabled = ref(true);

async function handleRegister() {
  if (!registerRef.value) {
    return;
  }

  try {
    await registerRef.value.validate();
  } catch {
    return;
  }

  loading.value = true;

  try {
    await register(registerForm.value);
    const username = registerForm.value.username;

    await ElMessageBox.alert(
      `<span style="color:#0f62fe;">账号 ${username} 注册成功，现在可以返回登录页继续使用系统。</span>`,
      "系统提示",
      {
        dangerouslyUseHTMLString: true,
        type: "success"
      }
    );

    await router.push("/login");
  } catch {
    // 注册失败时立即刷新验证码，避免用户重复提交无效验证码。
    if (captchaEnabled.value) {
      getCode();
    }
  } finally {
    loading.value = false;
  }
}

// 获取最新验证码，并同步更新 uuid 给后端做校验。
function getCode() {
  getCodeImg().then((res) => {
    captchaEnabled.value = res.captchaEnabled === undefined ? true : res.captchaEnabled;
    if (captchaEnabled.value) {
      codeUrl.value = `data:image/gif;base64,${res.img}`;
      registerForm.value.uuid = res.uuid;
    }
  });
}

getCode();
</script>

<style lang="scss" scoped>
.register-page {
  --page-padding: clamp(24px, 3vw, 40px);
  --shell-radius: 30px;
  --card-radius: 24px;
  --primary-color: #0f62fe;
  --primary-deep: #0a3ea8;
  --text-main: #11203b;
  --text-secondary: rgba(17, 32, 59, 0.72);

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

.register-shell {
  position: relative;
  z-index: 1;
  width: min(1240px, 100%);
  min-height: min(760px, calc(100vh - 48px));
  display: grid;
  grid-template-columns: minmax(0, 1.25fr) minmax(360px, 460px);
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
  display: flex;
  align-items: center;
  justify-content: center;
  padding: clamp(24px, 3vw, 36px);
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.92), rgba(247, 250, 255, 0.96));
}

.auth-card {
  width: 100%;
  padding: 34px 32px 30px;
  border-radius: var(--card-radius);
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(15, 98, 254, 0.08);
  box-shadow: 0 24px 48px rgba(19, 53, 104, 0.14);
}

.auth-header {
  margin-bottom: 28px;

  h2 {
    margin: 10px 0;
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

.register-form {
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

.register-code-img {
  display: block;
  width: 100%;
  height: 52px;
  object-fit: cover;
}

.register-button {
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

.register-button:hover,
.register-button:focus {
  background: linear-gradient(135deg, #2d79ff, #0b48bf);
}

.footer-link {
  margin-top: 18px;
  display: flex;
  justify-content: center;
  gap: 8px;
  font-size: 14px;
  color: var(--text-secondary);
}

.link-type {
  color: var(--primary-color);
  font-weight: 600;
}

@media (max-width: 1080px) {
  .register-shell {
    grid-template-columns: 1fr;
  }

  .brand-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .register-page {
    padding: 16px;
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
}
</style>
