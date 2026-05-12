import request from './request'

export function classifyNote(noteId) {
  return request.post(`/ai/classify/${noteId}`)
}

export function tagNote(noteId) {
  return request.post(`/ai/tag/${noteId}`)
}

export function summarizeNote(noteId) {
  return request.post(`/ai/summarize/${noteId}`)
}

export function getSummary(noteId) {
  return request.get(`/ai/summary/${noteId}`)
}

export function detectRelations(noteId) {
  return request.post(`/ai/relations/${noteId}`)
}

export function getRelations(noteId) {
  return request.get(`/ai/relations/${noteId}`)
}

export function chat(data) {
  return request.post('/ai/chat', data)
}

export function analyzeNote(noteId) {
  return request.post(`/ai/analyze/${noteId}`)
}
