import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'
import { chromium } from 'playwright-core'

const __filename = fileURLToPath(import.meta.url)
const __dirname = path.dirname(__filename)
const projectRoot = path.resolve(__dirname, '..', '..', '..')
const imageDir = path.join(projectRoot, 'thesis_assets', 'images')
const noteFile = path.join(projectRoot, 'thesis_assets', 'notes', 'screenshot_log.md')
const baseUrl = process.env.BASE_URL || 'http://localhost:3000'
const apiBase = process.env.API_BASE || 'http://localhost:8080/api'
const chromePath = '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome'

const credentials = {
  parent: { account: 'parent_demo', password: '123456', label: '家长账号' },
  doctor: { account: 'doctor_demo', password: '123456', label: '医生账号' },
  admin: { account: 'admin_demo', password: '123456', label: '管理员账号' }
}

const shots = []

function nowString() {
  return new Date().toLocaleString('zh-CN', {
    timeZone: 'Asia/Shanghai',
    hour12: false
  })
}

async function ensureOk(response, message) {
  if (!response.ok) {
    throw new Error(`${message}: ${response.status} ${response.statusText}`)
  }
  return response.json()
}

async function loginByApi(role) {
  const res = await fetch(`${apiBase}/user/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(credentials[role])
  })
  const json = await ensureOk(res, `登录失败(${role})`)
  if (json.code !== 200) {
    throw new Error(`登录失败(${role}): ${json.message || '未知错误'}`)
  }
  return json.data
}

async function getWithToken(token, url) {
  const res = await fetch(url, {
    headers: { Authorization: `Bearer ${token}` }
  })
  const json = await ensureOk(res, `请求失败: ${url}`)
  if (json.code !== 200) {
    throw new Error(`请求失败: ${url} ${json.message || ''}`.trim())
  }
  return json.data
}

async function injectAuth(page, auth) {
  await page.goto(`${baseUrl}/login`, { waitUntil: 'domcontentloaded' })
  await page.evaluate(data => {
    localStorage.setItem('token', data.token)
    localStorage.setItem('userInfo', JSON.stringify(data.userInfo))
  }, auth)
}

async function screenshot(page, fileName, pagePath, accountLabel, purpose, options = {}) {
  await page.goto(`${baseUrl}${pagePath}`, { waitUntil: 'networkidle' })
  if (options.waitFor) {
    await page.waitForSelector(options.waitFor, { timeout: 15000 })
  }
  if (options.afterLoad) {
    await options.afterLoad(page)
  }
  await page.waitForTimeout(options.delay ?? 1200)
  const output = path.join(imageDir, fileName)
  await page.screenshot({ path: output })
  shots.push({
    fileName,
    pagePath,
    accountLabel,
    purpose,
    timestamp: nowString()
  })
}

async function createBrowser() {
  return chromium.launch({
    executablePath: chromePath,
    headless: true
  })
}

async function capture() {
  fs.mkdirSync(imageDir, { recursive: true })
  fs.mkdirSync(path.dirname(noteFile), { recursive: true })

  const browser = await createBrowser()

  try {
    const loginPage = await browser.newPage({ viewport: { width: 1440, height: 900 } })
    await loginPage.goto(`${baseUrl}/login`, { waitUntil: 'networkidle' })
    await loginPage.waitForTimeout(800)
    await loginPage.screenshot({ path: path.join(imageDir, 'shot01_login.png') })
    shots.push({
      fileName: 'shot01_login.png',
      pagePath: '/login',
      accountLabel: '未登录',
      purpose: '实现展示 / 测试证明',
      timestamp: nowString()
    })
    await loginPage.close()

    const parentAuth = await loginByApi('parent')
    const parentPage = await browser.newPage({ viewport: { width: 1440, height: 900 } })
    await injectAuth(parentPage, parentAuth)
    const myConsultations = await getWithToken(parentAuth.token, `${apiBase}/consultation/my?page=1&size=10`)
    const consultationId = myConsultations?.list?.[0]?.id || 1

    await screenshot(parentPage, 'shot02_parent_home.png', '/home', credentials.parent.label, '实现展示 / 测试证明')
    await screenshot(parentPage, 'shot03_parent_profile_family.png', '/user/family', credentials.parent.label, '实现展示 / 测试证明')
    await screenshot(parentPage, 'shot04_maternal_profile.png', '/maternal/profile', credentials.parent.label, '实现展示 / 测试证明')
    await screenshot(parentPage, 'shot05_child_growth.png', '/child/growth', credentials.parent.label, '实现展示 / 测试证明', {
      waitFor: '.chart',
      delay: 1800
    })
    await screenshot(parentPage, 'shot06_appointment_list.png', '/appointment/list', credentials.parent.label, '实现展示 / 测试证明')
    await screenshot(parentPage, 'shot07_consultation_detail.png', `/consultation/detail/${consultationId}`, credentials.parent.label, '实现展示 / 测试证明')
    await screenshot(parentPage, 'shot08_reminder_center.png', '/reminder/list', credentials.parent.label, '实现展示 / 测试证明')
    await parentPage.close()

    const doctorAuth = await loginByApi('doctor')
    const doctorPage = await browser.newPage({ viewport: { width: 1440, height: 900 } })
    await injectAuth(doctorPage, doctorAuth)
    await screenshot(doctorPage, 'shot09_doctor_dashboard.png', '/doctor/dashboard', credentials.doctor.label, '实现展示 / 测试证明')
    await screenshot(doctorPage, 'shot10_doctor_maternal_push.png', '/doctor/maternal-list', credentials.doctor.label, '实现展示 / 测试证明', {
      afterLoad: async page => {
        await page.waitForSelector('.el-table__body', { timeout: 15000 })
        await page.waitForTimeout(2500)
        const pushButton = page.locator('button:has-text("推送提醒"), .el-button:has-text("推送提醒")').first()
        await pushButton.waitFor({ timeout: 15000 })
        await pushButton.click()
      },
      delay: 1500
    })
    await doctorPage.close()

    const adminAuth = await loginByApi('admin')
    const adminPage = await browser.newPage({ viewport: { width: 1440, height: 900 } })
    await injectAuth(adminPage, adminAuth)
    await screenshot(adminPage, 'shot11_admin_user_manage.png', '/admin/user-manage', credentials.admin.label, '实现展示 / 测试证明')
    await screenshot(adminPage, 'shot12_admin_content_manage.png', '/admin/content-manage', credentials.admin.label, '实现展示 / 测试证明')
    await adminPage.close()
  } finally {
    await browser.close()
  }

  const lines = [
    '# 截图记录',
    '',
    '| 图片文件 | 使用账号 | 页面路径 | 截图时间 | 用途 |',
    '| --- | --- | --- | --- | --- |',
    ...shots.map(item => `| ${item.fileName} | ${item.accountLabel} | ${item.pagePath} | ${item.timestamp} | ${item.purpose} |`)
  ]
  fs.writeFileSync(noteFile, `${lines.join('\n')}\n`, 'utf8')
  console.log(`已生成 ${shots.length} 张截图`)
}

capture().catch(error => {
  console.error(error)
  process.exit(1)
})
