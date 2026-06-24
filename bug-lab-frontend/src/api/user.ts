import request from './request'

export const login = (data: { username: string; password: string }) => {
  return request.post('/user/login', data)
}

export const getUserInfo = () => {
  return request.get('/user/info')
}

export const listUsers = (params: {
  pageNum?: number
  pageSize?: number
  name?: string
  roleId?: number
  status?: number
}) => {
  return request.get('/user/list', { params })
}

export const addUser = (data: any) => {
  return request.post('/user/add', data)
}

export const updateUser = (id: number, data: any) => {
  return request.put(`/user/update/${id}`, data)
}

export const deleteUser = (id: number) => {
  return request.delete(`/user/delete/${id}`)
}

export const resetPassword = (id: number) => {
  return request.put(`/user/reset-password/${id}`)
}

export const assignRoles = (userId: number, roleIds: number[]) => {
  return request.post(`/user/assign-roles/${userId}`, { roleIds })
}
