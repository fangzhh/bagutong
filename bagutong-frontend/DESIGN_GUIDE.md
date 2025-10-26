# 八股通设计指南

## 设计理念

本项目采用**苹果设计风格**，追求简洁、优雅、高效的用户体验。

## 核心设计原则

### 1. 简洁至上
- 去除不必要的装饰元素
- 大量留白，让内容呼吸
- 清晰的视觉层次

### 2. 一致性
- 统一的圆角（12px、16px）
- 统一的间距（4px 的倍数）
- 统一的颜色方案

### 3. 响应式
- 移动优先设计
- 流畅的断点过渡
- 适配各种屏幕尺寸

### 4. 微交互
- 平滑的过渡动画（200-300ms）
- 悬停状态反馈
- 点击状态反馈

## 颜色系统

### 主色调
```css
/* 品牌色 - 蓝紫渐变 */
from-blue-500 to-purple-600
#3B82F6 → #9333EA

/* 主要蓝色 */
blue-50:  #EFF6FF
blue-100: #DBEAFE
blue-500: #3B82F6
blue-600: #2563EB
```

### 中性色
```css
/* 背景色 */
gray-50:  #F9FAFB  /* 页面背景 */
white:    #FFFFFF  /* 卡片背景 */

/* 文字色 */
gray-900: #111827  /* 主要文字 */
gray-600: #4B5563  /* 次要文字 */
gray-500: #6B7280  /* 辅助文字 */

/* 边框色 */
gray-100: #F3F4F6  /* 浅边框 */
gray-200: #E5E7EB  /* 标准边框 */
```

### 功能色
```css
/* 成功 */
green-500: #10B981
green-600: #059669

/* 警告 */
orange-500: #F59E0B
orange-600: #D97706

/* 错误 */
red-500: #EF4444
red-600: #DC2626
```

## 排版系统

### 字体
```css
font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 
             'Roboto', 'Helvetica Neue', Arial, sans-serif;
```

### 字号
```css
text-xs:   12px  /* 辅助文字 */
text-sm:   14px  /* 次要文字 */
text-base: 16px  /* 正文 */
text-lg:   18px  /* 小标题 */
text-xl:   20px  /* 标题 */
text-2xl:  24px  /* 大标题 */
text-3xl:  30px  /* 页面标题 */
text-4xl:  36px  /* Hero 标题 */
text-5xl:  48px  /* 超大标题 */
```

### 字重
```css
font-normal:   400  /* 正文 */
font-medium:   500  /* 强调 */
font-semibold: 600  /* 小标题 */
font-bold:     700  /* 标题 */
```

## 间距系统

使用 4px 基础单位：

```css
space-1:  4px
space-2:  8px
space-3:  12px
space-4:  16px
space-6:  24px
space-8:  32px
space-12: 48px
space-16: 64px
space-20: 80px
```

## 圆角系统

```css
rounded-lg:  8px   /* 小元素 */
rounded-xl:  12px  /* 按钮、输入框 */
rounded-2xl: 16px  /* 卡片 */
rounded-full: 9999px /* 圆形 */
```

## 阴影系统

```css
/* 轻微阴影 - 默认卡片 */
shadow-sm: 0 1px 2px rgba(0, 0, 0, 0.05)

/* 标准阴影 - 悬停卡片 */
shadow: 0 1px 3px rgba(0, 0, 0, 0.1)

/* 中等阴影 - 弹出元素 */
shadow-md: 0 4px 6px rgba(0, 0, 0, 0.1)

/* 大阴影 - 模态框 */
shadow-lg: 0 10px 15px rgba(0, 0, 0, 0.1)

/* 超大阴影 - 强调元素 */
shadow-xl: 0 20px 25px rgba(0, 0, 0, 0.1)
```

## 组件设计规范

### 按钮

