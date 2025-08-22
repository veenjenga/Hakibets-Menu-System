<template>
  <div class="min-h-screen flex" style="margin: 0;">
    <div v-if="loading" class="flex items-center justify-center w-full h-screen">
      <p class="text-lg text-gray-600">Loading...</p>
    </div>
    <div v-else-if="error" class="flex items-center justify-center w-full h-screen">
      <p class="text-red-500 text-lg">{{ error }}</p>
    </div>
    <div v-else class="ml-64 flex-1 p-0">
      <div class="flex items-center justify-between mb-8 px-4">
        <div class="flex items-center space-x-4">
          <i class="fas fa-arrow-left text-gray-500 cursor-pointer" @click="$router.push('/dashboard')"></i>
          <span class="text-sm text-gray-600">Back to Dashboard</span>
        </div>
        <div class="flex items-center space-x-4">
          <div class="relative">
            <input
              type="text"
              v-model="searchQuery"
              placeholder="Search menu items..."
              class="bg-white border border-gray-300 px-4 py-2 pr-10 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            >
          </div>
          <button @click="showAddModal = true" class="bg-blue-600 hover:bg-blue-700 text-black px-4 py-2 rounded-lg text-sm font-medium whitespace-nowrap cursor-pointer">
            <i class="fas fa-plus mr-2"></i>Add New Item
          </button>
        </div>
      </div>
      <div class="mt-6 px-4">
        <div class="bg-white rounded-xl shadow-lg border border-gray-100 w-full max-w-full">
          <table class="w-full">
            <thead class="bg-gray-50 border-b border-gray-200">
              <tr>
                <th class="px-6 py-4 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Name</th>
                <th class="px-6 py-4 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Priority</th>
                <th class="px-6 py-4 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Status</th>
                <th class="px-6 py-4 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Icon</th>
                <th class="px-6 py-4 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Route</th>
                <th class="px-6 py-4 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Created Date</th>
                <th class="px-6 py-4 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Updated Date</th>
                <th class="px-6 py-4 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Actions</th>
              </tr>
            </thead>
            <tbody class="bg-white divide-y divide-gray-200">
              <tr v-if="filteredItems.length === 0" class="text-center">
                <td colspan="8" class="px-6 py-4 text-sm text-gray-500">No menu items found.</td>
              </tr>
              <tr v-for="(item, index) in filteredItems" :key="item.id" class="hover:bg-gray-50 transition-colors">
                <td v-if="editIndex !== index" class="px-6 py-4 whitespace-nowrap">
                  <div class="text-sm font-medium text-gray-900">{{ item.name }}</div>
                </td>
                <td v-if="editIndex === index" class="px-6 py-4 whitespace-nowrap">
                  <input
                    v-model="editedItem.name"
                    class="w-full px-2 py-1 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                    @keypress.enter="saveEdit(index)"
                  >
                </td>
                <td v-if="editIndex !== index" class="px-6 py-4 whitespace-nowrap">
                  <div class="text-sm text-gray-900">{{ item.priority }}</div>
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
                <td v-if="editIndex !== index" class="px-6 py-4 whitespace-nowrap">
                  <div class="w-10 h-10 bg-blue-100 rounded flex items-center justify-center">
                    <img :src="item.icon" alt="Icon" class="w-10 h-10 object-cover object-top">
                  </div>
                </td>
                <td v-if="editIndex === index" class="px-6 py-4 whitespace-nowrap">
                  <input
                    v-model="editedItem.icon"
                    class="w-full px-2 py-1 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                    @keypress.enter="saveEdit(index)"
                  >
                </td>
                <td v-if="editIndex !== index" class="px-6 py-4 whitespace-nowrap">
                  <div class="text-sm font-mono text-gray-700">{{ item.route }}</div>
                </td>
                <td v-if="editIndex === index" class="px-6 py-4 whitespace-nowrap">
                  <input
                    v-model="editedItem.route"
                    class="w-full px-2 py-1 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                    @keypress.enter="saveEdit(index)"
                  >
                </td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ item.createdDate }}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ item.updatedDate }}</td>
                <td v-if="editIndex !== index" class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                  <div class="flex space-x-3">
                    <button @click="editItem(index)" class="flex items-center space-x-2 text-blue-600 hover:text-blue-900 cursor-pointer px-3 py-1 rounded-lg border border-blue-200 hover:bg-blue-50">
                      <i class="fas fa-edit"></i>
                      <span>Edit</span>
                    </button>
                    <button @click="confirmDelete(item)" class="flex items-center space-x-2 text-red-600 hover:text-red-900 cursor-pointer px-3 py-1 rounded-lg border border-red-200 hover:bg-red-50">
                      <i class="fas fa-trash"></i>
                      <span>Delete</span>
                    </button>
                  </div>
                </td>
                <td v-if="editIndex === index" class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                  <div class="flex space-x-3">
                    <button @click="saveEdit(index)" class="flex items-center space-x-2 text-green-600 hover:text-green-900 cursor-pointer px-3 py-1 rounded-lg border border-green-200 hover:bg-green-50">
                      <i class="fas fa-save"></i>
                      <span>Save</span>
                    </button>
                    <button @click="cancelEdit(index)" class="flex items-center space-x-2 text-gray-600 hover:text-gray-900 cursor-pointer px-3 py-1 rounded-lg border border-gray-200 hover:bg-gray-50">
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
    <div v-if="showDeleteModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
      <div class="bg-white rounded-xl p-8 max-w-md w-full mx-4 shadow-2xl">
        <div class="text-center">
          <div class="w-16 h-16 bg-red-100 rounded-full flex items-center justify-center mx-auto mb-4">
            <i class="fas fa-exclamation-triangle text-red-600 text-2xl"></i>
          </div>
          <h3 class="text-xl font-semibold text-gray-900 mb-2">Confirm Delete</h3>
          <p class="text-gray-600 mb-8">Are you sure you want to delete this menu item? This action cannot be undone.</p>
          <div class="flex justify-center space-x-4">
            <button @click="showDeleteModal = false" class="px-6 py-2 text-gray-600 border border-gray-300 rounded-lg hover:bg-gray-50 cursor-pointer whitespace-nowrap">
              Cancel
            </button>
            <button @click="deleteItem" class="px-6 py-2 bg-red-600 text-white rounded-lg hover:bg-red-700 cursor-pointer whitespace-nowrap">
              Delete
            </button>
          </div>
        </div>
      </div>
    </div>
    <div v-if="showAddModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
      <div class="bg-white rounded-lg p-8 w-full max-w-md h-[80vh] mx-auto my-auto relative overflow-y-auto">
        <button @click="closeAddModal" class="absolute top-2 left-2 text-gray-500 hover:text-gray-700 text-2xl">&times;</button>
        <h3 class="text-lg font-semibold text-gray-900 mb-6 text-center">Add New Menu Item</h3>
        <form @submit.prevent="addMenuItem" class="space-y-6">
          <div>
            <label for="menuName" class="block text-sm text-gray-600">Name</label>
            <input
              v-model="newItem.name"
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
              v-model.number="newItem.priority"
              id="menuPriority"
              type="number"
              class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
              placeholder="Enter priority"
              required
              @input="checkPriority"
            >
            <p v-if="priorityTaken" class="text-red-500 text-sm mt-1">Priority already taken for this menu. Please choose another.</p>
          </div>
          <div>
            <label for="menuIcon" class="block text-sm text-gray-600">Icon URL</label>
            <input
              v-model="newItem.icon"
              id="menuIcon"
              type="text"
              class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
              placeholder="Enter icon URL"
              required
            >
          </div>
          <div>
            <label for="menuRoute" class="block text-sm text-gray-600">Route URL</label>
            <input
              v-model="newItem.route"
              id="menuRoute"
              type="text"
              class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
              placeholder="Enter route URL"
              required
            >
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
  </div>
