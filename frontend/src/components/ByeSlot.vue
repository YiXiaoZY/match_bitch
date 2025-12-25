<template>
  <div class="bye" @dragover.prevent="isAdmin && $event.preventDefault()" @drop="isAdmin && onDrop($event)">
    <div class="title">轮空槽位</div>
    <div class="cell" :class="{ locked: !isAdmin }">
      <div class="placeholder" v-if="!team">拖入队伍</div>
      <div class="tag" v-else :draggable="isAdmin" @dragstart="isAdmin && onDragOut($event)">
        <span>{{ team.name }}</span>
        <small>{{ team.school }}</small>
      </div>
    </div>
    <button @click="$emit('confirm-bye')" :disabled="!team || !isAdmin" v-if="isAdmin">确认轮空加分</button>
  </div>
</template>

<script setup>
import { computed } from 'vue';
import { useAuthStore } from '../stores/auth';

const props = defineProps({ team: Object });
const emit = defineEmits(['drop', 'confirm-bye', 'drag-out']);

const authStore = useAuthStore();
const isAdmin = computed(() => authStore.isAdmin);

const onDrop = (event) => {
  const data = event.dataTransfer.getData('application/json');
  if (!data) return;
  const team = JSON.parse(data);
  emit('drop', team);
};

const onDragOut = (event) => {
  if (!props.team) return;
  const payload = { from: 'slot', matchId: null, side: 'bye', team: props.team };
  event.dataTransfer.setData('application/json', JSON.stringify(payload));
  emit('drag-out');
};
</script>

<style scoped>
.bye {
  border: 1px solid transparent;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.65);
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  backdrop-filter: blur(15px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}
.title {
  font-weight: 700;
  color: #1e293b;
}
.cell {
  min-height: 60px;
  border: 1px dashed transparent;
  border-radius: 6px;
  padding: 8px;
  background: rgba(248, 250, 252, 0.5);
}
.cell.locked {
  opacity: 0.6;
  pointer-events: none;
}
.placeholder {
  color: #64748b;
  font-size: 14px;
  font-weight: 500;
}
.tag {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-weight: 600;
  color: #1e293b;
}
.tag small {
  color: #475569;
  font-weight: 500;
}
button {
  padding: 6px 10px;
  cursor: pointer;
}
</style>

