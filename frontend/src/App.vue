<script setup>
import { HugeiconsIcon } from '@hugeicons/vue'
import { Rocket01Icon } from '@hugeicons/core-free-icons'
</script>

<template>
  <div class="page">
    <header class="topbar">
      <RouterLink to="/" class="brand">
        <span class="brand-icon" aria-hidden="true">
          <HugeiconsIcon :icon="Rocket01Icon" :size="20" color="#07080a" :strokeWidth="1.9" />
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
:root,
html.dark {
  --rc-bg: #07080a;
  --rc-surface: #101111;
  --rc-card: rgba(27, 28, 30, 0.76);
  --rc-card-hover: rgba(34, 36, 39, 0.88);
  --rc-ink: #f4f4f6;
  --rc-muted: #9c9c9d;
  --rc-dim: #6a6b6c;
  --rc-blue: #55b3ff;
  --rc-blue-soft: rgba(85, 179, 255, 0.14);
  --rc-blue-border: rgba(85, 179, 255, 0.28);
  --rc-border: rgba(255, 255, 255, 0.08);
  --rc-border-strong: rgba(255, 255, 255, 0.16);
  --rc-cta: #e6e6e6;
  --rc-cta-hover: #ffffff;
  --rc-cta-ink: #101111;

  --el-color-primary: var(--rc-blue);
  --el-bg-color: #101111;
  --el-bg-color-overlay: #18191c;
  --el-fill-color-blank: #101111;
  --el-border-color: rgba(255, 255, 255, 0.12);
  --el-text-color-primary: #f4f4f6;
  --el-text-color-regular: #d4d4d8;
  --el-text-color-placeholder: #6a6b6c;
}

* {
  box-sizing: border-box;
}

body {
  font-family: "Inter", -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
  -webkit-font-smoothing: antialiased;
  background:
    radial-gradient(110% 45% at 50% 0%, rgba(85, 179, 255, 0.12), transparent 60%),
    var(--rc-bg);
  background-attachment: fixed;
  color: var(--rc-ink);
  letter-spacing: 0.01em;
  margin: 0;
  padding: 28px 20px 56px;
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
  margin-bottom: 28px;
  border-bottom: 1px solid var(--rc-border);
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
  background: var(--rc-ink);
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
  color: var(--rc-ink);
  letter-spacing: -0.02em;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 6px;
}

.nav-link {
  padding: 8px 14px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  text-decoration: none;
  color: var(--rc-muted);
  transition: background-color 0.15s ease, color 0.15s ease;
}

.nav-link:hover {
  background: rgba(255, 255, 255, 0.06);
  color: var(--rc-ink);
}

.nav-link.router-link-exact-active {
  background: rgba(255, 255, 255, 0.1);
  color: var(--rc-ink);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.08);
}

.nav-seller {
  color: var(--rc-muted);
}

.panel {
  background: var(--rc-card);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid var(--rc-border);
  box-shadow:
    0 12px 32px rgba(0, 0, 0, 0.45),
    inset 0 1px 0 rgba(255, 255, 255, 0.06);
  border-radius: 14px;
  padding: 26px;
}

.panel h2 {
  margin: 0 0 6px;
  font-size: 21px;
  font-weight: 600;
  letter-spacing: -0.02em;
  color: var(--rc-ink);
}

.panel-desc {
  margin: 0 0 22px;
  font-size: 14px;
  color: var(--rc-muted);
}

.btn-primary {
  margin-top: 20px;
  width: 100%;
  padding: 11px 16px;
  background: var(--rc-cta);
  color: var(--rc-cta-ink);
  border: none;
  border-radius: 8px;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.4);
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.18s ease, transform 0.12s ease;
}

.btn-primary:hover:not(:disabled) {
  background: var(--rc-cta-hover);
}

.btn-primary:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.btn-secondary {
  padding: 8px 14px;
  background: rgba(255, 255, 255, 0.05);
  color: var(--rc-ink);
  border: 1px solid var(--rc-border);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.05);
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.15s ease, border-color 0.15s ease;
}

.btn-secondary:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.09);
  border-color: var(--rc-border-strong);
}
</style>
