interface Config {
    baseURL: string
    timeout: number
}

const env = import.meta.env.MODE

// 各环境兜底值（当 .env 文件里没配 VITE_BASE_URL 时使用）
const defaultBaseURL: Record<string, string> = {
    development: 'http://localhost:8080',
    test: 'https://test.api.yourdomain.com',
    production: ''
}

const config: Config = {
    baseURL: import.meta.env.VITE_BASE_URL || defaultBaseURL[env] || '',
    timeout: Number(import.meta.env.VITE_TIMEOUT) || 10000
}

export default config
