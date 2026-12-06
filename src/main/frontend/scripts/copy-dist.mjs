// 将 Vite 构建产物 dist/ 复制到后端静态资源目录，实现"运行后端 = 全栈可用"
import { cpSync, rmSync, existsSync, mkdirSync } from 'node:fs'
import { resolve, dirname } from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = dirname(fileURLToPath(import.meta.url))
const root = resolve(__dirname, '..')
const dist = resolve(root, 'dist')
const target = resolve(root, '../resources/static')

if (!existsSync(dist)) {
  console.error('[copy-dist] 找不到 dist 目录，请先执行 vite build')
  process.exit(1)
}
mkdirSync(target, { recursive: true })
// 先清空旧文件，避免历史残留的 js/css 被加载
rmSync(target, { recursive: true, force: true })
cpSync(dist, target, { recursive: true })
console.log('[copy-dist] 前端已打包进后端:', target)
