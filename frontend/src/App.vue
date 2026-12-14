<script setup>
import { HugeiconsIcon } from '@hugeicons/vue'
import { Rocket01Icon } from '@hugeicons/core-free-icons'
</script>

<template>
  <div class="page">
    <header class="topbar">
      <RouterLink to="/" class="brand">
        <span class="brand-icon" aria-hidden="true">
          <HugeiconsIcon :icon="Rocket01Icon" :size="20" color="#ffffff" :strokeWidth="1.8" />
        </span>
        <span class="brand-name">FlashDrop</span>
      </RouterLink>

      <nav class="nav-links">
        <RouterLink to="/" class="nav-link">Flash Deals</RouterLink>
        <RouterLink to="/publish" class="nav-link nav-seller">Seller Portal</RouterLink>
      </nav>
    </header>

    <main>
      <RouterView />
    </main>
  </div>
</template>

<style>
:root {
  --color-midnight: #272970;
  --color-marble: #5881bd;
  --color-gold: #f9d47c;
  --color-grey: #818284;
  --color-white: #ffffff;
  --bg-canvas: #f5f7fb;
  --border-soft: #e2e8f0;
  --el-color-primary: var(--color-midnight);
}

* {
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
  background: var(--bg-canvas);
  color: var(--color-midnight);
  margin: 0;
  padding: 24px 20px 48px;
}

.page {
  max-width: 1080px;
  margin: 0 auto;
}

.topbar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 20px;
  margin-bottom: 24px;
  border-bottom: 1px solid var(--border-soft);
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
  outline: none;
}

.brand:focus,
.brand:focus-visible {
  outline: none;
}

.brand-icon {
  width: 34px;
  height: 34px;
  border-radius: 9px;
  background: var(--color-marble);
  border: none;
  outline: none;
  box-shadow: none;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.brand-name {
  font-size: 20px;
  font-weight: 700;
  color: var(--color-marble);
  letter-spacing: -0.02em;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nav-link {
  padding: 8px 14px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  text-decoration: none;
  color: var(--color-midnight);
  transition: all 0.15s ease;
}

.nav-link:hover {
  background: #eaeff7;
}

.nav-link.router-link-exact-active {
  background: var(--color-midnight);
  color: var(--color-white);
}

.nav-seller {
  color: var(--color-grey);
}

.panel {
  background: var(--color-white);
  border: 1px solid var(--border-soft);
  border-radius: 12px;
  padding: 24px;
}

.panel h2 {
  margin: 0 0 4px;
  font-size: 20px;
  color: var(--color-midnight);
}

.panel-desc {
  margin: 0 0 20px;
  font-size: 14px;
  color: var(--color-grey);
}

.btn-primary {
  margin-top: 18px;
  width: 100%;
  padding: 11px 14px;
  background: var(--color-midnight);
  color: var(--color-white);
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.btn-primary:hover:not(:disabled) {
  background: var(--color-marble);
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-secondary {
  padding: 8px 14px;
  background: var(--color-white);
  color: var(--color-midnight);
  border: 1px solid var(--border-soft);
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
}

.btn-secondary:hover:not(:disabled) {
  border-color: var(--color-marble);
  color: var(--color-marble);
}
</style>
