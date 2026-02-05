import request from '@/utils/request'

export function createReport(data) {
  return request({
    url: '/reports',
    method: 'post',
    data
  })
}

export function getReports(params) {
  return request({
    url: '/reports',
    method: 'get',
    params
  })
}

export function processReport(id, action, remark) {
  return request({
    url: `/reports/${id}/process`,
    method: 'post',
    params: { action, remark }
  })
}
