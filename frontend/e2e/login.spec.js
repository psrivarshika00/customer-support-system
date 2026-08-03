import { test, expect } from '@playwright/test'

// Matches the default app.admin.username/password seeded by AdminSeeder
// (backend/src/main/resources/application.yml), unless overridden.
const USERNAME = process.env.E2E_ADMIN_USERNAME ?? 'admin'
const PASSWORD = process.env.E2E_ADMIN_PASSWORD ?? 'admin123'

test('redirects unauthenticated visitors to the login page', async ({ page }) => {
  await page.goto('/')

  await expect(page).toHaveURL(/\/login$/)
  await expect(page.getByRole('heading', { name: 'Admin Login' })).toBeVisible()
})

test('shows an error on invalid credentials', async ({ page }) => {
  await page.goto('/login')

  await page.getByLabel('Username').fill(USERNAME)
  await page.getByLabel('Password').fill('wrong-password')
  await page.getByRole('button', { name: 'Log in' }).click()

  await expect(page.getByText('Invalid username or password')).toBeVisible()
  await expect(page).toHaveURL(/\/login$/)
})

test('logs in and out with valid credentials', async ({ page }) => {
  await page.goto('/login')

  await page.getByLabel('Username').fill(USERNAME)
  await page.getByLabel('Password').fill(PASSWORD)
  await page.getByRole('button', { name: 'Log in' }).click()

  await expect(page).toHaveURL('http://localhost:5173/')
  await expect(page.getByRole('heading', { name: 'Customer Support Dashboard' })).toBeVisible()

  await page.getByRole('button', { name: 'Logout' }).click()

  await expect(page).toHaveURL(/\/login$/)
  await page.goto('/')
  await expect(page).toHaveURL(/\/login$/)
})
