<template>
  <div class="p-2 min-h-screen flex items-start justify-center bg-gradient-to-br from-gray-100 to-white">
    <main class="w-full max-w-7xl">
      <!-- Game Filter Form -->
      <div
        v-if="showGameForm"
        class="max-w-md mx-auto mt-32 bg-white rounded-lg px-10 py-20 shadow-sm border border-gray-200"
        style="margin-left: auto; margin-right: auto; transform: translateX(-50px);"
      >
        <h2 class="text-xl font-medium text-gray-800 mb-16 text-center">Game Filter</h2>
        <form @submit.prevent="filterGames" class="space-y-28">
          <div>
            <label for="category" class="block text-sm text-gray-600 mb-6">Select Menu Category</label>
            <select
              v-model="filters.category"
              id="category"
              class="w-full px-3 py-3 border border-gray-300 rounded-lg text-gray-700 bg-white focus:outline-none focus:border-blue-500 appearance-none"
              @change="fetchMenuItemsByCategory"
            >
              <option value="">Choose a category...</option>
              <option v-for="category in categories" :key="category.id" :value="category.id">
                {{ category.name }}
              </option>
            </select>
          </div>
          <div>
            <label for="menuItem" class="block text-sm text-gray-600 mb-6">Select Menu Item</label>
            <select
              v-model="filters.menuItem"
              id="menuItem"
              class="w-full px-3 py-3 border border-gray-300 rounded-lg text-gray-700 bg-white focus:outline-none focus:border-blue-500 appearance-none"
              :disabled="!filters.category"
            >
              <option value="">Choose an item... (or None)</option>
              <option v-for="item in menuItemsByCategory" :key="item.id" :value="item.id">
                {{ item.name }}
              </option>
            </select>
          </div>
          <div class="flex space-x-10 pt-28">
            <button
              type="submit"
              :disabled="loading || !filters.category"
              class="flex-1 bg-blue-600 text-black py-2 px-4 rounded-lg font-medium hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-blue-500 disabled:bg-gray-400 disabled:cursor-not-allowed"
            >
              View Games
            </button>
            <button
              type="button"
              @click="toggleGameForm"
              class="flex-1 bg-gray-400 text-black py-2 px-4 rounded-lg font-medium hover:bg-gray-500 focus:outline-none focus:ring-2 focus:ring-gray-400"
            >
              Cancel
            </button>
          </div>
        </form>
      </div>
      <!-- Games Table View -->
      <div v-if="!showGameForm" class="min-h-screen flex" style="margin: 0;">
        <div class="ml-64 flex-1 p-0">
          <div class="flex items-center justify-between mb-8 px-4">
            <div class="flex items-center space-x-4">
              <button
                @click="toggleGameForm"
                class="bg-blue-600 text-black py-2 px-4 rounded-xl mb-6"
              >
                Back to Filter
              </button>
            </div>
            <div class="flex items-center space-x-4">
              <div class="relative">
                <input
                  type="text"
                  v-model="searchQuery"
                  placeholder="Search games..."
                  class="bg-white border border-gray-300 px-4 py-2 pr-10 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                >
              </div>
              <button
                @click="addNewGame"
                :disabled="loading"
                class="bg-blue-600 hover:bg-blue-700 text-black px-4 py-2 rounded-lg text-sm font-medium whitespace-nowrap cursor-pointer disabled:bg-gray-400 disabled:cursor-not-allowed"
              >
                <i class="fas fa-plus mr-2"></i>Add New
              </button>
            </div>
          </div>
          <div class="mt-6 px-4">
            <div v-if="error" class="text-red-500 mb-4">{{ error }}</div>
            <div v-else-if="filteredAndSearchedGames.length === 0 && !loading" class="text-gray-500 mb-4">No games found for selected category.</div>
            <div class="bg-white rounded-xl shadow-lg border border-gray-100 w-full max-w-full">
              <table class="w-full">
                <thead class="bg-gray-50 border-b border-gray-200">
                  <tr>
                    <th class="px-6 py-6 w-1/6 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Name</th>
                    <th class="px-6 py-6 w-1/6 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Priority</th>
                    <th class="px-6 py-6 w-1/6 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Status</th>
                    <th class="px-6 py-6 w-1/6 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Icon</th>
                    <th class="px-6 py-6 w-1/6 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Route</th>
                    <th class="px-6 py-6 w-1/6 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Created Date</th>
                    <th class="px-6 py-6 w-1/6 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Updated Date</th>
                    <th class="px-6 py-6 w-1/6 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Actions</th>
                  </tr>
                </thead>
                <tbody class="bg-white divide-y divide-gray-200">
                  <tr v-if="loading" class="text-center">
                    <td colspan="8" class="px-6 py-6 text-sm text-gray-500">Loading games...</td>
                  </tr>
                  <tr v-for="(game, index) in filteredAndSearchedGames" :key="game.id" class="hover:bg-gray-50 transition-colors">
                    <td v-if="editIndex !== index" class="px-6 py-6 whitespace-nowrap min-h-[64px] w-1/6">
                      <div class="text-sm font-medium text-gray-900">{{ game.name }}</div>
                    </td>
                    <td v-if="editIndex === index" class="px-6 py-6 whitespace-nowrap min-h-[64px] w-1/6">
                      <input
                        v-model="editedGame.name"
                        class="w-full px-2 py-1 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                        @keypress.enter="saveEdit(index)"
                      >
                    </td>
                    <td v-if="editIndex !== index" class="px-6 py-6 whitespace-nowrap min-h-[64px] w-1/6">
                      <div class="text-sm text-gray-900">{{ game.priority }}</div>
                    </td>
                    <td v-if="editIndex === index" class="px-6 py-6 whitespace-nowrap min-h-[64px] w-1/6">
                      <input
                        v-model.number="editedGame.priority"
                        type="number"
                        class="w-full px-2 py-1 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                        @keypress.enter="saveEdit(index)"
                      >
                    </td>
                    <td v-if="editIndex !== index" class="px-6 py-6 whitespace-nowrap min-h-[64px] w-1/6">
                      <span
                        :class="{
                          'bg-green-100 text-green-800 border-green-200': game.status === 'active',
                          'bg-red-100 text-red-800 border-red-200': game.status === 'inactive'
                        }"
                        class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium border"
                      >
                        {{ game.status || 'N/A' }}
                      </span>
                    </td>
                    <td v-if="editIndex === index" class="px-6 py-6 whitespace-nowrap min-h-[64px] w-1/6">
                      <select
                        v-model="editedGame.status"
                        class="w-full px-2 py-1 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                        :class="{
                          'bg-green-100 text-green-800 border-green-200': editedGame.status === 'active',
                          'bg-red-100 text-red-800 border-red-200': editedGame.status === 'inactive'
                        }"
                        @change="saveEdit(index)"
                      >
                        <option value="active">Active</option>
                        <option value="inactive">Inactive</option>
                      </select>
                    </td>
                    <td v-if="editIndex !== index" class="px-6 py-6 whitespace-nowrap min-h-[64px] w-1/6">
                      <div class="w-20 h-20 bg-blue-100 rounded flex items-center justify-center">
                        <img :src="game.icon" alt="Icon" class="w-20 h-20 object-contain">
                      </div>
                    </td>
                    <td v-if="editIndex === index" class="px-6 py-6 whitespace-nowrap min-h-[64px] w-1/6">
                      <input
                        v-model="editedGame.icon"
                        class="w-full px-2 py-1 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                        @keypress.enter="saveEdit(index)"
                      >
                    </td>
                    <td v-if="editIndex !== index" class="px-6 py-6 whitespace-nowrap min-h-[64px] w-1/6">
                      <div class="text-sm font-mono text-gray-700">{{ game.route }}</div>
                    </td>
                    <td v-if="editIndex === index" class="px-6 py-6 whitespace-nowrap min-h-[64px] w-1/6">
                      <input
                        v-model="editedGame.route"
                        class="w-full px-2 py-1 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                        @keypress.enter="saveEdit(index)"
                      >
                    </td>
                    <td class="px-6 py-6 whitespace-nowrap min-h-[64px] w-1/6 text-sm text-gray-500">{{ game.createdDate }}</td>
                    <td class="px-6 py-6 whitespace-nowrap min-h-[64px] w-1/6 text-sm text-gray-500">{{ game.updatedDate }}</td>
                    <td v-if="editIndex !== index" class="px-6 py-6 whitespace-nowrap min-h-[64px] w-1/6 text-sm font-medium">
                      <div class="flex space-x-3">
                        <button @click="editGame(index)" class="flex items-center space-x-2 text-green-600 hover:text-green-900 cursor-pointer px-3 py-1 rounded-lg border border-green-200 hover:bg-green-50">
                          <i class="fas fa-edit"></i>
                          <span>Edit</span>
                        </button>
                        <button @click="openDeleteModal(game)" class="flex items-center space-x-2 text-red-600 hover:text-red-900 cursor-pointer px-3 py-1 rounded-lg border border-red-200 hover:bg-red-50">
                          <i class="fas fa-trash"></i>
                          <span>Delete</span>
                        </button>
                      </div>
                    </td>
                    <td v-if="editIndex === index" class="px-6 py-6 whitespace-nowrap min-h-[64px] w-1/6 text-sm font-medium">
                      <div class="flex space-x-3">
                        <button @click="saveEdit(index)" class="flex items-center space-x-2 text-green-600 hover:text-green-900 cursor-pointer px-3 py-1 rounded-lg border border-green-200 hover:bg-green-50">
                          <i class="fas fa-save"></i>
                          <span>Save</span>
                        </button>
                        <button @click="cancelEdit" class="flex items-center space-x-2 text-gray-600 hover:text-gray-900 cursor-pointer px-3 py-1 rounded-lg border border-gray-200 hover:bg-gray-50">
                          <i class="fas fa-times"></i>
                          <span>Cancel</span>
                        </button>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
      <!-- Add Game Modal -->
      <div v-if="showAddModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
        <div class="bg-white rounded-lg p-8 w-full max-w-md h-[70vh] mx-auto my-auto relative overflow-y-auto">
          <button @click="closeAddModal" class="absolute top-2 right-2 text-gray-500 hover:text-gray-700 text-2xl">&times;</button>
          <h3 class="text-lg font-semibold text-gray-900 mb-6 text-center">Add New Game</h3>
          <form @submit.prevent="saveNewGame" class="space-y-6">
            <div>
              <label for="gameName" class="block text-sm text-gray-600">Name</label>
              <input
                v-model="newGame.name"
                id="gameName"
                type="text"
                class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                placeholder="Enter game name"
                required
              >
            </div>
            <div>
              <label for="gamePriority" class="block text-sm text-gray-600">Priority</label>
              <input
                v-model.number="newGame.priority"
                id="gamePriority"
                type="number"
                class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                placeholder="Enter priority"
                required
              >
            </div>
            <div>
              <label for="gameStatus" class="block text-sm text-gray-600">Status</label>
              <select
                v-model="newGame.status"
                id="gameStatus"
                class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                required
              >
                <option value="active">Active</option>
                <option value="inactive">Inactive</option>
              </select>
            </div>
            <div>
              <label for="gameIcon" class="block text-sm text-gray-600">Icon URL</label>
              <input
                v-model="newGame.icon"
                id="gameIcon"
                type="text"
                class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                placeholder="Enter icon URL"
                required
              >
            </div>
            <div>
              <label for="gameRoute" class="block text-sm text-gray-600">Route URL</label>
              <input
                v-model="newGame.route"
                id="gameRoute"
                type="text"
                class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                placeholder="Enter route URL"
                required
              >
            </div>
            <div class="flex justify-end space-x-6 mt-6">
              <button
                type="button"
                @click="closeAddModal"
                class="px-4 py-2 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300"
              >
                Cancel
              </button>
              <button
                type="submit"
                :disabled="loading"
                class="px-6 py-3 bg-blue-600 text-black rounded-lg hover:bg-blue-700 disabled:bg-blue-300 disabled:cursor-not-allowed text-lg font-medium"
              >
                Add
              </button>
            </div>
          </form>
        </div>
      </div>
      <!-- Delete Confirmation Modal -->
      <div v-if="showDeleteModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
        <div class="bg-white rounded-lg p-6 w-full max-w-md mx-auto relative">
          <button @click="closeDeleteModal" class="absolute top-2 right-2 text-gray-500 hover:text-gray-700 text-2xl">&times;</button>
          <h3 class="text-lg font-semibold text-gray-900 mb-4 text-center">Confirm Deletion</h3>
          <p class="text-gray-600 mb-6 text-center">Are you sure you want to delete <strong>{{ selectedGame.name }}</strong>?</p>
          <div class="flex justify-end space-x-4">
            <button
              type="button"
              @click="closeDeleteModal"
              class="px-4 py-2 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300"
            >
              Cancel
            </button>
            <button
              type="button"
              @click="confirmDelete"
              class="px-4 py-2 bg-red-600 text-white rounded-lg hover:bg-red-700"
            >
              Delete
            </button>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script>
