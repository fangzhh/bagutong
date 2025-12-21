<template>
  <div
    class="min-h-screen flex flex-col bg-gray-50 dark:bg-gray-900 transition-colors duration-300"
  >
    <!-- 顶部导航栏 -->
    <header
      class="sticky top-0 z-50 bg-white/80 dark:bg-gray-800/80 backdrop-blur-md border-b border-gray-200 dark:border-gray-700 transition-colors duration-300"
    >
      <nav class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex justify-between items-center h-16">
          <!-- Logo 和网站名称 -->
          <Logo />

          <!-- 中间导航 -->
          <div v-auto-animate class="hidden md:flex items-center space-x-1">
            <NuxtLink
              to="/"
              class="nav-link"
              :class="{ 'nav-link-active': $route.path === '/' }"
            >
              <HomeOutlined class="mr-1" />
              主页
            </NuxtLink>
            <NuxtLink
              to="/question-bank"
              class="nav-link"
              :class="{
                'nav-link-active': $route.path.startsWith('/question-bank'),
              }"
            >
              <DatabaseOutlined class="mr-1" />
              题库
            </NuxtLink>
            <NuxtLink
              to="/review"
              class="nav-link"
              :class="{
                'nav-link-active': $route.path.startsWith('/review') || $route.path.startsWith('/memory'),
              }"
            >
              <ReadOutlined class="mr-1" />
              智能复习
            </NuxtLink>
          </div>

          <!-- 右侧用户信息 -->
          <div class="flex items-center space-x-2">
            <!-- 搜索图标 -->
            <a-tooltip title="搜索题目">
              <button
                class="nav-icon-btn"
                @click="navigateTo('/questions')"
              >
                <SearchOutlined class="text-lg" />
              </button>
            </a-tooltip>

            <!-- VIP会员 -->
            <a-tooltip title="VIP会员">
              <a class="vip-btn hidden md:flex items-center cursor-pointer" @click="navigateTo('/vip')">
                <CrownOutlined class="vip-icon" />
                <span class="vip-text">会员</span>
              </a>
            </a-tooltip>

            <!-- 深色模式切换（使用 Ant Design 图标） -->
            <button
              class="p-2 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors flex items-center justify-center border-0 outline-none focus:outline-none"
              :title="
                colorMode.value === 'dark' ? '切换到浅色模式' : '切换到深色模式'
              "
              @click="toggleDarkMode"
            >
              <!-- 浅色模式：灯泡描边；深色模式：灯泡实心 -->
              <BulbOutlined
                v-if="colorMode.value !== 'dark'"
                class="text-lg text-gray-700"
              />
              <BulbFilled
                v-else
                class="text-lg text-yellow-300"
              />
            </button>

            <!-- 未登录 -->
            <template v-if="!isLogin">
              <a-button
                type="primary"
                shape="round"
                class="login-btn"
                @click="navigateTo('/login')"
              >
                <template #icon>
                  <UserOutlined />
                </template>
                登录
              </a-button>
            </template>

            <!-- 已登录 -->
            <template v-else>
              <a-dropdown>
                <div class="user-info">
                  <a-avatar :src="currentUser?.userAvatar" :size="36">
                    <template #icon>
                      <UserOutlined />
                    </template>
                  </a-avatar>
                  <span class="ml-2 hidden md:inline">{{
                    currentUser?.userName || "用户"
                  }}</span>
                </div>
                <template #overlay>
                  <a-menu>
                    <a-menu-item key="profile" @click="navigateTo('/profile')">
                      <UserOutlined class="mr-2" />
                      个人中心
                    </a-menu-item>
                    <a-menu-item key="my-bank" @click="navigateTo('/my/question-bank')">
                      <DatabaseOutlined class="mr-2" />
                      我的题库
                    </a-menu-item>
                    <template v-if="isAdmin">
                      <a-menu-item key="admin-bank" @click="navigateTo('/admin/question-bank')">
                        <DatabaseOutlined class="mr-2" />
                        题库管理
                      </a-menu-item>
                      <a-menu-item key="admin-questions" @click="navigateTo('/admin/questions')">
                        <ReadOutlined class="mr-2" />
                        题目管理
                      </a-menu-item>
                    </template>
                    <a-menu-item key="posts" @click="navigateTo('/posts/manage')">
                      <FormOutlined class="mr-2" />
                      帖子管理
                    </a-menu-item>
                    <a-menu-divider />
                    <a-menu-item key="logout" @click="handleLogout">
                      <LogoutOutlined class="mr-2" />
                      退出登录
                    </a-menu-item>
                  </a-menu>
                </template>
              </a-dropdown>
            </template>
          </div>

          <!-- 移动端菜单按钮 -->
          <div class="md:hidden">
            <a-button type="text" @click="mobileMenuOpen = !mobileMenuOpen">
              <MenuOutlined v-if="!mobileMenuOpen" />
              <CloseOutlined v-else />
            </a-button>
          </div>
        </div>

        <!-- 移动端菜单 -->
        <div
          v-if="mobileMenuOpen"
          class="md:hidden py-4 space-y-2 border-t border-gray-100"
        >
          <NuxtLink
            to="/"
            class="mobile-nav-link"
            @click="mobileMenuOpen = false"
          >
            <HomeOutlined class="mr-2" />
            主页
          </NuxtLink>
          <NuxtLink
            to="/question-bank"
            class="mobile-nav-link"
            @click="mobileMenuOpen = false"
          >
            <DatabaseOutlined class="mr-2" />
            题库
          </NuxtLink>
          <NuxtLink
            to="/review"
            class="mobile-nav-link"
            @click="mobileMenuOpen = false"
          >
            <ReadOutlined class="mr-2" />
            智能复习
          </NuxtLink>
        </div>
      </nav>
    </header>

    <!-- 主要内容区域 -->
    <main class="flex-1">
      <slot />
    </main>

    <!-- 底部 -->
    <footer
      class="bg-white dark:bg-gray-800 border-t border-gray-200 dark:border-gray-700 mt-auto transition-colors duration-300"
    >
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
        <div v-auto-animate class="grid grid-cols-1 md:grid-cols-4 gap-8">
          <!-- 关于 -->
          <div>
            <h3
              class="text-sm font-semibold text-gray-900 dark:text-gray-100 mb-4"
            >
              关于
            </h3>
            <ul class="space-y-2">
              <li>
                <a href="#" class="footer-link">关于我们</a>
              </li>
              <li>
                <a href="#" class="footer-link">团队介绍</a>
              </li>
              <li>
                <a href="#" class="footer-link">加入我们</a>
              </li>
            </ul>
          </div>

          <!-- 联系我们 -->
          <div>
            <h3
              class="text-sm font-semibold text-gray-900 dark:text-gray-100 mb-4"
            >
              联系我们
            </h3>
            <ul class="space-y-2">
              <li>
                <a href="#" class="footer-link">
                  <MailOutlined class="mr-1" />
                  邮箱联系
                </a>
              </li>
              <li>
                <a href="#" class="footer-link">
                  <WechatOutlined class="mr-1" />
                  微信客服
                </a>
              </li>
              <li>
                <a href="#" class="footer-link">
                  <QqOutlined class="mr-1" />
                  QQ交流群
                </a>
              </li>
            </ul>
          </div>

          <!-- 友情链接 -->
          <div>
            <h3
              class="text-sm font-semibold text-gray-900 dark:text-gray-100 mb-4"
            >
              友情链接
            </h3>
            <ul class="space-y-2">
              <li>
                <a href="#" class="footer-link">编程导航</a>
              </li>
              <li>
                <a href="#" class="footer-link">代码随想录</a>
              </li>
              <li>
                <a href="#" class="footer-link">力扣中国</a>
              </li>
            </ul>
          </div>

          <!-- 二维码 -->
          <div>
            <h3
              class="text-sm font-semibold text-gray-900 dark:text-gray-100 mb-4"
            >
              关注我们
            </h3>
            <div
              class="bg-gray-100 dark:bg-gray-700 w-32 h-32 rounded-lg flex items-center justify-center transition-colors duration-300"
            >
              <QrcodeOutlined
                class="text-4xl text-gray-400 dark:text-gray-500"
              />
            </div>
            <p class="text-xs text-gray-500 dark:text-gray-400 mt-2">
              扫码关注公众号
            </p>
          </div>
        </div>

        <!-- 底部版权信息 -->
        <div class="mt-8 pt-8 border-t border-gray-200 dark:border-gray-700">
          <div
            class="flex flex-col md:flex-row justify-between items-center space-y-4 md:space-y-0"
          >
            <div class="text-sm text-gray-500 dark:text-gray-400">
              © 2025 八股通. All rights reserved.
            </div>
            <div
              class="flex items-center space-x-4 text-sm text-gray-500 dark:text-gray-400"
            >
              <a
                href="#"
                class="hover:text-gray-900 dark:hover:text-gray-100 transition-colors"
              >
                <SafetyOutlined class="mr-1" />
                网络备案号：京ICP备XXXXXXXX号
              </a>
            </div>
          </div>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";
