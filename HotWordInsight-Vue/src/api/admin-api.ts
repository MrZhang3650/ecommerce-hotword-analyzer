import {get, post} from '@/utils/request'

export const adminAPI = {
  /**
   * 查询用户列表
   * @param param
   */
  queryUserPageList:(param: any,pageNum: any,pageSize: any) => {
    return post('/admin/list?pageNum=' + pageNum + '&pageSize=' + pageSize, param)
  },
  /**
   * 添加用户信息
   * @param param
   */
  addUserInfo:(param: any) => {
    return post('/admin/add', param)
  },
  /**
   * 删除用户信息
   * @param ids
   */
  deleteUserInfo:(ids: any) => {
    return post('/admin/delete?ids=' + ids, {})
  },  
  /**
   * 修改用户信息
   * @param param
   */
  updateUserInfo:(param: any) => {
    return post('/admin/update', param)
  },
    /**
   * 登录
   * @param param
   */
  login:(param: any) => {
    return post('/admin/login', param)
  },
      /**
   * 退出登录
   */
  loginout:() => {
    return post('/admin/logout', {})
  },
  getLogList:(param: any) => {
    return post('/admin/log/list', param)
  }
}
