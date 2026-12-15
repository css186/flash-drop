<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getDropEventDetail } from '../api/events'
import {
  claimedPercent,
  dealButtonLabel,
  discountPercent,
  formatCountdown,
  formatEventDate,
  formatPrice
} from '../utils/formatters'

const route = useRoute()

const detail = ref(null)
const isLoading = ref(false)
const errorMessage = ref('')
const activeIndex = ref(0)
const activeTab = ref('overview')
const brokenUrls = ref(new Set())
const nowMs = ref(Date.now())
let countdownTimer = null

const countdown = computed(() => {
  if (!detail.value?.endTime) return null

  const startMs = detail.value.startTime ? new Date(detail.value.startTime).getTime() : NaN
  const endMs = new Date(detail.value.endTime).getTime()
  if (Number.isNaN(endMs)) return null

  if (!Number.isNaN(startMs) && nowMs.value < startMs) {
    return {
      state: 'upcoming',
      label: 'Starts in',
      display: formatCountdown(startMs - nowMs.value)
    }
  }

  if (nowMs.value < endMs) {
    return {
      state: 'live',
      label: 'Ends in',
      display: formatCountdown(endMs - nowMs.value)
    }
  }

  return {
    state: 'ended',
    label: 'Status',
    display: 'Ended'
  }
})

const images = computed(() => detail.value?.images || [])

const activeImage = computed(() => {
  if (images.value.length === 0) return null
  return images.value[activeIndex.value] || images.value[0]
})

const isActiveImageBroken = computed(() => {
  const url = activeImage.value?.imageUrl
  return !url || brokenUrls.value.has(url)
})

function markImageBroken(url) {
  if (!url) return
  const next = new Set(brokenUrls.value)
  next.add(url)
  brokenUrls.value = next
}

function selectImage(index) {
  activeIndex.value = index
}

function stepImage(delta) {
  if (images.value.length <= 1) return
  const count = images.value.length
  activeIndex.value = (activeIndex.value + delta + count) % count
}

async function fetchDetail(id) {
  isLoading.value = true
  errorMessage.value = ''
  brokenUrls.value = new Set()
  activeIndex.value = 0
  activeTab.value = 'overview'

  try {
    const data = await getDropEventDetail(id)
    detail.value = data
    const coverIdx = (data.images || []).findIndex((img) => img.isCover)
    activeIndex.value = coverIdx >= 0 ? coverIdx : 0
  } catch (err) {
    detail.value = null
    errorMessage.value =
      err.status === 404
        ? 'This flash deal could not be found.'
        : 'Unable to load deal details right now.'
    ElMessage.error(errorMessage.value)
  } finally {
    isLoading.value = false
  }
}

function handleBuy() {
  if (!detail.value) return
  ElMessage.info(`Checkout for "${detail.value.name}" will be available soon.`)
}

onMounted(() => {
  fetchDetail(route.params.id)
  countdownTimer = setInterval(() => {
    nowMs.value = Date.now()
  }, 1000)
})

onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
    countdownTimer = null
  }
})

watch(
  () => route.params.id,
  (newId) => {
    if (newId) fetchDetail(newId)
  }
)
</script>

