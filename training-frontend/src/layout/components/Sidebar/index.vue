<template>
  <div :class="{ 'has-logo': showLogo }" class="sidebar-container">
    <logo v-if="showLogo" :collapse="isCollapse" />
    <el-scrollbar wrap-class="scrollbar-wrapper">
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :background-color="getMenuBackground"
        :text-color="getMenuTextColor"
        :unique-opened="true"
        :active-text-color="theme"
        :collapse-transition="false"
        mode="vertical"
        :class="[sideTheme, 'custom-menu']"
      >
        <sidebar-item
          v-for="(route, index) in sidebarRouters"
          :key="route.path + index"
          :item="route"
          :base-path="route.path"
        />
      </el-menu>
    </el-scrollbar>
  </div>
</template>

<script setup>
import Logo from './Logo'
import SidebarItem from './SidebarItem'
import variables from '@/assets/styles/variables.module.scss'
import useAppStore from '@/store/modules/app'
import useSettingsStore from '@/store/modules/settings'
import usePermissionStore from '@/store/modules/permission'

const route = useRoute();
const appStore = useAppStore()
const settingsStore = useSettingsStore()
const permissionStore = usePermissionStore()

const sidebarRouters = computed(() => permissionStore.sidebarRouters);
const showLogo = computed(() => settingsStore.sidebarLogo);
const sideTheme = computed(() => settingsStore.sideTheme);
const theme = computed(() => settingsStore.theme);
const isCollapse = computed(() => !appStore.sidebar.opened);

// 获取菜单背景色
const getMenuBackground = computed(() => {
  if (settingsStore.isDark) {
    return 'var(--sidebar-bg)';
  }
  return sideTheme.value === 'theme-dark' ? variables.menuBg : variables.menuLightBg;
});

// 获取菜单文字颜色
const getMenuTextColor = computed(() => {
  if (settingsStore.isDark) {
    return 'var(--sidebar-text)';
  }
  // 改成深灰色 - 和子菜单文字颜色一致
  return '#1f2937';
});

const activeMenu = computed(() => {
  const { meta, path } = route;
  if (meta.activeMenu) {
    return meta.activeMenu;
  }
  return path;
});
</script>

