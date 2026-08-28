import { ElMessageBox } from 'element-plus'

/**
 * 通用工具类（单一入口，按领域分类）
 * 文本 / 时间 / 金额 / 下载
 */

// ========== 文本 ==========
/**
 * 文本工具类：截断显示 + 点击查看完整内容
 */
export class TextUtils {
  /**
   * 截断文字
   * @param text 原始文本
   * @param maxLen 最大显示长度，默认 20
   */
  static truncate(text: string, maxLen: number = 20): string {
    if (!text) {
      return ''
    }
    const plainText = String(text).replace(/<[^>]+>/g, '')
    if (plainText.length <= maxLen) {
      return plainText
    }
    return plainText.substr(0, maxLen - 2) + '...'
  }

  /**
   * 弹窗显示完整内容
   * @param text 完整文本
   * @param title 弹窗标题
   */
  static showMore(text: string, title: string = '详细内容') {
    if (!text) {
      return
    }
    ElMessageBox.alert(text, title, {
      confirmButtonText: '关闭',
      customClass: 'mx-alert',
      customStyle: { whiteSpace: 'pre-wrap' }
    })
  }
}

// ========== 时间 ==========
/**
 * 时间工具类：时间戳/Date 格式化为显示字符串
 */
export class DateUtils {
  /** 完整日期时间（含毫秒） */
  static readonly YYYY_MM_DD_HH_MM_SS_SSS = 'yyyy-MM-dd hh:mm:ss.SSS'
  /** 完整日期时间 */
  static readonly YYYY_MM_DD_HH_MM_SS = 'yyyy-MM-dd hh:mm:ss'
  /** 日期 + 时分 */
  static readonly YYYY_MM_DD_HH_MM = 'yyyy-MM-dd hh:mm'
  /** 日期 */
  static readonly YYYY_MM_DD = 'yyyy-MM-dd'
  /** 年-月 */
  static readonly YYYY_MM = 'yyyy-MM'

  /**
   * 格式化日期
   * @param value 时间戳或 Date 对象
   * @param format 格式字符串，默认 DateUtils.YYYY_MM_DD_HH_MM_SS
   */
  static formatDate(value: number | string | Date, format: string = DateUtils.YYYY_MM_DD_HH_MM_SS): string {
    if (!value) {
      return ''
    }
    const date = value instanceof Date ? value : new Date(value)
    const map: Record<string, number> = {
      M: date.getMonth() + 1,
      d: date.getDate(),
      h: date.getHours(),
      m: date.getMinutes(),
      s: date.getSeconds(),
      S: date.getMilliseconds(),
    }
    return format.replace(/([yMdhmsS])+/g, (all, t) => {
      if (t === 'y') {
        return (date.getFullYear() + '').substr(4 - all.length)
      }
      const v = map[t]
      if (v !== undefined) {
        return all.length > 1 ? ('0' + v).slice(-all.length) : v.toString()
      }
      return all
    })
  }
}

// ========== 金额 ==========
/**
 * 金额工具类：格式化 + 元分换算
 */
export class PriceUtils {

  /**
   * 精确乘法（元 × 倍数 → 分），如 savePrice('100', 100) = 10000，提交表单用
   * @param arg1 元
   * @param arg2 倍数，一般传 100
   */
  static savePrice(arg1: number | string, arg2: number | string): number {
    let m = 0
    const s1 = arg1.toString()
    const s2 = arg2.toString()
    try {
      m += s1.split('.')[1].length
    } catch (e) {
      // 整数没有小数点
    }
    try {
      m += s2.split('.')[1].length
    } catch (e) {
      // 整数没有小数点
    }
    return Number(s1.replace('.', '')) * Number(s2.replace('.', '')) / Math.pow(10, m)
  }

  /**
   * 精确除法（分 ÷ 倍数 → 元），如 getPrice('10000', 100) = 100，回填表单用
   * @param arg1 分
   * @param arg2 倍数，一般传 100
   */
  static getPrice(arg1: number | string, arg2: number | string): number {
    let t1 = 0
    let t2 = 0
    try {
      t1 = arg1.toString().split('.')[1].length
    } catch (e) {
      // 整数没有小数点
    }
    try {
      t2 = arg2.toString().split('.')[1].length
    } catch (e) {
      // 整数没有小数点
    }
    const r1 = Number(arg1.toString().replace('.', ''))
    const r2 = Number(arg2.toString().replace('.', ''))
    return (r1 / r2) * Math.pow(10, t2 - t1)
  }

  /**
   * 补零到两位小数（保证显示 xx.00 / xx.x0 / xx.xx）
   * @param price 金额
   */
  static addPriceZero(price: number | string): string {
    const str = String(price)
    const dotIndex = str.indexOf('.')
    if (dotIndex >= 0) {
      const decimals = str.length - dotIndex - 1
      if (decimals === 2) {
        return str
      }
      if (decimals === 1) {
        return str + '0'
      }
      // 超过两位小数，截断保留两位
      return str.substring(0, dotIndex + 3)
    }
    return str + '.00'
  }
}

// ========== 下载 ==========
/**
 * 下载工具类
 */
export class DownloadUtils {
  /**
   * 下载文件
   * @param url 文件 URL
   * @param filename 下载文件名（可选）
   */
  static downloadFile(url: string, filename?: string): void {
    const link = document.createElement('a')
    link.href = url
    link.target = '_blank'
    if (filename) {
      link.download = filename
    }
    link.click()
  }
}

// ========== 表单过滤标记 ==========
/**
 * 表单字段过滤标记：带对应标记的字段跳过 赋值 / 清空 / 取值
 * - NO_SET:   赋值（回填）时跳过
 * - NO_CLEAR: 清空时跳过
 * - NO_GET:   取值（提交）时跳过
 */
export const Filter = {
  NO_SET: 'no_set',
  NO_CLEAR: 'no_clear',
  NO_GET: 'no_get',
}
