import request from '@hmdp/utils/request'

/**
 * 发送消息
 * @param {Object} data - { content, toUserId, messageType, shopId? }
 * messageType: 1-私信 2-商户留言
 */
export const sendMessage = (data) => {
  return request({
    url: '/message',
    method: 'post',
    data
  })
}

/**
 * 获取消息列表
 * @param {Object} params - { page, size, type?, targetUserId? }
 */
export const getMessageList = (params) => {
  return request({
    url: '/message/list',
    method: 'get',
    params
  })
}

/**
 * 获取未读消息数量
 */
export const getUnreadCount = () => {
  return request({
    url: '/message/unreadCount',
    method: 'get'
  })
}

/**
 * 标记单条消息已读
 * @param {Number} id - 消息ID
 */
export const markAsRead = (id) => {
  return request({
    url: `/message/read/${id}`,
    method: 'put'
  })
}

/**
 * 全部标记已读
 * @param {Object} data - { type? }
 */
export const markAllAsRead = (data = {}) => {
  return request({
    url: '/message/readAll',
    method: 'put',
    data
  })
}
