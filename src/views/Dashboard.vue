<template>
  <div class="p-8">
    <div class="mb-4">
      <h2 class="text-3xl font-bold text-gray-900 mb-2">Dashboard</h2>
      <p class="text-gray-600">Manage your menu</p>
      <p v-if="error" class="text-red-500 text-sm mt-2">{{ error }}</p>
    </div>
    <div class="flex items-center justify-between mb-8">
      <div></div>
      <div class="flex items-center space-x-4">
        <div class="relative">
          <input
            type="text"
            v-model="searchQuery"
            placeholder="Search menu items..."
            class="bg-white border border-gray-300 px-4 py-2 pr-10 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
          >
        </div>
        <button @click="showAddModal = true" class="bg-blue-600 hover:bg-blue-700 text-black px-4 py-2 rounded-lg text-sm font-medium whitespace-nowrap cursor-pointer transition-colors flex items-center">
          <i class="fas fa-plus mr-2"></i>Add New Item
        </button>
      </div>
    </div>
    <div class="bg-white rounded-xl shadow-lg overflow-hidden">
      <div class="px-6 py-4 border-b border-gray-200 bg-gray-50">
        <div class="flex items-center justify-between">
          <h3 class="text-lg font-semibold text-gray-900">Menus</h3>
          <div class="flex items-center space-x-4">
            <select v-model="selectedStatus" class="border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-400">
              <option value="">All Status</option>
              <option value="Active">Active</option>
              <option value="Inactive">Inactive</option>
            </select>
            <button class="text-gray-500 hover:text-gray-700 cursor-pointer">
              <i class="fas fa-filter"></i>
            </button>
          </div>
        </div>
      </div>
      <div class="overflow-x-auto w-full">
        <table class="w-full">
          <thead class="bg-gray-50 border-b border-gray-200">
            <tr>
              <th class="px-6 py-4 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                <div class="flex items-center space-x-1 cursor-pointer">
                  <span>Name</span>
                  <i class="fas fa-sort text-gray-400"></i>
                </div>
              </th>
              <th class="px-6 py-4 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                <div class="flex items-center space-x-1 cursor-pointer">
                  <span>Priority</span>
                  <i class="fas fa-sort text-gray-400"></i>
                </div>
              </th>
              <th class="px-6 py-4 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                <div class="flex items-center space-x-1 cursor-pointer">
                  <span>Status</span>
                  <i class="fas fa-sort text-gray-400"></i>
                </div>
              </th>
              <th class="px-6 py-4 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                <div class="flex items-center space-x-1 cursor-pointer">
                  <span>Created Date</span>
                  <i class="fas fa-sort text-gray-400"></i>
                </div>
              </th>
              <th class="px-6 py-4 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                <div class="flex items-center space-x-1 cursor-pointer">
                  <span>Updated Date</span>
                  <i class="fas fa-sort text-gray-400"></i>
                </div>
              </th>
              <th class="px-6 py-4 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                Actions
              </th>
            </tr>
          </thead>
          <tbody class="bg-white divide-y divide-gray-200">
            <tr v-for="(item, index) in filteredMenuItems" :key="item.id" class="hover:bg-gray-50 transition-colors">
              <td v-if="editIndex !== index" class="px-6 py-4 whitespace-nowrap">
                <div class="flex items-center">
                  <div class="w-10 h-10 bg-gradient-to-br from-blue-500 to-purple-600 rounded-lg flex items-center justify-center mr-3">
                    <i class="fas fa-utensils text-white text-sm"></i>
                  </div>
                  <div>
                    <div class="text-sm font-medium text-gray-900">{{ item.name }}</div>
                  </div>
                </div>
              </td>
              <td v-if="editIndex === index" class="px-6 py-4 whitespace-nowrap">
                <input
                  v-model="editedItem.name"
                  class="w-full px-2 py-1 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                  @keypress.enter="saveEdit(index)"
                >
              </td>
              <td v-if="editIndex !== index" class="px-6 py-4 whitespace-nowrap">
                <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium">
                  {{ item.priority }}
                </span>
              </td>
              <td v-if="editIndex === index" class="px-6 py-4 whitespace-nowrap">
                <input
                  v-model.number="editedItem.priority"
                  type="number"
                  class="w-full px-2 py-1 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                  @keypress.enter="saveEdit(index)"
                >
              </td>
              <td v-if="editIndex !== index" class="px-6 py-4 whitespace-nowrap">
                <span
                  :class="{
                    'bg-green-100 text-green-800 border-green-200': item.status === 'Active',
                    'bg-red-100 text-red-800 border-red-200': item.status === 'Inactive'
                  }"
                  class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium border"
                >
                  {{ item.status || 'N/A' }}
                </span>
              </td>
              <td v-if="editIndex === index" class="px-6 py-4 whitespace-nowrap">
                <select
                  v-model="editedItem.status"
                  class="w-full px-2 py-1 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                  :class="{
                    'bg-green-100 text-green-800 border-green-200': editedItem.status === 'Active',
                    'bg-red-100 text-red-800 border-red-200': editedItem.status === 'Inactive'
                  }"
                  @change="saveEdit(index)"
                >
                  <option value="Active">Active</option>
                  <option value="Inactive">Inactive</option>
                </select>
              </td>
              <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ item.createdDate }}</td>
              <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ item.updatedDate }}</td>
              <td v-if="editIndex !== index" class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                <div class="flex items-center space-x-2">
                  <button @click="viewItem(item)" class="bg-gray-100 hover:bg-gray-200 text-gray-600 px-3 py-1 rounded-lg flex items-center space-x-1 transition-colors whitespace-nowrap cursor-pointer" title="View Details">
                    <i class="fas fa-eye text-xs"></i>
                    <span class="text-xs">View</span>
                  </button>
                  <button @click="editItem(index)" class="bg-blue-100 hover:bg-blue-200 text-blue-600 px-3 py-1 rounded-lg flex items-center space-x-1 transition-colors whitespace-nowrap cursor-pointer" title="Edit Item">
                    <i class="fas fa-edit text-xs"></i>
                    <span class="text-xs">Edit</span>
                  </button>
                  <button @click="deleteItem(item.id)" class="bg-red-100 hover:bg-red-200 text-red-600 px-3 py-1 rounded-lg flex items-center space-x-1 transition-colors whitespace-nowrap cursor-pointer" title="Delete Item">
                    <i class="fas fa-trash text-xs"></i>
                    <span class="text-xs">Delete</span>
                  </button>
                </div>
              </td>
              <td v-if="editIndex === index" class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                <div class="flex items-center space-x-2">
                  <button @click="saveEdit(index)" class="bg-green-100 hover:bg-green-200 text-green-600 px-3 py-1 rounded-lg flex items-center space-x-1 transition-colors whitespace-nowrap cursor-pointer" title="Save Changes">
                    <i class="fas fa-save text-xs"></i>
                    <span class="text-xs">Save</span>
                  </button>
                  <button @click="cancelEdit(index)" class="bg-gray-100 hover:bg-gray-200 text-gray-600 px-3 py-1 rounded-lg flex items-center space-x-1 transition-colors whitespace-nowrap cursor-pointer" title="Cancel Edit">
                    <i class="fas fa-times text-xs"></i>
                    <span class="text-xs">Cancel</span>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div class="px-6 py-4 border-t border-gray-200 bg-gray-50">
        <div class="flex items-center justify-between">
          <div class="text-sm text-gray-500">Showing 1 to {{ filteredMenuItems.length }} of {{ menuItems.length }} results</div>
          <div class="flex items-center space-x-2">
            <button class="px-3 py-1 text-sm text-gray-500 hover:text-gray-700 cursor-pointer" :disabled="currentPage === 1" @click="currentPage--">
              <i class="fas fa-chevron-left"></i>
            </button>
            <button class="px-3 py-1 text-sm bg-blue-600 text-black rounded-lg cursor-pointer">
              {{ currentPage }}
            </button>
            <button class="px-6 py-1 text-sm text-gray-500 hover:text-gray-700 cursor-pointer" :disabled="currentPage === totalPages" @click="currentPage++">
              <i class="fas fa-chevron-right"></i>
            </button>
          </div>
        </div>
      </div>
    </div>
    <div class="flex justify-between mt-24 w-full">
      <div class="stats-card w-1/4">
        <div class="flex items-center">
          <div class="w-12 h-12 bg-blue-100 rounded-lg flex items-center justify-center">
            <i class="fas fa-list text-blue-600 text-xl"></i>
          </div>
          <div class="ml-4 flex-1">
            <p class="text-sm font-medium text-gray-500">Total Items</p>
            <p class="text-2xl font-bold text-gray-900">{{ menuItems.length }}</p>
          </div>
        </div>
      </div>
      <div class="stats-card w-1/4">
        <div class="flex items-center">
          <div class="w-12 h-12 bg-green-100 rounded-lg flex items-center justify-center">
            <i class="fas fa-check-circle text-green-600 text-xl"></i>
          </div>
          <div class="ml-4 flex-1">
            <p class="text-sm font-medium text-gray-500">Active Items</p>
            <p class="text-2xl font-bold text-gray-900">{{ activeItemsCount }}</p>
          </div>
        </div>
      </div>
      <div class="stats-card w-1/4">
        <div class="flex items-center">
          <div class="w-12 h-12 bg-gray-100 rounded-lg flex items-center justify-center">
            <i class="fas fa-pause-circle text-gray-600 text-xl"></i>
          </div>
          <div class="ml-4 flex-1">
            <p class="text-sm font-medium text-gray-500">Inactive Items</p>
            <p class="text-2xl font-bold text-gray-900">{{ inactiveItemsCount }}</p>
          </div>
        </div>
      </div>
      <div class="stats-card w-1/4">
        <div class="flex items-center">
          <div class="w-12 h-12 bg-purple-100 rounded-lg flex items-center justify-center">
            <i class="fas fa-clock text-purple-600 text-xl"></i>
          </div>
          <div class="ml-4 flex-1">
            <p class="text-sm font-medium text-gray-500">Last Updated</p>
            <p class="text-sm font-bold text-gray-900">{{ lastUpdated }}</p>
          </div>
        </div>
      </div>
    </div>
    <!-- Add Menu Modal -->
    <div v-if="showAddModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-end pr-20 z-50">
      <div class="bg-white rounded-lg p-8 w-full max-w-md max-h-[80vh] overflow-y-auto relative">
        <button @click="closeAddModal" class="absolute top-2 left-2 w-8 h-8 flex items-center justify-center text-gray-500 hover:text-gray-700 text-xl font-bold rounded-full hover:bg-gray-100">&times;</button>
        <h3 class="text-lg font-semibold text-gray-900 mb-6 text-center">Add New Menu Item</h3>
        <form @submit.prevent="addMenuItem" class="space-y-6">
          <div>
            <label for="menuName" class="block text-sm text-gray-600">Name</label>
            <input
              v-model="newMenu.name"
              id="menuName"
              type="text"
              class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
              placeholder="Enter menu name"
              required
            >
          </div>
          <div>
            <label for="menuPriority" class="block text-sm text-gray-600">Priority</label>
            <input
              v-model.number="newMenu.priority"
              id="menuPriority"
              type="number"
              class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
              placeholder="Enter priority"
              required
              @input="checkPriority"
            >
            <p v-if="priorityTaken" class="text-red-500 text-sm mt-1">Priority already taken. Please choose another.</p>
          </div>
          <div>
            <label for="menuStatus" class="block text-sm text-gray-600">Status</label>
            <select
              v-model="newMenu.status"
              id="menuStatus"
              class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
              required
            >
              <option value="" disabled>Select status</option>
              <option value="Active">Active</option>
              <option value="Inactive">Inactive</option>
            </select>
          </div>
          <div class="flex justify-end space-x-6 mt-6">
            <button
              type="button"
              @click="cancelAddMenu"
              class="px-4 py-2 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300"
            >
              Cancel
            </button>
            <button
              type="submit"
              :disabled="!isFormValid"
              class="px-6 py-3 bg-blue-600 text-black rounded-lg hover:bg-blue-700 disabled:bg-blue-300 disabled:cursor-not-allowed text-lg font-medium"
            >
              Add
            </button>
          </div>
        </form>
      </div>
    </div>
    <DeleteModal v-if="showDeleteModal" :show-delete-modal="showDeleteModal" @cancel="cancelDelete" @confirm="confirmDelete" />
  </div>