<template>
  <section class="detail-page">
    <div class="breadcrumb-row">
      <RouterLink to="/" class="back-link">&larr; Back to Flash Deals</RouterLink>
    </div>

    <div v-if="isLoading" class="panel detail-loading">
      <el-skeleton :rows="6" animated />
    </div>

    <div v-else-if="errorMessage || !detail" class="panel">
      <el-empty :description="errorMessage || 'Deal not found.'">
        <RouterLink to="/" class="btn-secondary back-home-btn">Browse Flash Deals</RouterLink>
      </el-empty>
    </div>

    <div v-else class="panel detail-layout">
      <!-- Left: Product Image Gallery -->
      <div class="gallery-col">
        <div class="main-stage">
          <img
            v-if="activeImage && !isActiveImageBroken"
            :src="activeImage.imageUrl"
            :alt="detail.name"
            class="main-image"
            @error="markImageBroken(activeImage.imageUrl)"
          />
          <div v-else class="image-fallback">
            <span>No preview available</span>
            <small v-if="activeImage?.imageUrl">{{ activeImage.imageUrl }}</small>
          </div>
        </div>

        <div v-if="images.length > 0" class="thumb-bar">
          <button
            v-if="images.length > 1"
            type="button"
            class="thumb-arrow"
            aria-label="Previous image"
            @click="stepImage(-1)"
          >
            &lsaquo;
          </button>

          <div class="thumb-list" role="list">
            <button
              v-for="(img, idx) in images"
              :key="img.id ?? idx"
              type="button"
              class="thumb-btn"
              :class="{ active: idx === activeIndex }"
              :aria-pressed="idx === activeIndex"
              @click="selectImage(idx)"
            >
              <img
                v-if="!brokenUrls.has(img.imageUrl)"
                :src="img.imageUrl"
                :alt="`${detail.name} thumbnail ${idx + 1}`"
                class="thumb-img"
                @error="markImageBroken(img.imageUrl)"
              />
              <span v-else class="thumb-broken">{{ idx + 1 }}</span>
            </button>
          </div>

          <button
            v-if="images.length > 1"
            type="button"
            class="thumb-arrow"
            aria-label="Next image"
            @click="stepImage(1)"
          >
            &rsaquo;
          </button>
        </div>
      </div>

      <!-- Right: Product & Drop Info -->
      <div class="info-col">
        <div class="badge-row">
          <span v-if="detail.status !== 1" class="badge badge-muted">Upcoming</span>
          <span v-else-if="detail.availableStock <= 0" class="badge badge-muted">Sold Out</span>
          <span v-else-if="discountPercent(detail) > 0" class="badge badge-blue">
            {{ discountPercent(detail) }}% OFF
          </span>
          <span v-else class="badge badge-blue">Flash Deal</span>
        </div>

        <h1 class="detail-title">{{ detail.name }}</h1>

        <p v-if="detail.description" class="detail-desc">{{ detail.description }}</p>

        <div v-if="countdown" class="countdown-bar" :class="`state-${countdown.state}`">
          <div class="countdown-left">
            <span class="countdown-dot" aria-hidden="true"></span>
            <span class="countdown-label">{{ countdown.label }}</span>
          </div>
          <span class="countdown-timer">{{ countdown.display }}</span>
        </div>

        <div class="price-box">
          <span class="sale-price">${{ formatPrice(detail.dropPrice) }}</span>
          <span
            v-if="Number(detail.originalPrice) > Number(detail.dropPrice)"
            class="orig-price"
          >
            ${{ formatPrice(detail.originalPrice) }}
          </span>
        </div>

        <div class="schedule-grid">
          <div class="schedule-item">
            <span class="schedule-label">Starts</span>
            <span class="schedule-value">{{ formatEventDate(detail.startTime) || '—' }}</span>
          </div>
          <div class="schedule-item">
            <span class="schedule-label">Ends</span>
            <span class="schedule-value">{{ formatEventDate(detail.endTime) || '—' }}</span>
          </div>
        </div>

        <div class="stock-box">
          <div class="stock-labels">
            <span>{{ claimedPercent(detail) }}% claimed</span>
            <span>{{ detail.availableStock }} / {{ detail.totalStock }} left</span>
          </div>
          <el-progress
            :percentage="claimedPercent(detail)"
            :stroke-width="8"
            :show-text="false"
            color="#55b3ff"
          />
        </div>

        <button
          type="button"
          class="btn-buy-detail"
          :disabled="detail.status !== 1 || detail.availableStock <= 0"
          @click="handleBuy"
        >
          {{ dealButtonLabel(detail) }}
        </button>
      </div>
    </div>

    <!-- Bottom: Product Description & Specs Tabs -->
    <div v-if="!isLoading && detail" class="panel detail-tabs-panel">
      <div class="tab-header" role="tablist" aria-label="Product details">
        <button
          type="button"
          role="tab"
          class="tab-btn"
          :class="{ active: activeTab === 'overview' }"
          :aria-selected="activeTab === 'overview'"
          @click="activeTab = 'overview'"
        >
          Overview
        </button>
        <button
          type="button"
          role="tab"
          class="tab-btn"
          :class="{ active: activeTab === 'specs' }"
          :aria-selected="activeTab === 'specs'"
          @click="activeTab = 'specs'"
        >
          Specifications
        </button>
        <button
          type="button"
          role="tab"
          class="tab-btn"
          :class="{ active: activeTab === 'terms' }"
          :aria-selected="activeTab === 'terms'"
          @click="activeTab = 'terms'"
        >
          Drop Rules
        </button>
      </div>

      <div v-if="activeTab === 'overview'" role="tabpanel" class="tab-body">
        <p class="overview-text">
          {{ detail.description || 'No additional description provided for this flash drop.' }}
        </p>
        <div class="overview-highlights">
          <div class="highlight-item">
            <span class="highlight-label">Gallery Photos</span>
            <span class="highlight-value">{{ images.length }} angle(s)</span>
          </div>
          <div class="highlight-item">
            <span class="highlight-label">Drop Discount</span>
            <span class="highlight-value">
              {{ discountPercent(detail) > 0 ? `${discountPercent(detail)}% OFF` : 'Special Offer' }}
            </span>
          </div>
          <div class="highlight-item">
            <span class="highlight-label">Stock Remaining</span>
            <span class="highlight-value">{{ detail.availableStock }} / {{ detail.totalStock }}</span>
          </div>
        </div>
      </div>

      <div v-else-if="activeTab === 'specs'" role="tabpanel" class="tab-body">
        <dl class="spec-grid">
          <div class="spec-row">
            <dt>Event Title</dt>
            <dd>{{ detail.name }}</dd>
          </div>
          <div class="spec-row">
            <dt>Product ID</dt>
            <dd>#{{ detail.commodityId }}</dd>
          </div>
          <div class="spec-row">
            <dt>Flash Price</dt>
            <dd>${{ formatPrice(detail.dropPrice) }}</dd>
          </div>
          <div class="spec-row">
            <dt>Regular Price</dt>
            <dd>${{ formatPrice(detail.originalPrice) }}</dd>
          </div>
          <div class="spec-row">
            <dt>Allocated Stock</dt>
            <dd>{{ detail.totalStock }} units</dd>
          </div>
          <div class="spec-row">
            <dt>Remaining Stock</dt>
            <dd>{{ detail.availableStock }} units</dd>
          </div>
          <div class="spec-row">
            <dt>Starts At</dt>
            <dd>{{ formatEventDate(detail.startTime) || '—' }}</dd>
          </div>
          <div class="spec-row">
            <dt>Ends At</dt>
            <dd>{{ formatEventDate(detail.endTime) || '—' }}</dd>
          </div>
        </dl>
      </div>

      <div v-else role="tabpanel" class="tab-body">
        <ul class="rules-list">
          <li>Limited quantity drop — inventory is reserved strictly while supplies last.</li>
          <li>Flash drop pricing is valid only between the scheduled start and end timestamps.</li>
          <li>Product specifications and gallery views correspond to Product #{{ detail.commodityId }}.</li>
        </ul>
      </div>
    </div>
  </section>
