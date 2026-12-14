<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const title = 'Publish Your FlashDrop Event'

const form = ref({
  name: '',
  commodityId: 1,
  originalPrice: 999,
  dropPrice: 999,
  totalStock: 100,
  status: 0,
  startTime: '',
  endTime: ''
})

const isSubmitting = ref(false)
const createdEvent = ref(null)
const errorMessage = ref('')

async function submitForm() {
  errorMessage.value = ''
  createdEvent.value = null

  if (!form.value.startTime || !form.value.endTime) {
    errorMessage.value = 'Please select start and end time.'
    ElMessage.error(errorMessage.value)
    return
  }

  isSubmitting.value = true

  try {
    const response = await fetch('http://localhost:8080/api/v1/events', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(form.value)
    })

    const data = await response.json()
    if (!response.ok) {
      errorMessage.value = data.detail || 'Failed to publish event'
      ElMessage.error(errorMessage.value)
      return
    }

    createdEvent.value = data
    ElMessage.success(`Event #${data.id} published!`)
  } catch (err) {
    errorMessage.value = 'Network error: please check if backend is running.'
    ElMessage.error(errorMessage.value)
  } finally {
    isSubmitting.value = false
  }
}

</script>

<template>
  <div class="container">
    <h1>{{ title }}</h1>

    <form @submit.prevent="submitForm">
      <div class="form-grid">
        <div class="form-group full-width">
          <label for="event-name">Event Name</label>
          <input id="event-name" type="text" v-model="form.name" placeholder="e.g. iPhone 16 Pro Flash Drop" required>
        </div>

        <div class="form-group">
          <label for="commodity-id">Commodity ID</label>
          <input id="commodity-id" type="number" v-model.number="form.commodityId" min="1" required>
        </div>

        <div class="form-group">
          <label for="status">Status</label>
          <select id="status" v-model.number="form.status">
            <option value="1">1 - Active</option>
            <option value="0">0 - Inactive</option>
          </select>
        </div>

        <div class="form-group">
          <label for="original-price">Original Price ($)</label>
          <input id="original-price" type="number" step="0.01" min="0" v-model.number="form.originalPrice" required>
        </div>

        <div class="form-group">
          <label for="drop-price">Drop Price ($)</label>
          <input id="drop-price" type="number" step="0.01" min="0" v-model.number="form.dropPrice" required>
        </div>

        <div class="form-group full-width">
          <label for="total-stock">Total Stock</label>
          <input id="total-stock" type="number" min="1" v-model.number="form.totalStock" required>
        </div>

        <div class="form-group">
          <label for="start-time">Start Time</label>
          <el-date-picker
              id="start-time"
              v-model="form.startTime"
              type="datetime"
              placeholder="Select start time"
              value-format="YYYY-MM-DDTHH:mm:ss"
              style="width: 100%"
          />
        </div>

        <div class="form-group">
          <label for="end-time">End Time</label>
          <el-date-picker
              id="end-time"
              v-model="form.endTime"
              type="datetime"
              placeholder="Select end time"
              value-format="YYYY-MM-DDTHH:mm:ss"
              style="width: 100%"
          />
        </div>
      </div>

      <button type="submit" class="btn-primary" :disabled="isSubmitting">
        {{ isSubmitting ? 'Publishing...' : 'Publish Event' }}
      </button>
    </form>

<!--    <el-alert-->
<!--        v-if="errorMessage"-->
<!--        :title="errorMessage"-->
<!--        type="error"-->
<!--        show-icon-->
<!--        :closable="false"-->
<!--        style="margin-top: 16px;"-->
<!--    />-->

    <template v-if="createdEvent">
      <el-alert
          :title="`Created Event #${createdEvent.id}`"
          type="success"
          show-icon
          :closable="false"
          style="margin-top: 16px;"
      />
      <div class="preview-box">
        <strong>Response Payload</strong>
        <pre>{{ createdEvent }}</pre>
      </div>
    </template>
  </div>
</template>

<style>

:root {
  --color-midnight: #272970;
  --color-marble: #5881bd;
  --color-gold: #f9d47c;
  --color-grey: #818284;
  --color-white: #ffffff;
  --bg-canvas: #f3f6fb;
  --border-soft: #d7e1ef;
  --el-color-primary: var(--color-midnight);
}

body {
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
  background: var(--bg-canvas);
  color: var(--color-midnight);
  margin: 0;
  padding: 40px 16px;
}

.container {
  max-width: 640px;
  margin: 0 auto;
  background: var(--color-white);
  padding: 28px;
  border-radius: 12px;
  border: 1px solid var(--border-soft);
  box-shadow: 0 8px 24px rgba(39, 41, 112, 0.06);
}

h1 {
  margin: 0 0 8px;
  font-size: 24px;
  color: var(--color-midnight);
}

.subtitle {
  margin: 0 0 24px;
  color: var(--color-grey);
  font-size: 14px;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-group.full-width {
  grid-column: 1 / -1;
}

label {
  font-size: 13px;
  font-weight: 600;
  color: var(--color-midnight);
}

.form-group > input,
.form-group > select {
  padding: 10px 12px;
  border: 1px solid var(--border-soft);
  border-radius: 8px;
  font-size: 14px;
  color: var(--color-midnight);
  background: var(--color-white);
  outline: none;
}

.form-group > input::placeholder {
  color: var(--color-grey);
}

.form-group > input:focus,
.form-group > select:focus {
  border-color: var(--color-marble);
  box-shadow: 0 0 0 3px rgba(88, 129, 189, 0.16);
}

.btn-primary {
  margin-top: 20px;
  width: 100%;
  padding: 12px;
  background: var(--color-midnight);
  color: var(--color-white);
  border: none;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.btn-primary:hover {
  background: var(--color-marble);
}

.preview-box {
  margin-top: 24px;
  padding: 16px;
  background: #eef3fa;
  border: 1px solid var(--color-marble);
  border-radius: 8px;
  font-size: 13px;
  color: var(--color-midnight);
}

.preview-box pre {
  margin: 8px 0 0;
  white-space: pre-wrap;
  word-break: break-all;
  color: var(--color-grey);
}

</style>