<style lang="scss" scoped>
// ===== 现代企业级侧边栏设计 - 浅色现代主题 =====
.sidebar-container {
  // 现代浅色渐变背景 - 加深至更接近白灰色
  background: linear-gradient(135deg, #e8eef8 0%, #dfe9f6 25%, #e1ecf8 50%, #dfe9f6 75%, #e8eef8 100%);
  border-right: 1px solid rgba(15, 23, 42, 0.15);
  position: relative;

  // 覆盖 Element Plus 的菜单悬停背景色 CSS 变量
  --el-menu-item-height: 48px;
  --el-menu-hover-bg-color: rgba(200, 210, 230, 0.4) !important;
  --el-menu-bg-color: transparent;
  --el-menu-text-color: #1f2937;

  // 添加背景光晕效果
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 300px;
    background: radial-gradient(300px 300px at 50% -50%, rgba(59, 130, 246, 0.12), transparent);
    pointer-events: none;
    z-index: 0;
  }

  .scrollbar-wrapper {
    padding: 16px 10px 20px 10px;
    background: transparent;
    position: relative;
    z-index: 1;
  }

  .el-menu {
    border: none;
    height: 100%;
    width: 100% !important;
    background: transparent;

    // 隐藏Element Plus默认的菜单分隔线
    :deep(.el-menu-item::after),
    :deep(.el-sub-menu__title::after) {
      display: none !important;
    }

    // 移除菜单项之间的边框和分隔符
    :deep(.el-menu-item) {
      border: none !important;
      border-bottom: none !important;
      border-top: none !important;
    }

    :deep(.el-sub-menu) {
      border: none !important;
      border-bottom: none !important;
      border-top: none !important;

      > .el-sub-menu__title {
        border: none !important;
        border-bottom: none !important;
        border-top: none !important;
      }
    }

    // 隐藏所有可能的分隔线元素
    :deep(.el-divider) {
      display: none !important;
    }

    // 隐藏菜单的默认分隔样式
    :deep(.el-menu--inline) {
      border: none !important;

      .el-menu-item,
      .el-sub-menu__title {
        border: none !important;
        border-bottom: none !important;

        &::after {
          display: none !important;
        }
      }
    }

    // ===== 全局菜单悬停样式覆盖 =====
    // 这是关键：覆盖 Element Plus 默认的悬停背景色
    &.custom-menu {
      :deep(.el-menu-item:hover),
      :deep(.el-sub-menu__title:hover) {
        background-color: rgba(200, 210, 230, 0.4) !important;
      }

      :deep(.el-menu--inline .el-menu-item:hover),
      :deep(.el-menu--inline .el-sub-menu__title:hover) {
        background-color: rgba(200, 210, 230, 0.4) !important;
      }

      // 特别针对嵌套菜单的悬停样式
      :deep(.nest-menu .el-menu-item:hover),
      :deep(.nest-menu .el-sub-menu__title:hover) {
        background-color: rgba(200, 210, 230, 0.4) !important;
      }
    }

    // 菜单项基础样式
    .el-menu-item,
    .el-sub-menu__title {
      height: 56px !important;
      line-height: 56px !important;
      margin: 4px 10px !important; // 增加上下左右间距
      padding: 0 16px !important;
      border-radius: 12px !important; // 更圆润的 SaaS 风格
      font-size: 14px;
      font-weight: 600;
      transition: all 0.35s cubic-bezier(0.25, 0.46, 0.45, 0.94);
      color: rgba(15, 23, 42, 0.9) !important;
      position: relative;
      backdrop-filter: blur(8px);
      border: 1px solid rgba(59, 130, 246, 0.15);
      display: flex;
      align-items: center;
      overflow: hidden;

      // 背景光晕效果
      &::after {
        content: '';
        position: absolute;
        top: 50%;
        left: 50%;
        width: 0;
        height: 0;
        border-radius: 50%;
        background: radial-gradient(circle, rgba(59, 130, 246, 0.15) 0%, transparent 70%);
        transform: translate(-50%, -50%);
        transition: width 0.6s, height 0.6s;
        z-index: 0;
      }

      &:hover {
        color: rgba(15, 23, 42, 0.98) !important;
        background: rgba(59, 130, 246, 0.12) !important;
        border-color: rgba(59, 130, 246, 0.3);
        transform: translateX(3px);
        box-shadow: 0 8px 24px rgba(15, 98, 254, 0.15), inset 0 1px 1px rgba(59, 130, 246, 0.12);

        &::after {
          width: 80px;
          height: 80px;
        }

        :deep(.svg-icon) {
          filter: brightness(1.1) drop-shadow(0 0 4px rgba(59, 130, 246, 0.3));
        }
      }

      :deep(.svg-icon) {
        position: relative;
        z-index: 1;
        transition: filter 0.3s ease;
      }

      :deep(.menu-title) {
        position: relative;
        z-index: 1;
      }
    }

    // 激活的菜单项 - 高级蓝色渐变，文字更清晰
    .el-menu-item.is-active {
      color: #ffffff !important;
      background: linear-gradient(135deg, #3b82f6 0%, #0f62fe 50%, #2563eb 100%) !important;
      border: 1px solid rgba(255, 255, 255, 0.2);
      box-shadow: 0 12px 32px rgba(15, 98, 254, 0.35), 
                  inset 0 1px 1px rgba(255, 255, 255, 0.2);
      font-weight: 700;
      transform: translateX(0);
      backdrop-filter: blur(16px);

      // 左侧发光指示器
      &::before {
        content: '';
        position: absolute;
        left: 6px;
        top: 50%;
        transform: translateY(-50%);
        width: 5px;
        height: 24px;
        background: linear-gradient(180deg, rgba(255, 255, 255, 0.3) 0%, rgba(255, 255, 255, 0.9) 50%, rgba(255, 255, 255, 0.3) 100%);
        border-radius: 3px;
        box-shadow: 0 0 12px rgba(255, 255, 255, 0.5);
        z-index: 2;
      }

      &::after {
        display: none;
      }

      &:hover {
        box-shadow: 0 16px 40px rgba(15, 98, 254, 0.4),
                    inset 0 1px 2px rgba(255, 255, 255, 0.3);
        transform: translateX(0) translateY(-1px);
      }

      :deep(.svg-icon) {
        filter: brightness(1.15) drop-shadow(0 0 6px rgba(255, 255, 255, 0.3));
      }
    }

    // 子菜单标题
    .el-sub-menu__title {
      &:hover {
        background: rgba(59, 130, 246, 0.12) !important;
        border-color: rgba(59, 130, 246, 0.3);
      }

      // 展开时的样式
      &.is-active {
        color: rgba(15, 23, 42, 0.95);
        background: rgba(59, 130, 246, 0.1) !important;
        border-color: rgba(59, 130, 246, 0.3);
      }
    }

    // SVG图标样式
    :deep(.el-menu-item .svg-icon),
    :deep(.el-sub-menu__title .svg-icon) {
      font-size: 18px;
      transition: all 0.3s cubic-bezier(0.25, 0.46, 0.45, 0.94);
      margin-right: 8px;
      opacity: 0.9;
      color: rgba(15, 23, 42, 0.85);
    }

    // 激活的子菜单
    :deep(.el-sub-menu.is-active > .el-sub-menu__title) {
      color: rgba(15, 23, 42, 0.95);
      background: rgba(59, 130, 246, 0.1) !important;
      border-color: rgba(59, 130, 246, 0.3);
      font-weight: 600;

      .svg-icon {
        filter: brightness(0.95);
        opacity: 1;
      }
    }

    // 嵌套菜单 - 使用相同的浅色背景
    :deep(.nest-menu) {
      background: linear-gradient(135deg, #e8eef8 0%, #dfe9f6 100%) !important;
      padding-left: 8px;
      margin-top: 0 !important;
      margin-left: -10px;
      margin-right: -10px;
      margin-bottom: 0;
      padding-right: 10px;
      padding-bottom: 4px;
      padding-left: 12px;
      border-left: 2px solid rgba(59, 130, 246, 0.25);
      border-top: none !important;
      border-bottom: none !important;

      // 极限覆盖 Element Plus 的悬停样式
      .el-menu-item {
        background-color: transparent !important;

        &:hover {
          background-color: rgba(200, 210, 230, 0.4) !important;
        }
      }

      .el-sub-menu__title {
        background-color: transparent !important;

        &:hover {
          background-color: rgba(200, 210, 230, 0.4) !important;
        }
      }

      // 直接覆盖 Element Plus 的菜单项悬停样式
      :deep(.el-menu-item:hover),
      :deep(.el-sub-menu__title:hover) {
        background-color: rgba(200, 210, 230, 0.4) !important;
        border-color: rgba(59, 130, 246, 0.2) !important;
        box-shadow: none !important;
        color: rgba(15, 23, 42, 0.95) !important;
      }

      .el-menu-item,
      .el-sub-menu__title {
        height: 44px;
        margin: 4px 6px;
        font-size: 13px;
        padding: 0 12px;
        border-radius: 10px;
        border: 1px solid rgba(59, 130, 246, 0.12);
        color: rgba(15, 23, 42, 0.9);
        font-weight: 500;
        background: transparent !important;
        border-top: none !important;
        border-bottom: none !important;
        
        &:hover {
          background: rgba(200, 210, 230, 0.4) !important;
          border-color: rgba(59, 130, 246, 0.2) !important;
          box-shadow: none !important;
          color: rgba(15, 23, 42, 0.95) !important;
        }

        .svg-icon {
          color: rgba(15, 23, 42, 0.8);
        }

        &:hover .svg-icon {
          color: rgba(15, 23, 42, 0.9);
        }
      }

      // 嵌套菜单的激活状态
      .el-menu-item.is-active {
        background: rgba(59, 130, 246, 0.15) !important;
        border-color: rgba(59, 130, 246, 0.2);
        box-shadow: none;
        color: rgba(15, 23, 42, 0.9) !important;
        font-weight: 600;
        border-bottom: none !important;

        &::before {
          width: 4px;
          height: 20px;
          left: 4px;
          background: rgba(59, 130, 246, 0.6);
          box-shadow: 0 0 6px rgba(59, 130, 246, 0.3);
        }

        .svg-icon {
          color: rgba(15, 23, 42, 0.85);
          filter: none;
          opacity: 1;
        }
      }
    }
  }
}
</style>

<style lang="scss">
// ===== 暗色模式适配 =====
html.dark .sidebar-container {
  background: #141414 !important;
  border-right: 1px solid rgba(255, 255, 255, 0.08) !important;

  &::before {
    display: none; // 移除背景光晕
  }

  .el-menu.custom-menu {
    .el-menu-item:not(.is-active),
    .el-sub-menu__title {
      color: #a0aec0 !important;
      border-color: transparent !important;
      background: transparent !important;

      &:hover {
        background: rgba(255, 255, 255, 0.05) !important;
        color: #e2e8f0 !important;
        border-color: rgba(255, 255, 255, 0.1) !important;
      }
    }

    .el-sub-menu.is-active > .el-sub-menu__title {
      color: #e2e8f0 !important;
      background: rgba(255, 255, 255, 0.05) !important;
    }

    .svg-icon {
      color: #a0aec0 !important;
    }

    .el-menu-item:not(.is-active):hover .svg-icon,
    .el-sub-menu__title:hover .svg-icon {
      color: #e2e8f0 !important;
    }

    // 激活项维持亮色/品牌色
    .el-menu-item.is-active {
      color: #ffffff !important;
      background: linear-gradient(135deg, rgba(59, 130, 246, 0.8) 0%, rgba(15, 98, 254, 0.8) 100%) !important;
      border: 1px solid rgba(255, 255, 255, 0.1);
    }

    .nest-menu {
      background: #1d1e1f !important;
      border-left: 2px solid rgba(255, 255, 255, 0.1);

      .el-menu-item,
      .el-sub-menu__title {
        color: #a0aec0 !important;
        border-color: transparent !important;

        &:hover {
          background: rgba(255, 255, 255, 0.05) !important;
          color: #e2e8f0 !important;
          border-color: rgba(255, 255, 255, 0.1) !important;
        }
      }
    }
  }
}
</style>
