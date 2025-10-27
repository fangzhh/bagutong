/**
 * 题目相关 API
 */

import { get, post, put, del } from '~/utils/request'
import type { PageResponse } from './user'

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
  id: number
  title: string
  description?: string
  picture?: string
  questionCount?: number
  viewCount?: number
  userId?: number
  createTime?: string
  updateTime?: string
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
 * 分页获取题库列表
 */
export function listQuestionBankByPage(data: QuestionBankQueryRequest) {
  return post<PageResponse<QuestionBankVO>>('/questionBank/list/page/vo', data, {
    showError: true,
  })
}

/**
 * 根据 id 获取题库
 */
export function getQuestionBankById(id: number) {
  return get<QuestionBankVO>('/questionBank/get/vo', { id }, {
    showError: true,
  })
}

/**
 * 获取题库下的题目列表
 */
export function listQuestionByBankId(bankId: number, data: QuestionQueryRequest) {
  return post<PageResponse<QuestionVO>>(`/questionBank/${bankId}/question/list/page/vo`, data, {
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
  }>('/questionBank/detail', { id }, {
    showError: true,
  })
}