import {
  HomeOutlined,
  DatabaseOutlined,
  ReadOutlined,
  UserOutlined,
  MenuOutlined,
  CloseOutlined,
  MailOutlined,
  WechatOutlined,
  QqOutlined,
  QrcodeOutlined,
  SafetyOutlined,
  SettingOutlined,
  LogoutOutlined,
  CrownOutlined,
  FormOutlined,
  SearchOutlined,
  BulbOutlined,
  BulbFilled,
  HeartOutlined,
} from "@ant-design/icons-vue";
import { vAutoAnimate } from "@formkit/auto-animate/vue";

const mobileMenuOpen = ref(false);
const searchKeyword = ref('');
const { currentUser, isLogin, isAdmin, logout } = useUser();
const colorMode = useColorMode();

// 导航栏搜索
const handleNavSearch = () => {
  if (searchKeyword.value.trim()) {
    navigateTo(`/questions?search=${encodeURIComponent(searchKeyword.value)}`);
  }
};

// 监听登录状态变化
watch(isLogin, (newValue) => {
  // 登录状态变化时可以执行相关逻辑
});

// 切换深色模式
const toggleDarkMode = () => {
  colorMode.preference = colorMode.value === "dark" ? "light" : "dark";
};

// 退出登录
const handleLogout = async () => {
  await logout();
};

