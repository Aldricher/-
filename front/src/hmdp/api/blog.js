import request from '@hmdp/utils/request'

// 上传图片
export function uploadBlogImage(data) {
  return request({
    url: '/upload/blog',
    method: 'post',
    data
  })
}

// 发布博客
export function publishBlog(data) {
  return request({
    url: '/blog',
    method: 'post',
    data
  })
}

// 查询附近的店铺
export function queryNearbyShops(params) {
  return request({
    url: '/shop/of/nearby',
    method: 'get',
    params
  })
}
// 查询店铺: 根据名称 名称为空时 查询所有店铺
export const queryShopsByName = (name) =>
  request.get('/shop/of/name', { params: { name } })
// 创建博客
export const createBlog = (data) => request.post('/blog', data)
// 删除博客图片
export const deleteBlogImage = (name) =>
  request.delete('/upload/blog/delete', { params: { name } })

// 根据 ID 获取博客详情
export const getBlogById = (id) => request.get('/blog/' + id)

// 获取博客点赞列表
export const getBlogLikes = (id) => request.get('/blog/likes/' + id)

// 点赞博客
export const likeBlog = (id) => request.put('/blog/like/' + id)

// 检查是否关注用户
export const isFollowed = (userId) => request.get('/follow/or/not/' + userId)

// 关注/取消关注用户
export const follow = (userId, isFollow) =>
  request.put('/follow/' + userId + '/' + isFollow)

// 获取店铺信息
export const getShopById = (id) => request.get('/shop/' + id)
