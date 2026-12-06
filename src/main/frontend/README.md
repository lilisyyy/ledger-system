# 前端说明

前端源码位于 `src/main/frontend`，构建产物由 `npm run build` 自动复制到 `src/main/resources/static/`，由后端统一提供访问。

完整运行步骤见项目根目录的 `README.md`（只用 IDEA 一个软件，运行后端后访问 http://localhost:8099 ）。

只有**修改了前端源码**才需要重新打包：

```bash
cd src/main/frontend
npm install
npm run build
```

技术栈：Vue3 + Vite + Element Plus + Pinia + Vue Router 4 + Axios + ECharts。
主题配色：`#F0FBF8` `#C6EAE5` `#9BCFD8` `#D7DDF4` `#627C91`（见 `src/styles/theme.css`）。
