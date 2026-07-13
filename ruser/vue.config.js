const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true,
  devServer: {
    proxy: {
      '/api': {
        target: 'http://localhost:8087/red',
        changeOrigin: true,
        pathRewrite: {
          '^/api': ''
        },
        cookieDomainRewrite: {
          '*': ''
        },
        cookiePathRewrite: {
          '*': ''
        }
      },
      '/news/comment': {
        target: 'http://localhost:8087/red',
        changeOrigin: true,
        cookieDomainRewrite: {
          '*': ''
        },
        cookiePathRewrite: {
          '*': ''
        }
      },
      '/images': {
        target: 'http://localhost:8087/red',
        changeOrigin: true,
        cookieDomainRewrite: {
          '*': ''
        },
        cookiePathRewrite: {
          '*': ''
        }
      }
    },
    port: 8083
  }
})