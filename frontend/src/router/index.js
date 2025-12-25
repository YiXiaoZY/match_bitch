import { createRouter, createWebHistory } from 'vue-router';
import TrackRobot from '../views/TrackRobot.vue';
import TrackObstacle from '../views/TrackObstacle.vue';
import TrackVision from '../views/TrackVision.vue';

const routes = [
  { path: '/', component: TrackRobot },
  { path: '/obstacle', component: TrackObstacle },
  { path: '/vision', component: TrackVision }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

export default router;

