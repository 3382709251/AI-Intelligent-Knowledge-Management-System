import request from './request'

export function getArchive() {
  return request.get('/archive')
}

export function getMonthNotes(year, month) {
  return request.get('/archive/notes', { params: { year, month } })
}
