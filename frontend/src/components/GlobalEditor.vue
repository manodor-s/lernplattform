<template>
  <div>
    <div v-if="showEditor" class="global-editor-bar">
      <button
          class="global-editor-toggle btn btn-dark"
          @click="editorOpen = !editorOpen">
        <span class="global-editor-toggle-icon" aria-hidden="true">{{ editorOpen ? '→' : '←' }}</span>
        <span class="global-editor-toggle-text">{{ editorOpen ? 'Schliessen' : 'Java-Editor' }}</span>
      </button>
    </div>

    <div
        v-if="showEditor && editorOpen"
        class="global-editor-overlay"
        @click="editorOpen = false"></div>

    <aside
        v-if="showEditor"
        class="global-editor-sidebar"
        :class="{ open: editorOpen }"
        :style="{ width: editorWidth }">
      <div
          class="global-editor-resizer"
          @pointerdown="startResize"
          role="separator"
          aria-orientation="vertical"
          aria-label="Editor-Breite anpassen"></div>
      <div class="global-editor-header">
        <div>
          <div class="global-editor-title">Java Playground</div>
          <div class="global-editor-subtitle">Teste Code direkt in der Plattform.</div>
        </div>
      </div>

      <div class="global-editor-body">
        <CodeEditor
          v-model:code="editorCode"
          :fileNames="editorFiles"
          :allowClose="true"
          :allowAdd="true"
          @add-file="openAddDialog"
          @remove-file="removeFile" />

        <div class="global-editor-actions">
          <button class="btn btn-primary router-link-bootstrap" :disabled="isRunning" @click="runCode">
            {{ isRunning ? 'Läuft...' : 'Ausführen' }}
          </button>
          <button class="btn btn-outline-secondary" @click="resetCode">Reset</button>
        </div>

        <label class="form-label mt-3">
          Eingabe
          <span
            class="global-editor-input-tooltip"
            title="Wenn scanner benutzt wird, darf dieses Feld nicht leer sein."
            aria-label="Wenn scanner benutzt wird, darf dieses Feld nicht leer sein.">?</span>
        </label>
        <textarea class="form-control global-editor-input" rows="3" v-model="editorInput"></textarea>

        <div class="global-editor-terminal">
          <div class="global-editor-terminal-header">
            <span>Ausgabe</span>
          </div>
          <pre class="global-editor-terminal-body">{{ editorOutput }}</pre>
        </div>
      </div>

      <div
        v-if="addDialogOpen"
        class="global-editor-dialog-backdrop"
        @click.self="closeAddDialog">
        <div class="global-editor-dialog" role="dialog" aria-modal="true" aria-label="Neue Klasse anlegen">
          <div class="global-editor-dialog-title">Neue Klasse anlegen</div>
          <input
            v-model="addDialogName"
            class="form-control"
            type="text"
            placeholder="z.B. Helper.java"
            @keyup.enter="confirmAddDialog" />
          <div class="global-editor-dialog-actions">
            <button class="btn btn-primary" @click="confirmAddDialog">Hinzufügen</button>
            <button class="btn btn-outline-secondary" @click="closeAddDialog">Abbrechen</button>
          </div>
        </div>
      </div>
    </aside>
  </div>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from 'vue';
import { useRoute } from 'vue-router';
import CodeEditor from './CodeEditor.vue';
import api from '../services/api';

const route = useRoute();
const editorOpen = ref(false);
const minEditorWidth = 320;
const maxEditorWidth = 720;
const editorWidth = ref(`${Math.min(460, maxEditorWidth)}px`);
const isResizing = ref(false);
const editorFiles = ref(['Main.java']);
const defaultEditorCode = {
  'Main.java': [
    'public class Main {',
    '    public static void main(String[] args) {',
    '        System.out.println("Hallo, Welt!");',
    '    }',
    '}'
  ].join('\n')
};
const editorCode = ref({ ...defaultEditorCode });
const editorInput = ref('');
const editorOutput = ref('Ausgabe erscheint hier...');
const isRunning = ref(false);

const showEditor = computed(() => {
  return ['home', 'lessons', 'lesson', 'quiz', 'exercise'].includes(String(route.name || ''));
});

const clamp = (value: number, min: number, max: number) => Math.min(max, Math.max(min, value));

