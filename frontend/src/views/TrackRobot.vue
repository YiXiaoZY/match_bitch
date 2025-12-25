<template>
  <div class="grid">
    <section class="left">
      <TeamPool :teams="poolTeams" @drag-start="onDragStart" @drop-back="onDropBackToPool" />
    </section>

    <section class="main" @dragover="handleAutoScroll">
      <div class="round-toggle">
        <button v-for="r in [1, 2, 3, 4, 5]" :key="r" :class="{ active: round === r }" @click="changeRound(r)">
          {{ getRoundName(r) }}
        </button>
        <button v-if="isAdmin" class="danger" @click="clearAll">清空当前轮槽位</button>
      </div>
      <ByeSlot v-if="round <= 2" :team="byeSlot?.byeTeam" @drop="onByeDrop" @drag-out="onByeDragOut" @confirm-bye="confirmBye" />
      <div class="slots">
        <MatchSlot
          v-for="m in matchSlots"
          :key="m.id"
          :slot="m.slot"
          :match-id="m.id"
          :home-team="m.homeTeam"
          :away-team="m.awayTeam"
          :home-score="m.homeScore"
          :away-score="m.awayScore"
          :status="m.status"
          @drop="(payload) => onSlotDrop(m, payload)"
          @submit-score="(score) => submitScore(m, score)"
        >
          <template v-if="round === 5" #extra>
            <span class="match-label">{{ m.slot === 1 ? '决赛' : '季军赛' }}</span>
          </template>
        </MatchSlot>
      </div>
    </section>

    <section class="right" v-if="round <= 2">
      <StandingsTable title="赛道一积分榜" :rows="standings" />
      <p class="hint">积分排序取前八晋级。</p>
    </section>
    <section class="right" v-else>
      <div class="playoff-info">
        <h3>{{ getRoundName(round) }}</h3>
        <p v-if="round === 3" class="hint">前两轮积分前8名队伍进行BO3淘汰赛（4场）</p>
        <p v-else-if="round === 4" class="hint">第三轮（八强）胜者进行BO3半决赛（2场）</p>
        <p v-else-if="round === 5" class="hint">第四轮（四强）队伍进行BO3决赛和季军赛（2场）</p>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue';
import { api } from '../api';
import { useAuthStore } from '../stores/auth';
import TeamPool from '../components/TeamPool.vue';
import MatchSlot from '../components/MatchSlot.vue';
import ByeSlot from '../components/ByeSlot.vue';
import StandingsTable from '../components/StandingsTable.vue';

const authStore = useAuthStore();
const isAdmin = computed(() => authStore.isAdmin);

const round = ref(1);
const teams = ref([]);
const matches = ref([]);
const standings = ref([]);
const allMatches = ref([]); // 存储所有轮次的matches

const poolTeams = computed(() => {
  if (round.value === 3) {
    // 第三轮：显示前8名队伍
    return top8Teams.value.filter((t) => {
      const usedIds = new Set();
      currentMatches.value.forEach((m) => {
        [m.homeTeam, m.awayTeam].forEach((team) => team && usedIds.add(team.id));
      });
      return !usedIds.has(t.id);
    });
  } else if (round.value === 4) {
    // 第四轮：显示第三轮胜者
    return round3Winners.value.filter((t) => {
      const usedIds = new Set();
      currentMatches.value.forEach((m) => {
        [m.homeTeam, m.awayTeam].forEach((team) => team && usedIds.add(team.id));
      });
      return !usedIds.has(t.id);
    });
  } else if (round.value === 5) {
    // 第五轮：显示第四轮所有队伍（包括胜者和败者，用于决赛和季军赛）
    const round4AllTeams = [];
    const round4Matches = allMatches.value.filter(m => m.round === 4);
    round4Matches.forEach(m => {
      if (m.homeTeam) round4AllTeams.push(m.homeTeam);
      if (m.awayTeam) round4AllTeams.push(m.awayTeam);
    });
    return round4AllTeams.filter((t) => {
      const usedIds = new Set();
      currentMatches.value.forEach((m) => {
        [m.homeTeam, m.awayTeam].forEach((team) => team && usedIds.add(team.id));
      });
      return !usedIds.has(t.id);
    });
  } else {
    // 第一、二轮：显示所有队伍
    const usedIds = new Set();
    currentMatches.value.forEach((m) => {
      [m.homeTeam, m.awayTeam, m.byeTeam].forEach((t) => t && usedIds.add(t.id));
    });
    return teams.value.filter((t) => !usedIds.has(t.id));
  }
});

