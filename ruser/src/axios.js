import axios from 'axios'

const instance = axios.create({
    baseURL: 'http://localhost:8087/red',
    timeout: 5000
})

export default instance
