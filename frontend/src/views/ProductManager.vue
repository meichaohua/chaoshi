<template>
  <div class="product-manager">
    <RouterView />
  </div>
</template>

<script setup lang="ts">
import { RouterView } from 'vue-router';
</script>

<style scoped>
.product-manager {
  min-height: 100vh;
}
</style>