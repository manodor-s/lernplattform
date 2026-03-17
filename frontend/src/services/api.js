import axios from 'axios';

const apiClient = axios.create({
  baseURL: '/api',
  withCredentials: true,
  headers: {
    'Accept': 'application/json',
    'Content-Type': 'application/json'
  },
  timeout: 20000
});

export default {
  // Lektionen
  getLessons() {
    return apiClient.get('/lessons');
  },
  getLesson(id) {
    return apiClient.get(`/lessons/${id}`);
  },
  getUserLessonStatus(lessonId) {
    return apiClient.get(`/user-lessons/lesson/${lessonId}`);
  },
  setUserLessonStatus(lessonId, finished) {
    return apiClient.patch(`/user-lessons/lesson/${lessonId}`, { finished });
  },

  // Quizze
  getQuizzesByLesson(lessonId) {
    return apiClient.get(`/quizzes/lesson/${lessonId}`);
  },
  getQuiz(id) {
    return apiClient.get(`/quizzes/${id}`);
  },
  checkQuizAnswer(quizId, answerIndex) {
    return apiClient.post(`/quizzes/${quizId}/check`, { answerIndex });
  },

  // Übungen
  getExercises() {
    return apiClient.get('/exercises');
  },
  getExercisesByLesson(lessonId) {
    return apiClient.get(`/exercises/by-lesson/${lessonId}`);
  },
  getExercise(id) {
    return apiClient.get(`/exercises/${id}`);
  },
  getUserExerciseStatus(exerciseId) {
    return apiClient.get(`/user-exercises/exercise/${exerciseId}`);
  },
  testCode(exerciseId, code, input) {
    return apiClient.post(`/exercises/${exerciseId}/test`, { code, input });
  },
  runCode(code, mainClass, input = '', exerciseId = null) {
    return apiClient.post('/exercises/run', { code, mainClass, input, exerciseId });
  },
  getExerciseSolution(exerciseId) {
    return apiClient.get(`/exercises/${exerciseId}/solution`);
  },
  getProfile() {
    return apiClient.get('/profile', { withCredentials: true });
  },
  getProfileDetails() {
    return apiClient.get('/profile/details', { withCredentials: true });
  },
  updateProfile(payload) {
    return apiClient.put('/profile', payload, { withCredentials: true });
  },
  uploadProfileAvatar(formData) {
    return apiClient.post('/profile/avatar', formData, {
      withCredentials: true,
      headers: { 'Content-Type': 'multipart/form-data' }
    });
  },
};

