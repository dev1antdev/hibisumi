import { expect, test } from '@playwright/test'
import { fill, fitsTheScreen, person } from './person'

test('signs in, stays signed in after a reload and signs out', async ({ page }) => {
  await page.goto('/')
  await expect(page.getByRole('heading', { level: 1 })).toHaveText('Sign in')
  await fitsTheScreen(page)
  await fill(page, person.name, person.password)
  await expect(page.getByText('Signed in as Anna.')).toBeVisible()

  await page.reload()
  await expect(page.getByText('Signed in as Anna.')).toBeVisible()

  await page.getByRole('button', { name: 'Sign out' }).click()
  await expect(page.getByRole('heading', { level: 1 })).toHaveText('Sign in')
})

test('a wrong password keeps what was typed', async ({ page }, info) => {
  const name = `Nobody ${info.project.name}`
  await page.goto('/')
  await fill(page, name, 'not the password')
  await expect(page.getByRole('alert')).toHaveText('The name or the password is wrong.')
  await expect(page.getByLabel('Name')).toHaveValue(name)
  await expect(page.getByLabel('Password')).toHaveValue('not the password')
})

test('says what to do when the server does not answer', async ({ page }) => {
  await page.goto('/')
  await expect(page.getByLabel('Name')).toBeVisible()
  await page.route('**/api/session', (route) => (route.request().method() === 'POST' ? route.abort() : route.continue()))
  await fill(page, person.name, person.password)
  await expect(page.getByRole('alert')).toContainText('The server is not answering.')

  await page.unroute('**/api/session')
  await page.getByRole('button', { name: 'Sign in' }).click()
  await expect(page.getByText('Signed in as Anna.')).toBeVisible()
})

test('signing in opens the page the person asked for', async ({ page }) => {
  await page.goto('/no/such/page')
  await fill(page, person.name, person.password)
  await expect(page.getByRole('heading', { level: 1 })).toHaveText('Page not found')
  await page.getByRole('link', { name: 'Go to the start page' }).click()
  await expect(page).toHaveURL('/')
})