// 页面加载时获取用户信息
onMounted(async () => {
  const { fetchCurrentUser } = useUser();
  await fetchCurrentUser();
});
</script>

<style scoped>
/* 导航链接样式 */
.nav-link {
  @apply px-4 py-2 rounded-lg text-gray-700 dark:text-gray-300 font-medium transition-all duration-200 flex items-center;
  @apply hover:bg-gray-100 dark:hover:bg-gray-700 hover:text-blue-600 dark:hover:text-blue-400;
}

.nav-link-active {
  @apply bg-blue-50 dark:bg-blue-900/30 text-blue-600 dark:text-blue-400;
}

/* 移动端导航链接 */
.mobile-nav-link {
  @apply block px-4 py-3 rounded-lg text-gray-700 dark:text-gray-300 font-medium transition-all duration-200;
  @apply hover:bg-gray-100 dark:hover:bg-gray-700 hover:text-blue-600 dark:hover:text-blue-400 flex items-center;
}

/* 登录按钮 */
.login-btn {
  @apply bg-gradient-to-r from-blue-500 to-purple-600 border-0 shadow-md;
  @apply hover:shadow-lg hover:scale-105 transition-all duration-200;
}

/* 底部链接 */
.footer-link {
  @apply text-sm text-gray-600 dark:text-gray-400 hover:text-blue-600 dark:hover:text-blue-400 transition-colors duration-200 flex items-center;
}

/* 用户信息 */
.user-info {
  @apply flex items-center cursor-pointer px-3 py-2 rounded-lg;
  @apply hover:bg-gray-100 dark:hover:bg-gray-700 transition-all duration-200;
}

/* 用户下拉菜单 - 深色模式整体背景与文字颜色 */
.dark :deep(.ant-dropdown-menu) {
  @apply bg-gray-800 border border-gray-700;
}

.dark :deep(.ant-dropdown-menu-item),
.dark :deep(.ant-dropdown-menu-submenu-title) {
  @apply text-white;
}

.dark :deep(.ant-dropdown-menu-item:hover),
.dark :deep(.ant-dropdown-menu-submenu-title:hover),
.dark :deep(.ant-dropdown-menu-item-selected) {
  @apply bg-gray-700 text-white;
}

.dark :deep(.ant-dropdown-menu-item-divider) {
  @apply border-gray-700;
}

/* 全局图标垂直居中优化 */
:deep(.anticon) {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  vertical-align: middle;
}

/* 登录按钮图标居中 */
.login-btn :deep(.anticon) {
  margin-right: 6px;
}

/* 菜单项图标居中 */
:deep(.ant-menu-item) {
  display: flex;
  align-items: center;
}

/* 导航栏图标按钮 */
.nav-icon-btn {
  @apply p-2 rounded-lg transition-all duration-200 border-0 outline-none;
  @apply text-gray-600 dark:text-gray-300;
  @apply hover:bg-gray-100 dark:hover:bg-gray-700 hover:text-blue-600 dark:hover:text-blue-400;
}

/* VIP会员按钮 */
.vip-btn {
  @apply px-3 py-1.5 rounded-lg transition-all duration-200;
  @apply hover:bg-purple-50 dark:hover:bg-purple-900/30;
}

.vip-icon {
  @apply text-purple-500 dark:text-purple-400 text-lg mr-1;
}

.vip-text {
  @apply text-purple-600 dark:text-purple-400 font-medium text-sm;
}
</style>

<!-- 全局样式：为 Ant Design 下拉菜单做深色模式适配（非 scoped，直接使用普通 CSS，避免 @apply 失效） -->
<style>
  /* 深色模式下，下拉菜单整体背景和边框 */
  .dark .ant-dropdown-menu {
    background-color: #111827 !important; /* gray-900 */
    border: 1px solid #374151 !important;  /* gray-700 */
    color: #e5e7eb !important;            /* gray-200 */
  }

  /* 菜单项文字和图标 */
  .dark .ant-dropdown-menu-item,
  .dark .ant-dropdown-menu-submenu-title {
    color: #e5e7eb !important; /* gray-200 */
  }

  .dark .ant-dropdown-menu .anticon {
    color: #e5e7eb !important;
  }

  /* hover / 选中状态：背景稍微亮一点，文字保持高对比度 */
  .dark .ant-dropdown-menu-item:hover,
  .dark .ant-dropdown-menu-submenu-title:hover,
  .dark .ant-dropdown-menu-item-selected {
    background-color: #1f2937 !important; /* gray-800 */
    color: #ffffff !important;
  }

  .dark .ant-dropdown-menu-item:hover .anticon,
  .dark .ant-dropdown-menu-submenu-title:hover .anticon,
  .dark .ant-dropdown-menu-item-selected .anticon {
    color: #ffffff !important;
  }

  /* 分割线颜色变暗一点 */
  .dark .ant-dropdown-menu-item-divider {
    border-color: #374151 !important;
  }
</style>
