<template>
  <div class="lessons-list">
    <h2 class="mb-4">Java-Lektionen</h2>

    <div v-if="loading" class="text-center p-5">
      <div class="spinner-border" role="status">
        <span class="visually-hidden">Laden...</span>
      </div>
      <p class="mt-2">Lektionen werden geladen...</p>
    </div>

    <div v-else-if="lessons.length === 0" class="alert alert-info">
      Derzeit sind keine Lektionen verfügbar.
    </div>

    <div v-else class="row">
      <div class="col-md-4 mb-4" v-for="lesson in lessons" :key="lesson.id">
        <div class="card h-100">
          <div class="card-body">
            <h5 class="card-title d-flex align-items-center gap-2">
              <span>{{ lesson.title }}</span>
              <span
                v-if="finishedByLesson[lesson.id]"
                class="status-dot"
                aria-hidden="true">
                <span class="status-check"></span>
              </span>
            </h5>
            <p class="card-text">{{ lesson.description }}</p>
          </div>
          <div class="card-footer bg-transparent">
            <router-link 
              :to="{ name: 'lesson', params: { id: lesson.id } }" 
              class="btn btn-primary router-link-bootstrap">
              Zur Lektion
            </router-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue';
import api from '../services/api';
import axios from 'axios';

export default {
  name: 'LessonsListView',
  
  setup() {
    const lessons = ref([]);
    const loading = ref(true);
    const finishedByLesson = ref({});

    const isLoggedIn = computed(() => localStorage.getItem('is_logged_in') === 'true');

    const loadLessons = async () => {
      loading.value = true;
      try {
        const response = await api.getLessons();
        lessons.value = response.data;
        await loadLessonStatuses();
      } catch (error) {
        console.error('Fehler beim Laden der Lektionen:', error);
      } finally {
        loading.value = false;
      }
    };

    const loadLessonStatuses = async () => {
      if (!isLoggedIn.value || lessons.value.length === 0) {
        finishedByLesson.value = {};
        return;
      }
      const entries = await Promise.all(
        lessons.value.map(async (lesson) => {
          try {
            const response = await api.getUserLessonStatus(lesson.id);
            return [lesson.id, Boolean(response.data?.finished)];
          } catch (error) {
            return [lesson.id, false];
          }
        })
      );
      finishedByLesson.value = Object.fromEntries(entries);
    };

    // Nur für Entwickler: Import-Fehler in der Konsole anzeigen
    const logImportErrors = async () => {
      try {
        const response = await axios.get('/api/lessons/import-errors');
        if (response.data && response.data.length > 0) {
          console.error('Fehler beim Import von Lektionen:', response.data);
        }
      } catch (e) {
        // Fehler beim Laden der Fehlerliste ignorieren
      }
    };

    onMounted(() => {
      loadLessons();
      logImportErrors();
    });

    return {
      lessons,
      loading,
      finishedByLesson
    };
  }
};
</script>

