import { charityClubs, creditLevelOf } from '../constants.js'
import { activeItems, items } from './catalog-data.js'
import { current } from './catalog-routes.js'
import { creditLogs, itemPublishers, messages, reports, reviews } from './community-data.js'
import { activities, donations, orders } from './exchange-data.js'
import { fail, paginate } from './shared.js'

let nextActivityId = 4
let nextJoinNo = 2001

function nextCertNo() {
  const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789'
  let code = 'CLD202611'
  for (let i = 0; i < 8; i++) {
    code += chars[Math.floor(Math.random() * chars.length)]
  }
  return code
}

export function exchangeRoutes(path, method, params, id) {
  // ---- 流转单 ----
  if (path === '/orders' && method === 'POST') {
    const targetItem = items.find((item) => item.itemId === Number(params.itemId))
    const offerItem = params.offerItemId ? items.find((item) => item.itemId === Number(params.offerItemId)) : null
    const ownerPub = targetItem ? itemPublishers[targetItem.ownerId] : null
    const order = {
      orderId: orders.length + 1,
      orderNo: 'CL2026' + String(11220000 + orders.length + 1),
      itemId: targetItem?.itemId ?? Number(params.itemId),
      itemTitle: targetItem?.title || '闲置物品',
      tradeMode: params.tradeMode || targetItem?.tradeMode || 'consign',
      offerItemId: offerItem?.itemId ?? null,
      offerItemTitle: offerItem?.title || '',
      orderStatus: 0,
      appointTime: '',
      appointPlace: '',
      closeReason: '',
      fromUserId: current.userId,
      fromUserName: current.realName || current.username,
      fromCredit: current.creditScore,
      toUserId: targetItem?.ownerId ?? 11,
      toUserName: ownerPub?.nickname || '对方同学',
      toCredit: ownerPub?.creditScore ?? 92,
      createTime: '2026-11-22 10:20:00',
      confirmTime: '',
      reviewed: false,
    }
    orders.unshift(order)
    return { orderId: order.orderId, orderNo: order.orderNo }
  }
  if (path === '/orders/mine' && method === 'GET') {
    const key = params.roleType === 'to' ? 'toUserId' : 'fromUserId'
    let list = orders.filter((order) => order[key] === current.userId)
    if (params.orderStatus !== undefined && params.orderStatus !== '')
      list = list.filter((order) => order.orderStatus === Number(params.orderStatus))
    return paginate(list, params)
  }
  if (/^\/orders\/\d+$/.test(path) && method === 'GET') {
    const order = orders.find((row) => row.orderId === id(/^\/orders\/(\d+)$/))
    if (!order) fail('流转单不存在')
    const item = items.find((row) => row.itemId === order.itemId || row.title === order.itemTitle)
    const offerItem = order.offerItemId ? items.find((row) => row.itemId === order.offerItemId) : null
    return { ...order, item, offerItem }
  }
  if (/^\/orders\/\d+\/(confirm|cancel|verify|appointment)$/.test(path) && method === 'POST') {
    const match = path.match(/^\/orders\/(\d+)\/(\w+)$/)
    const order = orders.find((row) => row.orderId === Number(match[1]))
    if (!order) fail('流转单不存在')
    if (match[2] === 'confirm') {
      order.orderStatus = 1
      order.confirmTime = '2026-11-22 10:30:00'
    } else if (match[2] === 'cancel') {
      order.orderStatus = 4
      order.closeReason = params.closeReason || '用户取消'
    } else if (match[2] === 'verify') {
      order.orderStatus = 3
    } else if (match[2] === 'appointment') {
      order.appointTime = params.appointTime
      order.appointPlace = params.appointPlace
      order.orderStatus = 2
    }
    return null
  }

  // ---- 评价 ----
  if (path === '/reviews' && method === 'GET') return paginate(reviews, params)
  if (path === '/reviews' && method === 'POST') {
    const order = orders.find((row) => row.orderId === Number(params.orderId))
    if (order) order.reviewed = true
    const tagList = String(params.tags || '')
      .split(/[,，\s]+/)
      .filter(Boolean)
    reviews.unshift({
      reviewId: reviews.length + 1,
      reviewerName: current.realName || current.username,
      score: Number(params.score),
      tags: tagList,
      content: params.content,
      createTime: '2026-11-22 10:40:00',
    })
    return null
  }

  // ---- 信用 ----
  if (path === '/credits/logs') {
    return {
      creditScore: current.creditScore,
      level: creditLevelOf(current.creditScore),
      avgScore: 4.7,
      reviewCount: reviews.length,
      tags: [
        { label: '准时守约', count: 8 },
        { label: '描述一致', count: 7 },
        { label: '沟通顺畅', count: 6 },
        { label: '成色很新', count: 4 },
      ],
      ...paginate(creditLogs, params),
    }
  }
  if (path === '/credits/appeals' && method === 'POST') {
    const log = creditLogs.find((row) => row.creditLogId === Number(params.creditLogId))
    if (!log) fail('积分流水不存在')
    if (log.appealStatus != null) fail('该条扣分记录已提交过申诉')
    log.appealStatus = 0
    reports.unshift({
      reportId: reports.length + 1,
      createTime: '2026-11-22 10:45:00',
      reportType: '积分申诉',
      targetTitle: '信用流水 #' + log.creditLogId + (log.orderNo ? '（' + log.orderNo + '）' : ''),
      reportContent: '[creditLogId=' + log.creditLogId + '] ' + (params.reason || ''),
      handleStatus: 0,
      reporterName: current.realName || current.username,
    })
    return null
  }

  // ---- 捐赠 ----
  if (path === '/donations/verify') {
    const cert = String(params.certificateNo || '').trim()
    if (!/^CLD\d{6}[A-HJ-NP-Z2-9]{8}$/.test(cert)) return { valid: false, certificateNo: cert }
    const donation = donations.find((row) => row.certificateNo === cert && row.auditStatus === 1)
    if (!donation) return { valid: false, certificateNo: cert }
    return {
      valid: true,
      certificateNo: donation.certificateNo,
      itemTitle: donation.title,
      donorMasked: (donation.donorName || '林')[0] + '**',
      clubName: donation.clubName,
      auditTime: donation.createTime,
    }
  }
  if (path === '/donations' && method === 'GET') {
    let list = [...donations]
    if (params.auditStatus !== undefined && params.auditStatus !== '')
      list = list.filter((row) => row.auditStatus === Number(params.auditStatus))
    return paginate(list, params)
  }
  if (path === '/donations' && method === 'POST') {
    const targetItem = items.find((item) => item.itemId === Number(params.itemId))
    const targetClub = charityClubs.find((c) => c.clubId === Number(params.clubId)) || charityClubs[0]
    donations.unshift({
      donationId: donations.length + 1,
      clubId: targetClub.clubId,
      clubName: targetClub.clubName,
      title: targetItem?.title || '闲置物品',
      donorName: current.realName || current.username,
      campus: targetItem?.campus || current.campus,
      conditionLevel: targetItem?.conditionLevel || '九成新',
      coverUrl: targetItem?.coverUrl || '',
      auditStatus: 0,
      auditRemark: '',
      certificateNo: '',
      createTime: '2026-11-22 10:30:00',
      itemId: Number(params.itemId),
      remark: params.remark || '',
    })
    return null
  }
  if (/^\/donations\/\d+\/audit$/.test(path) && method === 'POST') {
    const donation = donations.find((row) => row.donationId === id(/^\/donations\/(\d+)\/audit$/))
    if (!donation) fail('捐赠记录不存在')
    donation.auditStatus = params.pass ? 1 : 2
    donation.auditRemark = params.auditRemark || ''
    if (params.pass) donation.certificateNo = nextCertNo()
    return null
  }

  // ---- 消息 ----
  if (path === '/messages/unread-count') return { unreadCount: messages.filter((row) => !row.isRead).length }
  if (path === '/messages' && method === 'GET') {
    let list = [...messages]
    if (params.notifyType) list = list.filter((row) => row.notifyType === params.notifyType)
    if (params.isRead !== undefined && params.isRead !== '')
      list = list.filter((row) => row.isRead === (params.isRead === 'true' || params.isRead === true || params.isRead === '1' || params.isRead === 1))
    return paginate(list, params)
  }
  if (path === '/messages/read' && method === 'POST') {
    if (params.all) messages.forEach((row) => (row.isRead = true))
    else {
      const message = messages.find((row) => row.notifyId === Number(params.notifyId))
      if (message) message.isRead = true
    }
    return { unreadCount: messages.filter((row) => !row.isRead).length }
  }

  // ---- 集市活动 ----
  if (path === '/activities' && method === 'GET') {
    let list = [...activities]
    if (params.campus) list = list.filter((row) => row.campus === params.campus)
    if (params.status !== undefined && params.status !== '') list = list.filter((row) => row.status === Number(params.status))
    return paginate(list, params)
  }
  if (path === '/activities' && method === 'POST') {
    const activityId = Number(params.activityId)
    const existing = activities.find((row) => row.activityId === activityId)
    if (existing) {
      Object.assign(existing, params, { activityId })
      return { activityId }
    }
    const activity = {
      activityId: nextActivityId++,
      title: params.title,
      organizer: current.realName || '绿源公益社',
      tag: '校园集市',
      campus: params.campus,
      location: params.location,
      startTime: params.startTime,
      endTime: params.endTime,
      quota: Number(params.quota) || 1,
      remainQuota: Number(params.quota) || 1,
      creatorId: current.userId,
      status: Number(params.status) || 0,
      description: params.description || '',
      joined: false,
      items: [],
    }
    activities.unshift(activity)
    return { activityId: activity.activityId }
  }
  if (/^\/activities\/\d+$/.test(path) && method === 'GET') {
    const activity = activities.find((row) => row.activityId === id(/^\/activities\/(\d+)$/))
    if (!activity) fail('活动不存在')
    return { ...activity, items: activeItems().slice(0, 4) }
  }
  if (/^\/activities\/\d+\/join$/.test(path) && method === 'POST') {
    const activity = activities.find((row) => row.activityId === id(/^\/activities\/(\d+)\/join$/))
    if (!activity) fail('活动不存在')
    if (activity.status !== 1) fail('该活动当前不在报名阶段')
    if (activity.remainQuota <= 0) fail('名额已满')
    activity.remainQuota -= 1
    activity.joined = true
    return { remainQuota: activity.remainQuota, joinNo: 'ACT202611' + String(nextJoinNo++) }
  }
}
