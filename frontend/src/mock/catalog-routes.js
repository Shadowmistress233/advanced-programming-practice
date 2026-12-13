import { activeItems, categories, coverOf, items } from './catalog-data.js'
import { accounts, itemPublishers, reports } from './community-data.js'
import { skills } from './exchange-data.js'
import { fail, paginate } from './shared.js'

export let current = accounts.student
let signedOut = false
let nextItemId = 100
let nextSkillId = 7

function categoryName(id) {
  for (const parent of categories) {
    for (const child of parent.children || []) if (child.id === Number(id)) return child.categoryName
    if (parent.id === Number(id)) return parent.categoryName
  }
  return ''
}

function profileOf(account) {
  const { userId, username, realName, role, campus, college, studentNo, authStatus, creditScore } = account
  return { userId, username, realName, role, campus, college, studentNo, authStatus, creditScore }
}

const recReasons = [
  '同校区热门',
  '匹配你的「数码配件」兴趣',
  '匹配你的「考研教材」兴趣',
  '高信用发布 · 成色极佳',
  '近 7 天热度上升',
  '本学期刚需教材',
  '同学院同学发布',
  '支持校内自提点面交',
]

export function catalogRoutes(path, method, params, id) {
  // ---- 认证与账号 ----
  if (path === '/auth/login' && method === 'POST') {
    const account = accounts[params.role] || accounts.student
    signedOut = false
    current = account
    return profileOf(account)
  }
  if (path === '/auth/logout' && method === 'POST') {
    signedOut = true
    current = accounts.student
    return null
  }
  if (path === '/users/me') {
    if (signedOut) fail('登录状态已失效，请重新登录')
    return profileOf(current)
  }
  if (path === '/users/me/profile' && method === 'POST') {
    Object.assign(current, { campus: params.campus, college: params.college })
    return profileOf(current)
  }
  if (path === '/users/me/password' && method === 'POST') {
    if (params.newPassword !== params.confirmPassword) fail('两次新密码不一致')
    return null
  }

  // ---- 首页与分类 ----
  if (path === '/recommendations') {
    return activeItems()
      .slice(0, 8)
      .map((item, idx) => ({ ...item, reason: recReasons[idx % recReasons.length] }))
  }
  if (path === '/categories/tree') return categories

  // ---- 物品 ----
  if (path === '/items' && method === 'GET') {
    const keyword = (params.keyword || '').trim()
    let list = activeItems()
    if (params.campus) list = list.filter((item) => item.campus === params.campus)
    if (params.categoryId) {
      const cid = Number(params.categoryId)
      const parent = categories.find((c) => c.id === cid)
      const childIds = parent ? (parent.children || []).map((c) => c.id) : []
      list = list.filter((item) => item.categoryId === cid || childIds.includes(item.categoryId))
    }
    if (params.conditionLevel) list = list.filter((item) => item.conditionLevel === params.conditionLevel)
    if (params.tradeMode) list = list.filter((item) => item.tradeMode === params.tradeMode)
    if (params.minPrice) list = list.filter((item) => Number(item.price) >= Number(params.minPrice))
    if (params.maxPrice) list = list.filter((item) => Number(item.price) <= Number(params.maxPrice))
    if (keyword)
      list = list.filter((item) => (item.title + item.description + item.categoryName).includes(keyword))
    if (params.sort === 'price_asc') list = [...list].sort((a, b) => a.price - b.price)
    else if (params.sort === 'price_desc') list = [...list].sort((a, b) => b.price - a.price)
    else if (params.sort === 'hot') list = [...list].sort((a, b) => b.itemId - a.itemId)
    else list = [...list].sort((a, b) => b.itemId - a.itemId)
    return { ...paginate(list, params), fallbackList: activeItems().slice(0, 4) }
  }
  if (path === '/items/mine' && method === 'GET') {
    let list = items.filter((item) => item.ownerId === current.userId)
    if (params.status !== undefined && params.status !== '') list = list.filter((item) => item.status === Number(params.status))
    return paginate(list, params)
  }
  if (path === '/items' && method === 'POST') {
    const field = (key) => (params instanceof FormData ? params.get(key) ?? '' : params[key] ?? '')
    const editId = Number(field('itemId'))
    if (editId) {
      const existing = items.find((row) => row.itemId === editId)
      if (!existing) fail('物品不存在')
      Object.assign(existing, {
        title: String(field('title')) || existing.title,
        campus: String(field('campus')) || existing.campus,
        conditionLevel: String(field('conditionLevel')) || existing.conditionLevel,
        tradeMode: String(field('tradeMode') || existing.tradeMode),
        expectItem: String(field('expectItem')),
        price: Number(field('price')) || 0,
        categoryId: Number(field('categoryId')) || existing.categoryId,
        categoryName: categoryName(field('categoryId')) || existing.categoryName,
        description: String(field('description')),
        tradePlace: String(field('tradePlace')),
        status: 0,
      })
      return existing
    }
    const item = {
      itemId: nextItemId++,
      title: String(field('title')),
      campus: String(field('campus')),
      conditionLevel: String(field('conditionLevel')),
      status: 0,
      tradeMode: String(field('tradeMode') || 'consign'),
      expectItem: String(field('expectItem')),
      price: Number(field('price')) || 0,
      categoryId: Number(field('categoryId')) || 11,
      categoryName: categoryName(field('categoryId')),
      description: String(field('description')),
      tradePlace: String(field('tradePlace')),
      ownerId: current.userId,
      favorited: false,
      coverUrl: coverOf(String(field('title'))),
      images: coverOf(String(field('title'))) ? [coverOf(String(field('title')))] : [],
      createTime: '2026-11-22 10:00:00',
    }
    if (!item.title) fail('物品标题不能为空')
    items.unshift(item)
    return item
  }
  if (/^\/items\/\d+$/.test(path) && method === 'GET') {
    const item = items.find((row) => row.itemId === id(/^\/items\/(\d+)$/))
    if (!item) fail('物品不存在或已下架')
    const publisher = itemPublishers[item.ownerId]
    const isOwner = !signedOut && sessionStorage.getItem('campus-session') && item.ownerId === current.userId
    if (item.status === 1 && !isOwner) item.viewCount = (item.viewCount ?? 0) + 1
    return {
      ...item,
      sellerNickname: publisher?.nickname || '校内同学',
      sellerCampus: publisher?.campus || item.campus,
      sellerCreditScore: publisher?.creditScore ?? 90,
      viewCount: item.viewCount ?? 1,
    }
  }
  if (/^\/items\/\d+\/favorite$/.test(path) && method === 'POST') {
    const item = items.find((row) => row.itemId === id(/^\/items\/(\d+)\/favorite$/))
    if (!item) fail('物品不存在')
    item.favorited = !item.favorited
    return { favorited: item.favorited }
  }
  if (/^\/items\/\d+\/state$/.test(path) && method === 'POST') {
    const itemId = id(/^\/items\/(\d+)\/state$/)
    const item = items.find((row) => row.itemId === itemId)
    if (!item) fail('物品不存在')
    if (params.action === 'offShelf') item.status = 4
    else if (params.action === 'delete') items.splice(items.indexOf(item), 1)
    return null
  }

  // ---- 举报 ----
  if (path === '/reports' && method === 'POST') {
    reports.unshift({
      reportId: reports.length + 1,
      createTime: '2026-11-22 10:15:00',
      reportType: params.reportType || '虚假描述',
      targetTitle: items.find((x) => x.itemId === Number(params.itemId))?.title || '物品 #' + params.itemId,
      reportContent: params.reportContent || '',
      handleStatus: 0,
      reporterName: current.realName || current.username,
    })
    return null
  }

  // ---- 技能 ----
  if (path === '/skills' && method === 'GET') {
    let list = skills.filter((skill) => skill.status === 1)
    if (params.skillType) list = list.filter((skill) => skill.skillType === Number(params.skillType))
    if (params.level) list = list.filter((skill) => skill.level === params.level)
    if (params.keyword) {
      const keyword = params.keyword.trim()
      list = list.filter((skill) => (skill.skillName + skill.description + skill.expectSkill).includes(keyword))
    }
    return paginate(list, params)
  }
  if (path === '/skills' && method === 'POST') {
    const skillId = Number(params.skillId)
    const existing = skills.find((skill) => skill.skillId === skillId)
    if (existing) {
      const { skillType: _ignoredType, ...rest } = params
      Object.assign(existing, rest, { skillId })
      return { skillId }
    }
    const sType = Number(params.skillType) || 1
    const activeCount = skills.filter(
      (s) => s.userId === current.userId && s.skillType === sType && s.status === 1,
    ).length
    if (activeCount >= 3) fail('同类有效技能最多发布 3 条，请先关闭不再需要的技能')
    const skill = {
      skillId: nextSkillId++,
      skillType: sType,
      level: params.level || '入门',
      skillName: params.skillName || '',
      expectSkill: params.expectSkill || '',
      description: params.description || '',
      status: Number(params.status ?? 1),
      userId: current.userId,
      publisherName: current.realName || current.username,
      publisherCredit: current.creditScore,
      campus: current.campus,
      complementary: '',
      matchTags: [],
    }
    skills.unshift(skill)
    return { skillId: skill.skillId }
  }
  if (/^\/skills\/\d+$/.test(path) && method === 'GET') {
    const skill = skills.find((row) => row.skillId === id(/^\/skills\/(\d+)$/))
    if (!skill) fail('技能信息不存在')
    return skill
  }
  if (/^\/skills\/\d+\/invites$/.test(path) && method === 'POST') return null
}
