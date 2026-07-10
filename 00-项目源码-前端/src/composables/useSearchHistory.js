import { ref } from 'vue'

export function useSearchHistory(key) {
  const history = ref([])
  
  const loadHistory = () => {
    try {
      const stored = localStorage.getItem(`search_history_${key}`)
      history.value = stored ? JSON.parse(stored) : []
    } catch {
      history.value = []
    }
  }
  
  const addToHistory = (keyword) => {
    if (!keyword || !keyword.trim()) return
    const kw = keyword.trim()
    history.value = [kw, ...history.value.filter(h => h !== kw)].slice(0, 10)
    localStorage.setItem(`search_history_${key}`, JSON.stringify(history.value))
  }
  
  const clearHistory = () => {
    history.value = []
    localStorage.removeItem(`search_history_${key}`)
  }
  
  loadHistory()
  return { history, addToHistory, clearHistory }
}