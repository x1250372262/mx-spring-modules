import { reactive } from 'vue'
import CryptoJS from 'crypto-js'
import { DateUtils, Filter, PriceUtils } from '@/util/tool'

/**
 * 字段类型：决定取值(getValue)/赋值(setValue)时如何自动转换
 * - password: 提交时 md5；为空则不提交该字段；编辑/详情一律不回显
 * - datetime: 提交时字符串/Date 转时间戳；回填时时间戳转显示字符串
 * - money:    提交时元转分；回填时分转元
 * - text:     原样取值/赋值
 */
export type MxFieldType = 'password' | 'datetime' | 'money' | 'text'

/**
 * useMxForm 的配置项
 */
export interface MxFormOptions {
  /** 字段 → 类型 的转换表，只声明转换规则，不生成表单 */
  types?: Record<string, MxFieldType>
  /** 个别字段想特殊处理时覆盖 */
  transform?: {
    /** 取值转换（表单值 → 提交值） */
    get?: (value: any, field: string) => any
    /** 赋值转换（后端数据 → 表单值） */
    set?: (value: any, field: string) => any
  }
  /** 字段过滤标记：带对应标记的字段跳过 取值/赋值/清空
   *  - Filter.NO_GET:   取值(getValue)时跳过
   *  - Filter.NO_SET:   赋值(setValue)时跳过
   *  - Filter.NO_CLEAR: 清空(reset)时跳过
   */
  filters?: Record<string, string | string[]>
}

/** 各类型的默认转换规则 */
const DEFAULT_TRANSFORM: Record<MxFieldType, { get: (v: any) => any; set: (v: any) => any }> = {
  /** 密码：提交时 md5，为空不提交 */
  password: {
    get: (v) => {
      if (v) {
        return CryptoJS.MD5(String(v)).toString()
      }
      return undefined
    },
    /** 编辑/详情一律不回显密码 */
    set: () => undefined,
  },
  /** 日期时间：字符串/Date ↔ 时间戳，回填转显示字符串 */
  datetime: {
    get: (v) => {
      if (!v) {
        return undefined
      }
      if (typeof v === 'number' || v instanceof Date) {
        return new Date(v).getTime()
      }
      // 字符串日期可能带 '-'，转成 '/' 避免被当 UTC 解析（时区偏移）
      return new Date(String(v).replace(/-/g, '/')).getTime()
    },
    set: (v) => {
      if (v) {
        return DateUtils.formatDate(v)
      }
      return undefined
    },
  },
  /** 金额：前端元 ↔ 后端分 */
  money: {
    get: (v) => {
      if (v === '' || v == null) {
        return undefined
      }
      return PriceUtils.savePrice(v, 100)
    },
    set: (v) => {
      if (v == null) {
        return undefined
      }
      return PriceUtils.addPriceZero(PriceUtils.getPrice(v, 100))
    },
  },
  /** 文本：原样取值/赋值 */
  text: {
    get: (v) => v,
    set: (v) => v,
  },
}

/**
 * 表单取值/赋值组合式函数
 *
 * 用法：表单 HTML 写死在页面，v-model 全部绑到返回的 data 上。
 * - setValue(row): 把一行数据（含后端返回的类型）自动转换后回填到表单
 * - getValue():    把表单当前值自动转换后取出，直接用于提交
 * - reset():       清空表单
 */
export function useMxForm(options: MxFormOptions = {}) {
  /** 表单数据，页面所有 v-model 都绑到这里 */
  const data = reactive<Record<string, any>>({})

  /** 判断字段是否带某个过滤标记 */
  const hasFilter = (field: string, flag: string): boolean => {
    const f = options.filters?.[field]
    if (!f) {
      return false
    }
    if (Array.isArray(f)) {
      return f.includes(flag)
    }
    return f === flag
  }

  /** 取值：把表单当前值按字段类型转换后返回，用于提交（NO_GET 字段跳过） */
  const getValue = () => {
    const result: Record<string, any> = {}
    for (const field of Object.keys(data)) {
      if (hasFilter(field, Filter.NO_GET)) {
        continue
      }
      const type = options.types?.[field] || 'text'
      const t = DEFAULT_TRANSFORM[type]
      const custom = options.transform?.get
      if (custom) {
        result[field] = custom(data[field], field)
      } else {
        result[field] = t.get(data[field])
      }
    }
    return result
  }

  /** 赋值：把一行后端数据按字段类型反转换后回填到表单（NO_SET 字段跳过） */
  const setValue = (row?: Record<string, any>) => {
    const fields = new Set([
      ...Object.keys(data),
      ...Object.keys(options.types || {}),
      ...Object.keys(row || {}),
    ])
    for (const field of fields) {
      if (hasFilter(field, Filter.NO_SET)) {
        continue
      }
      const type = options.types?.[field] || 'text'
      const t = DEFAULT_TRANSFORM[type]
      const custom = options.transform?.set
      if (custom) {
        data[field] = custom(row?.[field], field)
      } else {
        data[field] = t.set(row?.[field])
      }
    }
  }

  /** 清空表单所有字段（NO_CLEAR 字段跳过） */
  const reset = () => {
    for (const key of Object.keys(data)) {
      if (hasFilter(key, Filter.NO_CLEAR)) {
        continue
      }
      data[key] = undefined
    }
  }

  return { data, getValue, setValue, reset }
}
