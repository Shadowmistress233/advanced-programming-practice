import { pickupPoints } from '../constants.js'
import { categories } from './catalog-data.js'

export const accounts = {
  student: {
    userId: 1,
    username: 'student',
    realName: '林小满',
    role: 'student',
    campus: '本部',
    college: '计算机科学与技术专业',
    studentNo: '2022214001',
    authStatus: 1,
    creditScore: 96,
  },
  club: {
    userId: 2,
    username: 'club',
    realName: '绿源公益社',
    role: 'club',
    campus: '本部',
    college: '公益社团',
    studentNo: 'C2022001',
    authStatus: 1,
    creditScore: 100,
  },
  admin: {
    userId: 3,
    username: 'admin',
    realName: '运营管理员',
    role: 'admin',
    campus: '本部',
    college: '校园服务中心',
    studentNo: 'A2022001',
    authStatus: 1,
    creditScore: 100,
  },
}

// 演示详情只返回发布人的公开昵称、校区与信用分。
export const itemPublishers = {
  1: { nickname: '林小满', campus: '本部', creditScore: accounts.student.creditScore },
  2: { nickname: '绿源公益社', campus: '本部', creditScore: accounts.club.creditScore },
  3: { nickname: '运营管理员', campus: '本部', creditScore: accounts.admin.creditScore },
  10: { nickname: '书页', campus: '本部', creditScore: 92 },
  11: { nickname: '树下等风', campus: '本部', creditScore: 89 },
  12: { nickname: '小麦', campus: '新校区', creditScore: 96 },
  13: { nickname: '青禾', campus: '铁道', creditScore: 88 },
  14: { nickname: '阿远', campus: '湘雅', creditScore: 91 },
  15: { nickname: '方糖', campus: '本部', creditScore: 84 },
  16: { nickname: '一只扳手', campus: '新校区', creditScore: 93 },
  19: { nickname: '南风', campus: '湘雅', creditScore: 90 },
  20: { nickname: '墨水瓶', campus: '本部', creditScore: 95 },
  21: { nickname: '木棉', campus: '新校区', creditScore: 87 },
}

export const messages = [
  { notifyId: 1, createTime: '2026-11-20 19:02:00', title: '流转单待确认', content: '你收到的「大学英语四级真题集」交换申请等待接单。', isRead: false, notifyType: 'order', refId: 2 },
  { notifyId: 2, createTime: '2026-11-19 11:30:00', title: '物品审核通过', content: '你发布的「罗技 M330 静音无线鼠标」已通过审核并上架，信用分 +2。', isRead: false, notifyType: 'audit', refId: 2 },
  { notifyId: 3, createTime: '2026-11-18 08:55:00', title: '信用分变动', content: '完成流转核销，信用分 +5。', isRead: true, notifyType: 'credit', refId: 3 },
  { notifyId: 4, createTime: '2026-11-17 20:14:00', title: '活动报名成功', content: '你已成功报名「新校区绿植与书籍交换日」。', isRead: true, notifyType: 'system', refId: 2 },
  { notifyId: 5, createTime: '2026-11-16 15:22:00', title: '捐赠凭证已生成', content: '捐赠编号 CLD2026119K4M7X2P 的电子凭证已生成并可下载。', isRead: true, notifyType: 'system', refId: 2 },
]

// 信用流水与标准 6 条规则对齐（+2/+5/+3/+5/-10/-15），同时呈现可申诉项（null）与待复核项（0）
export const creditLogs = [
  { creditLogId: 1, createTime: '2026-11-18 08:55:00', changeValue: 5, reasonType: 'finish', orderNo: 'CL20261112005', remark: '完成流转单 CL20261112005 面交核销', appealStatus: null },
  { creditLogId: 2, createTime: '2026-11-14 21:10:00', changeValue: -10, reasonType: 'no_show', orderNo: 'CL20261114009', remark: '流转单 CL20261114009 超预约 24 小时未核销', appealStatus: null },
  { creditLogId: 3, createTime: '2026-11-16 15:22:00', changeValue: 5, reasonType: 'donation', orderNo: 'CLD2026119K4M7X2P', remark: '公益捐赠「保温杯 500ml」审核入库', appealStatus: null },
  { creditLogId: 4, createTime: '2026-11-12 20:31:00', changeValue: 3, reasonType: 'good_review', orderNo: 'CL20261112005', remark: '收到来自「书页」的 5 星履约好评', appealStatus: null },
  { creditLogId: 5, createTime: '2026-11-06 18:10:00', changeValue: -10, reasonType: 'timeout', orderNo: 'CL20261106003', remark: '流转单 CL20261106003 爽约超时扣分', appealStatus: 0 },
  { creditLogId: 6, createTime: '2026-11-02 17:45:00', changeValue: 2, reasonType: 'publish', orderNo: 'ITEM-008', remark: '发布闲置物品通过审核上架', appealStatus: null },
]

