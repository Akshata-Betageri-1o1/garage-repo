import { createRouter, createWebHistory } from 'vue-router'
import DashboardView from '../views/DashboardView.vue'
import ParkingSpotsView from '../views/ParkingSpotsView.vue'
import CheckInView from '../views/CheckInView.vue'
import CheckOutView from '../views/CheckOutView.vue'
import HistoryView from '../views/HistoryView.vue'
import AdminView from '../views/AdminView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/parklane/' },
    {
      path: '/parklane/',
      name: 'dashboard',
      component: DashboardView,
      alias: '/parklane/dashboard',
    },
    { path: '/spots', name: 'spots', component: ParkingSpotsView },
    { path: '/check-in', name: 'check-in', component: CheckInView },
    { path: '/check-out', name: 'check-out', component: CheckOutView },
    { path: '/history', name: 'history', component: HistoryView },
    { path: '/admin', name: 'admin', component: AdminView },
    { path: '/:pathMatch(.*)*', redirect: '/' },
  ],
})

export default router
