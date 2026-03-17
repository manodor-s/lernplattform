<template>
  <div class="auth-container">
    <div class="auth-card">

      <h1 class="auth-title">Registrieren</h1>
      <p class="auth-subtitle">Erstelle dein Konto</p>

      <form @submit.prevent="register">
        <label>Name</label>
        <input
            type="text"
            v-model="name"
            placeholder="John Doe"
            required
        />

        <label>E-Mail</label>
        <input
            type="email"
            v-model="email"
            placeholder="email@example.com"
            required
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
        />

        <p v-if="passwordError" class="error-text">
          {{ passwordError }}
        </p>

        <div class="password-requirements">
          <p class="requirements-title">Passwort muss enthalten:</p>
          <ul>
            <li :class="{ valid: hasMinLength }">Mindestens 6 Zeichen</li>
            <li :class="{ valid: hasUpperCase }">Einen Großbuchstaben</li>
            <li :class="{ valid: hasLowerCase }">Einen Kleinbuchstaben</li>
            <li :class="{ valid: hasNumber }">Eine Zahl</li>
          </ul>
        </div>

        <button
            type="submit"
            class="auth-button"
        >Registrieren</button>
      </form>

      <p class="redirect-info">
        Du hast bereits ein Konto?
        <a class="redirect-link" @click="$router.push('/login')">Jetzt anmelden</a>
      </p>

    </div>
  </div>
</template>

<script>
import { register } from "@/services/authService";

export default {
  name: "RegisterPage",
  data() {
    return {
      name: "",
      email: "",
      password: "",
      emailError: "",
      passwordError: "",
    };
  },
  computed: {
    hasMinLength() {
      return this.password.length >= 6;
    },
    hasUpperCase() {
      return /[A-Z]/.test(this.password);
    },
    hasLowerCase() {
      return /[a-z]/.test(this.password);
    },
    hasNumber() {
      return /\d/.test(this.password);
    },
    isPasswordValid() {
      return this.hasMinLength &&
          this.hasUpperCase &&
          this.hasLowerCase &&
          this.hasNumber
    }
  },
  methods: {
    isValidEmail(email) {
      return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);
    },

    validatePassword() {
      if (this.password.length === 0) {
        this.passwordError = "";
        return false;
      }

      if (!this.hasMinLength) {
        this.passwordError = "Passwort muss mindestens 6 Zeichen lang sein.";
        return false;
      }
      if (!this.hasUpperCase) {
        this.passwordError = "Passwort muss mindestens einen Großbuchstaben enthalten.";
        return false;
      }
      if (!this.hasLowerCase) {
        this.passwordError = "Passwort muss mindestens einen Kleinbuchstaben enthalten.";
        return false;
      }
      if (!this.hasNumber) {
        this.passwordError = "Passwort muss mindestens eine Zahl enthalten.";
        return false;
      }

      this.passwordError = "";
      return true;
    },

    async register() {
      this.emailError = "";
      this.passwordError = "";

      if (!this.isValidEmail(this.email)) {
        this.emailError = "Bitte gib eine gültige E-Mail-Adresse ein.";
        return;
      }

      if (!this.validatePassword()) {
        return;
      }

      try {
        await register(this.name, this.email, this.password);
        this.$router.push("/login");
      } catch (e) {
        alert(e.message);
      }
    },
  },
};
</script>

<style scoped>
  @import "@/assets/auth.css";
</style>
