<template>
  <div id="app-container">
    <header class="app-header">
      <h1 @click="$router.push('/')">在线考试系统</h1>
    </header>
    <main class="app-main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
</script>
