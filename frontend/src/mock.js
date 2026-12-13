// 演示用本地假数据层：没有后端时让全部页面可交互。
// 接真实后端时把 MOCK_ENABLED 改成 false 即可恢复真实请求。
// 演示账号：student / club / admin，密码任意（6~20 位）。

import { catalogRoutes } from './mock/catalog-routes.js'
import { exchangeRoutes } from './mock/exchange-routes.js'
import { adminRoutes } from './mock/admin-routes.js'
import { fail } from './mock/shared.js'

export { mockFile } from './mock/file-routes.js'
export const MOCK_ENABLED = false

const dataRoutes = [catalogRoutes, exchangeRoutes, adminRoutes]

export async function mockData(path, method, params = {}) {
  const id = (match) => Number(path.match(match)?.[1])

  for (const route of dataRoutes) {
    const result = route(path, method, params, id)
    if (result !== undefined) return result
  }

  return fail('演示数据暂未覆盖该接口：' + method + ' ' + path)
}
