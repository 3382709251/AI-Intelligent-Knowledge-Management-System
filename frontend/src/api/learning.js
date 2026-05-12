import request from './request'

export function getLearningStats() {
  return request.get('/learning/stats')
}
