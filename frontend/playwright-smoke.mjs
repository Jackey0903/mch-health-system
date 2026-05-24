import { chromium } from 'playwright-core'

const baseUrl = 'http://localhost:3000'
const credentials = {
  parent: { account: 'parent_demo', password: '123456' },
  doctor: { account: 'doctor_demo', password: '123456' },
  admin: { account: 'admin_demo', password: '123456' }
}

const roleRoutes = {
  parent: [
    '/home',
    '/user/profile',
    '/user/family',
    '/maternal/profile',
    '/maternal/checkup',
    '/maternal/delivery',
    '/child/profile',
    '/child/growth',
    '/child/vaccine',
    '/appointment/list',
    '/consultation/list',
    '/consultation/create',
    '/reminder/list',
    '/knowledge/list'
  ],
  doctor: [
    '/home',
    '/doctor/dashboard',
    '/doctor/maternal-list',
    '/doctor/child-list',
    '/appointment/list',
    '/consultation/list'
  ],
  admin: [
    '/home',
    '/admin/user-manage',
    '/admin/role-manage',
    '/admin/content-manage',
    '/admin/statistics',
    '/knowledge/list'
  ]
}

async function login(page, account, password) {
  await page.goto(`${baseUrl}/login`, { waitUntil: 'networkidle' })
  await page.getByPlaceholder('用户名/手机号').fill(account)
  await page.getByPlaceholder('密码').fill(password)
  await page.getByRole('button', { name: '登录' }).click()
  await page.waitForURL('**/home', { timeout: 15000 })
}

async function runRole(role) {
  const browser = await chromium.launch({
    executablePath: '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome',
    headless: true
  })
  const page = await browser.newPage()
  const failures = []
  const consoleErrors = []

  page.on('response', async response => {
    if (response.status() >= 400) {
      failures.push({
        status: response.status(),
        url: response.url()
      })
    }
  })

  page.on('console', msg => {
    if (msg.type() === 'error') {
      consoleErrors.push(msg.text())
    }
  })

  await login(page, credentials[role].account, credentials[role].password)

  for (const route of roleRoutes[role]) {
    await page.goto(`${baseUrl}${route}`, { waitUntil: 'networkidle' })
    await page.waitForTimeout(800)
  }

  if (role === 'parent') {
    await page.goto(`${baseUrl}/user/family`, { waitUntil: 'networkidle' })
    await page.getByRole('button', { name: '添加成员' }).click()
    await page.getByLabel('姓名').fill('自动化测试成员')
    await page.getByLabel('关系').click()
    await page.getByRole('option', { name: '其他' }).click()
    await page.getByRole('button', { name: '保存' }).click()
    await page.waitForTimeout(1200)

    await page.goto(`${baseUrl}/consultation/create`, { waitUntil: 'networkidle' })
    await page.getByLabel('咨询分类').click()
    await page.getByRole('option', { name: '孕期保健' }).click()
    await page.getByLabel('咨询标题').fill('自动化测试咨询')
    await page.getByLabel('问题描述').fill('这是一次自动化烟雾测试咨询，用于验证页面和接口联通。')
    await page.getByRole('button', { name: '提交咨询' }).click()
    await page.waitForTimeout(1500)
  }

  if (role === 'doctor') {
    await page.goto(`${baseUrl}/doctor/dashboard`, { waitUntil: 'networkidle' })
    await page.waitForTimeout(1000)
  }

  if (role === 'admin') {
    await page.goto(`${baseUrl}/admin/user-manage`, { waitUntil: 'networkidle' })
    await page.waitForTimeout(1000)
  }

  await browser.close()

  return {
    role,
    failures,
    consoleErrors
  }
}

const results = []
for (const role of Object.keys(roleRoutes)) {
  results.push(await runRole(role))
}

console.log(JSON.stringify(results, null, 2))
