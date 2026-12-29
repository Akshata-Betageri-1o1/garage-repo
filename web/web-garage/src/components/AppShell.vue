<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const navigation = [
  { name: 'dashboard', label: 'Dashboard', path: '/parklane/' },
  { name: 'spots', label: 'Parking Spots', path: '/spots' },
  { name: 'check-in', label: 'Check-In', path: '/check-in' },
  { name: 'check-out', label: 'Check-Out', path: '/check-out' },
  { name: 'history', label: 'History', path: '/history' },
  { name: 'admin', label: 'Admin', path: '/admin' },
]
const pageTitle = computed(() => navigation.find((item) => item.name === route.name)?.label || 'Dashboard')
</script>

<template>
  <div class="app-frame">
    <header class="topbar">
      <RouterLink class="brand" to="/parklane/" aria-label="Parklane dashboard">
        <span class="brand-icon" aria-hidden="true">
          <svg viewBox="0 0 24 24" fill="none">
            <path d="M4 13.5 5.3 8a2 2 0 0 1 1.9-1.5h9.6A2 2 0 0 1 18.7 8l1.3 5.5v4H4v-4Z" />
            <path d="M5 13h14M7.5 17.5h.01M16.5 17.5h.01M7 6.5l1-2h8l1 2" />
          </svg>
        </span>
        <span class="brand-name">Parklane</span>
        <span class="brand-divider"></span>
        <span class="brand-caption">Garage Manager</span>
      </RouterLink>

      <nav class="main-nav" aria-label="Main navigation">
        <RouterLink
          v-for="item in navigation"
          :key="item.name"
          :to="item.path"
          class="nav-link"
          :class="{ 'is-active': route.name === item.name }"
        >
          {{ item.label }}
        </RouterLink>
      </nav>

      <div class="topbar-meta">
        <div class="profile-avatar" aria-label="Operator profile">OP</div>
      </div>
    </header>

    <main class="main-content">
      <div class="mobile-page-label">{{ pageTitle }}</div>
      <RouterView />
    </main>
    <footer class="app-footer">
      <span>Parklane Garage Manager</span>
    </footer>
  </div>
</template>
