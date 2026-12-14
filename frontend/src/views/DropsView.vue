<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getDropEvents } from '../api/events'

const events = ref([])
const isLoading = ref(false)

async function fetchEvents() {
  isLoading.value = true
  try {
    events.value = await getDropEvents()
  } catch (err) {
    ElMessage.error('Unable to load deals right now. Please try again later.')
  } finally {
    isLoading.value = false
  }
}

function formatPrice(value) {
  const num = Number(value)
  return Number.isNaN(num) ? '0.00' : num.toFixed(2)
}

function discountPercent(event) {
  const orig = Number(event.originalPrice)
  const drop = Number(event.dropPrice)
  if (!orig || orig <= drop) return 0
  return Math.round(((orig - drop) / orig) * 100)
}

function formatEndDate(isoString) {
  if (!isoString) return ''
  const date = new Date(isoString)
  if (Number.isNaN(date.getTime())) return isoString.replace('T', ' ').slice(0, 16)
  return date.toLocaleString('en-US', {
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

function claimedPercent(event) {
  if (!event.totalStock || event.totalStock <= 0) return 0
  const sold = Math.max(0, event.totalStock - (event.availableStock ?? 0))
  return Math.max(0, Math.min(100, Math.round((sold / event.totalStock) * 100)))
}

function buttonLabel(event) {
  if (event.status !== 1) return 'Coming Soon'
  if (event.availableStock <= 0) return 'Sold Out'
  return 'Buy Now'
}

function handleBuy(event) {
  ElMessage.info(`Checkout for "${event.name}" will be available soon.`)
}

onMounted(fetchEvents)
</script>

<template>
  <section class="storefront">
    <div class="section-header">
      <div>
        <h2>Today's Flash Deals</h2>
      </div>
      <button type="button" class="btn-secondary" :disabled="isLoading" @click="fetchEvents">
        {{ isLoading ? 'Loading...' : 'Refresh' }}
      </button>
    </div>

    <el-empty
      v-if="!isLoading && events.length === 0"
      description="No flash deals available right now. Check back soon!"
    />

    <div v-else class="deals-grid">
      <article v-for="event in events" :key="event.id" class="deal-card">
        <div class="deal-badges">
          <span v-if="event.status !== 1" class="badge badge-muted">Upcoming</span>
          <span v-else-if="event.availableStock <= 0" class="badge badge-muted">Sold Out</span>
          <span v-else-if="discountPercent(event) > 0" class="badge badge-gold">
            {{ discountPercent(event) }}% OFF
          </span>
          <span v-else class="badge badge-gold">Flash Deal</span>
        </div>

        <h3 class="deal-title">{{ event.name }}</h3>

        <div class="price-row">
          <span class="sale-price">${{ formatPrice(event.dropPrice) }}</span>
          <span v-if="Number(event.originalPrice) > Number(event.dropPrice)" class="orig-price">
            ${{ formatPrice(event.originalPrice) }}
          </span>
        </div>

        <div class="stock-info">
          <div class="stock-labels">
            <span>{{ claimedPercent(event) }}% claimed</span>
            <span>{{ event.availableStock }} left</span>
          </div>
          <el-progress
            :percentage="claimedPercent(event)"
            :stroke-width="6"
            :show-text="false"
            color="#55b3ff"
          />
        </div>

        <p v-if="event.endTime" class="deal-ends">Ends {{ formatEndDate(event.endTime) }}</p>

        <button
          type="button"
          class="btn-buy"
          :disabled="event.status !== 1 || event.availableStock <= 0"
          @click="handleBuy(event)"
        >
          {{ buttonLabel(event) }}
        </button>
      </article>
    </div>
  </section>
</template>

<style scoped>
.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 22px;
}

.section-header h2 {
  margin: 0;
  font-size: 22px;
  font-weight: 600;
  letter-spacing: -0.02em;
  color: var(--rc-ink);
}

.deals-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(264px, 1fr));
  gap: 18px;
}

.deal-card {
  background: var(--rc-card);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid var(--rc-border);
  box-shadow:
    0 10px 28px rgba(0, 0, 0, 0.42),
    inset 0 1px 0 rgba(255, 255, 255, 0.06);
  border-radius: 14px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  transition: background-color 0.2s ease, border-color 0.2s ease, transform 0.2s ease;
}

.deal-card:hover {
  background: var(--rc-card-hover);
  border-color: var(--rc-border-strong);
  transform: translateY(-2px);
}

.deal-badges {
  display: flex;
  align-items: center;
  min-height: 24px;
}

.badge {
  font-size: 11px;
  font-weight: 600;
  padding: 3px 8px;
  border-radius: 6px;
  letter-spacing: 0.02em;
}

.badge-gold {
  background: var(--rc-blue-soft);
  color: var(--rc-blue);
  border: 1px solid var(--rc-blue-border);
}

.badge-muted {
  background: rgba(255, 255, 255, 0.06);
  color: var(--rc-muted);
  border: 1px solid var(--rc-border);
}

.deal-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  line-height: 1.4;
  letter-spacing: -0.01em;
  color: var(--rc-ink);
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 8px;
  font-variant-numeric: tabular-nums;
}

.sale-price {
  font-size: 22px;
  font-weight: 700;
  color: #ffffff;
}

.orig-price {
  font-size: 13px;
  color: var(--rc-dim);
  text-decoration: line-through;
}

.stock-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.stock-info :deep(.el-progress-bar__outer) {
  background-color: rgba(255, 255, 255, 0.08);
}

.stock-labels {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  font-variant-numeric: tabular-nums;
  color: var(--rc-muted);
}

.deal-ends {
  margin: 0;
  font-size: 12px;
  font-variant-numeric: tabular-nums;
  color: var(--rc-muted);
}

.btn-buy {
  margin-top: auto;
  width: 100%;
  padding: 10px 14px;
  background: var(--rc-cta);
  color: var(--rc-cta-ink);
  border: none;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.4);
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.18s ease;
}

.btn-buy:hover:not(:disabled) {
  background: var(--rc-cta-hover);
}

.btn-buy:disabled {
  background: rgba(255, 255, 255, 0.07);
  color: var(--rc-dim);
  box-shadow: none;
  cursor: not-allowed;
}
</style>
