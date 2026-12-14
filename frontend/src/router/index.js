import { createRouter, createWebHistory } from 'vue-router'
import DropsView from '../views/DropsView.vue'
import EventDetailView from '../views/EventDetailView.vue'
import PublishEventView from '../views/PublishEventView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'drops', component: DropsView },
    { path: '/events/:id', name: 'event-detail', component: EventDetailView },
    { path: '/publish', name: 'publish', component: PublishEventView }
  ]
})

export default router