const currentMatches = computed(() => {
  if (round.value <= 2) {
    return (matches.value || []).filter((m) => m.round === round.value);
  } else {
    return (allMatches.value || []).filter((m) => m.round === round.value);
  }
});
const byeSlot = computed(() => currentMatches.value.find((m) => m.slot === 0));
const matchSlots = computed(() => currentMatches.value.filter((m) => m.slot !== 0).sort((a, b) => a.slot - b.slot));

// 前8名队伍（基于前两轮积分）
const top8Teams = computed(() => {
  return standings.value.slice(0, 8).map(s => s.team);
});

// 第三轮胜者（用于第四轮）
const round3Winners = computed(() => {
  const round3Matches = allMatches.value.filter(m => m.round === 3 && m.status === 'FINISHED');
  const winners = [];
  round3Matches.forEach(m => {
    if (m.homeScore != null && m.awayScore != null) {
      if (m.homeScore > m.awayScore && m.homeTeam) {
        winners.push(m.homeTeam);
      } else if (m.awayScore > m.homeScore && m.awayTeam) {
        winners.push(m.awayTeam);
      }
    }
  });
  return winners;
});

// 第四轮胜者（用于第五轮）
const round4Winners = computed(() => {
  const round4Matches = allMatches.value.filter(m => m.round === 4 && m.status === 'FINISHED');
  const winners = [];
  round4Matches.forEach(m => {
    if (m.homeScore != null && m.awayScore != null) {
      if (m.homeScore > m.awayScore && m.homeTeam) {
        winners.push(m.homeTeam);
      } else if (m.awayScore > m.homeScore && m.awayTeam) {
        winners.push(m.awayTeam);
      }
    }
  });
  return winners;
});

const fetchTeams = async () => {
  const res = await api.get('/teams', { params: { track: 'ROBOT' } });
  teams.value = res.data;
};

const fetchMatches = async () => {
  try {
    if (round.value <= 2) {
      const res = await api.get('/tracks/robot/matches', { params: { round: round.value } });
      matches.value = res.data || [];
    } else {
      // 加载所有playoff轮次
      const [r3, r4, r5] = await Promise.all([
        api.get('/tracks/robot/matches', { params: { round: 3 } }).catch(() => ({ data: [] })),
        api.get('/tracks/robot/matches', { params: { round: 4 } }).catch(() => ({ data: [] })),
        api.get('/tracks/robot/matches', { params: { round: 5 } }).catch(() => ({ data: [] }))
      ]);
      allMatches.value = [...(r3.data || []), ...(r4.data || []), ...(r5.data || [])];
    }
  } catch (error) {
    console.error('Failed to fetch matches:', error);
    if (round.value <= 2) {
      matches.value = [];
    } else {
      allMatches.value = [];
    }
  }
};

const fetchStandings = async () => {
  const res = await api.get('/tracks/ROBOT/standings');
  standings.value = res.data;
};

const onDragStart = (team, event) => {
  if (!isAdmin.value) {
    event.preventDefault();
    return;
  }
  event.dataTransfer.setData('application/json', JSON.stringify({ ...team, from: 'pool' }));
};

const onSlotDrop = async (match, { side, team, from, matchId, sideFrom }) => {
  if (!isAdmin.value || match.status === 'FINISHED') return;
  const pickedTeam = team || {};
  // prevent重复占用：如果该队已在本轮其他槽位中，阻止
  const occupied = currentMatches.value.some(
    (m) =>
      m.id !== match.id &&
      [m.homeTeam, m.awayTeam, m.byeTeam].some((t) => t && t.id === pickedTeam.id)
  );
  if (occupied) return;
  // prevent same team in both slots of same match
  if ((match.homeTeam && match.homeTeam.id === pickedTeam.id) || (match.awayTeam && match.awayTeam.id === pickedTeam.id)) return;
  // if dragging from another slot, clear that slot first
  if (from === 'slot' && matchId && sideFrom) {
    await clearMatchSlot(matchId, sideFrom);
  }
  const payload = {
    homeTeamId: side === 'home' ? pickedTeam.id : match.homeTeam?.id,
    awayTeamId: side === 'away' ? pickedTeam.id : match.awayTeam?.id,
    byeTeamId: match.byeTeam?.id
  };
  await api.put(`/tracks/robot/matches/${match.id}`, payload, authHeader());
  await fetchMatches();
};

