<template>
  <div class="exercise-view" v-if="exercise">
    <div class="d-flex align-items-center gap-2 flex-wrap">
      <h2 class="mb-0">{{ exercise.title }}</h2>
      <span
        v-if="exerciseFinished"
        class="exercise-finished-badge">
        <span class="status-dot" aria-hidden="true">
          <span class="status-check"></span>
        </span>
        Geschafft
      </span>
    </div>
    <p class="lead"></p>

    <div class="row mb-4">
      <div class="col-md-12">
        <div class="card">
          <div class="card-header">
            <h5 class="mb-0">Aufgabe</h5>
          </div>
          <div class="card-body">{{ exercise.description }}
            <div v-html="formattedInstructions"></div>
          </div>
        </div>
      </div>
    </div>

    <div class="row mb-3">
      <div class="col-md-8">
        <ExerciseEditor
          v-model:code="userCode"
          :fileName="templateClassName"
          :templateCode="exercise.templateklasse" />
      </div>
      <div class="col-md-4">
         <Hints :hints="exercise.hints" />

    <div class="exercise-actions mb-3">
      <div class="exercise-actions-row">
        <button
          class="btn btn-primary router-link-bootstrap"
          @click="runCode">
          Code ausführen <i class="bi bi-play-fill btn-icon-right" aria-hidden="true"></i>
        </button>
        <button
          class="btn btn-outline-secondary"
          @click="resetCode">
          Zurücksetzen <i class="bi bi-arrow-counterclockwise btn-icon-right" aria-hidden="true"></i>
        </button>
      </div>
      <div v-if="exerciseCompleted" class="exercise-actions-row">
        <button
          class="btn btn-outline-info info-button-bootstrap"
          @click="toggleSolution">
          <span>{{ showSolution ? 'Lösung verbergen' : 'Musterlösung anzeigen' }}</span>
          <i class="bi bi-lightbulb btn-icon-right" aria-hidden="true"></i>
        </button>
        <button
          v-if="exerciseCompleted && nextExerciseId"
          class="btn router-link-bootstrap next-button"
          @click="goToNextExercise">
          Nächste Aufgabe <i class="bi bi-arrow-right btn-icon-right" aria-hidden="true"></i>
        </button>
        <button
          v-else-if="exerciseCompleted && nextLessonId"
          class="btn router-link-bootstrap next-button"
          @click="goToNextLesson">
          Nächste Lektion <i class="bi bi-arrow-right btn-icon-right" aria-hidden="true"></i>
        </button>
      </div>
    </div>

        <TestResults :results="testResults" />
      </div>
    </div>

    <div v-if="showSolution && solutionCode" class="row mb-4">
      <div class="col-md-12">
        <div class="card">
          <div class="card-header solution-header text-white">
            <h5 class="mb-0">Musterlösung</h5>
          </div>
          <div class="card-body">
            <ul class="nav nav-tabs" v-if="Object.keys(solutionCode).length > 1">
              <li class="nav-item" v-for="(_, fileName) in solutionCode" :key="fileName">
                <button
                    class="nav-link"
                    :class="{ active: activeSolutionTab === fileName }"
                    @click="activeSolutionTab = fileName">
                  {{ fileName }}
                </button>
              </li>
            </ul>

            <pre class="bg-light p-3 mt-3"><code>{{ activeSolutionCode }}</code></pre>
          </div>
        </div>
      </div>
    </div>
  </div>

  <div v-else class="text-center p-5">
    <div class="spinner-border" role="status">
      <span class="visually-hidden">Laden...</span>
    </div>
    <p class="mt-2">Übung wird geladen...</p>
  </div>
</template>

<script>
import { ref, computed, onMounted, watch } from 'vue';
import { useRouter } from 'vue-router';
import { marked } from 'marked';
import ExerciseEditor from '../components/ExerciseEditor.vue';
import TestResults from '../components/TestResults.vue';
import Hints from '../components/Hints.vue';
import api from '../services/api';

