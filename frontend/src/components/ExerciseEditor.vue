<template>
  <CodeEditor
    :code="code"
    :fileNames="fileNames"
    @update:code="updateCode" />
</template>

<script>
import { computed, watch } from 'vue';
import CodeEditor from './CodeEditor.vue';

export default {
  name: 'ExerciseEditor',
  components: { CodeEditor },
  props: {
    code: {
      type: Object,
      default: () => ({})
    },
    fileName: {
      type: String,
      default: 'Main'
    },
    templateCode: {
      type: String,
      default: ''
    }
  },
  emits: ['update:code'],
  setup(props, { emit }) {
    const fileNames = computed(() => {
      const name = String(props.fileName || 'Main').trim() || 'Main';
      return [name];
    });

    const updateCode = (nextCode) => {
      emit('update:code', nextCode);
    };

    watch(() => props.templateCode, (nextTemplate) => {
      if (!nextTemplate) return;
      const key = fileNames.value[0];
      const current = props.code || {};
      if (!current[key]) {
        emit('update:code', { ...current, [key]: nextTemplate });
      }
    }, { immediate: true });

    return {
      fileNames,
      updateCode
    };
  }
};
</script>
