const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true,
  publicPath: '/',
  devServer: {
    host: '0.0.0.0',
    port: 8082,
    proxy: {
      '/api': {
        target: 'http://localhost:8087/red',
        changeOrigin: true,
        pathRewrite: { '^/api': '' },
        cookieDomainRewrite: '',
        cookiePathRewrite: '/',
        onProxyRes: function(proxyRes) {
          var cookies = proxyRes.headers['set-cookie']
          if (cookies) {
            proxyRes.headers['set-cookie'] = cookies.map(function(cookie) {
              return cookie.replace(/;\s*path=[^;]*/i, '; path=/')
            })
          }
        }
      },
      '/upload': {
        target: 'http://localhost:8087/red',
        changeOrigin: true,
        cookieDomainRewrite: '',
        cookiePathRewrite: '/',
        onProxyRes: function(proxyRes) {
          var cookies = proxyRes.headers['set-cookie']
          if (cookies) {
            proxyRes.headers['set-cookie'] = cookies.map(function(cookie) {
              return cookie.replace(/;\s*path=[^;]*/i, '; path=/')
            })
          }
        }
      },
      '/images': {
        target: 'http://localhost:8087/red',
        changeOrigin: true,
        cookieDomainRewrite: '',
        cookiePathRewrite: '/',
        onProxyRes: function(proxyRes) {
          var cookies = proxyRes.headers['set-cookie']
          if (cookies) {
            proxyRes.headers['set-cookie'] = cookies.map(function(cookie) {
              return cookie.replace(/;\s*path=[^;]*/i, '; path=/')
            })
          }
        }
      }
    }
  }
})