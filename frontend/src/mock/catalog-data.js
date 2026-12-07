import { pickupPoints } from '../constants.js'

export const categories = [
  {
    id: 1,
    categoryName: '教材书籍',
    children: [
      { id: 11, categoryName: '专业教材' },
      { id: 12, categoryName: '考研资料' },
      { id: 13, categoryName: '课外读物' },
    ],
  },
  {
    id: 2,
    categoryName: '数码电子',
    children: [
      { id: 21, categoryName: '电脑配件' },
      { id: 22, categoryName: '手机周边' },
    ],
  },
  {
    id: 3,
    categoryName: '生活用品',
    children: [
      { id: 31, categoryName: '宿舍电器' },
      { id: 32, categoryName: '日用杂物' },
    ],
  },
  { id: 4, categoryName: '运动器材', children: [{ id: 41, categoryName: '球类器械' }] },
]

const rawItems = [
  ['《数据结构与算法分析》C 语言版', '本部', '九成新', 1, 'consign', '', 28, '专业教材', 11, '书角有轻微折痕，无笔记。'],
  ['罗技 M330 静音无线鼠标', '本部', '九成新', 1, 'consign', '', 45, '电脑配件', 21, '大一购入，换机械键盘后闲置。'],
  ['小米 20000mAh 移动电源', '新校区', '七成新', 1, 'consign', '', 55, '手机周边', 22, '容量正常，附原装数据线。'],
  ['大学英语四级真题集（近五年）', '铁道', '全新', 1, 'exchange', '考研数学全套资料', 0, '考研资料', 12, '买重复了，未拆封。'],
  ['折叠自行车 20 寸', '湘雅', '可用', 1, 'exchange', '自行车或电动车', 0, '日用杂物', 32, '毕业转手，车锁一并给。'],
  ['罗技 K380 蓝牙键盘', '本部', '九成新', 1, 'consign', '', 89, '电脑配件', 21, '三设备切换正常。'],
  ['电工实验箱（含全套元器件）', '新校区', '七成新', 1, 'exchange', '模电实验箱', 0, '专业教材', 11, '元器件基本齐全。'],
  ['羽毛球拍一对（含球）', '本部', '九成新', 1, 'consign', '', 60, '球类器械', 41, '拉的 24 磅线，打过两次。'],
  ['机械制图工具套装', '铁道', '全新', 1, 'exchange', '绘图板或测绘仪器', 0, '专业教材', 11, '课程结束后一直放着。'],
  ['可调光护眼台灯', '湘雅', '七成新', 1, 'consign', '', 35, '宿舍电器', 31, '三档调光，宿舍限电可用。'],
  ['考研数学一全套资料', '本部', '九成新', 1, 'exchange', '英语政治全套资料', 0, '考研资料', 12, '含讲义与真题册。'],
  ['保温杯 500ml', '新校区', '全新', 1, 'consign', '', 25, '日用杂物', 32, '活动发的，用不上。'],
]

// 实物图片放在 frontend/public/picture/ 下，按物品标题关键字匹配。
const coverFiles = [
  ['数据结构与算法分析', '数据结构与算法分析.png'],
  ['罗技 M330', '罗技鼠标.png'],
  ['小米', '小米移动电源.png'],
  ['大学英语四级', '大学英语四级真题.png'],
  ['折叠自行车', '折叠自行车.png'],
  ['罗技 K380', '罗技键盘.png'],
  ['电工实验箱', '电工试验箱.png'],
  ['羽毛球拍', '羽毛球拍.png'],
  ['机械制图工具套装', '机械制图工具套装.png'],
  ['可调光护眼台灯', '可调光护眼台灯.png'],
  ['考研数学一', '考研数学一全套资料.png'],
  ['保温杯', '保温杯.png'],
]
export const coverOf = (title) => {
  const hit = coverFiles.find(([key]) => title.includes(key))
  return hit ? new URL('picture/' + hit[1], location.href).href : ''
}

const placeByCampus = {
  本部: '本部图书馆南门（有监控）',
  新校区: 'B栋教学楼大门口',
  铁道: '三舍楼下服务点',
  湘雅: '二食堂门口',
}

export const items = rawItems.map(
  ([title, campus, conditionLevel, status, tradeMode, expectItem, price, categoryName, categoryId, description], index) => ({
    itemId: index + 1,
    title,
    campus,
    conditionLevel,
    status,
    tradeMode,
    expectItem,
    price,
    categoryName,
    categoryId,
    description,
    tradePlace: placeByCampus[campus] || pickupPoints[0],
    ownerId: [8, 9].includes(index + 1) ? 1 : 10 + index,
    favorited: false,
    coverUrl: coverOf(title),
    images: coverOf(title) ? [coverOf(title)] : [],
    createTime: '2026-11-' + String(19 - (index % 5)).padStart(2, '0') + ' 1' + (index % 10) + ':20:00',
  }),
)
items.push(
  {
    itemId: 13,
    title: '宿舍小冰箱 60L',
    campus: '本部',
    conditionLevel: '七成新',
    status: 0,
    tradeMode: 'consign',
    expectItem: '',
    price: 180,
    categoryName: '宿舍电器',
    categoryId: 31,
    description: '毕业转手，制冷正常。',
    tradePlace: '三舍楼下服务点',
    ownerId: 1,
    favorited: false,
    coverUrl: '',
    images: [],
    createTime: '2026-11-20 09:12:00',
  },
  {
    itemId: 15,
    title: 'Adobe 全家桶账号（半年）',
    campus: '新校区',
    conditionLevel: '全新',
    status: 0,
    tradeMode: 'consign',
    expectItem: '',
    price: 60,
    categoryName: '电脑配件',
    categoryId: 21,
    description: '账号类物品，请审核是否允许上架。',
    tradePlace: 'B栋教学楼大门口',
    ownerId: 11,
    favorited: false,
    coverUrl: '',
    images: [],
    createTime: '2026-11-21 08:40:00',
  },
  {
    itemId: 16,
    title: '大学物理实验报告模板合集',
    campus: '铁道',
    conditionLevel: '九成新',
    status: 0,
    tradeMode: 'exchange',
    expectItem: '线性代数笔记',
    price: 0,
    categoryName: '专业教材',
    categoryId: 11,
    description: '含 12 个实验的完整报告。',
    tradePlace: '三舍楼下服务点',
    ownerId: 12,
    favorited: false,
    coverUrl: '',
    images: [],
    createTime: '2026-11-20 21:15:00',
  },
  {
    itemId: 14,
    title: '旧床垫 1.9×0.9',
    campus: '铁道',
    conditionLevel: '可用',
    status: 4,
    tradeMode: 'consign',
    expectItem: '',
    price: 30,
    categoryName: '日用杂物',
    categoryId: 32,
    description: '已下架。',
    tradePlace: '三舍楼下服务点',
    ownerId: 1,
    favorited: false,
    coverUrl: '',
    images: [],
    createTime: '2026-11-15 16:40:00',
  },
)

export function activeItems() {
  return items.filter((item) => item.status === 1)
}
