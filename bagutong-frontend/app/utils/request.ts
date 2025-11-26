/**
 * 请求工具类
 * 基于 ofetch 封装，提供统一的请求处理、错误处理、拦截器等功能
 */

import { message } from 'ant-design-vue'
import type { FetchOptions, FetchResponse } from 'ofetch'

/**
 * 后端统一响应格式
 */
export interface BaseResponse<T = any> {
  code: number
  data: T
  message: string
}

/**
 * 请求配置
 */
export interface RequestOptions extends FetchOptions {
  // 是否显示错误提示
  showError?: boolean
  // 是否显示成功提示
  showSuccess?: boolean
  // 成功提示文字
  successMessage?: string
  // 是否需要 token
  needToken?: boolean
}

/**
 * 错误码枚举
 */
export enum ErrorCode {
  SUCCESS = 0,
  PARAMS_ERROR = 40000,
  NOT_LOGIN_ERROR = 40100,
  NO_AUTH_ERROR = 40101,
  NOT_FOUND_ERROR = 40400,
  FORBIDDEN_ERROR = 40300,
  SYSTEM_ERROR = 50000,
  OPERATION_ERROR = 50001,
}

/**
 * 错误码对应的提示信息
 */
const ERROR_MESSAGE_MAP: Record<number, string> = {
  [ErrorCode.PARAMS_ERROR]: '请求参数错误',
  [ErrorCode.NOT_LOGIN_ERROR]: '未登录，请先登录',
  [ErrorCode.NO_AUTH_ERROR]: '无权限访问',
  [ErrorCode.NOT_FOUND_ERROR]: '请求的资源不存在',
  [ErrorCode.FORBIDDEN_ERROR]: '禁止访问',
  [ErrorCode.SYSTEM_ERROR]: '系统内部异常',
  [ErrorCode.OPERATION_ERROR]: '操作失败',
}

/**
 * 创建请求实例
 */
const request = $fetch.create({
  // 动态获取 baseURL
  // 开发环境使用代理，避免跨域 Cookie 问题
  baseURL: '/api',

  // 允许携带 cookie（重要：后端使用 session-cookie 认证）
  credentials: 'include',

  // 请求拦截器
  onRequest({ options }) {
    // 添加请求头
    const headers: Record<string, string> = {
      'Content-Type': 'application/json',
    }

    options.headers = {
      ...options.headers,
      ...headers,
    }

    // 打印请求日志（开发环境）
    if (import.meta.dev) {
      console.log('[Request]', options.method, options.baseURL)
    }
  },

  // 响应拦截器
  onResponse({ response, options }) {
    const data = response._data as BaseResponse
    const requestOptions = options as RequestOptions

    // 打印响应日志（开发环境）
    if (import.meta.dev) {
      console.log('[Response]', response.status, data)
    }

    // 成功响应
    if (data.code === ErrorCode.SUCCESS) {
      // 显示成功提示
      if (requestOptions.showSuccess && requestOptions.successMessage) {
        message.success(requestOptions.successMessage)
      }
      return
    }

    // 错误响应处理
    handleErrorResponse(data, requestOptions)
  },

  // 错误拦截器
  onResponseError({ response, options }) {
    const requestOptions = options as RequestOptions

    console.error('[Response Error]', response.status, response._data)

    // HTTP 错误处理
    const errorMessage = getHttpErrorMessage(response.status)

    if (requestOptions.showError !== false) {
      message.error(errorMessage)
    }

    // 401 未登录，跳转到登录页
    if (response.status === 401) {
      navigateTo('/login')
    }
  },
})

/**
 * 处理业务错误响应
 */
function handleErrorResponse(data: BaseResponse, options: RequestOptions) {
  const errorMessage = data.message || ERROR_MESSAGE_MAP[data.code] || '请求失败'

  // 显示错误提示
  if (options.showError !== false) {
    message.error(errorMessage)

    // 未登录错误，跳转到登录页
    if (data.code === ErrorCode.NOT_LOGIN_ERROR) {
      // 清除本地用户数据
      if (import.meta.client) {
        localStorage.removeItem('currentUser')
      }
      // 跳转到登录页
      navigateTo('/login')
    }

    // 抛出错误，让调用方可以捕获
    throw new Error(errorMessage)
  }

  // 如果 showError 为 false，不抛出错误，让调用方自行处理
  // 这样可以避免自动跳转到登录页
}

/**
 * 获取 HTTP 错误提示信息
 */
function getHttpErrorMessage(status: number): string {
  const messages: Record<number, string> = {
    400: '请求参数错误',
    401: '未授权，请重新登录',
    403: '拒绝访问',
    404: '请求的资源不存在',
    408: '请求超时',
    500: '服务器内部错误',
    501: '服务未实现',
    502: '网关错误',
    503: '服务不可用',
    504: '网关超时',
  }
  return messages[status] || `请求失败 (${status})`
}

/**
 * GET 请求
 */
export function get<T = any>(
  url: string,
  params?: Record<string, any>,
  options?: RequestOptions
): Promise<BaseResponse<T>> {
  return request(url, {
    method: 'GET',
    params,
    ...options,
  })
}

/**
 * POST 请求
 */
export function post<T = any>(
  url: string,
  data?: Record<string, any>,
  options?: RequestOptions
): Promise<BaseResponse<T>> {
  return request(url, {
    method: 'POST',
    body: data,
    ...options,
  })
}

/**
 * PUT 请求
 */
export function put<T = any>(
  url: string,
  data?: Record<string, any>,
  options?: RequestOptions
): Promise<BaseResponse<T>> {
  return request(url, {
    method: 'PUT',
    body: data,
    ...options,
  })
}

/**
 * DELETE 请求
 */
export function del<T = any>(
  url: string,
  params?: Record<string, any>,
  options?: RequestOptions
): Promise<BaseResponse<T>> {
  return request(url, {
    method: 'DELETE',
    params,
    ...options,
  })
}

/**
 * 上传文件
 */
export function upload<T = any>(
  url: string,
  file: File,
  options?: RequestOptions
): Promise<BaseResponse<T>> {
  const formData = new FormData()
  formData.append('file', file)

  return request(url, {
    method: 'POST',
    body: formData,
    headers: {
      // 让浏览器自动设置 Content-Type
    },
    ...options,
  })
}

/**
 * 下载文件
 */
export async function download(
  url: string,
  filename: string,
  params?: Record<string, any>
): Promise<void> {
  try {
    const response = await $fetch(url, {
      method: 'GET',
      params,
      baseURL: '/api',
      responseType: 'blob',
      credentials: 'include',
    })

    // 创建下载链接
    const blob = new Blob([response as any])
    const downloadUrl = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = downloadUrl
    link.download = filename
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(downloadUrl)

    message.success('下载成功')
  } catch (error) {
    console.error('下载失败:', error)
    message.error('下载失败')
  }
}

export default request

