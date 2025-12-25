<template>
  <div class="slot" @dragover.prevent="isAdmin && $event.preventDefault()" @drop="isAdmin && onDrop($event)">
    <header>
      <div class="title">第 {{ slot }} 场</div>
      <slot name="extra"></slot>
    </header>
    <div class="teams">
      <div class="cell" @dragover.prevent="isAdmin && $event.preventDefault()" @drop="isAdmin && onDrop($event, 'home')" :class="{ locked: locked }">
        <div class="placeholder" v-if="!homeTeam">拖入队伍</div>
        <div class="tag" v-else :draggable="isAdmin && !locked" @dragstart="isAdmin && !locked && onDragOut('home', $event)">
          <span>{{ homeTeam.name }}</span>
          <small>{{ homeTeam.school }}</small>
        </div>
      </div>
      <div class="cell" @dragover.prevent="isAdmin && $event.preventDefault()" @drop="isAdmin && onDrop($event, 'away')" :class="{ locked: locked }">
        <div class="placeholder" v-if="!awayTeam">拖入队伍</div>
        <div class="tag" v-else :draggable="isAdmin && !locked" @dragstart="isAdmin && !locked && onDragOut('away', $event)">
          <span>{{ awayTeam.name }}</span>
          <small>{{ awayTeam.school }}</small>
        </div>
      </div>
    </div>
    <div class="score">
      <input type="number" min="0" max="3" v-model.number="home" placeholder="0-3" :disabled="locked" />
      <span> : </span>
      <input type="number" min="0" max="3" v-model.number="away" placeholder="0-3" :disabled="locked" />
      <button @click="submitScore" :disabled="locked">保存比分</button>
      <span v-if="locked" class="locked-text">已确认</span>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, computed } from 'vue';
import { useAuthStore } from '../stores/auth';

const props = defineProps({
  slot: Number,
  matchId: Number,
  homeTeam: Object,
  awayTeam: Object,
  homeScore: Number,
  awayScore: Number,
  status: { type: String, default: 'SCHEDULED' }
});

const emit = defineEmits(['drop', 'submit-score', 'drag-out']);

const authStore = useAuthStore();
const isAdmin = computed(() => authStore.isAdmin);
const home = ref(props.homeScore);
const away = ref(props.awayScore);
const locked = computed(() => props.status === 'FINISHED' || !isAdmin.value);

watch(
  () => [props.homeScore, props.awayScore],
  ([h, a]) => {
    home.value = h;
    away.value = a;
  }
);

const onDrop = (event, side) => {
  if (locked.value) return;
  const data = event.dataTransfer.getData('application/json');
  if (!data) return;
  const team = JSON.parse(data);
  emit('drop', { side, team, from: team.from, matchId: team.matchId, sideFrom: team.side });
};

const onDragOut = (side, event) => {
  if (locked.value) return;
  const team = side === 'home' ? props.homeTeam : props.awayTeam;
  const payload = { from: 'slot', matchId: props.matchId, side, team };
  event.dataTransfer.setData('application/json', JSON.stringify(payload));
};

const submitScore = () => {
    if (locked.value) return;
    emit('submit-score', { home: home.value, away: away.value });
};
</script>

<style scoped>
.slot {
  border: 1px solid transparent;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.65);
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  backdrop-filter: blur(15px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}
header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.teams {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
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
.score {
  display: flex;
  align-items: center;
  gap: 8px;
}
input {
  width: 64px;
  padding: 4px 8px;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid rgba(203, 213, 225, 0.8);
  border-radius: 4px;
  color: #1e293b;
  font-weight: 500;
}
button {
  padding: 6px 10px;
  cursor: pointer;
}
button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
.locked-text {
  color: #16a34a;
  font-weight: 600;
}
.match-label {
  font-size: 12px;
  color: #3b82f6;
  font-weight: 600;
  margin-left: 8px;
}
</style>

