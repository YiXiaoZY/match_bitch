<template>
  <div class="table-wrap">
    <h3>{{ title }}</h3>
    <table>
      <thead>
        <tr>
          <th>#</th>
          <th>队伍</th>
          <th>学校</th>
          <th>积分</th>
          <th v-if="canEdit">操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="(row, idx) in rows" :key="row.team.id">
          <td>{{ idx + 1 }}</td>
          <td>{{ row.team.name }}</td>
          <td>{{ row.team.school }}</td>
          <td v-if="!canEdit">{{ row.points }}</td>
          <td v-else class="edit-cell">
            <input type="number" min="0" v-model.number="localPoints[row.team.id]" />
          </td>
          <td v-if="canEdit">
            <button @click="save(row.team.id)">保存</button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup>
import { reactive, watch, computed } from 'vue';
import { useAuthStore } from '../stores/auth';

const props = defineProps({
  title: { type: String, default: '积分榜' },
  rows: { type: Array, default: () => [] },
  editable: { type: Boolean, default: false }
});

const emit = defineEmits(['save']);
const localPoints = reactive({});

const authStore = useAuthStore();
const isAdmin = computed(() => authStore.isAdmin);
const canEdit = computed(() => props.editable && isAdmin.value);

watch(
  () => props.rows,
  (rows) => {
    rows.forEach((r) => {
      localPoints[r.team.id] = r.points;
    });
  },
  { immediate: true }
);

const save = (teamId) => {
  emit('save', { teamId, points: localPoints[teamId] ?? 0 });
};
</script>

<style scoped>
.table-wrap {
  background: rgba(255, 255, 255, 0.65);
  border: 1px solid transparent;
  border-radius: 8px;
  padding: 12px;
  backdrop-filter: blur(15px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}
table {
  width: 100%;
  border-collapse: collapse;
}
th, td {
  padding: 8px;
  text-align: left;
  color: #1e293b;
  font-weight: 500;
}
th {
  font-weight: 600;
  color: #0f172a;
}
tbody tr:nth-child(odd) {
  background: rgba(248, 250, 252, 0.5);
}
.edit-cell input {
  width: 80px;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid rgba(203, 213, 225, 0.8);
  border-radius: 4px;
  color: #1e293b;
  font-weight: 500;
}
button {
  padding: 4px 8px;
  cursor: pointer;
}
</style>

