<template>
  <div class="modern-login">
    <div class="login-container">
      <!-- 左侧品牌展示区 -->
      <div class="brand-section">
        <img src="@sky/assets/login/login-l.png" alt="苍穹外卖" class="brand-image" />
        <div class="brand-overlay">
          <div class="brand-content">
            <h2 class="brand-name">商家后台管理</h2>
            <p class="brand-slogan">高效管理 · 智慧经营</p>
          </div>
        </div>
      </div>

      <!-- 右侧登录表单区 -->
      <div class="form-section">
        <div class="form-container">
          <div class="form-header">
            <h1 class="form-title">商家后台登录</h1>
            <p class="form-subtitle">请输入您的账号信息</p>
          </div>

          <el-form
            ref="loginFormRef"
            :model="loginForm"
            :rules="loginRules"
            class="login-form"
          >
            <el-form-item prop="username" class="form-item">
              <el-input
                v-model="loginForm.username"
                type="text"
                auto-complete="off"
                placeholder="请输入账号"
                size="large"
                class="modern-input"
              >
                <template #prefix>
                  <i class="iconfont icon-user input-icon"></i>
                </template>
              </el-input>
            </el-form-item>

            <el-form-item prop="password" class="form-item">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                size="large"
                class="modern-input"
                @keyup.enter="handleLogin"
              >
                <template #prefix>
                  <i class="iconfont icon-lock input-icon"></i>
                </template>
              </el-input>
            </el-form-item>

            <el-button
              :loading="loading"
              type="primary"
              size="large"
              class="modern-login-btn"
              @click.prevent="handleLogin"
            >
              {{ loading ? '登录中...' : '立即登录' }}
            </el-button>
          </el-form>
        </div>
      </div>
    </div>

    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <div class="decoration-circle circle-1"></div>
      <div class="decoration-circle circle-2"></div>
      <div class="decoration-circle circle-3"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import type { FormInstance } from 'element-plus'
import { useUserStore } from '@sky/stores/user'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref<FormInstance>()
const loading = ref(false)

const loginForm = reactive({ username: 'admin', password: '123456' })

const validateUsername = (rule: any, value: string, callback: Function) => {
  if (!value) callback(new Error('请输入用户名'))
  else callback()
}
const validatePassword = (rule: any, value: string, callback: Function) => {
  if (value.length < 6) callback(new Error('密码必须在 6 位以上'))
  else callback()
}

const loginRules = {
  username: [{ validator: validateUsername, trigger: 'blur' }],
  password: [{ validator: validatePassword, trigger: 'blur' }]
}

async function handleLogin() {
  try {
    const valid = await loginFormRef.value?.validate()
    if (!valid) return
    
    loading.value = true
    const res = await userStore.Login(loginForm)
    if (res && String(res.code) === '1') {
      router.push('/admin/dashboard')
    }
  } catch (error: any) {
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss">
// 主容器样式
.modern-login {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: #fff;
  overflow: hidden;

  // 背景装饰图案
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-image:
      radial-gradient(circle at 20% 80%, rgba(255, 194, 0, 0.1) 0%, transparent 50%),
      radial-gradient(circle at 80% 20%, rgba(255, 255, 255, 0.05) 0%, transparent 50%);
    pointer-events: none;
  }
}

// 背景装饰圆圈
.bg-decoration {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;

  .decoration-circle {
    position: absolute;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.03);
    animation: float 20s infinite linear;

    &.circle-1 {
      width: 200px;
      height: 200px;
      top: 10%;
      left: 10%;
      animation-delay: 0s;
    }

    &.circle-2 {
      width: 150px;
      height: 150px;
      top: 60%;
      right: 15%;
      animation-delay: -7s;
    }

    &.circle-3 {
      width: 100px;
      height: 100px;
      bottom: 20%;
      left: 20%;
      animation-delay: -14s;
    }
  }
}

@keyframes float {
  0% { transform: translateY(0px) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(180deg); }
  100% { transform: translateY(0px) rotate(360deg); }
}

// 登录容器
.login-container {
  position: relative;
  width: 1200px;
  height: 600px;
  border-radius: 20px;
  display: flex;
  overflow: hidden;
  box-shadow:
    0 20px 60px rgba(0, 21, 41, 0.3),
    0 8px 32px rgba(24, 144, 255, 0.2);
  backdrop-filter: blur(10px);
  z-index: 1;
}