</template>

<style scoped>
.detail-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.breadcrumb-row {
  display: flex;
  align-items: center;
}

.back-link {
  font-size: 13px;
  font-weight: 500;
  color: var(--rc-muted);
  text-decoration: none;
  transition: color 0.15s ease;
}

.back-link:hover {
  color: var(--rc-ink);
}

.back-home-btn {
  display: inline-block;
  text-decoration: none;
}

.detail-loading {
  padding: 32px;
}

.detail-layout {
  display: grid;
  grid-template-columns: 1.05fr 1fr;
  gap: 28px;
  align-items: start;
}

@media (max-width: 760px) {
  .detail-layout {
    grid-template-columns: 1fr;
    gap: 22px;
  }
}

.gallery-col {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.main-stage {
  aspect-ratio: 4 / 3;
  width: 100%;
  border-radius: 12px;
  background: var(--rc-surface);
  border: 1px solid var(--rc-border);
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.main-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
  display: block;
}

.image-fallback {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  color: var(--rc-muted);
  font-size: 13px;
  padding: 16px;
  text-align: center;
}

.image-fallback small {
  color: var(--rc-dim);
  font-family: ui-monospace, SFMono-Regular, Menlo, monospace;
  font-size: 11px;
  word-break: break-all;
}

.thumb-bar {
  display: flex;
  align-items: center;
  gap: 8px;
}

.thumb-arrow {
  width: 30px;
  height: 64px;
  flex-shrink: 0;
  border-radius: 8px;
  border: 1px solid var(--rc-border);
  background: rgba(255, 255, 255, 0.04);
  color: var(--rc-muted);
  font-size: 18px;
  cursor: pointer;
  transition: background-color 0.15s ease, color 0.15s ease;
}

.thumb-arrow:hover {
  background: rgba(255, 255, 255, 0.09);
  color: var(--rc-ink);
}

.thumb-list {
  display: flex;
  gap: 10px;
  overflow-x: auto;
  padding: 2px;
}

.thumb-btn {
  width: 64px;
  height: 64px;
  flex-shrink: 0;
  padding: 0;
  border-radius: 8px;
  background: var(--rc-surface);
  border: 1px solid var(--rc-border);
  overflow: hidden;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: border-color 0.15s ease, box-shadow 0.15s ease;
}

.thumb-btn:hover {
  border-color: var(--rc-border-strong);
}

.thumb-btn.active {
  border-color: var(--rc-blue);
  box-shadow: 0 0 0 2px rgba(85, 179, 255, 0.25);
}

.thumb-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.thumb-broken {
  font-size: 12px;
  color: var(--rc-dim);
}

.info-col {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.badge-row {
  display: flex;
  align-items: center;
}

.badge {
  font-size: 11px;
  font-weight: 600;
  padding: 4px 9px;
  border-radius: 6px;
  letter-spacing: 0.02em;
}

.badge-blue {
  background: var(--rc-blue-soft);
  color: var(--rc-blue);
  border: 1px solid var(--rc-blue-border);
}

.badge-muted {
  background: rgba(255, 255, 255, 0.06);
  color: var(--rc-muted);
  border: 1px solid var(--rc-border);
}

.detail-title {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  line-height: 1.3;
  letter-spacing: -0.02em;
  color: var(--rc-ink);
}

.detail-desc {
  margin: 0;
  font-size: 14px;
  line-height: 1.6;
  color: var(--rc-muted);
}

.countdown-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 10px 14px;
  border-radius: 10px;
  background: var(--rc-surface);
  border: 1px solid var(--rc-border);
}

.countdown-bar.state-live {
  background: var(--rc-blue-soft);
  border-color: var(--rc-blue-border);
}

.countdown-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.countdown-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--rc-dim);
}

