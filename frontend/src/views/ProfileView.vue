<template>
  <div class="row justify-content-center">
    <div class="col-lg-8">
      <div class="card profile-card">
        <div class="card-body">
          <div class="d-flex align-items-center gap-3 mb-4 flex-wrap">
            <div class="profile-avatar">
              <img v-if="avatarPreview" :src="avatarPreview" alt="Profilbild" />
              <div v-else class="avatar-fallback">{{ initials }}</div>
            </div>
            <div>
              <h1 class="h4 mb-1">Profil bearbeiten</h1>
              <p class="text-muted mb-0">Ändere hier deinen Nutzernamen, deine E-Mail oder dein Profilbild.</p>
            </div>
          </div>

          <div v-if="loading" class="alert alert-secondary">Lade Profil</div>
          <div v-else-if="saving" class="alert alert-secondary">Speichere Änderungen</div>
          <div v-else-if="error" class="alert alert-danger">{{ error }}</div>
          <div v-else-if="success" class="alert alert-success">{{ success }}</div>

          <form @submit.prevent="saveChanges">
            <div class="mb-3">
              <label class="form-label">Nutzername</label>
              <input v-model="name" type="text" class="form-control" placeholder="Dein Name" />
            </div>

            <div class="mb-3">
              <label class="form-label">E-Mail</label>
              <input v-model="email" type="email" class="form-control" placeholder="dein@email.de" />
            </div>

            <div class="mb-4">
              <label class="form-label">Profilbild</label>
              <input type="file" class="form-control" accept="image/*" @change="onAvatarChange" />
              <div class="form-text">PNG oder JPG empfohlen (max. 2 MB).</div>
            </div>

            <button class="btn btn-primary router-link-bootstrap" type="submit">Änderungen speichern</button>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue';
import api from '@/services/api';
import { getUserEmail, getUserName, setUserEmail, setUserName } from '@/services/authService';

const name = ref(getUserName() || '');
const email = ref(getUserEmail() || '');
const avatarPreview = ref('');
const avatarFile = ref(null);

const loading = ref(true);
const saving = ref(false);
const error = ref('');
const success = ref('');

const initials = computed(() => {
  const text = name.value.trim();
  if (!text) return 'LP';
  const parts = text.split(' ').filter(Boolean);
  return parts.slice(0, 2).map((part) => part[0].toUpperCase()).join('');
});

const loadProfile = async () => {
  loading.value = true;
  error.value = '';
  try {
    const response = await api.getProfileDetails();
    name.value = response?.data?.name ?? '';
    email.value = response?.data?.email ?? '';
    avatarPreview.value = response?.data?.avatarData ?? '';
  } catch (err) {
    error.value = err?.response?.data || 'Profil konnte nicht geladen werden.';
  } finally {
    loading.value = false;
  }
};

const onAvatarChange = (event) => {
  const file = event.target.files?.[0];
  if (!file) return;
  avatarFile.value = file;
  const reader = new FileReader();
  reader.onload = () => {
    avatarPreview.value = String(reader.result || '');
  };
  reader.readAsDataURL(file);
};

const saveChanges = async () => {
  saving.value = true;
  error.value = '';
  success.value = '';

  try {
    const profileResponse = await api.updateProfile({
      name: name.value,
      email: email.value
    });

    if (profileResponse?.data?.name) {
      name.value = profileResponse.data.name;
      setUserName(profileResponse.data.name);
    }

    if (profileResponse?.data?.email) {
      email.value = profileResponse.data.email;
      setUserEmail(profileResponse.data.email);
    }

    if (avatarFile.value) {
      const formData = new FormData();
      formData.append('file', avatarFile.value);
      const avatarResponse = await api.uploadProfileAvatar(formData);
      avatarPreview.value = avatarResponse?.data?.avatarData ?? avatarPreview.value;
      avatarFile.value = null;
    }

    success.value = 'Änderungen gespeichert.';
  } catch (err) {
    error.value = err?.response?.data || 'Änderungen konnten nicht gespeichert werden.';
  } finally {
    saving.value = false;
  }
};

onMounted(loadProfile);
</script>

<style scoped>
.profile-avatar {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: var(--standart-dark);
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  overflow: hidden;
  border: 2px solid rgba(15, 53, 84, 0.15);
}

.profile-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-fallback {
  font-size: 20px;
}

.profile-card {
  border-radius: var(--radius-md);
  border: 1px solid rgba(15, 53, 84, 0.08);
  box-shadow: var(--shadow-soft);
  background: var(--surface);
}

.profile-card .form-control {
  border-radius: 10px;
  border-color: rgba(15, 53, 84, 0.2);
  box-shadow: none;
}

.profile-card .form-control:focus {
  border-color: var(--standart-dark-hover);
  box-shadow: 0 0 0 3px rgba(31, 85, 97, 0.18);
}

.profile-card .form-label {
  color: var(--ink);
  font-weight: 600;
}

.profile-card .form-text {
  color: var(--muted);
}
</style>
