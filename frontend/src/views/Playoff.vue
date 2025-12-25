<template>
  <div class="grid">
    <section class="left">
      <h3>队伍池 (前8名)</h3>
      <div class="pool" @dragover.prevent @drop="dropBack">
        <div
          v-for="team in poolTeams"
          :key="team.id"
          class="tag"
          draggable="true"
          @dragstart="onDragStart(team, $event)"
        >
          <div class="name">{{ team.name }}</div>
          <div class="meta">{{ team.school }} · {{ team.captain }}</div>
        </div>
      </div>
    </section>

    <section class="main" @dragover="handleAutoScroll">
      <div class="bracket-tree">
        <!-- 八强 -->
        <div class="round round-qf">
          <h3>八强</h3>
          <div class="round-content">
            <div class="bracket-column left">
              <div class="match-wrapper" v-for="m in round3Left" :key="m.id">
                <MatchSlot
                  :slot="m.slot"
                  :match-id="m.id"
                  :home-team="m.homeTeam"
                  :away-team="m.awayTeam"
                  :home-score="m.homeScore"
                  :away-score="m.awayScore"
                  :status="m.status"
                  @drop="(payload) => onSlotDrop(m, payload)"
                  @submit-score="(score) => submitScore(m, score)"
                />
                <div class="connector right" v-if="m.status === 'FINISHED' && getWinner(m)"></div>
              </div>
            </div>
            <div class="bracket-column right">
              <div class="match-wrapper" v-for="m in round3Right" :key="m.id">
                <div class="connector left" v-if="m.status === 'FINISHED' && getWinner(m)"></div>
                <MatchSlot
                  :slot="m.slot"
                  :match-id="m.id"
                  :home-team="m.homeTeam"
                  :away-team="m.awayTeam"
                  :home-score="m.homeScore"
                  :away-score="m.awayScore"
                  :status="m.status"
                  @drop="(payload) => onSlotDrop(m, payload)"
                  @submit-score="(score) => submitScore(m, score)"
                />
              </div>
            </div>
          </div>
        </div>

        <!-- 四强 -->
        <div class="round round-sf">
          <h3>四强</h3>
          <div class="round-content">
            <div class="bracket-column left">
              <div class="match-wrapper" v-if="round4Left">
                <div class="connector-vertical-top" v-if="round3Left.some(m => m.status === 'FINISHED' && getWinner(m))"></div>
                <MatchSlot
                  :slot="round4Left.slot"
                  :match-id="round4Left.id"
                  :home-team="round4Left.homeTeam"
                  :away-team="round4Left.awayTeam"
                  :home-score="round4Left.homeScore"
                  :away-score="round4Left.awayScore"
                  :status="round4Left.status"
                  @drop="(payload) => onSlotDrop(round4Left, payload)"
                  @submit-score="(score) => submitScore(round4Left, score)"
                />
                <div class="connector right" v-if="round4Left.status === 'FINISHED' && getWinner(round4Left)"></div>
              </div>
            </div>
            <div class="bracket-column right">
              <div class="match-wrapper" v-if="round4Right">
                <div class="connector left" v-if="round4Right.status === 'FINISHED' && getWinner(round4Right)"></div>
                <div class="connector-vertical-top" v-if="round3Right.some(m => m.status === 'FINISHED' && getWinner(m))"></div>
                <MatchSlot
                  :slot="round4Right.slot"
                  :match-id="round4Right.id"
                  :home-team="round4Right.homeTeam"
                  :away-team="round4Right.awayTeam"
                  :home-score="round4Right.homeScore"
                  :away-score="round4Right.awayScore"
                  :status="round4Right.status"
                  @drop="(payload) => onSlotDrop(round4Right, payload)"
                  @submit-score="(score) => submitScore(round4Right, score)"
                />
              </div>
            </div>
          </div>
        </div>

        <!-- 决赛 -->
        <div class="round round-final">
          <h3>决赛</h3>
          <div class="round-content">
            <div class="match-wrapper final" v-if="round5[0]">
              <div class="connector-vertical-top" v-if="round4.value.some(m => m.status === 'FINISHED' && getWinner(m))"></div>
              <MatchSlot
                :slot="round5[0].slot"
                :match-id="round5[0].id"
                :home-team="round5[0].homeTeam"
                :away-team="round5[0].awayTeam"
                :home-score="round5[0].homeScore"
                :away-score="round5[0].awayScore"
                :status="round5[0].status"
                @drop="(payload) => onSlotDrop(round5[0], payload)"
                @submit-score="(score) => submitScore(round5[0], score)"
              />
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue';
import { api } from '../api';
import MatchSlot from '../components/MatchSlot.vue';

