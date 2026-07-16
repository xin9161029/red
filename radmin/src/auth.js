// 封装 fetch，自动携带 adminToken
export function authFetch(url, options = {}) {
  const token = localStorage.getItem('adminToken')
  
  if (!options.headers) {
    options.headers = {}
  }
  
  if (options.headers instanceof Headers) {
    const obj = {}
    options.headers.forEach((value, key) => {
      obj[key] = value
    })
    options.headers = obj
  }
  
  if (token) {
    options.headers['Authorization'] = token
  }
  
  if (!options.headers['Accept']) {
    options.headers['Accept'] = 'application/json'
  }
  
  options.credentials = 'include'
  
  return fetch(url, options)
}
