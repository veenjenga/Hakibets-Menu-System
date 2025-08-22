<template>
  <div v-if="showAddGameModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
    <div class="bg-white rounded-xl p-6 max-w-md w-full mx-4">
      <h3 class="text-lg font-semibold text-gray-900 mb-4">Add New Game</h3>
      <input v-model="newGameData.name" placeholder="Name" class="w-full mb-2 p-2 border rounded">
      <input v-model.number="newGameData.priority" type="number" placeholder="Priority" class="w-full mb-2 p-2 border rounded">
      <select v-model="newGameData.status" class="w-full mb-2 p-2 border rounded">
        <option value="Active">Active</option>
        <option value="Inactive">Inactive</option>
      </select>
      <input v-model="newGameData.icon" placeholder="Icon URL" class="w-full mb-2 p-2 border rounded">
      <input v-model="newGameData.route" placeholder="Route" class="w-full mb-2 p-2 border rounded">
      <div class="flex justify-end space-x-3 mt-4">
        <button @click="$emit('cancel')" class="px-4 py-2 bg-gray-200 rounded">Cancel</button>
        <button @click="$emit('confirm')" class="px-4 py-2 bg-blue-600 text-white rounded">Add</button>
      </div>
    </div>
  </div>
</template>
<script>
export default {
  props: ['showAddGameModal'],
  emits: ['cancel', 'confirm'],
};
</script>