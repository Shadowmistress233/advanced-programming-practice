<script setup>
import { reactive, computed, ref } from 'vue'
import { AlertTriangle, BarChart3, CheckCircle2, Download, HeartHandshake, PackagePlus } from '@lucide/vue'
import { get, download, useLoad, useAction, campuses } from '../api'
import LoadState from '../components/LoadState.vue'
import TrendChart from '../components/TrendChart.vue'
import AnalyticsChart from '../components/AnalyticsChart.vue'

const filters = reactive({ campus: '', startDate: '', endDate: '' })
// 表单只负责编辑。按下“查看统计”才应用条件，导出始终使用屏幕上这份报表的范围。
const query = ref({ ...filters })
const state = useLoad(async () => {
  const report = await get('/admin/dashboard', query.value)
  // 公共请求工具仍可能在接口缺失时回退到演示数据，不能把它当作真实报表。
  if (!report?.totals || !report.startDate || !report.endDate) {
    throw new Error('统计接口未返回完整报表，请检查后端是否已部署。')
  }
  return report
}, [query])
const { busy, issue, run } = useAction()

function exportReport() {
  const { campus, startDate, endDate } = state.data.value
  const name = campus === 'ALL' ? '全校' : campus
  run(() => download('/admin/dashboard/export', `运营统计-${name}-${startDate}-${endDate}.xlsx`,
    { campus, startDate, endDate }))
}

// 用北京时间的昨天作截止日，和凌晨一点的汇总任务对齐。
function recent(days) {
  const today = new Intl.DateTimeFormat('sv-SE', { timeZone: 'Asia/Shanghai' }).format(new Date())
  const date = new Date(today + 'T00:00:00Z')
  date.setUTCDate(date.getUTCDate() - 1)
  filters.endDate = date.toISOString().slice(0, 10)
  date.setUTCDate(date.getUTCDate() - days + 1)
  filters.startDate = date.toISOString().slice(0, 10)
  query.value = { ...filters }
}

const hasData = computed(() => Object.values(state.data.value?.totals || {}).some((n) => n > 0))
const series = computed(() => {
  const t = state.data.value?.trend || []
  return Array.isArray(t)
    ? {
        dates: t.map((r) => r.statDate),
        published: t.map((r) => r.publishCount),
        completed: t.map((r) => r.finishCount),
      }
    : t
})

const toChartList = (obj) =>
  Object.entries(obj || {}).map(([name, val]) => ({
    name: val?.name ?? val?.label ?? name,
    value: Number(val?.value ?? val?.count ?? val) || 0,
  }))

const categoryList = computed(() => toChartList(state.data.value?.categoryShare))
const tradeModeList = computed(() => toChartList(state.data.value?.tradeModeShare))
const funnelList = computed(() => {
  const items = toChartList(state.data.value?.funnel)
  return items.some((item) => item.value > 0) ? items : []
})

const indicators = [
  ['publishCount', '发布总量', PackagePlus],
  ['finishCount', '流转成交', CheckCircle2],
  ['donationCount', '公益捐赠', HeartHandshake],
  ['defaultRate', '已记录违约率', AlertTriangle],
]
</script>
<template>
  <main class="wrap live dash-live">
    <header class="page-title">
      <h1>校园运营概览</h1>
      <small>按校区与起止日期聚合发布、成交、捐赠、违约率与 4 步转化漏斗</small>
    </header>
    <form class="toolbar dash-bar" @submit.prevent="query = { ...filters }">
      <label class="field">
        <span>校区</span>
        <select v-model="filters.campus">
          <option value="">全部校区</option>
          <option v-for="c in campuses" :key="c">{{ c }}</option>
        </select>
      </label>
      <label class="field">
        <span>起始日期</span>
        <input v-model="filters.startDate" type="date" :max="filters.endDate" />
      </label>
      <label class="field">
        <span>结束日期</span>
        <input v-model="filters.endDate" type="date" :min="filters.startDate" />
      </label>
      <button type="button" @click="recent(7)">近 7 天</button>
      <button type="button" @click="recent(30)">近 30 天</button>
      <button class="primary">
        <BarChart3 :size="15" :stroke-width="1.8" />
        <span>查看统计</span>
      </button>
      <button
        type="button"
        :disabled="busy || !state.data.value?.startDate"
        @click="exportReport"
      >
        <Download :size="15" :stroke-width="1.8" />
        <span>导出当前报表</span>
      </button>
    </form>
    <p v-if="issue" role="alert" class="error">{{ issue }}</p>
    <LoadState :state="state" v-slot="{ data }">
      <p v-if="data" class="muted">
        {{ data.campus === 'ALL' ? '全校' : data.campus }} · {{ data.startDate }} 至 {{ data.endDate }}
        · 有记录的日期共 {{ data.trend.length }} 天。浏览与违约仅含已采集事件，未采集期间的零值不代表没有发生。
      </p>
      <div v-if="hasData" class="stack dash-stack">
        <div class="score-strip">
          <div v-for="[key, label, Icon] in indicators" :key="key">
            <small class="kpi-label">
              <component :is="Icon" :size="14" :stroke-width="1.8" />
              <span>{{ label }}</span>
            </small>
            <h1>{{ key === 'defaultRate' ? Number(data.defaultRate).toFixed(2) + '%' : data.totals[key] }}</h1>
          </div>
        </div>
        <section class="panel dash-panel">
          <h2>发布与成交趋势</h2>
          <TrendChart v-if="series.dates?.length" :series="series" />
          <p v-else class="empty">当前区间暂无趋势数据</p>
        </section>
        <div class="three">
          <section class="panel dash-panel">
            <h2>分类占比（ECharts 饼图）</h2>
            <AnalyticsChart v-if="categoryList.length" kind="pie" :items="categoryList" />
            <p v-else class="empty">暂无数据</p>
          </section>
          <section class="panel dash-panel">
            <h2>流转方式（ECharts 环形图）</h2>
            <AnalyticsChart v-if="tradeModeList.length" kind="ring" :items="tradeModeList" />
            <p v-else class="empty">暂无数据</p>
          </section>
          <section class="panel dash-panel">
            <h2>转化漏斗（发布→浏览→意向→成交）</h2>
            <AnalyticsChart v-if="funnelList.length" kind="funnel" :items="funnelList" />
            <p v-else class="empty">暂无数据</p>
          </section>
        </div>
      </div>
      <p v-else class="empty">当前区间暂无统计数据</p>
    </LoadState>
  </main>
</template>

<style scoped>
.dash-live {
  gap: 12px;
}
.dash-bar {
  padding: 2px 0;
}
.dash-stack {
  gap: 12px;
}
.dash-panel {
  padding: 14px 18px;
}
.dash-panel h2 {
  font-size: 15.5px;
  margin-bottom: 4px;
}
.kpi-label {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}
</style>
