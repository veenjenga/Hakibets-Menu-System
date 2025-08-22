<template>
  <aside class="sidebar">
    <nav class="p-4 space-y-2">
      <div class="bg-blue-600 rounded-lg">
        <router-link to="/dashboard" class="flex items-center space-x-3 px-4 py-3 text-white cursor-pointer">
          <i class="fas fa-tachometer-alt"></i>
          <span>Dashboard</span>
        </router-link>
      </div>
      <router-link to="/games" class="flex items-center space-x-3 px-4 py-3 text-gray-300 hover:text-white hover:bg-slate-700 rounded-lg transition-colors cursor-pointer">
        <i class="fas fa-gamepad"></i>
        <span>Games</span>
      </router-link>
      <router-link to="/profile" class="flex items-center space-x-3 px-4 py-3 text-gray-300 hover:text-white hover:bg-slate-700 rounded-lg transition-colors cursor-pointer">
        <i class="fas fa-user"></i>
        <span>Profile</span>
      </router-link>
      <router-link to="/settings" class="flex items-center space-x-3 px-4 py-3 text-gray-300 hover:text-white hover:bg-slate-700 rounded-lg transition-colors cursor-pointer">
        <i class="fas fa-cog"></i>
        <span>Settings</span>
      </router-link>
    </nav>
  </aside>
</template>

<script>
export default {
  name: 'Sidebar',
}
</script>