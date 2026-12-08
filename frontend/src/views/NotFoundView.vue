<template>
  <div class="notfound">
    <div class="inner">
      <h1>404</h1>
      <p>这条乡间小路走不通了，可能是商品已经下架</p>
      <div class="actions">
        <el-button type="primary" round @click="$router.push('/')">回到首页</el-button>
        <el-button round @click="$router.push('/products')">去逛商品</el-button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.notfound {
  min-height: 100vh;
  display: grid;
  place-items: center;
  background: radial-gradient(circle at 50% 30%, #eef4ec, #faf6ee 70%);
}

.inner {
  text-align: center;
}

h1 {
  margin: 0;
  font-size: 96px;
  letter-spacing: 6px;
  color: var(--brand);
  opacity: 0.85;
}

p {
  margin: 8px 0 26px;
  color: var(--muted);
}

.actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}
</style>