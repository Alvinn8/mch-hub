<template>
  <div class="surface-card p-3 border-round shadow-1">
    <h2 class="mt-0">About Mch Hub</h2>
    <p>
      An application for managing and viewing
      <a href="https://github.com/Alvinn8/mch" target="_blank" rel="noopener">mch</a> repositories.
      The source code is available on
      <a href="https://github.com/Alvinn8/mch-hub" target="_blank" rel="noopener">GitHub</a>.
    </p>
    <h3>Versions</h3>
    <table>
      <tbody>
        <tr v-for="(version, name) in versions" :key="name">
          <th class="text-left font-normal text-500 pr-5 py-1">{{ name }}</th>
          <td class="py-1">{{ version }}</td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { fetchVersion } from '../api';
import type { Version } from '../types';

const version = ref<Version | null>(null);

const versions = computed(() => ({
  'mch-hub': version.value?.version ?? 'unknown',
  mch: version.value?.mchVersion ?? 'unknown',
  // Set when building the Docker image, see web/Dockerfile
  'File manager': import.meta.env.VITE_FILE_MANAGER_VERSION || 'dev',
}));

onMounted(async () => {
  try {
    version.value = (await fetchVersion()).data;
  } catch (e) {
    console.error('Failed to load version:', e);
  }
});
</script>