export const reviews = [
  { reviewId: 1, reviewerName: '书页', score: 5, tags: ['准时守约', '描述一致'], content: '物品和描述完全一致，图书馆南门见面非常准时。', createTime: '2026-11-18 09:20:00' },
  { reviewId: 2, reviewerName: '小麦', score: 5, tags: ['沟通顺畅', '成色很新'], content: '沟通非常顺畅，还贴心带了包装袋，强烈推荐。', createTime: '2026-11-12 20:31:00' },
  { reviewId: 3, reviewerName: '南风', score: 4, tags: ['物品实用'], content: '东西很实用，因为下课赶过来稍微等了五分钟。', createTime: '2026-11-05 12:08:00' },
]

export const reports = [
  {
    reportId: 1,
    createTime: '2026-11-20 13:24:00',
    reportType: '虚假描述',
    targetTitle: '《高等数学》上下册合集',
    reportContent: '商品描述称全新无笔记，实际内页有多处荧光笔涂画。',
    handleStatus: 0,
    reporterName: '林小满',
  },
  {
    reportId: 2,
    createTime: '2026-11-19 10:15:00',
    reportType: '积分申诉',
    targetTitle: '信用流水 #5（CL20261106003）',
    reportContent: '[creditLogId=5] 当天校车晚点已提前站内告知对方改期，申请复核撤回超时扣分。',
    handleStatus: 0,
    reporterName: '林小满',
  },
  {
    reportId: 3,
    createTime: '2026-11-15 16:33:00',
    reportType: '违禁物品',
    targetTitle: '大功率热得快',
    reportContent: '宿舍违禁大功率发热电器，不符合校园安全规范。',
    handleStatus: 1,
    reporterName: '王思远',
    handleRemark: '已核实下架物品并扣除发布人信用分',
  },
  {
    reportId: 4,
    createTime: '2026-11-10 11:02:00',
    reportType: '恶意爽约',
    targetTitle: '流转单 CL20261109011',
    reportContent: '到达自提点等待半小时对方未现身也未回复。',
    handleStatus: 2,
    reporterName: '李佳',
    handleRemark: '双方已重新约定面交且无实际损失，驳回惩罚请求',
  },
]

export const auditLogs = [
  { logId: 1, operTime: '2026-11-20 14:05:00', operType: '物品审核', userName: '运营管理员', operDesc: '审核通过物品 2 件' },
  { logId: 2, operTime: '2026-11-20 13:41:00', operType: '工单处置', userName: '运营管理员', operDesc: '处置违禁物品举报工单 #3 并下架物品' },
  { logId: 3, operTime: '2026-11-19 10:18:00', operType: '字典维护', userName: '运营管理员', operDesc: '更新校内自提点白名单字典' },
  { logId: 4, operTime: '2026-11-18 09:02:00', operType: '用户管理', userName: '运营管理员', operDesc: '核验学生认证信息' },
  { logId: 5, operTime: '2026-11-17 16:50:00', operType: '物品审核', userName: '运营管理员', operDesc: '驳回违规物品 1 件' },
]

export const dicts = {
  category: categories,
  condition: ['全新', '九成新', '七成新', '可用'],
  pickup_point: [...pickupPoints],
  credit_rule: [
    { key: 'publish', label: '发布审核通过', delta: '+2' },
    { key: 'finish', label: '完成流转核销', delta: '+5' },
    { key: 'good_review', label: '收到履约好评', delta: '+3' },
    { key: 'donation', label: '公益捐赠审核通过', delta: '+5' },
    { key: 'no_show', label: '爽约 / 超时违约', delta: '-10' },
    { key: 'report_valid', label: '举报核实成立', delta: '-15' },
  ],
}
// 兼容旧字典 key 别名
dicts.pickup = dicts.pickup_point
dicts.credit = dicts.credit_rule