import axios from 'axios';
import { mapState, mapMutations } from 'vuex';

export default {
  name: 'Games',
  data() {
    return {
      showGameForm: true,
      searchQuery: '',
      showAddModal: false,
      showDeleteModal: false,
      selectedGame: null,
      editIndex: null,
      editedGame: {
        id: null,
        name: '',
        priority: null,
        status: '',
        icon: '',
        route: '',
        category_menu_id: null,
        menu_item_id: null,
        createdDate: '',
        updatedDate: '',
      },
      filters: {
        category: '',
        menuItem: ''
      },
      newGame: {
        name: '',
        priority: null,
        status: 'active',
        icon: '',
        route: '',
        category_menu_id: null,
        menu_item_id: null,
      },
      menuItemsByCategory: [],
      loading: false,
      error: null,
    };
  },
  computed: {
    ...mapState(['menuItems', 'subMenuItems', 'gameItems']),
    categories() {
      console.log('Categories:', this.menuItems);
      return this.menuItems || [];
    },
    filteredGames() {
      console.log('Filtering games with:', this.filters.category, this.filters.menuItem, this.gameItems);
      if (!this.filters.category || !this.gameItems) {
        console.warn('No category or game items available for filtering');
        return [];
      }
      return this.gameItems.filter(game => {
        const categoryMatch = game.category_menu_id === parseInt(this.filters.category);
        const menuItemMatch = this.filters.menuItem ? game.menu_item_id === parseInt(this.filters.menuItem) : true;
        return categoryMatch && menuItemMatch;
      });
    },
    filteredAndSearchedGames() {
      console.log('Filtered and searched games:', this.filteredGames, this.searchQuery);
      if (!this.searchQuery) return this.filteredGames || [];
      return (this.filteredGames || []).filter(game =>
        game.name.toLowerCase().includes(this.searchQuery.toLowerCase())
      );
    },
  },
  mounted() {
    console.log('Component mounted, fetching initial data...');
    this.fetchInitialData();
  },
  methods: {
    ...mapMutations(['setGameItems', 'setSubMenuItems']),
    async fetchInitialData() {
      this.loading = true;
      this.error = null;
      try {
        console.log('Fetching initial data...');
        const [menuResponse, subMenuResponse, gameResponse] = await Promise.all([
          axios.get('http://localhost:8080/api/category_menu'),
          axios.get('http://localhost:8080/api/menu_items'),
          axios.get('http://localhost:8080/api/menu_game_items'),
        ]);
        console.log('Fetched menu items:', menuResponse.data);
        console.log('Fetched subMenu items:', subMenuResponse.data);
        console.log('Fetched game items:', gameResponse.data);
        this.setGameItems(gameResponse.data || []);
        this.$store.commit('setMenuItems', menuResponse.data || []);
        this.setSubMenuItems(subMenuResponse.data || []);
      } catch (err) {
        this.error = 'Failed to load initial data: ' + (err.message || 'Unknown error');
        console.error('Error fetching initial data:', err);
      } finally {
        this.loading = false;
      }
    },
    async fetchMenuItemsByCategory() {
      this.filters.menuItem = '';
      if (this.filters.category) {
        try {
          console.log('Fetching menu items for category:', this.filters.category);
          const response = await axios.get(`http://localhost:8080/api/menu_items?category_menu_id=${this.filters.category}`);
          this.menuItemsByCategory = response.data || [];
          console.log('Fetched menu items by category:', this.menuItemsByCategory);
        } catch (err) {
          this.error = 'Failed to load menu items: ' + (err.message || 'Unknown error');
          console.error('Error fetching menu items:', err);
          this.menuItemsByCategory = [];
        }
      } else {
        this.menuItemsByCategory = [];
      }
    },
    toggleGameForm() {
      this.showGameForm = !this.showGameForm;
      if (this.showGameForm) {
        this.filters.category = '';
        this.filters.menuItem = '';
        this.menuItemsByCategory = [];
      }
    },
    async filterGames() {
      if (this.filters.category) {
        this.loading = true;
        this.error = null;
        try {
          await this.fetchInitialData();
          this.showGameForm = false;
        } catch (err) {
          this.error = 'Failed to filter games. Please try again: ' + (err.message || 'Unknown error');
          console.error('Error filtering games:', err);
        } finally {
          this.loading = false;
        }
      }
    },
    async updateStatus(id, newStatus) {
      this.loading = true;
      try {
        await axios.put(`http://localhost:8080/api/menu_game_items/${id}`, { id, status: newStatus });
        const updatedItems = this.gameItems.map(item =>
          item.id === id ? { ...item, status: newStatus, updatedDate: new Date().toLocaleDateString() } : item
        );
        this.setGameItems(updatedItems);
      } catch (err) {
        this.error = 'Failed to update status. Please try again: ' + (err.message || 'Unknown error');
        console.error('Error updating status:', err);
      } finally {
        this.loading = false;
      }
    },
    addNewGame() {
      this.showAddModal = true;
      this.newGame = {
        name: '',
        priority: null,
        status: 'active',
        icon: '',
        route: '',
        category_menu_id: parseInt(this.filters.category),
        menu_item_id: this.filters.menuItem ? parseInt(this.filters.menuItem) : null,
      };
    },
    closeAddModal() {
      this.showAddModal = false;
      this.newGame = {
        name: '',
        priority: null,
        status: 'active',
        icon: '',
        route: '',
        category_menu_id: null,
        menu_item_id: null,
      };
    },
    async saveNewGame() {
      if (this.newGame.name && this.newGame.priority !== null && this.newGame.icon && this.newGame.route && this.newGame.category_menu_id) {
        this.loading = true;
        try {
          const payload = {
            name: this.newGame.name,
            priority: this.newGame.priority,
            status: this.newGame.status,
            icon: this.newGame.icon,
            route: this.newGame.route,
            category_menu_id: this.newGame.category_menu_id,
            menu_item_id: this.newGame.menu_item_id,
          };
          console.log('Sending new game payload:', JSON.stringify(payload, null, 2));
          const response = await axios.post('http://localhost:8080/api/menu_game_items', payload, {
            headers: { 'Content-Type': 'application/json' },
          });
          console.log('API response:', response.data);
          const newItem = response.data;
          const updatedItems = [...this.gameItems, newItem];
          this.setGameItems(updatedItems);
          this.closeAddModal();
        } catch (err) {
          const errorMsg = err.response
            ? `Failed to add new game: ${err.response.status} - ${err.response.data.error || err.response.data.message || 'Unknown error'}`
            : `Failed to add new game: ${err.message}`;
          this.error = errorMsg;
          console.error('Error adding game:', err.response ? err.response.data : err.message, err.response ? err.response.status : null);
        } finally {
          this.loading = false;
        }
      } else {
        this.error = 'Please fill all required fields.';
      }
    },
    editGame(index) {
      this.editIndex = index;
      this.editedGame = { ...this.filteredAndSearchedGames[index] };
    },
    async saveEdit(index) {
      if (this.editIndex === index) {
        this.loading = true;
        try {
          const originalGame = this.filteredAndSearchedGames[index];
          const updatedGame = {
            id: originalGame.id,
            name: this.editedGame.name !== originalGame.name ? this.editedGame.name : originalGame.name,
            priority: this.editedGame.priority !== originalGame.priority ? this.editedGame.priority : originalGame.priority,
            status: this.editedGame.status !== originalGame.status ? this.editedGame.status : originalGame.status,
            icon: this.editedGame.icon !== originalGame.icon ? this.editedGame.icon : originalGame.icon,
            route: this.editedGame.route !== originalGame.route ? this.editedGame.route : originalGame.route,
            category_menu_id: originalGame.category_menu_id,
            menu_item_id: originalGame.menu_item_id,
          };
          const response = await axios.put(`http://localhost:8080/api/menu_game_items/${originalGame.id}`, updatedGame);
          const updatedData = response.data;
          const updatedItems = this.gameItems.map(item =>
            item.id === updatedData.id ? { ...updatedData, updatedDate: updatedData.updatedDate || new Date().toLocaleDateString() } : item
          );
          this.setGameItems(updatedItems);
          this.editIndex = null;
        } catch (err) {
          this.error = 'Failed to save changes. Please try again: ' + (err.message || 'Unknown error');
          console.error('Error saving edit:', err);
        } finally {
          this.loading = false;
        }
      }
    },
    cancelEdit() {
      this.editIndex = null;
      this.editedGame = {
        id: null,
        name: '',
        priority: null,
        status: '',
        icon: '',
        route: '',
        category_menu_id: null,
        menu_item_id: null,
        createdDate: '',
        updatedDate: '',
      };
    },
    openDeleteModal(game) {
      this.selectedGame = game;
      this.showDeleteModal = true;
    },
    closeDeleteModal() {
      this.showDeleteModal = false;
      this.selectedGame = null;
    },
    async confirmDelete() {
      if (this.selectedGame) {
        this.loading = true;
        try {
          await axios.delete(`http://localhost:8080/api/menu_game_items/${this.selectedGame.id}`);
          const updatedItems = this.gameItems.filter(item => item.id !== this.selectedGame.id);
          this.setGameItems(updatedItems);
          this.closeDeleteModal();
        } catch (err) {
          this.error = 'Failed to delete game. Please try again: ' + (err.message || 'Unknown error');
          console.error('Error deleting game:', err);
        } finally {
          this.loading = false;
        }
      }
    },
  },
};
</script>

<style scoped>
.shadow-sm {
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}
.border-gray-200 {
  border-color: #e5e7eb;
}
</style>