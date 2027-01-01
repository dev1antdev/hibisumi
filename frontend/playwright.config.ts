import { defineConfig, devices } from '@playwright/test'

/** Runs against the app from `docker compose up --build --wait`. */
export default defineConfig({
  testDir: 'e2e',
  fullyParallel: true,
  forbidOnly: true,
  use: { ...devices['Desktop Chrome'], baseURL: 'http://localhost:8080' },
  projects: [
    { name: 'desktop' },
    { name: 'phone', use: { viewport: { width: 320, height: 640 }, hasTouch: true, isMobile: true } },
    { name: 'reduced motion', use: { contextOptions: { reducedMotion: 'reduce' } } },
  ],
})
