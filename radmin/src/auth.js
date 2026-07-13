// 封装 fetch，自动携带 adminToken
export function authFetch(url, options = {}) {
  const token = localStorage.getItem('adminToken')
  
  if (!options.headers) {
    options.headers = {}
  }
  
  // 如果是 Headers 对象，转为普通对象
  if (options.headers instanceof Headers) {
    const obj = {}
    options.headers.forEach((value, key) => {
      obj[key] = value
    })
    options.headers = obj
  }
  
  // 添加 Authorization 头
  if (token) {
    options.headers['Authorization'] = token
  }
  
  // 确保 Accept 头存在
  if (!options.headers['Accept']) {
    options.headers['Accept'] = 'application/json'
  }
  
  return fetch(url, options)
}
