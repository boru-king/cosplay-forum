import request from '@/utils/request'

export function getSensitiveWords(params) {
  return request({
    url: '/admin/sensitive-words',
    method: 'get',
    params
  })
}

export function addSensitiveWord(data) {
  return request({
    url: '/admin/sensitive-words',
    method: 'post',
    data
  })
}

export function deleteSensitiveWord(id) {
  return request({
    url: `/admin/sensitive-words/${id}`,
    method: 'delete'
  })
}

export function refreshSensitiveWords() {
  return request({
    url: '/admin/sensitive-words/refresh',
    method: 'post'
  })
}
