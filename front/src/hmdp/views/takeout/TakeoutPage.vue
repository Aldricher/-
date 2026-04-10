<template>
  <div class="takeout-page">
    <div class="header">
      <h1>苍穹外卖</h1>
      <p class="subtitle">美食外卖，快速到家</p>
    </div>

    <div class="qr-section">
      <div class="qr-container">
        <img src="@hmdp/assets/imgs/takeout-qr.svg" alt="小程序二维码" class="qr-code" />
      </div>
      <p class="qr-text">请用微信扫描上方二维码</p>
      <p class="qr-text">打开"外卖"小程序</p>
    </div>

    <div class="tips">
      <p>或在微信中搜索小程序：<strong>多多外卖</strong></p>
      <p class="app-id">AppID: wxbe53449f15a9ac23</p>
    </div>

    <div class="btn-group">
      <button @click="goBack" class="back-btn">返回首页</button>
      <button @click="goAdmin" class="admin-btn">进入管理后台</button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goBack = () => {
  router.push('/')
}

const goAdmin = () => {
  router.push('/admin/dashboard')
}
</script>

<style scoped>
.takeout-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #ff6b35 0%, #f7931e 100%);
  padding: 40px 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: white;
}

.header {
  text-align: center;
  margin-bottom: 40px;
}

.header h1 {
  font-size: 2.5rem;
  font-weight: bold;
  margin: 0 0 10px 0;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.subtitle {
  font-size: 1.1rem;
  opacity: 0.9;
  margin: 0;
}

.qr-section {
  background: white;
  border-radius: 20px;
  padding: 30px;
  margin-bottom: 30px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  text-align: center;
}

.qr-container {
  margin-bottom: 20px;
}

.qr-code {
  width: 200px;
  height: 200px;
  border: 2px solid #f0f0f0;
  border-radius: 10px;
}

.qr-text {
  color: #333;
  font-size: 1rem;
  margin: 5px 0;
}

.tips {
  text-align: center;
  margin-bottom: 40px;
}

.tips p {
  margin: 10px 0;
  font-size: 1rem;
}

.app-id {
  font-size: 0.9rem;
  opacity: 0.8;
}

.back-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 2px solid white;
  color: white;
  padding: 12px 30px;
  border-radius: 25px;
  font-size: 1rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.back-btn:hover {
  background: white;
  color: #ff6b35;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.btn-group {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
  justify-content: center;
}

.admin-btn {
  background: rgba(0, 0, 0, 0.2);
  border: 2px solid rgba(255, 255, 255, 0.6);
  color: white;
  padding: 12px 30px;
  border-radius: 25px;
  font-size: 1rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.admin-btn:hover {
  background: white;
  color: #333;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

@media (max-width: 768px) {
  .takeout-page {
    padding: 20px 15px;
  }

  .header h1 {
    font-size: 2rem;
  }

  .qr-section {
    padding: 20px;
  }

  .qr-code {
    width: 160px;
    height: 160px;
  }
}
</style>
