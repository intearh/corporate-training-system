<template>
  <div class="navbar">
    <div class="navbar-left">
      <hamburger
        id="hamburger-container"
        :is-active="appStore.sidebar.opened"
        class="hamburger-container"
        @toggleClick="toggleSideBar"
      />
      <breadcrumb v-if="!settingsStore.topNav" id="breadcrumb-container" class="breadcrumb-container" />
      <top-nav v-if="settingsStore.topNav" id="topmenu-container" class="topmenu-container" />
    </div>

    <div class="right-menu">

      <div class="avatar-container">
        <el-dropdown trigger="click" @command="handleCommand">
          <div class="avatar-wrapper">
            <div class="avatar-meta">
              <span class="avatar-label">当前账号</span>
              <strong class="avatar-name">{{ displayName }}</strong>
            </div>
            <img :src="userStore.avatar" class="user-avatar" alt="用户头像" />
            <el-icon class="caret-icon"><caret-bottom /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <router-link to="/user/profile">
                <el-dropdown-item>个人中心</el-dropdown-item>
              </router-link>
              <el-dropdown-item v-if="settingsStore.showSettings" command="setLayout">
                <span>布局设置</span>
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <span>退出登录</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ElMessageBox } from "element-plus";
import Breadcrumb from "@/components/Breadcrumb";
import TopNav from "@/components/TopNav";
import Hamburger from "@/components/Hamburger";
import useAppStore from "@/store/modules/app";
import useUserStore from "@/store/modules/user";
import useSettingsStore from "@/store/modules/settings";

const appStore = useAppStore();
const userStore = useUserStore();
const settingsStore = useSettingsStore();
const displayName = computed(() => {
  if (!userStore.name) {
    return "系统管理员";
  }
  if (userStore.name.toLowerCase() === "admin") {
    return "系统管理员";
  }
  return userStore.name;
});

function toggleSideBar() {
  appStore.toggleSideBar();
}

function handleCommand(command) {
  switch (command) {
    case "setLayout":
      setLayout();
      break;
    case "logout":
      logout();
      break;
    default:
      break;
  }
}

function logout() {
  ElMessageBox.confirm("确定注销并退出当前系统吗？", "系统提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning"
  }).then(() => {
    userStore.logOut().then(() => {
      location.href = "/";
    });
  }).catch(() => {});
}

const emits = defineEmits(["setLayout"]);

function setLayout() {
  emits("setLayout");
}


</script>

<style lang="scss" scoped>
.navbar {
  min-height: 68px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 0 8px;
  border-radius: 24px;
  background: var(--navbar-bg);
  border: 1px solid var(--navbar-border, rgba(148, 163, 184, 0.18));
  box-shadow: var(--app-shadow, 0 24px 60px rgba(15, 23, 42, 0.08));
  backdrop-filter: blur(16px);
  overflow: visible;  // 确保下拉菜单不会被裁剪
}

.navbar-left {
  min-width: 0;
  flex: 1;
  display: flex;
  align-items: center;
}

.hamburger-container {
  width: 52px;
  height: 52px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 18px;
  transition: background 0.2s ease, transform 0.2s ease;
  -webkit-tap-highlight-color: transparent;

  &:hover {
    background: rgba(15, 98, 254, 0.08);
    transform: translateY(-1px);
  }
}

.breadcrumb-container {
  min-width: 0;
}

.topmenu-container {
  min-width: 0;
}

.right-menu {
  display: flex;
  align-items: center;
  gap: 16px;
  height: 100%;

  &:focus {
    outline: none;
  }
}



// 用户头像区域
.avatar-container {
  display: flex;
  align-items: center;
  min-height: 44px;
}

.avatar-wrapper {
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 8px 6px 12px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.8);
  border: 1px solid rgba(148, 163, 184, 0.14);
  cursor: pointer;
  transition: all 0.2s ease;
  height: auto;
  max-height: none;

  &:hover {
    background: rgba(255, 255, 255, 0.95);
    border-color: rgba(15, 98, 254, 0.2);
    transform: translateY(-1px);
    box-shadow: 0 8px 16px rgba(15, 23, 42, 0.1);
  }
}

.avatar-meta {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  line-height: 1.3;
  min-width: 0;
}

.avatar-label {
  font-size: 10px;
  color: var(--app-text-secondary);
  letter-spacing: 0.05em;
  white-space: nowrap;
}

.avatar-name {
  font-size: 13px;
  color: var(--app-text-primary);
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 12px;
  object-fit: cover;
  box-shadow: 0 6px 14px rgba(15, 23, 42, 0.12);
  flex-shrink: 0;
}

.caret-icon {
  color: var(--app-text-secondary);
  font-size: 11px;
  flex-shrink: 0;
}

@media (max-width: 768px) {
  .navbar {
    min-height: 60px;
    padding: 0 6px;
    border-radius: 18px;
  }

  .right-menu {
    gap: 8px;
  }



  .avatar-meta {
    display: none;
  }

  .avatar-wrapper {
    padding: 6px 8px;
  }
}
</style>
