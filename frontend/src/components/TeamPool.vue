<template>
  <div class="pool">
    <h3>队伍池 ({{ teams.length }})</h3>
    <div class="list" @dragover.prevent @drop="onDropBack">
      <div
        v-for="team in teams"
        :key="team.id"
        class="tag"
        :class="{ 'no-drag': !isAdmin }"
        :draggable="isAdmin"
        @dragstart="isAdmin && $emit('drag-start', team, $event)"
      >
        <div class="name">{{ team.name }}</div>
        <div class="meta">{{ team.school }} · {{ team.captain }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue';
import { useAuthStore } from '../stores/auth';

defineProps({
  teams: { type: Array, default: () => [] }
});
const emit = defineEmits(['drag-start', 'drop-back']);

const authStore = useAuthStore();
const isAdmin = computed(() => authStore.isAdmin);

const onDropBack = (event) => {
  const raw = event.dataTransfer.getData('application/json');
  if (!raw) return;
  try {
    const payload = JSON.parse(raw);
    if (payload.from === 'slot') {
      emit('drop-back', payload);
    }
  } catch (e) {
    // ignore bad payload
  }
};
</script>

<style scoped>
.pool {
  background: rgba(255, 255, 255, 0.65);
  border: 1px solid transparent;
  border-radius: 8px;
  padding: 12px;
  backdrop-filter: blur(15px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}
.list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.tag {
  padding: 8px;
  border-radius: 6px;
  border: 1px dashed transparent;
  background: rgba(248, 250, 252, 0.5);
  cursor: grab;
}
.tag.no-drag {
  cursor: default;
  opacity: 0.8;
}
.name {
  font-weight: 600;
  color: #1e293b;
}
.meta {
  font-size: 12px;
  color: #475569;
  font-weight: 500;
}
</style>