const setEditorWidth = (value: number) => {
  const next = clamp(value, minEditorWidth, maxEditorWidth);
  editorWidth.value = `${next}px`;
  localStorage.setItem('global_editor_width', String(next));
};

const startResize = (event: PointerEvent) => {
  if (!editorOpen.value) return;
  isResizing.value = true;
  (event.target as HTMLElement).setPointerCapture(event.pointerId);
};

const onPointerMove = (event: PointerEvent) => {
  if (!isResizing.value) return;
  const next = window.innerWidth - event.clientX;
  setEditorWidth(next);
};

const stopResize = (event: PointerEvent) => {
  if (!isResizing.value) return;
  isResizing.value = false;
  try {
    (event.target as HTMLElement).releasePointerCapture(event.pointerId);
  } catch {
  }
};

onMounted(() => {
  const storedWidth = Number(localStorage.getItem('global_editor_width'));
  if (!Number.isNaN(storedWidth) && storedWidth > 0) {
    setEditorWidth(storedWidth);
  }

  window.addEventListener('pointermove', onPointerMove);
  window.addEventListener('pointerup', stopResize);
});

onBeforeUnmount(() => {
  window.removeEventListener('pointermove', onPointerMove);
  window.removeEventListener('pointerup', stopResize);
});

const runCode = async () => {
  isRunning.value = true;
  editorOutput.value = 'Code wird ausgefuehrt...';
  try {
    const mainFile = editorFiles.value[0] || 'Main.java';
    const mainClass = mainFile.replace(/\.java$/i, '');
    const normalizedCode: Record<string, string> = {};
    Object.entries(editorCode.value || {}).forEach(([fileName, code]) => {
      const className = fileName.replace(/\.java$/i, '');
      normalizedCode[className] = String(code ?? '');
    });
    const response = await api.runCode(normalizedCode, mainClass, editorInput.value);
    const output = response?.data?.output ?? '';
    editorOutput.value = output || 'Keine Ausgabe.';
  } catch (error: any) {
    const message = error?.message || 'Unbekannter Fehler';
    editorOutput.value = `Fehler beim Ausführen: ${message}`;
  } finally {
    isRunning.value = false;
  }
};

const resetCode = () => {
  editorCode.value = { ...defaultEditorCode };
  editorInput.value = '';
  editorOutput.value = 'Ausgabe erscheint hier...';
};

const normalizeFileName = (value: string) => {
  const trimmed = value.trim();
  if (!trimmed) return '';
  return trimmed.toLowerCase().endsWith('.java') ? trimmed : `${trimmed}.java`;
};

const addFile = (rawName: string) => {
  const normalized = normalizeFileName(rawName);
  if (!normalized) return;
  if (editorFiles.value.includes(normalized)) {
    return;
  }
  editorFiles.value = [...editorFiles.value, normalized];
  const className = normalized.replace(/\.java$/i, '');
  editorCode.value = {
    ...editorCode.value,
    [normalized]: `public class ${className} {\n}\n`
  };
};

const addDialogOpen = ref(false);
const addDialogName = ref('');

const openAddDialog = () => {
  addDialogName.value = '';
  addDialogOpen.value = true;
};

const closeAddDialog = () => {
  addDialogOpen.value = false;
};

const confirmAddDialog = () => {
  if (!addDialogName.value.trim()) return;
  addFile(addDialogName.value);
  addDialogOpen.value = false;
};

const removeFile = (fileName: string) => {
  if (editorFiles.value.length <= 1) return;
  editorFiles.value = editorFiles.value.filter((name) => name !== fileName);
  const nextCode = { ...editorCode.value };
  delete nextCode[fileName];
  editorCode.value = nextCode;
};
</script>

<style scoped>
.global-editor-bar {
  position: fixed;
  right: 0;
  top: 90px;
  z-index: 1046;
}

.global-editor-toggle {
  border-radius: 999px 0 0 999px;
  padding: 0.55rem 1rem 0.55rem 0.85rem;
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.12);
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
}

.global-editor-toggle-icon {
  font-size: 1.1rem;
  line-height: 1;
}

.global-editor-toggle-text {
  letter-spacing: 0.01em;
}

.global-editor-overlay {
  position: fixed;
  inset: 0;
  z-index: 1035;
}

