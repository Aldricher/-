import request from '@sky/utils/request'

/**
 * 获取商户收到的用户留言列表
 */
export const getMerchantMessages = (params: any) => {
  return request({
    url: '/message/merchant/list',
    method: 'get',
    params
  })
}

/**
 * 标记留言已读
 */
export const markMessageRead = (id: any) => {
  return request({
    url: `/message/read/${id}`,
    method: 'put'
  })
}

/**
 * 全部标记已读
 */
export const markAllRead = () => {
  return request({
    url: '/message/readAll',
    method: 'put'
  })
}
