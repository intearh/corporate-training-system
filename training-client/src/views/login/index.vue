<script setup lang="ts">
import { Flag, Lock, PictureFilled, RefreshRight, User } from '@element-plus/icons-vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCodeImg } from '@/api/login'
import { useUserStore } from '@/store/modules/user'

const pageText = {
  usernameRequired: '请输入账号',
  passwordRequired: '请输入密码',
  codeRequired: '请输入验证码',
  captchaLoadFailed: '验证码加载失败，请稍后重试',
  loginSuccess: '登录成功',
  loginFailed: '登录失败，请检查账号、密码或验证码后重试',
  portalName: '企业培训与成长中心',
  headerAction: '知识驱动成长，培训连接未来',
  heroTitle: '打造统一、可信、可持续运营的企业培训入口',
  heroDescription:
    '聚合课程学习、公告发布、培训计划与成长反馈，帮助组织建立标准化、数字化的人才培养体系。',
  featureOne: '统一账号认证，快速进入学习空间',
  featureTwo: '培训资源集中管理，业务协同更顺畅',
  featureThree: '学习轨迹与成果沉淀，支撑人才发展闭环',
  loginTitle: '账号登录',
  loginSubtitle: '欢迎进入企业培训学习门户',
  usernamePlaceholder: '请输入账号',
  passwordPlaceholder: '请输入密码',
  codePlaceholder: '请输入验证码',
  captchaAlt: '验证码',
  refreshCode: '刷新验证码',
  submitText: '登录并进入门户',
  captchaTip: '验证码看不清？',
  refreshLink: '点击刷新',
}

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)
const captchaUrl = ref('')
const captchaEnabled = ref(true)

const formModel = reactive({
  username: '',
  password: '',
  code: '',
  uuid: '',
})

const formRules = reactive<FormRules>({
  username: [{ required: true, message: pageText.usernameRequired, trigger: 'blur' }],
  password: [{ required: true, message: pageText.passwordRequired, trigger: 'blur' }],
  code: [{ required: true, message: pageText.codeRequired, trigger: 'blur' }],
})

const loadCaptcha = async () => {
  try {
    const data = await getCodeImg()
    captchaEnabled.value = data?.captchaEnabled !== false

    if (!captchaEnabled.value) {
      captchaUrl.value = ''
      formModel.code = ''
      formModel.uuid = ''
      return
    }

    captchaUrl.value = `data:image/gif;base64,${data.img || ''}`
    formModel.uuid = data.uuid || ''
  } catch (error) {
    captchaUrl.value = ''
    formModel.code = ''
    formModel.uuid = ''
    ElMessage.error(pageText.captchaLoadFailed)
  }
}

const handleLogin = async () => {
  if (!formRef.value) {
    return
  }

  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }

  loading.value = true

  try {
    await userStore.login(formModel)
    await userStore.getInfo()
    ElMessage.success(pageText.loginSuccess)

    const redirectPath =
      typeof route.query.redirect === 'string' && route.query.redirect ? route.query.redirect : '/'

    router.push(redirectPath)
  } catch (error: any) {
    const message =
      error?.response?.data?.msg ||
      error?.response?.msg ||
      error?.msg ||
      error?.message ||
      pageText.loginFailed

    if (!error?.__handled) {
      ElMessage.error(message)
    }

    formModel.password = ''
    formModel.code = ''
    await loadCaptcha()
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  if (userStore.token) {
    try {
      await userStore.getInfo()
      router.replace('/')
      return
    } catch (error) {
      await userStore.logout()
    }
  }

  await loadCaptcha()
})
</script>

