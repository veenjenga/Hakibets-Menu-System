import { createApp } from 'vue';
import App from './App.vue';
import router from './router';
import store from './store';
import axios from 'axios';

// Create Axios instance with configurable base URL
const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';
const api = axios.create({
  baseURL,
});

// Add interceptor for retry logic to handle 404 during backend startup
api.interceptors.response.use(
  response => response,
  async error => {
    const originalRequest = error.config;
    if (error.response && error.response.status === 404 && !originalRequest._retry) {
      originalRequest._retry = true;
      console.log(`Retrying request to ${originalRequest.url} after 404...`);
      await new Promise(resolve => setTimeout(resolve, 2000)); // Wait 2 seconds before retry
      return api(originalRequest);
    }
    return Promise.reject(error);
  }
);

// Initialize the app
const app = createApp(App);
app.use(store);
app.use(router);

// Fetch initial data on app mount
store.dispatch('fetchMenuItems').then(() => {
  app.mount('#app');
}).catch(error => {
  console.error('Error fetching initial data:', error);
  app.mount('#app'); // Mount anyway to show error state
});