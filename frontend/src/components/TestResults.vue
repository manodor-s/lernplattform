<template>
  <div class="test-results">
    <div v-if="results">
      <div class="alert" :class="results.success ? 'alert-success' : 'alert-danger'">
        <h5>{{ results.success ? 'Richtig!' : 'Falsch' }}</h5>
      </div>

      <div v-if="results.testCaseResults && results.testCaseResults.length > 0" class="mb-3">
        <h6>Testergebnisse:</h6>
        <ul class="list-group">
          <li
              v-for="(testCase, index) in results.testCaseResults"
              :key="index"
              class="list-group-item d-flex justify-content-between align-items-center">
            {{ testCase.testName }}
            <span
                class="badge"
                :class="testCase.passed ? 'bg-success' : 'bg-danger'">
              {{ testCase.passed ? 'Bestanden' : 'Fehlgeschlagen' }}
            </span>
          </li>
        </ul>
      </div>

      <div v-if="results.stderr || results.compilationOutput" class="mb-3">
        <h6>Fehler:</h6>
        <pre class="bg-light p-2 rounded text-danger">{{ results.stderr || results.compilationOutput }}</pre>
      </div>
    </div>

    <div v-else class="text-muted">
      <p>Führe deinen Code aus, um die Ergebnisse zu sehen.</p>
    </div>
  </div>
</template>

<script>
export default {
  name: 'TestResults',
  props: {
    results: {
      type: Object,
      default: null
    }
  }
};
</script>
