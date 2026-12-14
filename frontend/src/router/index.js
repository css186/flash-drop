import { createRouter, createWebHistory } from 'vue-router'
import DropsView from '../views/DropsView.vue'
import PublishEventView from '../views/PublishEventView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'drops', component: DropsView },
    { path: '/publish', name: 'publish', component: PublishEventView }
  ]
})

export default router
