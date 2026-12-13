export function fail(message) {
  throw new Error(message)
}

export function paginate(list, params = {}, size = 12) {
  const pageSize = Number(params.pageSize) || size
  const pageNum = Number(params.page) || 1
  const start = (pageNum - 1) * pageSize
  return {
    list: list.slice(start, start + pageSize),
    total: list.length,
    pages: Math.max(1, Math.ceil(list.length / pageSize)),
  }
}
