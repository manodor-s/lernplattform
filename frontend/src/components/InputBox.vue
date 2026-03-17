<template>
  <div class="input-box mb-3">
    <label class="form-label">Eingabe (für Scanner):</label>
    <textarea
        class="form-control"
        v-model="inputValue"
        rows="3"
        placeholder="Gib hier Testdaten für Scanner ein..."
    ></textarea>
  </div>
</template>

<script>
import { ref, watch } from 'vue';

export default {
  name: 'InputBox',
  props: {
    modelValue: {
      type: String,
      default: ''
    }
  },

  emits: ['update:modelValue'],

  setup(props, { emit }) {
    const inputValue = ref(props.modelValue);

    watch(() => props.modelValue, (newValue) => {
      inputValue.value = newValue;
    });

    watch(inputValue, (newValue) => {
      emit('update:modelValue', newValue);
    });

    return {
      inputValue
    };
  }
};
</script>