.countdown-bar.state-live .countdown-dot {
  background: var(--rc-blue);
  box-shadow: 0 0 8px rgba(85, 179, 255, 0.8);
}

.countdown-label {
  font-size: 12px;
  font-weight: 500;
  color: var(--rc-muted);
  text-transform: uppercase;
  letter-spacing: 0.04em;
}

.countdown-bar.state-live .countdown-label {
  color: var(--rc-blue);
}

.countdown-timer {
  font-family: ui-monospace, SFMono-Regular, Menlo, monospace;
  font-size: 16px;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
  color: var(--rc-ink);
}

.price-box {
  display: flex;
  align-items: baseline;
  gap: 10px;
  padding: 14px 16px;
  border-radius: 10px;
  background: var(--rc-surface);
  border: 1px solid var(--rc-border);
  font-variant-numeric: tabular-nums;
}

.sale-price {
  font-size: 28px;
  font-weight: 700;
  color: #ffffff;
}

.orig-price {
  font-size: 15px;
  color: var(--rc-dim);
  text-decoration: line-through;
}

.schedule-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.schedule-item {
  padding: 10px 12px;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid var(--rc-border);
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.schedule-label {
  font-size: 11px;
  color: var(--rc-dim);
  text-transform: uppercase;
  letter-spacing: 0.04em;
}

.schedule-value {
  font-size: 13px;
  font-variant-numeric: tabular-nums;
  color: var(--rc-ink);
}

.stock-box {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.stock-box :deep(.el-progress-bar__outer) {
  background-color: rgba(255, 255, 255, 0.08);
}

.stock-labels {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  font-variant-numeric: tabular-nums;
  color: var(--rc-muted);
}

.btn-buy-detail {
  margin-top: 6px;
  width: 100%;
  padding: 12px 16px;
  background: var(--rc-cta);
  color: var(--rc-cta-ink);
  border: none;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.4);
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.18s ease;
}

.btn-buy-detail:hover:not(:disabled) {
  background: var(--rc-cta-hover);
}

.btn-buy-detail:disabled {
  background: rgba(255, 255, 255, 0.07);
  color: var(--rc-dim);
  box-shadow: none;
  cursor: not-allowed;
}

.detail-tabs-panel {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.tab-header {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--rc-border);
}

.tab-btn {
  padding: 7px 14px;
  border-radius: 8px;
  border: 1px solid transparent;
  background: transparent;
  color: var(--rc-muted);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.15s ease, color 0.15s ease, border-color 0.15s ease;
}

.tab-btn:hover {
  background: rgba(255, 255, 255, 0.05);
  color: var(--rc-ink);
}

.tab-btn.active {
  background: rgba(255, 255, 255, 0.1);
  border-color: var(--rc-border);
  color: var(--rc-ink);
}

.tab-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.overview-text {
  margin: 0;
  font-size: 14px;
  line-height: 1.7;
  color: var(--rc-ink);
}

.overview-highlights {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
  gap: 12px;
}

.highlight-item {
  padding: 12px 14px;
  border-radius: 10px;
  background: var(--rc-surface);
  border: 1px solid var(--rc-border);
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.highlight-label {
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.04em;
  color: var(--rc-dim);
}

.highlight-value {
  font-size: 14px;
  font-weight: 600;
  font-variant-numeric: tabular-nums;
  color: var(--rc-ink);
}

.spec-grid {
  margin: 0;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 10px;
}

.spec-row {
  padding: 10px 14px;
  border-radius: 10px;
  background: var(--rc-surface);
  border: 1px solid var(--rc-border);
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.spec-row dt {
  font-size: 13px;
  color: var(--rc-muted);
}

.spec-row dd {
  margin: 0;
  font-size: 13px;
  font-weight: 500;
  font-variant-numeric: tabular-nums;
  color: var(--rc-ink);
  text-align: right;
}

.rules-list {
  margin: 0;
  padding-left: 18px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  font-size: 14px;
  line-height: 1.6;
  color: var(--rc-muted);
}
</style>