<template>
  <div class="login-page">
    <div class="background-glow glow-left"></div>
    <div class="background-glow glow-right"></div>

    <header class="page-header">
      <div class="brand">
        <el-icon class="brand-icon"><Flag /></el-icon>
        <router-link to="/">{{ pageText.portalName }}</router-link>
      </div>
      <div class="header-action">{{ pageText.headerAction }}</div>
    </header>

    <main class="hero">
      <section class="hero-copy">
        <p class="eyebrow">Corporate Learning Portal</p>
        <h1>{{ pageText.heroTitle }}</h1>
        <p class="description">{{ pageText.heroDescription }}</p>
        <div class="feature-list">
          <div class="feature-item">{{ pageText.featureOne }}</div>
          <div class="feature-item">{{ pageText.featureTwo }}</div>
          <div class="feature-item">{{ pageText.featureThree }}</div>
        </div>
      </section>

      <section class="login-panel">
        <div class="panel-decoration"></div>
        <el-card shadow="never" class="login-card">
          <div class="card-head">
            <h2>{{ pageText.loginTitle }}</h2>
            <p>{{ pageText.loginSubtitle }}</p>
          </div>

          <el-form ref="formRef" :model="formModel" :rules="formRules" label-position="top">
            <el-form-item prop="username">
              <el-input
                v-model="formModel.username"
                size="large"
                :placeholder="pageText.usernamePlaceholder"
                :prefix-icon="User"
                @keyup.enter="handleLogin"
              />
            </el-form-item>

            <el-form-item prop="password">
              <el-input
                v-model="formModel.password"
                size="large"
                type="password"
                show-password
                :placeholder="pageText.passwordPlaceholder"
                :prefix-icon="Lock"
                @keyup.enter="handleLogin"
              />
            </el-form-item>

            <el-form-item v-if="captchaEnabled" prop="code">
              <div class="captcha-row">
                <el-input
                  v-model="formModel.code"
                  size="large"
                  :placeholder="pageText.codePlaceholder"
                  :prefix-icon="PictureFilled"
                  @keyup.enter="handleLogin"
                />
                <button type="button" class="captcha-box" @click="loadCaptcha">
                  <img
                    v-if="captchaUrl"
                    :src="captchaUrl"
                    :alt="pageText.captchaAlt"
                    class="captcha-image"
                  >
                  <span v-else class="captcha-fallback">
                    <el-icon><RefreshRight /></el-icon>
                    {{ pageText.refreshCode }}
                  </span>
                </button>
              </div>
            </el-form-item>

            <el-button
              class="submit-button"
              type="primary"
              size="large"
              :loading="loading"
              @click="handleLogin"
            >
              {{ pageText.submitText }}
            </el-button>

            <div class="card-footer">
              <span>{{ pageText.captchaTip }}</span>
              <button type="button" class="text-action" @click="loadCaptcha">
                {{ pageText.refreshLink }}
              </button>
            </div>
          </el-form>
        </el-card>
      </section>
    </main>
  </div>
</template>

<style scoped>
.login-page {
  --panel-bg: rgba(255, 255, 255, 0.78);
  --panel-border: rgba(255, 255, 255, 0.58);
  --brand: #0e4c92;
  --brand-deep: #0a2f57;
  --accent: #f28c28;
  --text-main: #12263f;
  --text-muted: #5f738c;
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  background:
    radial-gradient(circle at top left, rgba(14, 76, 146, 0.18), transparent 34%),
    radial-gradient(circle at 90% 18%, rgba(242, 140, 40, 0.16), transparent 28%),
    linear-gradient(135deg, #f5f8fc 0%, #e7eef6 42%, #f8fbff 100%);
  color: var(--text-main);
  font-family: 'Trebuchet MS', 'Segoe UI', 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

.background-glow {
  position: absolute;
  border-radius: 999px;
  filter: blur(12px);
  opacity: 0.95;
}

.glow-left {
  width: 320px;
  height: 320px;
  left: -100px;
  top: 140px;
  background: rgba(14, 76, 146, 0.16);
}

.glow-right {
  width: 360px;
  height: 360px;
  right: -120px;
  bottom: 80px;
  background: rgba(242, 140, 40, 0.18);
}

.page-header {
  position: relative;
  z-index: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 28px 56px 0;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 0.04em;
}

.brand a {
  color: var(--brand-deep);
  text-decoration: none;
}

.brand-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: linear-gradient(135deg, var(--brand), #1c6bc1);
  color: #fff;
  box-shadow: 0 12px 24px rgba(14, 76, 146, 0.18);
}

.header-action {
  font-size: 14px;
  color: var(--text-muted);
}

.hero {
  position: relative;
  z-index: 1;
  min-height: calc(100vh - 88px);
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(360px, 460px);
  gap: 48px;
  align-items: center;
  padding: 32px 56px 56px;
}

.hero-copy {
  max-width: 700px;
  padding-right: 24px;
}

.eyebrow {
  display: inline-flex;
  align-items: center;
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(14, 76, 146, 0.08);
  color: var(--brand);
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.hero-copy h1 {
  margin: 22px 0 18px;
  font-size: clamp(34px, 4vw, 56px);
  line-height: 1.12;
  letter-spacing: 0.02em;
}

.description {
  max-width: 640px;
  margin: 0 0 28px;
  font-size: 18px;
  line-height: 1.9;
  color: var(--text-muted);
}

.feature-list {
  display: grid;
  gap: 14px;
}

.feature-item {
  display: flex;
  align-items: center;
  min-height: 58px;
  padding: 0 20px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.54);
  border: 1px solid rgba(255, 255, 255, 0.58);
  box-shadow: 0 20px 40px rgba(18, 38, 63, 0.06);
  color: #21415f;
  font-size: 15px;
}

.feature-item::before {
  content: '';
  width: 10px;
  height: 10px;
  margin-right: 14px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--brand), var(--accent));
  box-shadow: 0 0 0 6px rgba(14, 76, 146, 0.08);
}

