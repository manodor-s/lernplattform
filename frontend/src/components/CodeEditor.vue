<template>
  <div class="code-editor-container">
    <div class="editor-tabs mb-2">
      <ul class="nav nav-tabs">
        <li class="nav-item" v-for="(file, index) in fileNames" :key="index">
          <button
              class="nav-link code-editor-tab"
              :class="{ active: activeTab === index }"
              @click="setActiveTab(index)">
            <span class="code-editor-tab-name">{{ file }}</span>
            <span
              v-if="allowClose && fileNames.length > 1"
              class="code-editor-tab-close"
              role="button"
              aria-label="Datei schließen"
              @click.stop="removeFileTab(file)">
              ×
            </span>
          </button>
        </li>
        <li v-if="allowAdd" class="nav-item">
          <button
            class="nav-link code-editor-tab code-editor-tab-add"
            type="button"
            aria-label="Neue Klasse anlegen"
            @click="requestAddFile">
            <span aria-hidden="true">+</span>
          </button>
        </li>
      </ul>
    </div>

    <div ref="monacoContainer" style="height: 400px; border: 1px solid #ddd;"></div>
  </div>
</template>

<script>
import * as monaco from 'monaco-editor';
import { onMounted, onBeforeUnmount, ref, watch } from 'vue';

export default {
  name: 'CodeEditor',
  props: {
    code: {
      type: Object,
      default: () => ({})
    },
    fileNames: {
      type: Array,
      default: () => ['Main.java']
    },
    allowClose: {
      type: Boolean,
      default: false
    },
    allowAdd: {
      type: Boolean,
      default: false
    }
  },

  emits: ['update:code', 'remove-file', 'add-file'],

  setup(props, { emit }) {
    const monacoContainer = ref(null);
    const activeTab = ref(0);
    let editor = null;
    let models = {};

    const setActiveTab = (index) => {
      activeTab.value = index;
      const fileName = props.fileNames[index];
      editor.setModel(models[fileName]);
    };

    onMounted(() => {
      editor = monaco.editor.create(monacoContainer.value, {
        language: 'java',
        theme: 'vs',
        automaticLayout: true,
        minimap: { enabled: false },
        scrollBeyondLastLine: false,
        fontSize: 14,
        tabSize: 4
      });

      props.fileNames.forEach(fileName => {
        const value = props.code[fileName] ||
            `public class ${fileName.replace('.java', '')} {\n    // Schreibe deinen Code hier\n}`;

        models[fileName] = monaco.editor.createModel(
            value,
            'java',
            monaco.Uri.parse(`file:///${fileName}`)
        );

        models[fileName].onDidChangeContent(() => {
          const updatedCode = { ...props.code };
          updatedCode[fileName] = models[fileName].getValue();
          emit('update:code', updatedCode);
        });
      });

      if (props.fileNames.length > 0) {
        editor.setModel(models[props.fileNames[0]]);
      }
    });

    onBeforeUnmount(() => {
      if (editor) {
        editor.dispose();
      }

      Object.values(models).forEach(model => {
        model.dispose();
      });
    });

    const ensureModelsForFiles = (fileNames) => {
      if (!editor) return;
      const existing = new Set(Object.keys(models));
      fileNames.forEach(fileName => {
        if (models[fileName]) {
          existing.delete(fileName);
          return;
        }
        const value = props.code[fileName] ||
            `public class ${fileName.replace('.java', '')} {\n    // Schreibe deinen Code hier\n}`;
        models[fileName] = monaco.editor.createModel(
            value,
            'java',
            monaco.Uri.parse(`file:///${fileName}`)
        );
        models[fileName].onDidChangeContent(() => {
          const updatedCode = { ...props.code };
          updatedCode[fileName] = models[fileName].getValue();
          emit('update:code', updatedCode);
        });
      });

      existing.forEach(fileName => {
        models[fileName].dispose();
        delete models[fileName];
      });

      if (activeTab.value >= fileNames.length) {
        activeTab.value = Math.max(0, fileNames.length - 1);
      }
      const activeFile = fileNames[activeTab.value];
      if (activeFile && models[activeFile]) {
        editor.setModel(models[activeFile]);
      }
    };

    watch(() => props.code, (newCode) => {
      if (!editor) return;

      Object.keys(newCode).forEach(fileName => {
        if (models[fileName]) {
          const currentValue = models[fileName].getValue();
          if (currentValue !== newCode[fileName]) {
            models[fileName].setValue(newCode[fileName]);
          }
        }
      });
    }, { deep: true });

    watch(() => props.fileNames, (newFiles) => {
      ensureModelsForFiles(newFiles);
    }, { deep: true });

    const removeFileTab = (file) => {
      emit('remove-file', file);
    };

    const requestAddFile = () => {
      emit('add-file');
    };

    return {
      monacoContainer,
      activeTab,
      setActiveTab,
      removeFileTab,
      requestAddFile
    };
  }
};
</script>

<style scoped>
.code-editor-container {
  margin-bottom: 20px;
}

.editor-tabs {
  user-select: none;
}

.code-editor-tab {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
}

.nav-tabs .nav-link.active {
  color: #ffffff;
  background-color: var(--standart-dark);
  border-color: var(--standart-dark);
}

.nav-tabs .nav-link {
  color: var(--standart-dark);
  border: 1px solid rgba(71, 41, 80, 0.25);
}

.nav-tabs .nav-link:hover {
  border-color: var(--standart-dark-hover);
}

.nav-tabs .nav-link.active:hover {
  background-color: var(--standart-dark-hover);
  border-color: var(--standart-dark-hover);
}

.code-editor-tab-close {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 18px;
  height: 18px;
  border-radius: 0;
  font-size: 1rem;
  line-height: 18px;
  text-align: center;
  background: transparent;
  color: #111827;
}

.code-editor-tab-add {
  font-weight: 700;
  letter-spacing: 0.02em;
  border-style: dashed;
  color: #0f172a;
}

.code-editor-tab-add:hover,
.code-editor-tab-add:focus {
  color: #0b1324;
  background: rgba(15, 23, 42, 0.06);
}
</style>