export default {
  name: 'ExerciseView',
  components: {
    ExerciseEditor,
    TestResults,
    Hints
  },

  props: {
    id: {
      type: [String, Number],
      required: true
    },
    lessonId: {
      type: [String, Number],
      required: true
    }
  },

  setup(props) {
    const router = useRouter();
    const exercise = ref(null);
    const lessonExercises = ref([]);
    const lessons = ref([]);
    const userCode = ref({});
    const scannerInput = ref('');
    const testResults = ref(null);
    const showSolution = ref(false);
    const solutionCode = ref(null);
    const activeSolutionTab = ref('');
    const templateClassName = ref('Main');
    const isLoggedIn = computed(() => localStorage.getItem('is_logged_in') === 'true');
    const exerciseFinished = ref(false);
    const exerciseCompleted = computed(() => {
      return Boolean(testResults.value?.success) || exerciseFinished.value;
    });

    const formattedInstructions = computed(() => {
      if (!exercise.value || !exercise.value.instructions) return '';
      return marked(exercise.value.instructions);
    });

    const activeSolutionCode = computed(() => {
      if (!solutionCode.value || !activeSolutionTab.value) return '';
      return solutionCode.value[activeSolutionTab.value] || '';
    });

    const nextExerciseId = computed(() => {
      if (!exercise.value || lessonExercises.value.length === 0) return null;
      const currentId = Number(exercise.value.id ?? exercise.value.Id ?? props.id);
      const index = lessonExercises.value.findIndex((item) => {
        const itemId = Number(item.id ?? item.Id);
        return itemId === currentId;
      });
      if (index < 0 || index + 1 >= lessonExercises.value.length) return null;
      const next = lessonExercises.value[index + 1];
      return next?.id ?? next?.Id ?? null;
    });

    const nextLessonId = computed(() => {
      if (!props.lessonId || lessons.value.length === 0) return null;
      const currentId = Number(props.lessonId);
      const index = lessons.value.findIndex((item) => Number(item.id ?? item.Id) === currentId);
      if (index < 0 || index + 1 >= lessons.value.length) return null;
      const next = lessons.value[index + 1];
      return next?.id ?? next?.Id ?? null;
    });

    const resolveClassName = (source) => {
      if (!source) return '';
      const match = source.match(/\bclass\s+([A-Za-z_][A-Za-z0-9_]*)/);
      return match ? match[1] : '';
    };

    const applyTemplateCode = () => {
      const template = exercise.value?.templateklasse || '';
      const className = resolveClassName(template) || 'Main';
      templateClassName.value = className;
      userCode.value = { [className]: template || '' };
    };

    const loadUserExerciseState = async () => {
      if (!isLoggedIn.value) return;
      try {
        const response = await api.getUserExerciseStatus(props.id);
        const finished = Boolean(response.data?.finished);
        const answerCode = response.data?.answerCode || {};
        exerciseFinished.value = finished;
        if (finished && answerCode && Object.keys(answerCode).length > 0) {
          const firstKey = Object.keys(answerCode)[0];
          templateClassName.value = firstKey;
          userCode.value = answerCode;
        }
      } catch (error) {
        console.error('Fehler beim Laden des Exercise-Status:', error);
      }
    };

    const loadExercise = async () => {
      try {
        const response = await api.getExercise(props.id);
        exercise.value = response.data;
        const responseLessonId = Number(exercise.value?.lessonId);
        if (responseLessonId && responseLessonId !== Number(props.lessonId)) {
          router.replace({
            name: 'exercise',
            params: { lessonId: responseLessonId, id: exercise.value.id ?? props.id }
          });
          return;
        }
        applyTemplateCode();
        await loadUserExerciseState();
      } catch (error) {
        console.error('Fehler beim Laden der Übung:', error);
      }
    };

    const loadLessonExercises = async () => {
      if (!props.lessonId) return;
      try {
        const response = await api.getExercisesByLesson(props.lessonId);
        lessonExercises.value = Array.isArray(response.data) ? response.data : [];
      } catch (error) {
        console.error('Fehler beim Laden der Übungen:', error);
      }
    };

    const loadLessons = async () => {
      try {
        const response = await api.getLessons();
        lessons.value = Array.isArray(response.data) ? response.data : [];
      } catch (error) {
        console.error('Fehler beim Laden der Lektionen:', error);
      }
    };

    const goToNextExercise = () => {
      if (!nextExerciseId.value) return;
      router.push({
        name: 'exercise',
        params: { lessonId: props.lessonId, id: nextExerciseId.value }
      });
    };

    const goToNextLesson = () => {
      if (!nextLessonId.value) return;
      router.push({
        name: 'lesson',
        params: { id: nextLessonId.value }
      });
    };

    const runCode = async () => {
      try {
        const response = await api.testCode(props.id, userCode.value, scannerInput.value);
        testResults.value = response.data;
      } catch (error) {
        console.error('Fehler beim Ausführen des Codes:', error);
        testResults.value = {
          success: false,
          stderr: 'Ein Fehler ist aufgetreten: ' + (error.message || 'Unbekannter Fehler')
        };
      }
    };

    const resetCode = () => {
      if (exercise.value) {
        applyTemplateCode();
      }
      testResults.value = null;
    };

    const toggleSolution = async () => {
      showSolution.value = !showSolution.value;

      if (showSolution.value && !solutionCode.value) {
        const localSolution = exercise.value?.solutionklasse;
        if (localSolution) {
          const className = resolveClassName(localSolution) || 'Solution';
          const fileName = `${className}.java`;
          solutionCode.value = { [fileName]: localSolution };
          activeSolutionTab.value = fileName;
          return;
        }

        try {
          const response = await api.getExerciseSolution(props.id);
          solutionCode.value = response.data;

          if (Object.keys(response.data).length > 0) {
            activeSolutionTab.value = Object.keys(response.data)[0];
          }
        } catch (error) {
          console.error('Fehler beim Laden der Lösung:', error);
        }
      }
    };

    onMounted(() => {
      loadExercise();
      loadLessonExercises();
      loadLessons();
    });

    watch(() => [props.id, props.lessonId], () => {
      loadExercise();
      loadLessonExercises();
      loadLessons();
      testResults.value = null;
      showSolution.value = false;
      solutionCode.value = null;
    });

    return {
      exercise,
      userCode,
      scannerInput,
      testResults,
      showSolution,
      solutionCode,
      activeSolutionTab,
      templateClassName,
      nextExerciseId,
      nextLessonId,
      isLoggedIn,
      exerciseFinished,
      exerciseCompleted,
      formattedInstructions,
      activeSolutionCode,
      runCode,
      resetCode,
      toggleSolution,
      goToNextExercise,
      goToNextLesson
    };
  }
};
</script>

