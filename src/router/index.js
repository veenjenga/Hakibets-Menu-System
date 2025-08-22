import { createRouter, createWebHistory } from 'vue-router';
import Dashboard from '../views/Dashboard.vue';
import Games from '../views/Games.vue';
import Profile from '../views/Profile.vue';
import Settings from '../views/Settings.vue';

const routes = [
  { path: '/', redirect: '/dashboard' },
  {
    path: '/dashboard',
    component: Dashboard,
    name: 'Dashboard',
    meta: { requiresAuth: true }
  },
  {
    path: '/games',
    component: Games,
    name: 'Games',
    meta: { requiresAuth: true }
  },
  {
    path: '/profile',
    component: Profile,
    name: 'Profile',
    meta: { requiresAuth: true }
  },
  {
    path: '/settings',
    component: Settings,
    name: 'Settings',
    meta: { requiresAuth: true }
  },
  {
    path: '/menu-items',
    component: () => import('../views/MenuItems.vue'), // Lazy load if needed
    name: 'MenuItems',
    meta: { requiresAuth: true },
    props: route => ({ menuId: route.query.menuId })
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

router.beforeEach((to, from, next) => {
  const isAuthenticated = true; // Replace with actual auth logic (e.g., check token)
  if (to.meta.requiresAuth && !isAuthenticated) {
    next('/login'); // Add a login route if needed
  } else {
    next();
  }
});

export default router;