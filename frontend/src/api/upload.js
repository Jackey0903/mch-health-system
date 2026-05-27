import request from '@/utils/request'

export function uploadVideo(file) {
  const data = new FormData()
  data.append('file', file)
  return request({
    url: '/upload/video',
    method: 'post',
    data,
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 120000
  })
}

export function uploadImage(file) {
  const data = new FormData()
  data.append('file', file)
  return request({
    url: '/upload/image',
    method: 'post',
    data,
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 120000
  })
}
