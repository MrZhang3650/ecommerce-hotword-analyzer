import {get, post} from '@/utils/request'

export const commonApi = {
  /**
   * 获取验证码
   */
  getCaptcha:()=> {
    return get('/common/GetCaptcha', {})
  }
}