.global-editor-sidebar {
  position: fixed;
  top: 0;
  right: 0;
  max-width: 92vw;
  height: 100vh;
  background: linear-gradient(180deg, #f7f2e8 0%, #eef5f0 100%);
  border-left: 1px solid rgba(15, 23, 42, 0.1);
  box-shadow: -24px 0 40px rgba(15, 23, 42, 0.18);
  transform: translateX(100%);
  transition: transform 0.25s ease;
  z-index: 1045;
  display: flex;
  flex-direction: column;
}

.global-editor-resizer {
  position: absolute;
  left: 0;
  top: 0;
  width: 10px;
  height: 100%;
  cursor: ew-resize;
  background: linear-gradient(90deg, rgba(15, 23, 42, 0.12), rgba(15, 23, 42, 0));
}

.global-editor-resizer::after {
  content: '';
  position: absolute;
  left: 2px;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 44px;
  border-radius: 999px;
  background: rgba(15, 23, 42, 0.35);
}

.global-editor-sidebar.open {
  transform: translateX(0);
}

.global-editor-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 1rem;
  padding: 1.5rem;
  border-bottom: 1px solid rgba(15, 23, 42, 0.08);
}

.global-editor-title {
  font-weight: 700;
  font-size: 1.1rem;
}

.global-editor-subtitle {
  font-size: 0.85rem;
  color: #4b5563;
}

.global-editor-body {
  padding: 1.25rem 1.5rem 1.5rem;
  overflow-y: auto;
}

.global-editor-actions {
  display: flex;
  gap: 0.75rem;
  margin-top: 0.75rem;
}

.global-editor-input {
  resize: vertical;
  font-family: "JetBrains Mono", "Fira Code", "Courier New", monospace;
  font-size: 0.9rem;
}

.global-editor-input-tooltip {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 20px;
  height: 20px;
  margin-left: 6px;
  border-radius: 999px;
  font-size: 0.72rem;
  font-weight: 700;
  color: #1f2937;
  background: linear-gradient(145deg, #f8fafc, #e2e8f0);
  border: 1px solid rgba(15, 23, 42, 0.15);
  box-shadow: 0 2px 6px rgba(15, 23, 42, 0.12);
  cursor: help;
  transition: transform 0.15s ease, box-shadow 0.15s ease, background 0.2s ease;
}

.global-editor-input-tooltip:hover,
.global-editor-input-tooltip:focus {
  transform: translateY(-1px);
  box-shadow: 0 6px 14px rgba(15, 23, 42, 0.2);
  background: linear-gradient(145deg, #ffffff, #e5e7eb);
}

.global-editor-terminal {
  margin-top: 1.5rem;
  border-radius: 12px;
  overflow: hidden;
  background: #0f172a;
  color: #e2e8f0;
  border: 1px solid rgba(148, 163, 184, 0.3);
}

.global-editor-terminal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.6rem 0.9rem;
  background: rgba(15, 23, 42, 0.85);
  font-size: 0.85rem;
  letter-spacing: 0.02em;
}

.global-editor-terminal-body {
  margin: 0;
  padding: 0.9rem;
  min-height: 160px;
  font-size: 0.85rem;
  white-space: pre-wrap;
}

.global-editor-body .btn-primary,
.global-editor-dialog .btn-primary {
  background-color: var(--standart-dark) !important;
  border-color: var(--standart-dark) !important;
}

.global-editor-body .btn-primary:hover,
.global-editor-dialog .btn-primary:hover {
  background-color: var(--standart-dark-hover) !important;
  border-color: var(--standart-dark-hover) !important;
}

.global-editor-dialog-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.35);
  z-index: 1050;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1rem;
}

.global-editor-dialog {
  width: min(420px, 92vw);
  background: #ffffff;
  border-radius: 16px;
  padding: 1.25rem;
  box-shadow: 0 24px 60px rgba(15, 23, 42, 0.28);
  border: 1px solid rgba(15, 23, 42, 0.12);
}

.global-editor-dialog-title {
  font-weight: 700;
  margin-bottom: 0.75rem;
}

.global-editor-dialog-actions {
  margin-top: 0.9rem;
  display: flex;
  gap: 0.6rem;
  justify-content: flex-end;
}
</style>

