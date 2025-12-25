<template>
  <div class="layout">
    <header class="topbar">
      <h1>晋级之路赛事管理</h1>
      <nav>
        <RouterLink to="/">赛道一</RouterLink>
        <RouterLink to="/obstacle">赛道二</RouterLink>
        <RouterLink to="/vision">赛道三</RouterLink>
      </nav>
    </header>
    <main>
      <RouterView />
    </main>
  </div>
</template>

<style scoped>
.layout {
  max-width: 1280px;
  margin: 0 auto;
  padding: 16px;
  position: relative;
  z-index: 1;
}
.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
  background: rgba(255, 255, 255, 0.65);
  padding: 12px 16px;
  border-radius: 8px;
  backdrop-filter: blur(15px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border: 1px solid transparent;
}
nav {
  display: flex;
  gap: 12px;
}
.topbar h1 {
  color: #1e293b;
  font-weight: 700;
}
nav a {
  color: #475569;
  font-weight: 500;
  padding: 6px 12px;
  border-radius: 6px;
  transition: all 0.2s;
}
nav a:hover {
  background: rgba(37, 99, 235, 0.1);
  color: #2563eb;
}
nav a.router-link-active {
  background: rgba(37, 99, 235, 0.2);
  color: #2563eb;
  font-weight: 600;
}
</style>

