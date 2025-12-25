<template>
  <div class="grid">
    <div class="left-spacer"></div>
    <div class="main-content">
      <h2>赛道二：障碍运输赛</h2>
      <div class="actions">
        <button @click="fetchTeams">刷新</button>
        <button v-if="isAdmin" class="danger" @click="resetPoints">清零积分</button>
      </div>
      <StandingsTable v-if="rows.length" title="积分榜" :rows="rows" editable @save="onSave" />
      <p v-else class="hint">暂无数据，请刷新。</p>
    </div>
    <div class="right-spacer"></div>
  </div>
</template>

<script setup>
import { onMounted, ref, computed } from 'vue';
import { api } from '../api';
import { useAuthStore } from '../stores/auth';
import StandingsTable from '../components/StandingsTable.vue';

const authStore = useAuthStore();
const isAdmin = computed(() => authStore.isAdmin);

const teams = ref([]);

const fetchTeams = async () => {
  const res = await api.get('/teams', { params: { track: 'OBSTACLE' } });
  teams.value = res.data;
};

const rows = computed(() => teams.value.map((t) => ({ team: t, points: t.points ?? 0 })));

const onSave = async ({ teamId, points }) => {
  const basic = btoa('admin:123456');
  await api.put(`/teams/${teamId}/points`, { points }, { headers: { Authorization: `Basic ${basic}` } });
  await fetchTeams();
};

const resetPoints = async () => {
  if (!confirm('确认清零赛道二全部队伍积分？')) return;
  const basic = btoa('admin:123456');
  await api.post('/teams/reset-points', null, { params: { track: 'OBSTACLE' }, headers: { Authorization: `Basic ${basic}` } });
  await fetchTeams();
};

onMounted(fetchTeams);
</script>

<style scoped>
.grid {
  display: grid;
  grid-template-columns: 260px 1fr 280px;
  gap: 16px;
  position: relative;
  z-index: 1;
}
.main-content {
  position: relative;
  z-index: 1;
}
h2 {
  margin: 0 0 16px 0;
  color: #1e293b;
  font-weight: 700;
}
.actions {
  display: flex;
  gap: 8px;
  margin: 8px 0 12px;
}
button {
  padding: 6px 10px;
  cursor: pointer;
  border-radius: 6px;
  border: none;
  font-weight: 500;
}
button.danger {
  background: #ef4444;
  color: #fff;
}
.hint {
  color: #475569;
  font-weight: 500;
}
@media (max-width: 1024px) {
  .grid {
    grid-template-columns: 1fr;
  }
}
</style>

