<template>
  <div class="sidebar-logo-container" :class="{ collapse }">
    <transition name="sidebarLogoFade">
      <router-link v-if="collapse" key="collapse" class="sidebar-logo-link" to="/">
        <div class="logo-mark">
          <svg class="sidebar-logo" width="36" height="36" viewBox="0 0 36 36" fill="none" xmlns="http://www.w3.org/2000/svg">
            <rect x="4" y="4" width="28" height="28" rx="10" fill="url(#logoMiniGradient)" />
            <path d="M11 12.5H25V15H11V12.5ZM11 17.25H25V19.75H11V17.25ZM11 22H19.5V24.5H11V22Z" fill="white" />
            <defs>
              <linearGradient id="logoMiniGradient" x1="4" y1="4" x2="32" y2="32" gradientUnits="userSpaceOnUse">
                <stop stop-color="#48A3FF" />
                <stop offset="1" stop-color="#0F62FE" />
              </linearGradient>
            </defs>
          </svg>
        </div>
        <h1 class="sidebar-title collapse-title">{{ title }}</h1>
      </router-link>

      <router-link v-else key="expand" class="sidebar-logo-link" to="/">
        <div class="logo-mark">
          <svg class="sidebar-logo" width="42" height="42" viewBox="0 0 42 42" fill="none" xmlns="http://www.w3.org/2000/svg">
            <rect x="4" y="4" width="34" height="34" rx="12" fill="url(#logoGradient)" />
            <path d="M13 14.5H29V17.2H13V14.5ZM13 20H29V22.7H13V20ZM13 25.5H22.5V28.2H13V25.5Z" fill="white" />
            <defs>
              <linearGradient id="logoGradient" x1="4" y1="4" x2="38" y2="38" gradientUnits="userSpaceOnUse">
                <stop stop-color="#5DC7FF" />
                <stop offset="1" stop-color="#0F62FE" />
              </linearGradient>
            </defs>
          </svg>
        </div>
        <h1 class="sidebar-title">{{ title }}</h1>
      </router-link>
    </transition>
  </div>
</template>

<script setup>
defineProps({
  collapse: {
    type: Boolean,
    required: true
  }
});

const title = import.meta.env.VITE_APP_TITLE;
</script>

<style lang="scss" scoped>
.sidebarLogoFade-enter-active {
  transition: opacity 0.5s ease;
}

.sidebarLogoFade-enter,
.sidebarLogoFade-leave-to {
  opacity: 0;
}

.sidebar-logo-container {
  position: relative;
  width: 100%;
  padding: 12px 0 !important; // 极简内边距，保持容器紧凑
  display: flex !important;
  flex-direction: column !important;
  align-items: center !important;
  justify-content: center !important;
  overflow: visible;

  &.collapse {
    width: 54px !important;
    padding: 0 !important;
    display: flex !important;
    justify-content: center !important;
    align-items: center !important;
    background: transparent !important;

    .sidebar-logo-link {
      width: 100% !important;
      height: 100% !important;
      padding: 0 !important;
      display: flex !important;
      align-items: center !important;
      justify-content: center !important;
      background: transparent !important;
      border: none !important;
      box-shadow: none !important;
      backdrop-filter: none !important;

      &:hover .collapse-title {
        opacity: 1;
        visibility: visible;
        transform: translateY(-50%) translateX(10px) scale(1);
      }
    }

    .logo-mark {
      width: 34px !important;
      height: 34px !important;
      border-radius: 10px;
      box-shadow: 0 4px 12px rgba(15, 98, 254, 0.2);
      margin: 0 !important;
      float: none !important;
      display: flex !important;
      align-items: center !important;
      justify-content: center !important;
      
      &::before {
        display: none;
      }
    }

    .sidebar-logo {
      margin: 0 !important;
      float: none !important;
      display: block !important;
    }

    .collapse-title {
      position: fixed;
      left: 64px;
      top: 50%;
      transform: translateY(-50%) scale(0.95);
      max-width: 240px;
      padding: 12px 16px;
      border-radius: 12px;
      background: linear-gradient(135deg, rgba(15, 23, 42, 0.95), rgba(15, 17, 42, 0.95));
      border: 1px solid rgba(59, 130, 246, 0.3);
      box-shadow: 0 20px 48px rgba(15, 23, 42, 0.35), inset 0 1px 1px rgba(255, 255, 255, 0.08);
      pointer-events: none;
      z-index: 100;
      backdrop-filter: blur(16px);
      opacity: 0;
      visibility: hidden;
      transition: all 0.3s cubic-bezier(0.25, 0.46, 0.45, 0.94);
      font-weight: 700;
      color: #ffffff;
    }
  }
}

.sidebar-logo-link {
  width: 100%;
  display: flex !important;
  flex-direction: column !important;
  align-items: center !important;
  text-decoration: none;
  transition: all 0.3s cubic-bezier(0.25, 0.46, 0.45, 0.94);

  &:hover {
    background: transparent;
    transform: translateY(-2px);
  }
}

.logo-mark {
  width: 44px;
  height: 44px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 14px;
  background: linear-gradient(135deg, #3b82f6 0%, #0f62fe 100%);
  box-shadow: 0 8px 16px rgba(15, 98, 254, 0.3), inset 0 1px 1px rgba(255, 255, 255, 0.2);
  position: relative;
  overflow: hidden;
  margin-bottom: 12px !important; // 增加图标与下方文字的呼吸空间

  // 背景光效
  &::before {
    content: '';
    position: absolute;
    top: -50%;
    right: -50%;
    width: 200%;
    height: 200%;
    background: radial-gradient(circle, rgba(255, 255, 255, 0.1), transparent);
    animation: shine 3s infinite;
  }

  svg {
    position: relative;
    z-index: 1;
    width: 100%;
    height: 100%;
  }
}

@keyframes shine {
  0% {
    transform: translate(0, 0);
  }
  50% {
    transform: translate(10%, 10%);
  }
  100% {
    transform: translate(0, 0);
  }
}

.sidebar-title {
  margin: 0;
  color: rgba(15, 23, 42, 0.95);
  font-weight: 800;
  line-height: 1.2;
  font-size: 15px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  letter-spacing: 0.5px;
}
</style>
