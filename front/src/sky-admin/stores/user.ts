import { defineStore } from 'pinia'
import { login, userLogout } from '@sky/api/employee'
import { getToken, setToken, removeToken, getUserInfo, setUserInfo, removeUserInfo } from '@sky/utils/cookies'
import Cookies from 'js-cookie'
import { ElMessage } from 'element-plus'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken() || '',
    name: '',
    avatar: '',
    storeId: (Cookies.get('storeId') as string) || '',
    introduction: '',
    userInfo: {} as any,
    roles: [] as string[],
    username: Cookies.get('username') || ''
  }),
  actions: {
    async Login(userInfo: { username: string; password: string }) {
      let { username, password } = userInfo
      username = username.trim()
      this.username = username
      Cookies.set('username', username)
      const { data } = await login({ username, password })
      if (String(data.code) === '1') {
        // 正确提取 token 和用户信息
        this.token = data.data.token
        setToken(data.data.token)
        this.userInfo = { ...data.data }
        setUserInfo(data.data)
        return data
      } else {
        ElMessage.error(data.msg || '登录失败')
        return null
      }
    },
    ResetToken() {
      removeToken()
      this.token = ''
      this.roles = []
    },
    async changeStore(data: any) {
      this.storeId = data.data
      this.token = data.authorization
      Cookies.set('storeId', data.data)
      setToken(data.authorization)
    },
    async GetUserInfo() {
      if (!this.token) throw Error('GetUserInfo: token is undefined!')
      const raw = getUserInfo()
      const data = raw ? JSON.parse(raw as string) : null
      if (!data) throw Error('Verification failed, please Login again.')
      const { roles, name, avatar, introduction, applicant, storeManagerName, storeId = '' } = data
      if (!roles || roles.length <= 0) throw Error('GetUserInfo: roles must be a non-null array!')
      this.roles = roles
      this.userInfo = data
      this.name = name || applicant || storeManagerName || ''
      this.avatar = avatar || ''
      this.introduction = introduction || ''
    },
    async LogOut() {
      await userLogout({})
      removeToken()
      this.token = ''
      this.roles = []
      Cookies.remove('username')
      Cookies.remove('user_info')
      removeUserInfo()
    }
  }
})
