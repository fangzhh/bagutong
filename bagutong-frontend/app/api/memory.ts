/**
 * 记忆清单相关 API
 */

import { get, post } from '~/utils/request'

/**
 * 题库卡片进度视图（对应后端 QuestionBankCardProgressVO）
 */
export interface QuestionBankCardProgressVO {
  questionBankId: number
  title: string
  description?: string
  picture?: string
  totalQuestions: number
  totalCards: number
  newCards: number
  learnedCards: number
  progressPercentage: number
}

/**
 * 题目视图（对应后端 QuestionVO）
 */
export interface QuestionVO {
  cardId: number
  id: number
  title: string
  content?: string
  createTime?: string
  updateTime?: string
  tagList?: string[]
}

/**
 * 用户题目卡片视图（对应后端 UserQuestionCardVO）
 * 注意：后端返回的是扁平化结构，直接包含题目字段
 */
export interface UserQuestionCardVO {
  cardId: number
  id: number
  title: string
  content?: string
  answer?: string
  createTime?: string
  updateTime?: string
  tagList?: string[]
}

/**
 * 获取用户的题库学习进度列表
 */
export function getUserQuestionBanksProgress() {
  return get<QuestionBankCardProgressVO[]>('/userQuestionCard/question-banks/progress', {}, {
    showError: false,
  })
}

/**
 * 根据题库添加卡片（将整个题库的所有题目添加为用户卡片）
 */
export function addQuestionBankToMemory(questionBankId: number) {
  return post<number>('/userQuestionCard/add/by-bank', {
    questionBankId,
  }, {
    showError: true,
    showSuccess: true,
    successMessage: '已添加到记忆清单',
  })
}

/**
 * 删除用户题目卡片（根据题库ID删除该题库下的所有卡片）
 */
export function removeQuestionBankFromMemory(questionBankId: number) {
  return post<boolean>(`/userQuestionCard/delete/by-bank?questionBankId=${questionBankId}`, {}, {
    showError: true,
    showSuccess: true,
    successMessage: '已从记忆清单中移除',
  })
}

/**
 * 获取当天待学习卡片
 * @param questionBankId 题库ID（可选）
 */
export function getTodayCards(questionBankId?: number) {
  return get<UserQuestionCardVO[]>('/userQuestionCard/today', {
    questionBankId,
  }, {
    showError: true,
  })
}

/**
 * 复习卡片（FSRS算法评分）
 * @param id 卡片ID
 * @param rating 评分：1-不会/2-模糊/4-掌握
 */
export function reviewCard(id: number, rating: number) {
  return post<boolean>('/userQuestionCard/review', {
    id,
    rating,
  }, {
    showError: true,
    showSuccess: false,
  })
}
