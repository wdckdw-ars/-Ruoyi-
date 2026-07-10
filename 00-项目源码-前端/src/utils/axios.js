import axios from 'axios'

const instance = axios.create({
  baseURL: '/api',
  timeout: 5000
})

instance.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = 'Bearer ' + token
  }
  const userId = localStorage.getItem('userId')
  const userType = localStorage.getItem('userType')
  if (userId && userType !== 'admin') {
    config.headers['X-User-Id'] = userId
  }
  return config
}, error => {
  return Promise.reject(error)
})

instance.interceptors.response.use(response => {
  return response.data
}, error => {
  if (error.response && error.response.status === 401) {
    localStorage.removeItem('token')
    localStorage.removeItem('userId')
    localStorage.removeItem('realName')
    localStorage.removeItem('username')
    localStorage.removeItem('userType')
    window.location.href = '/login'
  }
  return Promise.reject(error)
})

export default instance