/**
 * 用户相关 API
 */

import { get, post, put, del } from '~/utils/request'
import type { BaseResponse } from '~/utils/request'

/**
 * 用户登录请求参数
 */
export interface UserLoginRequest {
  userAccount: string
  userPassword: string
}

/**
 * 用户注册请求参数
 */
export interface UserRegisterRequest {
  userAccount: string
  userPassword: string
  checkPassword: string
}

/**
 * 用户信息
 */
export interface UserVO {
  id: number
  userName?: string
  userAvatar?: string
  userProfile?: string
  userRole?: string
  createTime?: string
}

/**
 * 用户查询请求参数
 */
export interface UserQueryRequest {
  current?: number
  pageSize?: number
  id?: number
  userName?: string
  userProfile?: string
  userRole?: string
  sortField?: string
  sortOrder?: string
}

/**
 * 分页响应
 */
export interface PageResponse<T> {
  records: T[]
  total: number | string
  size: number | string
  current: number | string
  pages: number | string
}

/**
 * 用户登录
 */
export function userLogin(data: UserLoginRequest) {
  return post<UserVO>('/user/login', data, {
    showError: true,
    showSuccess: true,
    successMessage: '登录成功',
  })
}

/**
 * 用户注册
 */
export function userRegister(data: UserRegisterRequest) {
  return post<number>('/user/register', data, {
    showError: true,
    showSuccess: true,
    successMessage: '注册成功',
  })
}

/**
 * 获取当前登录用户
 */
export function getCurrentUser() {
  return get<UserVO>('/user/get/login', undefined, {
    showError: false,
  })
}

/**
 * 用户退出登录
 */
export function userLogout() {
  return post<boolean>('/user/logout', undefined, {
    showError: true,
    showSuccess: true,
    successMessage: '退出成功',
  })
}

/**
 * 分页获取用户列表
 */
export function listUserByPage(data: UserQueryRequest) {
  return post<PageResponse<UserVO>>('/user/list/page/vo', data, {
    showError: true,
  })
}

/**
 * 根据 id 获取用户
 */
export function getUserById(id: number) {
  return get<UserVO>('/user/get/vo', { id }, {
    showError: true,
  })
}