const onByeDrop = async (payload) => {
  if (!isAdmin.value) return;
  // payload could be team or enriched object
  const team = payload.team || payload;
  // prevent重复占用
  const occupied = currentMatches.value.some(
    (m) => [m.homeTeam, m.awayTeam, m.byeTeam].some((t) => t && t.id === team.id)
  );
  if (occupied) return;
  if (payload.from === 'slot' && payload.matchId && payload.sideFrom) {
    await clearMatchSlot(payload.matchId, payload.sideFrom);
  }
  const req = { homeTeamId: null, awayTeamId: null, byeTeamId: team.id };
  await api.put(`/tracks/robot/matches/${byeSlot.value.id}`, req, authHeader());
  await fetchMatches();
};

const onByeDragOut = async () => {
  if (!isAdmin.value || !byeSlot.value?.byeTeam) return;
  const req = { homeTeamId: null, awayTeamId: null, byeTeamId: null };
  await api.put(`/tracks/robot/matches/${byeSlot.value.id}`, req, authHeader());
  await fetchMatches();
};

const confirmBye = async () => {
  if (!isAdmin.value || !byeSlot.value?.byeTeam) return;
  await api.post(`/tracks/robot/matches/${byeSlot.value.id}/bye`, {}, authHeader());
  await fetchStandings();
  await fetchMatches();
};

const submitScore = async (match, score) => {
  if (!isAdmin.value) return;
  await api.put(`/tracks/robot/matches/${match.id}/result`, { homeScore: score.home, awayScore: score.away }, authHeader());
  if (round.value <= 2) {
    await fetchStandings();
  }
  await fetchMatches();
  // 管理员手动拖动队伍，不需要自动推进
};

const getRoundName = (r) => {
  const names = { 1: '第一轮', 2: '第二轮', 3: '第三轮（八强）', 4: '第四轮（四强）', 5: '第五轮（决赛+季军赛）' };
  return names[r] || `第 ${r} 轮`;
};

const changeRound = async (r) => {
  round.value = r;
  // 如果是playoff轮次，确保allMatches有数据
  if (r > 2 && (!allMatches.value || allMatches.value.length === 0)) {
    const [r3, r4, r5] = await Promise.all([
      api.get('/tracks/robot/matches', { params: { round: 3 } }).catch(() => ({ data: [] })),
      api.get('/tracks/robot/matches', { params: { round: 4 } }).catch(() => ({ data: [] })),
      api.get('/tracks/robot/matches', { params: { round: 5 } }).catch(() => ({ data: [] }))
    ]);
    allMatches.value = [...(r3.data || []), ...(r4.data || []), ...(r5.data || [])];
  }
  await fetchMatches();
  // 如果是第三轮，确保加载前8名
  if (r === 3) {
    await fetchStandings();
  }
};

const authHeader = () => {
  const basic = btoa('admin:123456');
  return { headers: { Authorization: `Basic ${basic}` } };
};

const clearAll = async () => {
  if (!isAdmin.value) return;
  const roundName = getRoundName(round.value);
  if (!confirm(`确认清空${roundName}所有槽位？${round.value <= 2 ? '已填写的积分将被回滚。' : ''}`)) return;
  await api.post(`/tracks/robot/matches/clear`, null, {
    params: { round: round.value },
    ...authHeader()
  });
  await fetchMatches();
  if (round.value <= 2) {
    await fetchStandings();
  }
};

const onDropBackToPool = async (payload) => {
  if (!isAdmin.value || payload.from !== 'slot' || !payload.matchId || !payload.side) return;
  await clearMatchSlot(payload.matchId, payload.side);
  await fetchMatches();
};

const clearMatchSlot = async (matchId, side) => {
  const targetMatchId = matchId || byeSlot.value?.id;
  const match = matches.value.find((m) => m.id === targetMatchId);
  if (!match || match.status === 'FINISHED') return;
  const req = {
    homeTeamId: side === 'home' ? null : match.homeTeam?.id,
    awayTeamId: side === 'away' ? null : match.awayTeam?.id,
    byeTeamId: side === 'bye' ? null : match.byeTeam?.id
  };
  await api.put(`/tracks/robot/matches/${targetMatchId}`, req, authHeader());
};

