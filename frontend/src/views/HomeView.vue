<template>
  <div class="home">
    <div v-if="isLoggedIn">
      <div class="jumbotron bg-light p-5 rounded mb-4">
  <div class="row align-items-center g-0">
    <div class="col-md-7">
      <h1 class="welcome-title">("Willkommen zurück, {{userName}}!");</h1>
      <p>
        <router-link to="/lessons" class="router-link-button">
          Zu den Lektionen
        </router-link>
      </p>
    </div>
    <div class="col-md-5 text-center">
      <img src="@/assets/cat_hello.png" alt="Willkommen Katze" class="welcome-hero-image" />
    </div>
  </div>
</div>

<div class="card mb-4">
        <div class="card-body">
          <h5 class="card-title mb-3">Dein Fortschritt</h5>
          <div v-if="progressLoading" class="text-muted">Lade Fortschritt...</div>
          <div v-else-if="progressError" class="text-danger">{{ progressError }}</div>
          <div v-else class="row">
            <div class="col-md-6 mb-3">
              <div class="progress-card">
                <div class="progress-value">{{ progress.finishedLessons }} von {{ progress.totalLessons }}</div>
                <div class="progress-label">Lektionen geschafft</div>
                <div class="progress mt-2 progress-theme" role="progressbar" :aria-valuenow="lessonProgressPercent" aria-valuemin="0" aria-valuemax="100">
                  <div class="progress-bar progress-theme-bar" :style="{ width: lessonProgressPercent + '%' }"></div>
                </div>
              </div>
            </div>
            <div class="col-md-6 mb-3">
              <div class="progress-card">
                <div class="progress-value">{{ progress.finishedExercises }} von {{ progress.totalExercises }}</div>
                <div class="progress-label">Übungen geschafft</div>
                <div class="progress mt-2 progress-theme" role="progressbar" :aria-valuenow="exerciseProgressPercent" aria-valuemin="0" aria-valuemax="100">
                  <div class="progress-bar progress-theme-bar" :style="{ width: exerciseProgressPercent + '%' }"></div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <div v-else>
      <div class="jumbotron home-card">
        <h1 class="display-4">Java Programmieren lernen</h1>
        <p class="lead">
          Die moderne Lernplattform für Java-Entwickler. Lerne Java mit
          interaktiven Lektionen und praktischen Programmieraufgaben.
          Teste Code direkt im Browser.
        </p>
      </div>

      <div class="row mb-4">
        <div class="col-12">
          <h2 class="text-center mb-4">Warum unsere Plattform?</h2>
        </div>
      </div>

      <div class="row">
        <div class="col-md-6 mb-4">
          <div class="card h-100 text-center">
            <div class="card-body">
              <div class="feature-icon mb-3">
                <i class="bi bi-journal-bookmark" aria-hidden="true"></i>
              </div>
              <h5 class="card-title">Strukturierte Lektionen</h5>
              <p class="card-text">Lerne Java Schritt für Schritt - vom Anfänger zum Profi.</p>
            </div>
          </div>
        </div>

        <div class="col-md-6 mb-4">
          <div class="card h-100 text-center">
            <div class="card-body">
              <div class="feature-icon mb-3">
                <i class="bi bi-code-slash" aria-hidden="true"></i>
              </div>
              <h5 class="card-title">Praktische Übungen</h5>
              <p class="card-text">Programmiere direkt im Browser mit Echtzeit-Feedback.</p>
            </div>
          </div>
        </div>
      </div>

      <!-- Call to Action -->
      <div class="text-center mt-5 mb-4">
        <h3>Bereit, Java zu lernen?</h3>
        <p class="lead">Erstelle jetzt dein kostenloses Konto und starte durch!</p>
        <router-link to="/register" class="router-link-button">
          Kostenlos registrieren
        </router-link>
      </div>
    </div>
  </div>
</template>

<script>
  import {isAuthenticated, getUserName} from '@/services/authService';
  import api from '@/services/api';

  export default {
    name: 'HomeView',
    data() {
      return {
        isLoggedIn: false,
        userName: '',
        progressLoading: false,
        progressError: '',
        progress: {
          finishedLessons: 0,
          finishedExercises: 0,
          totalLessons: 0,
          totalExercises: 0
        }
      };
    },
    computed: {
      lessonProgressPercent() {
        if (!this.progress.totalLessons) return 0;
        return Math.round((this.progress.finishedLessons / this.progress.totalLessons) * 100);
      },
      exerciseProgressPercent() {
        if (!this.progress.totalExercises) return 0;
        return Math.round((this.progress.finishedExercises / this.progress.totalExercises) * 100);
      }
    },
    mounted() {
      this.checkAuthStatus();
      if (this.isLoggedIn) {
        this.loadProgress();
        this.loadTotals();
      }
    },
    methods: {
      checkAuthStatus() {
        this.isLoggedIn = isAuthenticated();

        if (this.isLoggedIn) {
          this.userName = getUserName();
        }
      },
      async loadProgress() {
        this.progressLoading = true;
        this.progressError = '';
        try {
          const response = await api.getProfile();
          this.progress = {
            finishedLessons: response.data?.finishedLessons ?? 0,
            finishedExercises: response.data?.finishedExercises ?? 0,
            totalLessons: this.progress.totalLessons,
            totalExercises: this.progress.totalExercises
          };
        } catch (e) {
          this.progressError = 'Fortschritt konnte nicht geladen werden.';
        } finally {
          this.progressLoading = false;
        }
      },
      async loadTotals() {
        try {
          const [lessonsRes, exercisesRes] = await Promise.all([
            api.getLessons(),
            api.getExercises()
          ]);
          this.progress.totalLessons = Array.isArray(lessonsRes.data) ? lessonsRes.data.length : 0;
          this.progress.totalExercises = Array.isArray(exercisesRes.data) ? exercisesRes.data.length : 0;
        } catch (e) {
        }
      },
    }
  };
</script>

<style scoped>
.progress-card {
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 1rem;
  background: #f8fafc;
  text-align: center;
}

.progress-value {
  font-size: 2rem;
  font-weight: 700;
  color: var(--standart-dark);
  line-height: 1;
}

.progress-label {
  margin-top: 0.35rem;
  color: #6c757d;
  font-weight: 600;
  font-size: 0.9rem;
}

.progress-theme {
  height: 0.6rem;
  background: #efe7f0;
}

.progress-theme-bar {
  background: var(--standart-dark);
}

.welcome-hero-image {
  max-width: 170px;
  width: 100%;
  height: auto;
  opacity: 80%;
}

.welcome-title {
  white-space: nowrap;
}

.feature-icon i {
  font-size: 2rem;
  display: inline-block;
}
</style>
