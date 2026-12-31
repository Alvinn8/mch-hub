<template>
  <div class="p-3">
    <div class="flex align-items-center justify-content-between">
      <router-link to="/" class="flex align-items-center gap-2">
        <span class="pi pi-server text-primary" style="font-size: 1.5rem"></span>
        <span class="text-lg font-bold">Mch Hub</span>
      </router-link>
      <div class="text-sm text-500">Future login area</div>
    </div>
    <router-view class="mt-3" />
    <footer class="mt-3 text-center text-sm text-500">
      <router-link to="/about">{{ versionText }}</router-link>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { fetchVersion } from './api';
import type { Version } from './types';

const version = ref<Version | null>(null);
const versionText = computed(() =>
  version.value
    ? `Mch Hub ${version.value.version} / mch ${version.value.mchVersion}`
    : 'About Mch Hub'
);

onMounted(async () => {
  try {
    version.value = (await fetchVersion()).data;
  } catch (e) {
    console.error('Failed to load version:', e);
  }
});
</script>

<style scoped>
.text-primary {
  color: #38bdf8;
}
</style>
