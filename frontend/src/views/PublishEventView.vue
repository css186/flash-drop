<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createDropEvent } from '../api/events'

const router = useRouter()

const form = ref({
  name: '',
  commodityId: 1,
  originalPrice: 999,
  dropPrice: 599,
  totalStock: 100,
  status: 1,
  startTime: '',
  endTime: ''
})

const isSubmitting = ref(false)
const errorMessage = ref('')

async function submitForm() {
  errorMessage.value = ''

  if (!form.value.startTime || !form.value.endTime) {
    errorMessage.value = 'Please select both start and end time.'
    ElMessage.error(errorMessage.value)
    return
  }

  isSubmitting.value = true

  try {
    await createDropEvent(form.value)
    ElMessage.success('Flash deal published.')
    router.push('/')
  } catch (err) {
    errorMessage.value = err.message || 'Unable to publish deal. Please try again.'
    ElMessage.error(errorMessage.value)
  } finally {
    isSubmitting.value = false
  }
}
</script>

<template>
  <section class="panel form-wrapper">
    <h2>Create Flash Deal</h2>
    <p class="panel-desc">Set up pricing, stock, and schedule for a new drop.</p>

    <form @submit.prevent="submitForm">
      <div class="form-grid">
        <div class="form-group full-width">
          <label for="event-name">Deal Title</label>
          <input
            id="event-name"
            type="text"
            v-model="form.name"
            placeholder="e.g. iPhone 16 Pro 256GB"
            required
          />
        </div>

        <div class="form-group">
          <label for="commodity-id">Product ID</label>
          <input id="commodity-id" type="number" v-model.number="form.commodityId" min="1" required />
        </div>

        <div class="form-group">
          <label for="status">Visibility</label>
          <select id="status" v-model.number="form.status">
            <option :value="1">Active (Visible now)</option>
            <option :value="0">Draft (Coming soon)</option>
          </select>
        </div>

        <div class="form-group">
          <label for="original-price">Regular Price ($)</label>
          <input
            id="original-price"
            type="number"
            step="0.01"
            min="0"
            v-model.number="form.originalPrice"
            required
          />
        </div>

        <div class="form-group">
          <label for="drop-price">Sale Price ($)</label>
          <input
            id="drop-price"
            type="number"
            step="0.01"
            min="0"
            v-model.number="form.dropPrice"
            required
          />
        </div>

        <div class="form-group full-width">
          <label for="total-stock">Stock Quantity</label>
          <input id="total-stock" type="number" min="1" v-model.number="form.totalStock" required />
        </div>

        <div class="form-group">
          <label for="start-time">Starts At</label>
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
          <label for="end-time">Ends At</label>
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
        {{ isSubmitting ? 'Publishing...' : 'Publish Deal' }}
      </button>
    </form>

    <el-alert
      v-if="errorMessage"
      :title="errorMessage"
      type="error"
      show-icon
      :closable="false"
      style="margin-top: 16px"
    />
  </section>
</template>

<style scoped>
.form-wrapper {
  max-width: 600px;
  margin: 0 auto;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

@media (max-width: 600px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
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
  font-weight: 500;
  color: var(--rc-ink);
}

.form-group > input,
.form-group > select {
  padding: 9px 11px;
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 8px;
  font-size: 14px;
  color: var(--rc-ink);
  background: var(--rc-surface);
  outline: none;
  transition: border-color 0.15s ease, box-shadow 0.15s ease;
}

.form-group > input::placeholder {
  color: var(--rc-dim);
}

.form-group > input:focus,
.form-group > select:focus {
  border-color: var(--rc-blue);
  box-shadow: 0 0 0 3px rgba(85, 179, 255, 0.2);
}
</style>
