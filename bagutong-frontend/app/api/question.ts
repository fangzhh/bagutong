/**
 * 题目相关 API
 */

import { get, post, put, del } from '~/utils/request'
import type { PageResponse, UserVO } from './user'

/**
 * 题目信息
 */
export interface QuestionVO {
  id: number
  title: string
  content?: string
  answer?: string
  tags?: string[]
  difficulty?: 'easy' | 'medium' | 'hard'
  category?: string
  viewCount?: number
  thumbCount?: number
  favourCount?: number
  userId?: number
  createTime?: string
  updateTime?: string
}

/**
 * 题库信息
 */
export interface QuestionBankVO {
  id: number | string
  title: string
  description?: string
  picture?: string
  questionCount?: number
  viewCount?: number
  userId?: number | string
  createTime?: string
  updateTime?: string
  user?: UserVO
  inMemoryPlan?: boolean
}

/**
 * 题目查询请求参数
 */
export interface QuestionQueryRequest {
  current?: number
  pageSize?: number
  id?: number
  title?: string
  content?: string
  tags?: string[]
  difficulty?: string
  category?: string
  userId?: number
  sortField?: string
  sortOrder?: string
  questionBankId?: number
}

/**
 * 题库查询请求参数
 */
export interface QuestionBankQueryRequest {
  current?: number
  pageSize?: number
  id?: number
  title?: string
  description?: string
  userId?: number
  sortField?: string
  sortOrder?: string
  fromSmartReview?: boolean
}

/**
 * 题目添加请求参数
 */
export interface QuestionAddRequest {
  title: string
  content?: string
  answer?: string
  tags?: string[]
  difficulty?: string
  category?: string
}

/**
 * 题目更新请求参数
 */
export interface QuestionUpdateRequest {
  id: number
  title?: string
  content?: string
  answer?: string
  tags?: string[]
  difficulty?: string
  category?: string
}

/**
 * 题库添加请求参数
 */
export interface QuestionBankAddRequest {
  title: string
  description?: string
  picture?: string
  isPublic?: number
}

/**
 * 题库更新请求参数（管理员）
 */
export interface QuestionBankUpdateRequest {
  id: number
  title?: string
  description?: string
  picture?: string
}

/**
 * 题库编辑请求参数（当前登录用户自己的题库）
 */
export interface QuestionBankEditRequest {
  id: number
  title?: string
  description?: string
  picture?: string
}

/**
 * 分页获取题目列表
 */
export function listQuestionByPage(data: QuestionQueryRequest) {
  return post<PageResponse<QuestionVO>>('/question/list/page/vo', data, {
    showError: true,
  })
}

/**
 * 根据 id 获取题目
 */
export function getQuestionById(id: number) {
  return get<QuestionVO>('/question/get/vo', { id }, {
    showError: true,
  })
}

/**
 * 添加题目
 */
export function addQuestion(data: QuestionAddRequest) {
  return post<number>('/question/add', data, {
    showError: true,
    showSuccess: true,
    successMessage: '添加成功',
  })
}

/**
 * 更新题目
 */
export function updateQuestion(data: QuestionUpdateRequest) {
  return post<boolean>('/question/update', data, {
    showError: true,
    showSuccess: true,
    successMessage: '更新成功',
  })
}

/**
 * 删除题目
 */
export function deleteQuestion(id: number) {
  return post<boolean>('/question/delete', { id }, {
    showError: true,
    showSuccess: true,
    successMessage: '删除成功',
  })
}

/**
 * 分页获取题库视图列表（公开）
 */
export function listQuestionBankByPage(data: QuestionBankQueryRequest) {
  return post<PageResponse<QuestionBankVO>>('/question_bank/list/page/vo', data, {
    showError: true,
  })
}

/**
 * 分页获取我的题库列表
 */
export function listMyQuestionBankByPage(data: QuestionBankQueryRequest) {
  return post<PageResponse<QuestionBankVO>>('/question_bank/my/list/page/vo', data, {
    showError: false, // 禁用自动错误提示，由调用方手动处理
  })
}

/**
 * 分页获取题库列表（管理员）
 */
export function listQuestionBankPage(data: QuestionBankQueryRequest) {
  return post<PageResponse<QuestionBankVO>>('/question_bank/list/page', data, {
    showError: true,
  })
}

/**
 * 根据 id 获取题库
 */
export function getQuestionBankById(id: number) {
  return get<QuestionBankVO>('/question_bank/get/vo', { id }, {
    showError: true,
  })
}

/**
 * 创建题库
 */
export function addQuestionBank(data: QuestionBankAddRequest) {
  return post<number>('/question_bank/add', data, {
    showError: true,
    showSuccess: true,
    successMessage: '创建成功',
  })
}

/**
 * 更新题库（管理员）
 */
export function updateQuestionBank(data: QuestionBankUpdateRequest) {
  return post<boolean>('/question_bank/update', data, {
    showError: true,
    showSuccess: true,
    successMessage: '更新成功',
  })
}

/**
 * 编辑题库（当前登录用户自己的题库）
 */
export function editQuestionBank(data: QuestionBankEditRequest) {
  return post<boolean>('/question_bank/edit', data, {
    showError: true,
    showSuccess: true,
    successMessage: '保存成功',
  })
}

/**
 * 删除题库（支持 number 或 string 类型的 ID，避免大整数精度丢失）
 */
export function deleteQuestionBank(id: number | string) {
  return post<boolean>('/question_bank/delete', { id }, {
    showError: true,
    showSuccess: true,
    successMessage: '删除成功',
  })
}

/**
 * 分页获取题库下的题目列表
 */
export function listQuestionBankQuestionByPage(bankId: number | string, data: QuestionQueryRequest) {
  return post<PageResponse<QuestionVO>>('/question_bank/question/list/page/vo', {
    ...data,
    questionBankId: bankId, // 直接传递，让后端处理
  }, {
    showError: true,
  })
}

/**
 * 题库题目查询请求参数（带筛选条件）
 */
export interface QuestionBankQuestionQueryRequest extends QuestionQueryRequest {
  bankId: number
  searchKeyword?: string
  status?: 'not-started' | 'in-progress' | 'completed'
}

/**
 * 获取题库详情（包含统计信息）
 */
export function getQuestionBankDetail(id: number) {
  return get<QuestionBankVO & {
    questionCount: number
    estimatedTime: number
    completionRate: number
  }>('/question_bank/detail', { id }, {
    showError: true,
  })
}

