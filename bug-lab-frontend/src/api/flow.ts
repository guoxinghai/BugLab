import request from './request'

export const listFlows = (params: {
  pageNum?: number
  pageSize?: number
  flowName?: string
}) => {
  return request.get('/flow/list', { params })
}

export const addFlow = (data: any) => {
  return request.post('/flow/add', data)
}

export const updateFlow = (id: number, data: any) => {
  return request.put(`/flow/update/${id}`, data)
}

export const deleteFlow = (id: number) => {
  return request.delete(`/flow/delete/${id}`)
}

export const publishFlow = (id: number) => {
  return request.put(`/flow/publish/${id}`)
}

export const getFlowNodes = (flowId: number) => {
  return request.get(`/flow/${flowId}/nodes`)
}

export const saveFlowNodes = (flowId: number, data: any) => {
  return request.post(`/flow/${flowId}/nodes`, data)
}

export const getPublishedFlows = () => {
  return request.get('/flow-instance/published-flows')
}

export const startFlow = (data: any) => {
  return request.post('/flow-instance/start', data)
}

export const getTodoList = (params: { pageNum?: number; pageSize?: number }) => {
  return request.get('/flow-instance/todo', { params })
}

export const getMyStarted = (params: { pageNum?: number; pageSize?: number }) => {
  return request.get('/flow-instance/my-started', { params })
}

export const getMyHandled = (params: { pageNum?: number; pageSize?: number }) => {
  return request.get('/flow-instance/my-handled', { params })
}

export const getFlowDetail = (id: number) => {
  return request.get(`/flow-instance/${id}/detail`)
}

export const approveFlow = (id: number, comment: string, formData?: Record<string, any>) => {
  return request.post(`/flow-instance/${id}/approve`, { comment, formData })
}

export const rejectFlow = (id: number, comment: string) => {
  return request.post(`/flow-instance/${id}/reject`, { comment })
}

export const getAssignableUsers = (instanceId: number) => {
  return request.get(`/flow-instance/${instanceId}/assignable-users`)
}

export const distributeFlow = (instanceId: number, data: { auditorIds: number[]; reviewerIds: number[] }) => {
  return request.post(`/flow-instance/${instanceId}/distribute`, data)
}

export const getAllProcessingFlows = (params: { pageNum?: number; pageSize?: number; keyword?: string }) => {
  return request.get('/flow-instance/admin/processing', { params })
}

export const deleteFlowInstance = (id: number) => {
  return request.delete(`/flow-instance/admin/${id}`)
}
