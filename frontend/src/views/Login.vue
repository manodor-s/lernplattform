<template>
  <div class="auth-container">
    <div class="auth-card">

      <h1 class="auth-title">Anmelden</h1>
      <p class="auth-subtitle">Bitte melde dich mit deinem Konto an</p>

      <form @submit.prevent="login">
        <label>E-Mail</label>
        <input
            type="email"
            v-model="email"
            placeholder="email@example.com"
            required
            @input="clearErrors"
        />

        <p v-if="emailError" class="error-text">
          {{ emailError }}
        </p>

        <label>Passwort</label>
        <input
            type="password"
            v-model="password"
            placeholder="••••••••"
            required
            @input="clearErrors"
        />

        <p v-if="passwordError" class="error-text">
          {{ passwordError }}
        </p>

        <button
            type="submit"
            class="auth-button"
        >Login</button>
      </form>

      <p class="redirect-info">
        Noch kein Konto?
        <a class="redirect-link" @click="$router.push('/register')">Registrieren</a>
      </p>

    </div>
  </div>
</template>

<script>
import { login } from "@/services/authService";
export default {
  name: "LoginPage",
  data() {
    return {
      email: "",
      password: "",
      emailError: "",
      passwordError: "",
    };
  },
  methods: {
    isValidEmail(email) {
      return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);
    },

    clearErrors() {
      this.emailError = "";
      this.passwordError = "";
    },

    async login() {
      this.clearErrors();

      if (!this.isValidEmail(this.email)) {
        this.emailError = "Bitte gib eine gültige E-Mail-Adresse ein.";
        return;
      }

      try {
        await login(this.email, this.password);
        this.$router.push("/");
      } catch (e) {
        const errorMessage = e.message.toLowerCase();

        if (errorMessage.includes("user") ||
            errorMessage.includes("nicht gefunden")) {
          this.emailError = "Benutzer nicht gefunden.";
        } else if (errorMessage.includes("passwort") ||
            errorMessage.includes("password") ||
            errorMessage.includes("falsch") ||
            errorMessage.includes("incorrect")) {
          this.passwordError = "Falsches Passwort.";
        } else {
          this.passwordError = "E-Mail oder Passwort falsch.";
        }
      }
    },
  },
};
</script>

<style scoped>
  @import "@/assets/auth.css";
</style>