<style scoped>
.solution-header {
  background: var(--standart-dark);
  color: #fff;
}

.next-button {
  color: #fff !important;
}

.exercise-actions {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
  margin-top: 0.5rem;
}

.exercise-actions-row {
  display: flex;
  flex-wrap: wrap;
  gap: 0.6rem;
}

.exercise-actions-row .btn {
  flex: 1 1 180px;
  min-height: 42px;
  font-weight: 600;
}

.exercise-actions-row .btn:disabled {
  opacity: 0.65;
}

.btn-icon-right {
  margin-left: 0.5rem;
  font-size: 1rem;
}

.exercise-actions-row .btn-outline-secondary,
.exercise-actions-row .btn-outline-info {
  background-color: var(--standart-dark) !important;
  border-color: var(--standart-dark) !important;
  color: #ffffff !important;
}

.exercise-actions-row .btn-outline-secondary:hover,
.exercise-actions-row .btn-outline-info:hover {
  background-color: var(--standart-dark-hover) !important;
  border-color: var(--standart-dark-hover) !important;
}

.exercise-actions-row .next-button {
  box-shadow: 0 10px 20px rgba(15, 53, 84, 0.18);
}

.exercise-finished-badge {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.35rem 0.75rem;
  border-radius: 999px;
  background: #e9f7ef;
  border: 1px solid #198754;
  color: #198754;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.03em;
  font-size: 0.75rem;
}

</style>
