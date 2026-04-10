import request from '@sky/utils/request'

interface DishPageParams {
  page?: number
  pageSize?: number
  name?: string
  categoryId?: string | number
  status?: string | number
}

interface CategoryListParams {
  type?: number
  page?: number
  pageSize?: number
}

interface DishListParams {
  categoryId?: string | number
  status?: number
  name?: string
}

/**
 *
 * 菜品管理
 *
 **/
// 查询列表接口
export const getDishPage = (params: DishPageParams) => {
  return request({
    url: '/dish/page',
    method: 'get',
    params
  })
}

// 删除接口
export const deleteDish = (ids: string) => {
  return request({
    url: '/dish',
    method: 'delete',
    params: { ids }
  })
}

// 修改接口
export const editDish = (params: any) => {
  return request({
    url: '/dish',
    method: 'put',
    data: { ...params }
  })
}

// 新增接口
export const addDish = (params: any) => {
  return request({
    url: '/dish',
    method: 'post',
    data: { ...params }
  })
}

// 查询详情
export const queryDishById = (id: string | (string | null)[]) => {
  return request({
    url: `/dish/${id}`,
    method: 'get'
  })
}

// 获取菜品分类列表
export const getCategoryList = (params: CategoryListParams) => {
  return request({
    url: '/category/list',
    method: 'get',
    params
  })
}

// 查菜品列表的接口
export const queryDishList = (params: DishListParams) => {
  return request({
    url: '/dish/list',
    method: 'get',
    params
  })
}

// 文件down 预览
export const commonDownload = (params: { name?: string }) => {
  return request({
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8'
    },
    url: '/common/download',
    method: 'get',
    params
  })
}

// 起售停售---批量起售停售接口
export const dishStatusByStatus = (params: { status: string | number; id: string | string[] }) => {
  return request({
    url: `/dish/status/${params.status}`,
    method: 'post',
    params: { id: params.id }
  })
}

//菜品分类数据查询
export const dishCategoryList = (params: { type?: number }) => {
  return request({
    url: `/category/list`,
    method: 'get',
    params: { ...params }
  })
}