</template>

<script>
import axios from 'axios';
import { mapState, mapMutations } from 'vuex';

export default {
  props: {
    menuId: {
      type: [String, Number],
      default: null,
    },
  },
  data() {
    return {
      showDeleteModal: false,
      itemToDelete: null,
      searchQuery: '',
      showAddModal: false,
      editIndex: null,
      editedItem: {
        id: null,
        name: '',
        priority: null,
        status: '',
        icon: '',
        route: '',
        createdDate: '',
        updatedDate: '',
      },
      newItem: {
        name: '',
        priority: null,
        status: 'Active',
        icon: '',
        route: '',
      },
      priorityTaken: false,
      loading: false,
      error: null,
      subMenuItems: [],
    };
  },
  computed: {
    ...mapState(['menuItems']),
    filteredItems() {
      const categoryId = this.menuId ? parseInt(this.menuId) : null;
      let filtered = this.subMenuItems.filter(item =>
        (categoryId === null || item.category_menu_id === categoryId) &&
        item.name.toLowerCase().includes(this.searchQuery.toLowerCase())
      );
      filtered.sort((a, b) => a.priority - b.priority);
      return filtered;
    },
    isFormValid() {
      return this.newItem.name.trim() && this.newItem.priority !== null && this.newItem.icon.trim() && this.newItem.route.trim();
    },
  },
  mounted() {
    this.fetchMenuItems().catch(err => {
      this.error = 'Failed to load menu items. Check console for details.';
      console.error('Error in mounted:', err);
    });
  },
  methods: {
    ...mapMutations(['setSubMenuItems']),
    async fetchMenuItems() {
      this.loading = true;
      this.error = null;
      try {
        console.log('Fetching menu items from http://localhost:8080/api/menu_items');
        const response = await axios.get('http://localhost:8080/api/menu_items', {
          headers: { 'Content-Type': 'application/json' },
          timeout: 5000,
        });
        console.log('Fetch response:', response.data);
        this.subMenuItems = response.data;
        this.setSubMenuItems(response.data);
      } catch (err) {
        this.error = `Failed to fetch menu items: ${err.response?.statusText || err.message}`;
        console.error('Error fetching menu items:', err.response ? err.response.status : err.message, err.config.url);
        this.subMenuItems = [];
      } finally {
        this.loading = false;
      }
    },
    async updateStatus(id, newStatus) {
      this.loading = true;
      try {
        console.log(`Updating status for ID ${id} to ${newStatus}`);
        const response = await axios.put(`http://localhost:8080/api/menu_items/${id}`, { id, status: newStatus });
        console.log('Status update response:', response.data);
        const updatedItem = response.data;
        const index = this.subMenuItems.findIndex(item => item.id === id);
        if (index !== -1) {
          const updatedItems = [...this.subMenuItems];
          updatedItems[index] = { ...updatedItem, updatedDate: updatedItem.updatedDate || new Date().toLocaleDateString() };
          this.subMenuItems = updatedItems;
          this.setSubMenuItems(updatedItems);
        } else {
          console.warn(`Item with ID ${id} not found in subMenuItems`);
        }
      } catch (err) {
        this.error = `Failed to update status: ${err.response?.data?.message || err.message}`;
        console.error('Error updating status:', err);
      } finally {
        this.loading = false;
      }
    },
    editItem(index) {
      this.editIndex = index;
      this.editedItem = JSON.parse(JSON.stringify(this.subMenuItems[index]));
      console.log('Editing item at index', index, ':', this.editedItem);
    },
    async saveEdit(index) {
      if (this.editIndex === index) {
        this.loading = true;
        try {
          const originalItem = this.subMenuItems[index];
          const updatedItem = {
            id: originalItem.id,
            name: this.editedItem.name !== originalItem.name ? this.editedItem.name : originalItem.name,
            priority: this.editedItem.priority !== originalItem.priority ? this.editedItem.priority : originalItem.priority,
            status: this.editedItem.status !== originalItem.status ? this.editedItem.status : originalItem.status,
            icon: this.editedItem.icon !== originalItem.icon ? this.editedItem.icon : originalItem.icon,
            route: this.editedItem.route !== originalItem.route ? this.editedItem.route : originalItem.route,
            createdDate: originalItem.createdDate,
            updatedDate: new Date().toLocaleDateString(),
          };
          console.log('Saving edit with:', updatedItem);
          const response = await axios.put(`http://localhost:8080/api/menu_items/${originalItem.id}`, updatedItem);
          console.log('Save response:', response.data);
          const updatedData = response.data;
          const updatedItems = [...this.subMenuItems];
          updatedItems[index] = { ...updatedData, updatedDate: updatedData.updatedDate || new Date().toLocaleDateString() };
          this.subMenuItems = updatedItems;
          this.setSubMenuItems(updatedItems);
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
    confirmDelete(item) {
      this.itemToDelete = item;
      this.showDeleteModal = true;
      console.log('Delete triggered for:', item);
    },
    async deleteItem() {
      if (this.itemToDelete) {
        this.loading = true;
        try {
          console.log('Deleting item with ID:', this.itemToDelete.id);
          await axios.delete(`http://localhost:8080/api/menu_items/${this.itemToDelete.id}`);
          console.log('Delete successful');
          const updatedItems = this.subMenuItems.filter(item => item.id !== this.itemToDelete.id);
          this.subMenuItems = updatedItems;
          this.setSubMenuItems(updatedItems);
          this.showDeleteModal = false;
          this.itemToDelete = null;
        } catch (err) {
          this.error = `Failed to delete item: ${err.response?.data?.message || err.message}`;
          console.error('Error deleting item:', err);
        } finally {
          this.loading = false;
        }
      }
    },
    closeAddModal() {
      this.showAddModal = false;
      this.newItem = {
        name: '',
        priority: null,
        status: 'Active',
        icon: '',
        route: '',
      };
      this.priorityTaken = false;
    },
    cancelAddMenu() {
      this.newItem = {
        name: '',
        priority: null,
        status: 'Active',
        icon: '',
        route: '',
      };
      this.priorityTaken = false;
    },
    checkPriority() {
      const categoryId = this.menuId ? parseInt(this.menuId) : null;
      if (categoryId) {
        const sameMenuItems = this.subMenuItems.filter(item => item.category_menu_id === categoryId);
        const existingPriorities = sameMenuItems.map(item => item.priority);
        this.priorityTaken = existingPriorities.includes(this.newItem.priority);
      } else {
        this.priorityTaken = false;
      }
    },
    async addMenuItem() {
      if (this.isFormValid) {
        this.loading = true;
        try {
          const payload = {
            ...this.newItem,
            category_menu_id: this.menuId ? parseInt(this.menuId) : null,
          };
          console.log('Adding new item with:', payload);
          const response = await axios.post('http://localhost:8080/api/menu_items', payload);
          console.log('Add response:', response.data);
          const newItem = response.data;
          this.subMenuItems = [...this.subMenuItems, newItem];
          this.setSubMenuItems(this.subMenuItems);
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