const advanceToRound4 = async (match, score) => {
  if (score.home == null || score.away == null) return;
  const winner = score.home > score.away ? match.homeTeam : score.away > score.home ? match.awayTeam : null;
  if (!winner) return;
  
  // 根据第三轮的slot确定第四轮的slot
  // slot 1,2 -> round4 slot 1; slot 3,4 -> round4 slot 2
  const targetSlot = match.slot <= 2 ? 1 : 2;
  const round4Matches = allMatches.value.filter(m => m.round === 4);
  const targetMatch = round4Matches.find(m => m.slot === targetSlot);
  
  if (targetMatch && targetMatch.status !== 'FINISHED') {
    const payload = {
      homeTeamId: targetSlot === 1 && match.slot === 1 ? winner.id : targetMatch.homeTeam?.id ?? winner.id,
      awayTeamId: targetSlot === 1 && match.slot === 2 ? winner.id : targetMatch.awayTeam?.id,
      byeTeamId: null
    };
    await api.put(`/tracks/robot/matches/${targetMatch.id}`, payload, authHeader());
    await fetchMatches();
  }
};

const advanceToRound5 = async (match, score) => {
  if (score.home == null || score.away == null) return;
  const winner = score.home > score.away ? match.homeTeam : score.away > score.home ? match.awayTeam : null;
  if (!winner) return;
  
  const round5Matches = allMatches.value.filter(m => m.round === 5);
  const finalMatch = round5Matches[0];
  
  if (finalMatch && finalMatch.status !== 'FINISHED') {
    const payload = {
      homeTeamId: finalMatch.homeTeam ? finalMatch.homeTeam.id : winner.id,
      awayTeamId: finalMatch.homeTeam ? winner.id : finalMatch.awayTeam?.id,
      byeTeamId: null
    };
    await api.put(`/tracks/robot/matches/${finalMatch.id}`, payload, authHeader());
    await fetchMatches();
  }
};

const handleAutoScroll = (e) => {
  const threshold = 120;
  const scrollStep = 100;
  if (e.clientY < threshold) {
    window.scrollBy({ top: -scrollStep, behavior: 'smooth' });
  } else if (window.innerHeight - e.clientY < threshold) {
    window.scrollBy({ top: scrollStep, behavior: 'smooth' });
  }
};

onMounted(async () => {
  await fetchTeams();
  await fetchStandings();
  // 预加载所有playoff轮次
  const [r3, r4, r5] = await Promise.all([
    api.get('/tracks/robot/matches', { params: { round: 3 } }).catch(() => ({ data: [] })),
    api.get('/tracks/robot/matches', { params: { round: 4 } }).catch(() => ({ data: [] })),
    api.get('/tracks/robot/matches', { params: { round: 5 } }).catch(() => ({ data: [] }))
  ]);
  allMatches.value = [...(r3.data || []), ...(r4.data || []), ...(r5.data || [])];
  await fetchMatches();
});
</script>

<style scoped>
.grid {
  display: grid;
  grid-template-columns: 260px 1fr 280px;
  gap: 16px;
  position: relative;
  z-index: 1;
}
.round-toggle {
  display: flex;
  gap: 8px;
  margin-bottom: 10px;
}
.round-toggle button {
  padding: 6px 10px;
}
.round-toggle .active {
  background: #2563eb;
  color: #fff;
}
.round-toggle .danger {
  margin-left: auto;
  background: #ef4444;
  color: #fff;
}
.slots {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 12px;
}
.hint {
  color: #475569;
  font-size: 13px;
  margin-top: 8px;
}
.playoff-info {
  padding: 16px;
  background: rgba(248, 250, 252, 0.65);
  border-radius: 8px;
  backdrop-filter: blur(15px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border: 1px solid transparent;
}
.playoff-info h3 {
  margin: 0 0 12px 0;
  color: #1e293b;
  font-weight: 700;
}
.playoff-info .hint {
  color: #475569;
  font-weight: 500;
}
@media (max-width: 1024px) {
  .grid {
    grid-template-columns: 1fr;
  }
}
</style>

