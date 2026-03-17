<template>
  <div class="lesson-view" v-if="lesson">
    <h2>{{ lesson.title }}</h2>
    <p class="lead">{{ lesson.description }}</p>
    
    <div class="row mb-4">
      <div class="col-md-8">
        <div class="card">
          <div class="card-body">
            <div v-if="lesson.sections && lesson.sections.length">
              <div v-for="(section, sIdx) in lesson.sections" :key="sIdx" :class="[section.type === 'learning-goals' ? 'learning-goals-section mb-5' : 'section-spacing']">
                <h4 class="mt-4">{{ section.title }}</h4>
                <div v-if="section.content && section.content.format === 'markdown'" v-html="renderMarkdown(section.content.value)"></div>
                <div v-else>{{ section.content ? section.content.value : '' }}</div>
              </div>
            </div>

            <div class="mt-4 pt-3 border-top">
              <div v-if="isLoggedIn" class="d-flex align-items-center gap-2">
                <button
                  class="btn"
                  :class="lessonFinished ? 'btn-outline-secondary' : 'btn-success'"
                  :disabled="finishedLoading"
                  @click="toggleLessonFinished">
                  {{ lessonFinished ? 'Als unerledigt markieren' : 'Als erledigt markieren' }}
                </button>
                <span v-if="lessonFinished" class="text-success">Erledigt</span>
              </div>
              <div v-else class="text-muted">
                Zum Markieren bitte einloggen.
              </div>
              <div v-if="finishedError" class="text-danger mt-2">
                {{ finishedError }}
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="col-md-4">
        <div class="card mb-3">
          <div class="card-header">
            <h5 class="mb-0">Quizze</h5>
          </div>
          <ul class="list-group list-group-flush">
            <li v-for="quiz in quizzes" :key="quiz.id" class="list-group-item">
              <router-link :to="{ name: 'quiz', params: { id: quiz.id } }">
                {{ quiz.title }}
              </router-link>
            </li>
            <li v-if="quizzes.length === 0" class="list-group-item text-muted">
              Keine Quizze verfügbar
            </li>
          </ul>
        </div>
        
        
        
        <div class="card">
          <div class="card-header">
            <h5 class="mb-0">Übungen</h5>
          </div>
          <ul class="list-group list-group-flush">
            <li v-for="exercise in exercises" :key="exercise.Id || exercise.id" class="list-group-item">
                 <router-link class="list-link" :to="{ name: 'exercise', params: { lessonId: lesson.id, id: exercise.Id || exercise.id } }">
                   {{ exercise.title }}
                 </router-link>
                 <span
                   v-if="finishedExercises[exercise.Id || exercise.id]"
                   class="status-dot ms-2"
                   aria-hidden="true">
                   <span class="status-check"></span>
                 </span>
               </li>
               <li v-if="exercises.length === 0" class="list-group-item text-muted">
                 Keine Übungen verfügbar
               </li>
          </ul>
        </div>
      </div>
    </div>
  </div>
  
  <div v-else class="text-center p-5">
    <div class="spinner-border" role="status">
      <span class="visually-hidden">Laden...</span>
    </div>
    <p class="mt-2">Lektion wird geladen...</p>
  </div>
</template>


<script>
import { ref, onMounted, watch, computed } from 'vue';
import { useRoute } from 'vue-router';
import api from '../services/api';
import { marked } from 'marked'; // Für Markdown-Rendering
import Prism from 'prismjs';  //damit codeblöcke in Markdown farbig dargestellt werden
import 'prismjs/themes/prism.css';
import 'prismjs/components/prism-java';

export default {
  name: 'LessonView',
  setup() {
    const lesson = ref(null);
    const quizzes = ref([]);
    const exercises = ref([]);
    const finishedExercises = ref({});
    const lessonFinished = ref(false);
    const finishedLoading = ref(false);
    const finishedError = ref('');
    const route = useRoute();

    // Lektion laden
    const loadLesson = async () => {
      try {
        const response = await api.getLesson(route.params.id);
        lesson.value = response.data;
      } catch (error) {
        console.error('Fehler beim Laden der Lektion:', error);
      }
    };

    const isLoggedIn = computed(() => localStorage.getItem('is_logged_in') === 'true');

    const loadExerciseStatuses = async () => {
      if (!isLoggedIn.value || exercises.value.length === 0) {
        finishedExercises.value = {};
        return;
      }
      const entries = await Promise.all(
        exercises.value.map(async (exercise) => {
          const id = exercise.Id || exercise.id;
          try {
            const response = await api.getUserExerciseStatus(id);
            return [id, Boolean(response.data?.finished)];
          } catch (error) {
            return [id, false];
          }
        })
      );
      finishedExercises.value = Object.fromEntries(entries);
    };

    const loadLessonStatus = async () => {
      finishedError.value = '';
      if (!isLoggedIn.value) {
        lessonFinished.value = false;
        return;
      }
      try {
        finishedLoading.value = true;
        const response = await api.getUserLessonStatus(route.params.id);
        lessonFinished.value = Boolean(response.data?.finished);
      } catch (error) {
        finishedError.value = 'Status konnte nicht geladen werden.';
        console.error('Fehler beim Laden des Status:', error);
      } finally {
        finishedLoading.value = false;
      }
    };

    const toggleLessonFinished = async () => {
      finishedError.value = '';
      if (!isLoggedIn.value) {
        finishedError.value = 'Bitte zuerst einloggen.';
        return;
      }
      const next = !lessonFinished.value;
      try {
        finishedLoading.value = true;
        await api.setUserLessonStatus(route.params.id, next);
        lessonFinished.value = next;
      } catch (error) {
        finishedError.value = 'Speichern fehlgeschlagen.';
        console.error('Fehler beim Speichern des Status:', error);
      } finally {
        finishedLoading.value = false;
      }
    };

     // Übungen für die aktuelle Lektion laden
    const loadExercises = async () => {
      try {
        const response = await api.getExercisesByLesson(route.params.id);
        exercises.value = response.data;
        if (exercises.value.length === 0) {
          console.warn('Keine Übungen gefunden für lessonId:', route.params.id);
        }
        await loadExerciseStatuses();
      } catch (error) {
        console.error('Fehler beim Laden der Übungen:', error);
      } finally {
      }
    };

    onMounted(() => {
      loadLesson();
      loadExercises();
      loadLessonStatus();
    });
    watch(() => route.params.id, () => {
      loadLesson();
      loadExercises();
      loadLessonStatus();
    });

    function renderMarkdown(md) {
      const html = marked(md || '');
      setTimeout(() => Prism.highlightAll(), 0);
      return html;
    }

    return {
      lesson,
      quizzes,
      exercises,
      finishedExercises,
      isLoggedIn,
      lessonFinished,
      finishedLoading,
      finishedError,
      toggleLessonFinished,
      renderMarkdown
    };
  }
};
</script>

<style scoped>
.learning-goals-section {
  background: #ecf2f7;
  border-left: 5px solid #007bff;
  padding: 0 1.5rem 0 ;
  margin-bottom: 3rem !important;
}

.section-spacing {
  margin-bottom: 3rem;
}

</style>