// 左侧品牌区域
.brand-section {
  position: relative;
  width: 55%;
  height: 100%;
  overflow: hidden;

  .brand-image {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .brand-overlay {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: linear-gradient(45deg, rgba(0, 21, 41, 0.7), rgba(24, 144, 255, 0.3));
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .brand-content {
    text-align: center;
    color: white;

    .brand-name {
      font-size: 36px;
      font-weight: 700;
      margin-bottom: 16px;
      background: linear-gradient(135deg, #ffffff, #40a9ff);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      letter-spacing: 4px;
    }

    .brand-slogan {
      font-size: 16px;
      opacity: 0.9;
      letter-spacing: 2px;
      font-weight: 300;
    }
  }
}

// 右侧表单区域
.form-section {
  width: 45%;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;

  // 装饰性边框
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    width: 4px;
    height: 100%;
    background: linear-gradient(180deg, #1890FF, #FFC200);
  }
}

.form-container {
  width: 320px;
  padding: 40px 0;
}

// 表单头部
.form-header {
  text-align: center;
  margin-bottom: 40px;

  .form-title {
    font-size: 28px;
    font-weight: 700;
    background: linear-gradient(135deg, #1890FF, #40a9ff);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    margin-bottom: 12px;
    letter-spacing: 2px;
    position: relative;

    &::after {
      content: '';
      position: absolute;
      bottom: -8px;
      left: 50%;
      transform: translateX(-50%);
      width: 60px;
      height: 3px;
      background: linear-gradient(90deg, #1890FF, #FFC200);
      border-radius: 2px;
    }
  }

  .form-subtitle {
    font-size: 14px;
    color: #818693;
    margin-top: 20px;
    font-weight: 400;
  }
}

// 登录表单
.login-form {
  .form-item {
    margin-bottom: 24px;
    animation: slideInUp 0.6s ease forwards;

    &:nth-child(1) { animation-delay: 0.1s; }
    &:nth-child(2) { animation-delay: 0.2s; }
  }
}

@keyframes slideInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

// 现代化输入框
.modern-input {
  :deep(.el-input__wrapper) {
    border: 2px solid #E5E7EB;
    border-radius: 12px;
    background: #FAFBFC;
    transition: all 0.3s ease;
    padding: 16px 20px;
    box-shadow: none;

    &:hover {
      border-color: #1890FF;
      background: #fff;
    }

    &.is-focus {
      border-color: #1890FF;
      background: #fff;
      box-shadow: 0 0 0 4px rgba(24, 144, 255, 0.1);
    }
  }

  :deep(.el-input__inner) {
    border: none;
    background: transparent;
    font-size: 14px;
    color: #1F2937;
    height: auto;
    line-height: 1.5;

    &::placeholder {
      color: #9CA3AF;
      font-weight: 400;
    }
  }

  .input-icon {
    color: #6B7280;
    font-size: 18px;
  }

  // 错误状态
  &.is-error {
    :deep(.el-input__wrapper) {
      border-color: #EF4444;
      background: #FEF2F2;

      &.is-focus {
        box-shadow: 0 0 0 4px rgba(239, 68, 68, 0.1);
      }
    }
  }
}

// 现代化登录按钮
.modern-login-btn {
  width: 100%;
  margin-top: 16px;
  border-radius: 12px;
  padding: 16px 24px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #1890FF, #40a9ff);
  border: none;
  color: white;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
  animation: slideInUp 0.6s ease forwards;
  animation-delay: 0.3s;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: -100%;
    width: 100%;
    height: 100%;
    background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
    transition: left 0.5s ease;
  }

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 25px rgba(24, 144, 255, 0.3);

    &::before {
      left: 100%;
    }
  }

  &:active {
    transform: translateY(0);
  }

  &.is-loading {
    background: linear-gradient(135deg, #91d5ff, #bae7ff);
    cursor: not-allowed;
    transform: none;

    &:hover {
      transform: none;
      box-shadow: none;
    }
  }
}

// 错误震动动画
.error-shake {
  animation: shake 0.5s ease-in-out;
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-5px); }
  75% { transform: translateX(5px); }
}

// 响应式设计
@media (max-width: 1200px) {
  .login-container {
    width: 90%;
    max-width: 1000px;
  }
}

@media (max-width: 768px) {
  .modern-login {
    padding: 20px;
  }

  .login-container {
    flex-direction: column;
    height: auto;
    width: 100%;
    max-width: 400px;

    .brand-section {
      width: 100%;
      height: 200px;

      .brand-content {
        .brand-name {
          font-size: 28px;
        }

        .brand-slogan {
          font-size: 14px;
        }
      }
    }

    .form-section {
      width: 100%;
      padding: 40px 20px;

      &::before {
        width: 100%;
        height: 4px;
        top: 0;
        left: 0;
        background: linear-gradient(90deg, #1890FF, #FFC200);
      }
    }
  }

  .form-container {
    width: 100%;
    max-width: 300px;
  }

  .form-header .form-title {
    font-size: 24px;
  }
}
</style>
