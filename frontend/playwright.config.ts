import { defineConfig, devices } from '@playwright/test'

/** `npm run test:browser` starts a separate app with an empty database on this port. */
export default defineConfig({
  testDir: 'e2e',
  fullyParallel: true,
  forbidOnly: true,
  use: { ...devices['Desktop Chrome'], baseURL: 'http://localhost:18080' },
  projects: [
    { name: 'first account', testMatch: 'first-account.ts' },
    { name: 'desktop', dependencies: ['first account'] },
    { name: 'phone', dependencies: ['first account'], use: { viewport: { width: 320, height: 640 }, hasTouch: true, isMobile: true } },
    { name: 'reduced motion', dependencies: ['first account'], use: { contextOptions: { reducedMotion: 'reduce' } } },
  ],
})
