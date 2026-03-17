<template>
  <div class="quiz-view" v-if="quiz">
    <h2>{{ quiz.title }}</h2>
    <p class="lead">{{ quiz.description }}</p>

    <div class="card mb-4">
      <div class="card-header">
        <h5 class="mb-0">Frage</h5>
      </div>
      <div class="card-body">
        <p class="card-text">{{ quiz.question }}</p>

        <form @submit.prevent="submitAnswer">
          <div class="list-group mb-3">
            <label
                v-for="(option, index) in quiz.options"
                :key="index"
                class="list-group-item list-group-item-action"
                :class="{
                'active': selectedAnswer === index,
                'list-group-item-success': showFeedback && index === quiz.correctOptionIndex,
                'list-group-item-danger': showFeedback && selectedAnswer === index && selectedAnswer !== quiz.correctOptionIndex
              }">
              <input
                  type="radio"
                  :name="'quizOption'"
                  :value="index"
                  v-model="selectedAnswer"
                  :disabled="showFeedback"
                  class="form-check-input me-2"
              >
              {{ option }}
            </label>
          </div>

          <div v-if="showFeedback" class="alert" :class="isCorrect ? 'alert-success' : 'alert-danger'">
            <strong>{{ isCorrect ? 'Richtig!' : 'Falsch!' }}</strong>
            <p v-if="!isCorrect">Die richtige Antwort ist: {{ quiz.options[quiz.correctOptionIndex] }}</p>
          </div>

          <div class="d-flex">
            <button
                type="submit"
                class="btn btn-primary me-2 router-link-bootstrap"
                :disabled="selectedAnswer === null || showFeedback">
              Antwort prüfen
            </button>
            <button
                v-if="showFeedback"
                type="button"
                class="btn btn-outline-secondary"
                @click="navigateNext">
              Weiter
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>

  <div v-else class="text-center p-5">
    <div class="spinner-border" role="status">
      <span class="visually-hidden">Laden...</span>
    </div>
    <p class="mt-2">Quiz wird geladen...</p>
  </div>
</template>

<script>
import { ref, onMounted, watch } from 'vue';
import { useRouter } from 'vue-router';
import api from '../services/api';

export default {
  name: 'QuizView',
  props: {
    id: {
      type: [String, Number],
      required: true
    }
  },

  setup(props) {
    const router = useRouter();
    const quiz = ref(null);
    const selectedAnswer = ref(null);
    const showFeedback = ref(false);
    const isCorrect = ref(false);

    // Quiz laden
    const loadQuiz = async () => {
      try {
        const response = await api.getQuiz(props.id);
        quiz.value = response.data;
        // Reset state
        selectedAnswer.value = null;
        showFeedback.value = false;
      } catch (error) {
        console.error('Fehler beim Laden des Quiz:', error);
      }
    };

    // Antwort einreichen
    const submitAnswer = async () => {
      if (selectedAnswer.value === null) return;

      try {
        const response = await api.checkQuizAnswer(props.id, selectedAnswer.value);
        isCorrect.value = response.data.correct;
        showFeedback.value = true;
      } catch (error) {
        console.error('Fehler beim Prüfen der Antwort:', error);
      }
    };

    // Zur nächsten Aktivität navigieren
    const navigateNext = () => {
      // Hier könnte eine Logik zum Navigieren zur nächsten Aktivität implementiert werden
      // Zurück zur Lektionsübersicht als Beispiel:
      if (quiz.value && quiz.value.lesson) {
        router.push({ name: 'lesson', params: { id: quiz.value.lesson.id } });
      }
    };

    onMounted(loadQuiz);

    // Quiz neu laden, wenn sich die ID ändert
    watch(() => props.id, loadQuiz);

    return {
      quiz,
      selectedAnswer,
      showFeedback,
      isCorrect,
      submitAnswer,
      navigateNext
    };
  }
};
</script>
