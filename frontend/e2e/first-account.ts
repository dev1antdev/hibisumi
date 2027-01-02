import { expect, test } from '@playwright/test'
import { fill, fitsTheScreen, person } from './person'

test('a new server asks for its first account', async ({ page }) => {
  await page.goto('/')
  await expect(page.getByRole('heading', { level: 1 })).toHaveText('Create the first account')
  await fitsTheScreen(page)

  await fill(page, ' ', 'short')
  await expect(page.getByLabel('Name')).toHaveAccessibleDescription('Enter a name.')
  await expect(page.getByLabel('Name')).toBeFocused()
  await expect(page.getByLabel('Password')).toHaveAccessibleDescription('Use at least 12 characters.')
  await expect(page.getByLabel('Password')).toHaveValue('short')

  await fill(page, person.name, person.password)
  await expect(page.getByText('Signed in as Anna.')).toBeVisible()
})