const teams = ref([]);
const matches = ref([]);

const round3 = computed(() => matches.value.filter((m) => m.round === 3).sort((a, b) => a.slot - b.slot));
const round4 = computed(() => matches.value.filter((m) => m.round === 4).sort((a, b) => a.slot - b.slot));
const round5 = computed(() => matches.value.filter((m) => m.round === 5).sort((a, b) => a.slot - b.slot));

const round3Left = computed(() => round3.value.filter((m) => m.slot <= 2));
const round3Right = computed(() => round3.value.filter((m) => m.slot > 2));
const round4Left = computed(() => round4.value.find((m) => m.slot === 1));
const round4Right = computed(() => round4.value.find((m) => m.slot === 2));

const poolTeams = computed(() => {
  const used = new Set();
  [...round3.value, ...round4.value, ...round5.value].forEach((m) => {
    [m.homeTeam, m.awayTeam].forEach((t) => t && used.add(t.id));
  });
  return teams.value.filter((t) => !used.has(t.id));
});

const authHeader = () => {
  const basic = btoa('admin:123456');
  return { headers: { Authorization: `Basic ${basic}` } };
};

const fetchMatches = async () => {
  try {
    const [r3, r4, r5] = await Promise.all([
      api.get('/tracks/robot/matches', { params: { round: 3 } }),
      api.get('/tracks/robot/matches', { params: { round: 4 } }),
      api.get('/tracks/robot/matches', { params: { round: 5 } })
    ]);
    matches.value = [...(r3.data || []), ...(r4.data || []), ...(r5.data || [])];
  } catch (error) {
    console.error('Failed to fetch matches:', error);
    matches.value = [];
  }
};

const fetchTeams = async () => {
  try {
    // 获取前8名队伍（基于Standing积分）
    const res = await api.get('/tracks/ROBOT/standings/top8');
    // 将Standing转换为Team格式
    teams.value = (res.data || []).map(s => s.team);
  } catch (error) {
    console.error('Failed to fetch top 8 teams:', error);
    teams.value = [];
  }
};

const onDragStart = (team, event) => {
  event.dataTransfer.setData('application/json', JSON.stringify({ ...team, from: 'pool' }));
};

const onSlotDrop = async (match, { side, team }) => {
  if (match.status === 'FINISHED') return;
  // prevent same team in same match
  if ((match.homeTeam && match.homeTeam.id === team.id) || (match.awayTeam && match.awayTeam.id === team.id)) return;
  const payload = {
    homeTeamId: side === 'home' ? team.id : match.homeTeam?.id,
    awayTeamId: side === 'away' ? team.id : match.awayTeam?.id,
    byeTeamId: null
  };
  await api.put(`/tracks/robot/matches/${match.id}`, payload, authHeader());
  await fetchMatches();
};

const submitScore = async (match, score) => {
  await api.put(`/tracks/robot/matches/${match.id}/result`, { homeScore: score.home, awayScore: score.away }, authHeader());
  await fetchMatches();
  // 从更新后的matches中获取最新的match数据
  const updatedMatch = matches.value.find(m => m.id === match.id);
  if (updatedMatch) {
    await advanceWinner(updatedMatch);
  }
};

const advanceWinner = async (match) => {
  const { round, slot, homeTeam, awayTeam, homeScore, awayScore } = match;
  if (homeScore == null || awayScore == null) return;
  let winner = null;
  if (homeScore > awayScore) winner = homeTeam;
  else if (awayScore > homeScore) winner = awayTeam;
  if (!winner) return;

  if (round === 3) {
    // quarterfinals: slot1 vs slot2 -> semi slot1; slot3 vs slot4 -> semi slot2
    const targetSlot = slot <= 2 ? 1 : 2;
    const semi = round4.value.find((m) => m.slot === targetSlot);
    if (semi && semi.status !== 'FINISHED') {
      const payload = {
        homeTeamId: targetSlot === 1 && slot === 1 ? winner.id : semi.homeTeam?.id ?? winner.id,
        awayTeamId: targetSlot === 1 && slot === 2 ? winner.id : semi.awayTeam?.id,
        byeTeamId: null
      };
      await api.put(`/tracks/robot/matches/${semi.id}`, payload, authHeader());
      await fetchMatches();
    }
  } else if (round === 4) {
    // semifinals to final
    const final = round5.value[0];
    if (final && final.status !== 'FINISHED') {
      const payload = {
        homeTeamId: final.homeTeam ? final.homeTeam.id : winner.id,
        awayTeamId: final.homeTeam ? winner.id : final.awayTeam?.id,
        byeTeamId: null
      };
      await api.put(`/tracks/robot/matches/${final.id}`, payload, authHeader());
      await fetchMatches();
    }
  }
};

