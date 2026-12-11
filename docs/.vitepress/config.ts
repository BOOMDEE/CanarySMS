import { defineConfig } from "vitepress";

export default defineConfig({
  title: "CanarySMS",
  description: "Android 自建 SMS 短信网关节点文档",
  lang: "zh-CN",
  cleanUrls: true,
  lastUpdated: true,
  themeConfig: {
    nav: [
      { text: "首页", link: "/" },
      { text: "快速开始", link: "/guide/quick-start" },
      { text: "API", link: "/guide/api" },
      { text: "配置", link: "/guide/configuration" },
      { text: "开发", link: "/guide/development" },
    ],
    sidebar: [
      {
        text: "开始使用",
        items: [
          { text: "项目概览", link: "/" },
          { text: "快速开始", link: "/guide/quick-start" },
          { text: "配置与权限", link: "/guide/configuration" },
          { text: "Cloudflare Tunnel", link: "/guide/tunnel" },
        ],
      },
      {
        text: "接口参考",
        items: [
          { text: "HTTP API", link: "/guide/api" },
          { text: "错误与限流", link: "/guide/errors" },
        ],
      },
      {
        text: "项目开发",
        items: [
          { text: "本地开发", link: "/guide/development" },
          { text: "项目结构", link: "/guide/structure" },
        ],
      },
    ],
    search: { provider: "local" },
    socialLinks: [{ icon: "github", link: "https://github.com/BOOMDEE/CanarySMS" }],
    footer: {
      message: "CanarySMS 开源项目文档",
      copyright: "Copyright © 尹嘉骐 · Apache-2.0",
    },
  },
});