#### 主要按钮
```vue
<a-button type="primary" shape="round" size="large">
  按钮文字
</a-button>
```
- 渐变背景（蓝紫）
- 圆角 24px
- 悬停时阴影增强
- 点击时轻微缩放

#### 次要按钮
```vue
<a-button shape="round" size="large">
  按钮文字
</a-button>
```
- 白色背景
- 灰色边框
- 悬停时边框变蓝

### 卡片

```vue
<div class="card-apple">
  <!-- 内容 -->
</div>
```
- 白色背景
- 16px 圆角
- 轻微阴影
- 悬停时阴影增强、边框变蓝、轻微上移

### 输入框

```vue
<a-input size="large" class="input-apple" />
```
- 12px 圆角
- 灰色边框
- 聚焦时蓝色边框和光晕

### 导航链接

```vue
<NuxtLink class="nav-link">
  链接文字
</NuxtLink>
```
- 灰色文字
- 悬停时背景变浅、文字变蓝
- 激活时蓝色背景、蓝色文字

## 动画规范

### 过渡时间
```css
duration-200: 200ms  /* 快速交互 */
duration-300: 300ms  /* 标准过渡 */
duration-500: 500ms  /* 慢速过渡 */
```

### 缓动函数
```css
ease-in-out: cubic-bezier(0.4, 0, 0.2, 1)  /* 标准 */
ease-out: cubic-bezier(0, 0, 0.2, 1)       /* 进入 */
ease-in: cubic-bezier(0.4, 0, 1, 1)        /* 退出 */
```

### 常用动画

#### 淡入
```css
@keyframes fade-in {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
```

#### 缩放
```css
hover:scale-105  /* 悬停放大 */
active:scale-95  /* 点击缩小 */
```

## 响应式断点

```css
sm:  640px   /* 手机横屏 */
md:  768px   /* 平板 */
lg:  1024px  /* 小屏电脑 */
xl:  1280px  /* 桌面 */
2xl: 1536px  /* 大屏 */
```

## 布局规范

### 容器宽度
```css
max-w-7xl: 1280px  /* 主容器 */
max-w-4xl: 896px   /* 内容容器 */
max-w-2xl: 672px   /* 窄容器 */
```

### 内边距
```css
px-4:  16px  /* 移动端 */
px-6:  24px  /* 平板 */
px-8:  32px  /* 桌面 */
```

### 网格布局
```css
/* 移动端 */
grid-cols-1

/* 平板 */
md:grid-cols-2

/* 桌面 */
lg:grid-cols-3
xl:grid-cols-4
```

## 图标使用

使用 Ant Design Icons：

```vue
import { 
  HomeOutlined,
  UserOutlined,
  SettingOutlined 
} from '@ant-design/icons-vue'
```

- 统一使用 Outlined 风格
- 大小与文字对齐
- 颜色继承父元素

## 可访问性

### 颜色对比度
- 正文文字：至少 4.5:1
- 大文字：至少 3:1

### 焦点状态
- 所有可交互元素都有明显的焦点状态
- 使用蓝色光晕表示焦点

### 语义化 HTML
- 使用正确的 HTML 标签
- 添加适当的 ARIA 属性

## 性能优化

### 图片
- 使用 WebP 格式
- 提供多种尺寸
- 懒加载非首屏图片

### 动画
- 使用 CSS 动画而非 JS
- 使用 transform 和 opacity
- 避免触发重排

### 字体
- 使用系统字体栈
- 避免加载外部字体

## 开发建议

1. **组件化**：将重复的 UI 抽象为组件
2. **复用样式**：使用 Tailwind 的 @apply 指令
3. **保持一致**：遵循设计系统
4. **测试响应式**：在多种设备上测试
5. **优化性能**：关注加载速度和动画流畅度

## 参考资源

- [Apple Human Interface Guidelines](https://developer.apple.com/design/human-interface-guidelines/)
- [Tailwind CSS 文档](https://tailwindcss.com/)
- [Ant Design Vue 文档](https://antdv.com/)

