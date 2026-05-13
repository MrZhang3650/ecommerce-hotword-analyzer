import { post } from '@/utils/request'

export interface ChangePasswordParams {
  oldPassword: string
  newPassword: string
}

export const userApi = {
  /**
   * 用户修改密码
   */
  changePassword: (param: ChangePasswordParams) => {
    return post('/user/changePassword', param)
  },
}