const getWinner = (match) => {
  if (!match.homeScore && match.homeScore !== 0) return null;
  if (!match.awayScore && match.awayScore !== 0) return null;
  if (match.homeScore > match.awayScore) return match.homeTeam;
  if (match.awayScore > match.homeScore) return match.awayTeam;
  return null;
};

const dropBack = async (e) => {
  const raw = e.dataTransfer.getData('application/json');
  if (!raw) return;
  const payload = JSON.parse(raw);
  if (payload.from !== 'slot') return;
  const match = matches.value.find((m) => m.id === payload.matchId);
  if (!match || match.status === 'FINISHED') return;
  const req = {
    homeTeamId: payload.side === 'home' ? null : match.homeTeam?.id,
    awayTeamId: payload.side === 'away' ? null : match.awayTeam?.id,
    byeTeamId: null
  };
  await api.put(`/tracks/robot/matches/${payload.matchId}`, req, authHeader());
  await fetchMatches();
};

const handleAutoScroll = (e) => {
  const threshold = 120;
  const scrollStep = 60;
  if (e.clientY < threshold) {
    window.scrollBy({ top: -scrollStep, behavior: 'smooth' });
  } else if (window.innerHeight - e.clientY < threshold) {
    window.scrollBy({ top: scrollStep, behavior: 'smooth' });
  }
};

onMounted(async () => {
  await fetchTeams();
  await fetchMatches();
});
</script>

<style scoped>
.grid {
  display: grid;
  grid-template-columns: 260px 1fr;
  gap: 16px;
}
.main {
  min-height: 80vh;
  padding: 16px;
}
.pool {
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  background: #fff;
  padding: 12px;
  min-height: 200px;
  max-height: calc(100vh - 140px);
  overflow-y: auto;
}
.tag {
  padding: 8px;
  border: 1px dashed #cbd5e1;
  border-radius: 6px;
  margin-bottom: 8px;
  background: #f8fafc;
  cursor: grab;
}
.name {
  font-weight: 600;
}
.meta {
  font-size: 12px;
  color: #475569;
}
.bracket-tree {
  display: flex;
  flex-direction: column;
  gap: 50px;
  position: relative;
}
.round {
  position: relative;
}
.round h3 {
  text-align: center;
  margin-bottom: 24px;
  font-size: 20px;
  color: #1e293b;
  font-weight: 600;
}
.round-content {
  display: flex;
  justify-content: center;
  gap: 80px;
  position: relative;
}
.bracket-column {
  display: flex;
  flex-direction: column;
  gap: 100px;
  align-items: center;
}
.bracket-column.left {
  align-items: flex-end;
}
.bracket-column.right {
  align-items: flex-start;
}
.match-wrapper {
  position: relative;
  min-width: 260px;
}
.match-wrapper.final {
  margin: 0 auto;
}
.connector {
  position: absolute;
  top: 50%;
  width: 50px;
  height: 3px;
  background: #3b82f6;
  z-index: 1;
}
.connector.right {
  right: -50px;
  transform: translateY(-50%);
}
.connector.right::after {
  content: '';
  position: absolute;
  right: -8px;
  top: -5px;
  width: 0;
  height: 0;
  border-left: 10px solid #3b82f6;
  border-top: 6px solid transparent;
  border-bottom: 6px solid transparent;
}
.connector.left {
  left: -50px;
  transform: translateY(-50%);
}
.connector.left::after {
  content: '';
  position: absolute;
  left: -8px;
  top: -5px;
  width: 0;
  height: 0;
  border-right: 10px solid #3b82f6;
  border-top: 6px solid transparent;
  border-bottom: 6px solid transparent;
}
.connector-vertical-top {
  position: absolute;
  top: -35px;
  left: 50%;
  width: 3px;
  height: 35px;
  background: #3b82f6;
  z-index: 1;
  transform: translateX(-50%);
}
.round-sf .match-wrapper,
.round-final .match-wrapper {
  position: relative;
}
.round-qf .bracket-column {
  gap: 140px;
}
.round-sf .bracket-column {
  gap: 0;
  justify-content: center;
}
.round-final .round-content {
  justify-content: center;
}
@media (max-width: 1400px) {
  .round-content {
    gap: 40px;
  }
  .connector {
    width: 30px;
  }
  .connector.right {
    right: -30px;
  }
  .connector.left {
    left: -30px;
  }
  .round-qf .bracket-column {
    gap: 100px;
  }
}
button {
  padding: 6px 10px;
  cursor: pointer;
  margin-top: 8px;
}
</style>

