import request from './request'

export const listRoles = () => {
  return request.get('/role/list')
}

export const getAllMenus = () => {
  return request.get('/role/menus/all')
}

export const getMenusByRoleId = (roleId: number) => {
  return request.get(`/role/menus/${roleId}`)
}

export const assignMenus = (roleId: number, menuIds: number[]) => {
  return request.post(`/role/assign-menus/${roleId}`, { menuIds })
}
