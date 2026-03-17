<template>
  <div class="hints mb-3">
    <div class="d-flex justify-content-between align-items-center mb-2">
      <h6 class="mb-0">Hinweise:</h6>
      <button
          class="btn btn-sm btn-outline-primary outline-button-bootstrap"
          @click="showNextHint"
          :disabled="availableHints === 0 || currentHintIndex >= availableHints - 1">
        Nächster Hinweis
      </button>
    </div>

    <div v-if="availableHints > 0">
      <div class="alert alert-info" v-for="(hint, index) in visibleHints" :key="index">
         {{ typeof hint === 'string' ? hint : (hint.text || hint) }}
      </div>

      <div v-if="currentHintIndex < availableHints - 1" class="text-muted small">
        {{ availableHints - currentHintIndex - 1 }} weitere Hinweise verfügbar
      </div>
    </div>

    <div v-else class="text-muted">
      Keine Hinweise verfügbar.
    </div>
  </div>
</template>

<script>
import { ref, computed } from 'vue';

export default {
  name: 'Hints',
  props: {
    hints: {
      type: Array,
      default: () => []
    }
  },

  setup(props) {
    const currentHintIndex = ref(-1);

    const availableHints = computed(() => {
      return props.hints ? props.hints.length : 0;
    });

    const visibleHints = computed(() => {
      if (!props.hints) return [];
      return props.hints.slice(0, currentHintIndex.value + 1);
    });

    const showNextHint = () => {
      if (currentHintIndex.value < availableHints.value - 1) {
        currentHintIndex.value++;
      }
    };

    return {
      currentHintIndex,
      availableHints,
      visibleHints,
      showNextHint
    };
  }
};
</script>
