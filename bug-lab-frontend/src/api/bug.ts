import request from './request'

export const listBugs = (params: {
  pageNum?: number
  pageSize?: number
  bugName?: string
  bugType?: string
}) => {
  return request.get('/bug/list', { params })
}

export const addBug = (data: any) => {
  return request.post('/bug/add', data)
}

export const updateBug = (id: number, data: any) => {
  return request.put(`/bug/update/${id}`, data)
}

export const deleteBug = (id: number) => {
  return request.delete(`/bug/delete/${id}`)
}

export const toggleBug = (id: number, status: number) => {
  return request.put(`/bug/toggle/${id}`, { status })
}

export const bindBug = (data: any) => {
  return request.post('/bug/bind', data)
}

export const getBugBindings = (bugId: number) => {
  return request.get(`/bug/bindings/${bugId}`)
}
