import { createStore } from 'vuex';
import axios from 'axios';

const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';
const api = axios.create({
  baseURL,
});

export default createStore({
  state() {
    return {
      menuItems: [],
      subMenuItems: [],
      gameItems: [],
    };
  },
  mutations: {
    setMenuItems(state, items) {
      state.menuItems = items;
    },
    setSubMenuItems(state, items) {
      state.subMenuItems = items;
    },
    setGameItems(state, items) {
      state.gameItems = items;
    },
  },
  actions: {
    async fetchMenuItems({ commit }) {
      try {
        const menuResponse = await api.get('/api/category_menu');
        commit('setMenuItems', menuResponse.data);

        const subMenuResponse = await api.get('/api/menu_items');
        commit('setSubMenuItems', subMenuResponse.data);

        const gameResponse = await api.get('/api/menu_game_items');
        commit('setGameItems', gameResponse.data);
      } catch (error) {
        console.error('Error fetching menu data:', error.message, error.response ? error.response.status : 'No response');
        commit('setMenuItems', []);
        commit('setSubMenuItems', []);
        commit('setGameItems', []);
      }
    },
  },
  getters: {
    menuItems(state) {
      return state.menuItems;
    },
    subMenuItems(state) {
      return state.subMenuItems;
    },
    gameItems(state) {
      return state.gameItems;
    },
  },
});