<template>
  <div class="app-container">
    <header class="navbar navbar-expand-lg navbar-dark mb-4">
      <div class="container-fluid">
        <router-link class="navbar-brand brand" to="/">
          <img src="@/assets/logo.png" alt="Java Lernplattform Logo" class="brand-logo" />
          <span>Java Lernplattform</span>
        </router-link>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
          <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="navbarNav">
          <ul class="navbar-nav" v-if="isLoggedIn">
            <li class="nav-item">
              <router-link class="nav-link" to="/">Home</router-link>
            </li>
            <li class="nav-item">
              <router-link class="nav-link" to="/lessons">Lektionen</router-link>
            </li>
          </ul>
          <ul class="navbar-nav nav-bar-right">
            <li class="nav-item" v-if="!isLoggedIn">
              <router-link class="nav-link" to="/login">Login</router-link>
            </li>
            <li class="nav-item" v-if="!isLoggedIn">
              <router-link class="nav-link" to="/register">Registrieren</router-link>
            </li>

            <li class="nav-item dropdown" v-if="isLoggedIn">
              <a class="nav-link dropdown-toggle" href="#" id="userDropdown" role="button"
                 data-bs-toggle="dropdown" aria-expanded="false">
                <span class="nav-avatar" aria-label="Profilbild">
                  <img v-if="avatarPreview" :src="avatarPreview" alt="Profilbild" />
                  <span v-else class="nav-avatar-fallback">{{ initials }}</span>
                </span>
              </a>
              <ul class="dropdown-menu dropdown-menu-end" aria-labelledby="userDropdown">
                <li>
                  <router-link class="dropdown-item" to="/profile">
                    Profil
                  </router-link>
                </li>
                <li><hr class="dropdown-divider"></li>
                <li>
                  <a class="dropdown-item" href="#" @click.prevent="handleLogout">
                    Logout
                  </a>
                </li>
              </ul>
            </li>
          </ul>
        </div>
      </div>
    </header>

    <main class="container py-4">
      <GlobalEditor />
      <router-view />
    </main>

    <footer class="bg-light py-3 mt-auto">
      <div class="container text-center">
        <p class="mb-0">© {{ new Date().getFullYear() }} Java-Programmier-Lernplattform</p>
      </div>
    </footer>
  </div>
</template>

<script>
import { isAuthenticated, logout, getUserName} from '@/services/authService';
import api from '@/services/api';
import GlobalEditor from "@/components/GlobalEditor.vue";

export default {
  name: 'App',
  components: {GlobalEditor},
  data() {
    return {
      isLoggedIn: false,
      userName: '',
      avatarPreview: '',
    };
  },
  computed: {
    initials() {
      const text = (this.userName || '').trim();
      if (!text) return 'U';
      const parts = text.split(' ').filter(Boolean);
      return parts.slice(0, 2).map((part) => part[0].toUpperCase()).join('');
    }
  },
  mounted() {
    this.checkAuth();

    this.$router.afterEach(() => {
      this.checkAuth();
    });
  },
  methods: {
    checkAuth() {
      this.isLoggedIn = isAuthenticated();
      if (this.isLoggedIn) {
        this.userName = getUserName() || '';
        this.loadProfileAvatar();
      } else {
        this.name = '';
        this.avatarPreview = '';
      }
    },
    async loadProfileAvatar() {
      try {
        const response = await api.getProfileDetails();
        this.avatarPreview = response?.data?.avatarData || '';
      } catch (error) {
        this.avatarPreview = '';
      }
    },
    handleLogout() {
      logout();
      this.checkAuth();
    }
  }
};
</script>
