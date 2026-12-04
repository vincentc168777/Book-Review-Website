const KEY = 'tempUserId'

export function getUserId() {
  try {
    let id = localStorage.getItem(KEY)
    if (!id) {
      id = 'user-' + Math.random().toString(36).slice(2, 8)
      localStorage.setItem(KEY, id)
    }
    return id
  } catch {
    return 'user-anon'
  }
}

export function setUserId(id) {
  try {
    localStorage.setItem(KEY, id)
  } catch {
    /* storage unavailable, ignore */
  }
}