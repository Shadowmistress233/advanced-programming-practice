import appointmentQrUrl from '../assets/appointment-code.png'
import { donations } from './exchange-data.js'
import { fail } from './shared.js'

function textBlob(content, type) {
  return new Blob([content], { type })
}

export async function mockFile(path) {
  if (/^\/orders\/\d+\/qrcode$/.test(path)) {
    const resp = await fetch(appointmentQrUrl)
    return resp.blob()
  }
  if (path === '/admin/dashboard/export')
    return textBlob('校区,发布时间,成交时间\n本部,2026-11-20,2026-11-20\n', 'application/vnd.ms-excel')
  if (/^\/donations\/\d+\/certificate$/.test(path)) {
    const donation = donations.find((row) => row.donationId === Number(path.match(/\d+/)[0]))
    return textBlob('校园循环 · 捐赠电子凭证\n编号：' + (donation?.certificateNo || '—') + '\n物品：' + (donation?.title || '—') + '\n', 'application/pdf')
  }
  return fail('演示数据暂未覆盖该文件接口：' + path)
}