.login-panel {
  position: relative;
}

.panel-decoration {
  position: absolute;
  inset: 14px -20px -18px 20px;
  border-radius: 32px;
  background: linear-gradient(180deg, rgba(14, 76, 146, 0.22), rgba(242, 140, 40, 0.18));
  filter: blur(24px);
}

.login-card {
  position: relative;
  border: 1px solid var(--panel-border);
  border-radius: 28px;
  background: var(--panel-bg);
  backdrop-filter: blur(18px);
  box-shadow: 0 30px 60px rgba(18, 38, 63, 0.12);
}

.card-head {
  margin-bottom: 26px;
}

.card-head h2 {
  margin: 0;
  font-size: 30px;
  color: var(--brand-deep);
}

.card-head p {
  margin: 10px 0 0;
  color: var(--text-muted);
  font-size: 14px;
}

.captcha-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 128px;
  gap: 12px;
  align-items: stretch;
}

.captcha-box {
  border: 0;
  padding: 0;
  border-radius: 16px;
  overflow: hidden;
  background: #edf4fb;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.captcha-box:hover {
  transform: translateY(-1px);
  box-shadow: 0 12px 24px rgba(14, 76, 146, 0.14);
}

.captcha-image,
.captcha-fallback {
  width: 100%;
  height: 100%;
  min-height: 48px;
}

.captcha-image {
  object-fit: cover;
  display: block;
}

.captcha-fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  color: var(--brand);
  font-size: 13px;
}

.submit-button {
  width: 100%;
  height: 50px;
  margin-top: 10px;
  border: 0;
  border-radius: 16px;
  background: linear-gradient(135deg, var(--brand), #1762b5 64%, #2a7bd3);
  box-shadow: 0 18px 34px rgba(14, 76, 146, 0.24);
  font-weight: 700;
  letter-spacing: 0.06em;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  font-size: 13px;
  color: var(--text-muted);
}

.text-action {
  border: 0;
  background: transparent;
  color: var(--brand);
  font-weight: 600;
  cursor: pointer;
}

:deep(.el-card__body) {
  padding: 34px 34px 28px;
}

:deep(.el-input__wrapper) {
  min-height: 50px;
  border-radius: 16px;
  box-shadow: 0 0 0 1px rgba(14, 76, 146, 0.1);
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px rgba(14, 76, 146, 0.45);
}

:deep(.el-form-item) {
  margin-bottom: 18px;
}

@media (max-width: 980px) {
  .page-header {
    padding: 24px 20px 0;
  }

  .header-action {
    display: none;
  }

  .hero {
    grid-template-columns: 1fr;
    gap: 24px;
    padding: 20px 20px 40px;
  }

  .hero-copy {
    padding-right: 0;
  }

  .hero-copy h1 {
    font-size: 34px;
  }

  .description {
    font-size: 16px;
  }

  .login-panel {
    width: 100%;
    max-width: 480px;
  }
}

@media (max-width: 640px) {
  .feature-list {
    gap: 10px;
  }

  .feature-item {
    padding: 16px 18px;
    align-items: flex-start;
  }

  .captcha-row {
    grid-template-columns: 1fr;
  }

  :deep(.el-card__body) {
    padding: 24px 20px;
  }
}
</style>

