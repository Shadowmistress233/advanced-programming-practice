import { categories, items } from './catalog-data.js'
import { auditLogs, creditLogs, dicts, reports } from './community-data.js'
import { fail, paginate } from './shared.js'

let nextCategoryId = 50

export function adminRoutes(path, method, params, id) {
  // ---- 管理端 ----
  if (path === '/admin/dashboard') {
    const campus = params.campus
    const scale = campus ? 0.6 : 1
    return {
      kpi: {
        publishCount: Math.round(128 * scale),
        finishCount: Math.round(86 * scale),
        donationCount: Math.round(23 * scale),
        defaultRate: campus ? '3.1%' : '2.4%',
      },
      trend: [
        { statDate: '2026-11-15', publishCount: 12, finishCount: 8 },
        { statDate: '2026-11-16', publishCount: 18, finishCount: 11 },
        { statDate: '2026-11-17', publishCount: 15, finishCount: 13 },
        { statDate: '2026-11-18', publishCount: 24, finishCount: 16 },
        { statDate: '2026-11-19', publishCount: 21, finishCount: 19 },
        { statDate: '2026-11-20', publishCount: 28, finishCount: 22 },
      ].map((row) => ({
        statDate: row.statDate,
        publishCount: Math.round(row.publishCount * scale),
        finishCount: Math.round(row.finishCount * scale),
      })),
      categoryShare: { 教材书籍: 42, 数码电子: 28, 生活用品: 35, 运动器材: 18 },
      tradeModeShare: { 以物易物: 61, 低价寄售: 45 },
      funnel: { 发布: 128, 浏览: 642, 意向: 96, 成交: 86 },
    }
  }
  if (path === '/admin/audit-logs') {
    let list = [...auditLogs]
    if (params.userName) list = list.filter((row) => row.userName.includes(params.userName))
    if (params.operType) list = list.filter((row) => row.operType.includes(params.operType))
    return paginate(list, params)
  }
  if (path === '/admin/reports' && method === 'GET') {
    let list = [...reports]
    if (params.handleStatus !== undefined && params.handleStatus !== '')
      list = list.filter((row) => row.handleStatus === Number(params.handleStatus))
    if (params.reportType) list = list.filter((row) => row.reportType === params.reportType)
    return paginate(list, params)
  }
  if (/^\/admin\/reports\/\d+\/handle$/.test(path) && method === 'POST') {
    const report = reports.find((row) => row.reportId === id(/^\/admin\/reports\/(\d+)\/handle$/))
    if (!report) fail('工单不存在')
    report.handleStatus = Number(params.handleStatus)
    report.handleRemark = params.remark || ''
    if (report.reportType === '积分申诉') {
      const m = report.reportContent?.match(/\[creditLogId=(\d+)\]/)
      if (m) {
        const log = creditLogs.find((r) => r.creditLogId === Number(m[1]))
        if (log) log.appealStatus = report.handleStatus === 1 ? 1 : 2
      }
    }
    return null
  }
  if (/^\/admin\/dicts\/\w+$/.test(path) && method === 'POST') {
    const dictType = path.split('/').pop()
    const op = params.op || 'list'
    const p = params.payload || {}
    if (dictType === 'condition' && op !== 'list') {
      fail('成色为系统只读枚举，不支持增删改')
    }
    if (op === 'list') return { dictType, list: dicts[dictType] || [] }
    if (dictType === 'category') {
      if (op === 'add' && p.categoryName) {
        if (p.parentId) {
          const parent = categories.find((c) => c.id === Number(p.parentId))
          if (parent) parent.children.push({ id: nextCategoryId++, categoryName: p.categoryName })
        } else {
          categories.push({ id: nextCategoryId++, categoryName: p.categoryName, children: [] })
        }
      } else if (op === 'delete' && p.id) {
        const idx = categories.findIndex((c) => c.id === Number(p.id))
        if (idx >= 0) categories.splice(idx, 1)
        else {
          for (const parent of categories) {
            const cIdx = (parent.children || []).findIndex((c) => c.id === Number(p.id))
            if (cIdx >= 0) parent.children.splice(cIdx, 1)
          }
        }
      }
      return { dictType, list: dicts.category }
    }
    if (dictType === 'pickup_point' || dictType === 'pickup') {
      if (op === 'add' && p.name) dicts.pickup_point.push(p.name)
      else if (op === 'delete' && p.index != null) dicts.pickup_point.splice(Number(p.index), 1)
      else if (op === 'update' && p.index != null && p.name) dicts.pickup_point[Number(p.index)] = p.name
      return { dictType, list: dicts.pickup_point }
    }
    if (dictType === 'credit_rule' || dictType === 'credit') {
      if (op === 'update' && p.key) {
        const hit = dicts.credit_rule.find((r) => r.key === p.key)
        if (hit) {
          if (p.delta) hit.delta = String(p.delta)
          if (p.label) hit.label = String(p.label)
        }
      }
      return { dictType, list: dicts.credit_rule }
    }
    return { dictType, op, payload: p, list: dicts[dictType] || [] }
  }
  if (path === '/admin/items/pending') {
    let list = items.filter((item) => item.status === 0)
    if (params.campus) list = list.filter((item) => item.campus === params.campus)
    if (params.categoryId) list = list.filter((item) => item.categoryId === Number(params.categoryId))
    return paginate(list, params)
  }
  if (path === '/admin/items/audit' && method === 'POST') {
    for (const itemId of params.itemIds || []) {
      const item = items.find((row) => row.itemId === Number(itemId))
      if (!item) continue
      item.status = params.pass ? 1 : 4
      item.remark = params.reason || ''
    }
    return null
  }
}