</template>

<script>
import axios from 'axios';
import DeleteModal from '../components/DeleteModal.vue';
import { mapState, mapActions } from 'vuex';

export default {
  name: 'Dashboard',
  components: {
    DeleteModal,
  },
  data() {
    return {
      showDeleteModal: false,
      deleteId: null,
      currentPage: 1,
      totalPages: 1,
      searchQuery: '',
      showAddModal: false,
      selectedStatus: '',
      editIndex: null,
      editedItem: {
        id: null,
        name: '',
        priority: null,
        status: '',
        createdDate: '',
        updatedDate: '',
      },
      newMenu: {
        name: '',
        priority: null,
        status: '',
      },
      priorityTaken: false,
      loading: false,
      error: null,
    };
  },
  computed: {
    ...mapState(['menuItems']),
    activeItemsCount() {
      return this.menuItems.filter(item => item.status === 'Active').length;
    },
    inactiveItemsCount() {
      return this.menuItems.filter(item => item.status === 'Inactive').length;
    },
    lastUpdated() {
      const dates = this.menuItems.map(item => new Date(item.updatedDate));
      const latest = new Date(Math.max.apply(null, dates));
      return latest.toLocaleDateString();
    },
    filteredMenuItems() {
      let filtered = [...this.menuItems];
      if (this.searchQuery) {
        filtered = filtered.filter(item =>
          item.name.toLowerCase().includes(this.searchQuery.toLowerCase())
        );
      }
      if (this.selectedStatus) {
        filtered = filtered.filter(item => item.status === this.selectedStatus);
      }
      filtered.sort((a, b) => a.priority - b.priority);
      return filtered;
    },
    isFormValid() {
      return this.newMenu.name.trim() && this.newMenu.priority !== null && this.newMenu.status && !this.priorityTaken;
    },
  },
  mounted() {
    this.fetchMenuItems().catch(err => {
      this.error = 'Failed to load menu items. Check console for details.';
      console.error('Error in mounted:', err);
    });
  },
  methods: {
    ...mapActions(['fetchMenuItems']),
    async updateStatus(id, newStatus) {
      this.loading = true;
      try {
        console.log(`Updating status for ID ${id} to ${newStatus}`);
        const response = await axios.put(`http://localhost:8080/api/category_menu/${id}`, { id, status: newStatus });
        console.log('Status update response:', response.data);
        const updatedItem = response.data;
        const index = this.menuItems.findIndex(item => item.id === id);
        if (index !== -1) {
          const updatedItems = [...this.menuItems];
          updatedItems[index] = { ...updatedItem, updatedDate: updatedItem.updatedDate || new Date().toLocaleDateString() };
          this.$store.commit('setMenuItems', updatedItems);
        } else {
          console.warn(`Item with ID ${id} not found in menuItems`);
        }
      } catch (err) {
        this.error = `Failed to update status: ${err.response?.data?.message || err.message}`;
        console.error('Error updating status:', err);
      } finally {
        this.loading = false;
      }
    },
    viewItem(item) {
      this.$router.push({ path: '/menu-items', query: { menuId: item.id } });
    },
    editItem(index) {
      this.editIndex = index;
      this.editedItem = JSON.parse(JSON.stringify(this.menuItems[index]));
      console.log('Editing item at index', index, ':', this.editedItem);
    },
    async saveEdit(index) {
      if (this.editIndex === index) {
        this.loading = true;
        try {
          const originalItem = this.menuItems[index];
          const updatedItem = {
            id: originalItem.id,
            name: this.editedItem.name !== originalItem.name ? this.editedItem.name : originalItem.name,
            priority: this.editedItem.priority !== originalItem.priority ? this.editedItem.priority : originalItem.priority,
            status: this.editedItem.status !== originalItem.status ? this.editedItem.status : originalItem.status,
            createdDate: originalItem.createdDate,
            updatedDate: new Date().toLocaleDateString(),
          };
          console.log('Saving edit with:', updatedItem);
          const response = await axios.put(`http://localhost:8080/api/category_menu/${originalItem.id}`, updatedItem);
          console.log('Save response:', response.data);
          const updatedData = response.data;
          const updatedItems = [...this.menuItems];
          updatedItems[index] = { ...updatedData, updatedDate: updatedData.updatedDate || new Date().toLocaleDateString() };
          this.$store.commit('setMenuItems', updatedItems);
          this.editIndex = null;
        } catch (err) {
          this.error = `Failed to save changes: ${err.response?.data?.message || err.message}`;
          console.error('Error saving edit:', err);
        } finally {
          this.loading = false;
        }
      }
    },
    cancelEdit(index) {
      this.editIndex = null;
      // Do not reset editedItem here; it will be re-initialized on next edit
      console.log('Cancelled edit for index', index);
    },
    deleteItem(id) {
      this.deleteId = id;
      this.showDeleteModal = true;
      console.log('Delete triggered for ID:', id);
    },
    async confirmDelete() {
      if (this.deleteId !== null) {
        this.loading = true;
        try {
          console.log('Confirming delete for ID:', this.deleteId);
          await axios.delete(`http://localhost:8080/api/category_menu/${this.deleteId}`);
          console.log('Delete request completed');
          const updatedItems = this.menuItems.filter(item => item.id !== this.deleteId);
          this.$store.commit('setMenuItems', updatedItems);
          this.showDeleteModal = false;
          this.deleteId = null;
        } catch (err) {
          this.error = `Failed to delete item: ${err.response?.data?.message || err.message}`;
          console.error('Error deleting item:', err);
        } finally {
          this.loading = false;
        }
      }
    },
    cancelDelete() {
      this.showDeleteModal = false;
      this.deleteId = null;
    },
    closeAddModal() {
      this.showAddModal = false;
      this.newMenu = {
        name: '',
        priority: null,
        status: '',
      };
      this.priorityTaken = false;
    },
    cancelAddMenu() {
      this.newMenu = {
        name: '',
        priority: null,
        status: '',
      };
      this.priorityTaken = false;
    },
    checkPriority() {
      const existingPriorities = this.menuItems.map(item => item.priority);
      this.priorityTaken = existingPriorities.includes(this.newMenu.priority);
    },
    async addMenuItem() {
      if (this.isFormValid) {
        this.loading = true;
        try {
          console.log('Adding new item with:', this.newMenu);
          const response = await axios.post('http://localhost:8080/api/category_menu', this.newMenu);
          console.log('Add response:', response.data);
          const newItem = response.data;
          const updatedItems = [...this.menuItems, newItem];
          this.$store.commit('setMenuItems', updatedItems);
          this.closeAddModal();
        } catch (err) {
          this.error = `Failed to add new item: ${err.response?.data?.message || err.message}`;
          console.error('Error adding item:', err);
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
button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
.stats-card {
  background: white;
  padding: 1rem;
  border-radius: 0.5rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}
</style>