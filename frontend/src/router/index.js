import { createRouter, createWebHistory } from 'vue-router'
import { isAuthenticated } from '@/services/authService';
import LessonView from '../views/LessonView.vue'
import QuizView from '../views/QuizView.vue'
import ExerciseView from '../views/ExerciseView.vue'
import HomeView from '../views/HomeView.vue'
import LessonsListView from "../views/LessonsListView.vue";
import Login from "../views/Login.vue";
import Register from "../views/Register.vue";
import ProfileView from "../views/ProfileView.vue";

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {
            path: '/',
            name: 'home',
            component: HomeView
        },
        {
            path: '/lessons',
            name: 'lessons',
            component: LessonsListView,
            meta: { requiresAuth: true }
        },
        {
            path: '/lessons/:id',
            name: 'lesson',
            component: LessonView,
            props: true,
            meta: { requiresAuth: true }
        },
        {
            path: '/quizzes/:id',
            name: 'quiz',
            component: QuizView,
            props: true,
            meta: { requiresAuth: true }
        },
        {
            path: '/lessons/:lessonId/exercises/:id',
            name: 'exercise',
            component: ExerciseView,
            props: true,
            meta: { requiresAuth: true }
        },
        {
            path: "/login",
            name: "LoginPage",
            component: Login,
            meta: { requiresGuest: true }
        },
        {
            path: "/register",
            name: "RegisterPage",
            component: Register,
            meta: { requiresGuest: true }
        },
        {
            path: "/profile",
            name: "ProfilePage",
            component: ProfileView,
            meta: { requiresAuth: true }
        }
    ]
})

router.beforeEach((to, from, next) => {
    const loggedIn = isAuthenticated();

    if (to.meta.requiresAuth && !loggedIn) {
        next('/login');
    } else if (to.meta.requiresGuest && loggedIn) {
        next('/');
    } else {
        next();
    }
});

export default router
