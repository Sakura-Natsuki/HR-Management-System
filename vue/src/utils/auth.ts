import type { UserRecord } from '../api'

const USER_KEY = 'currentUser'
const TOKEN_KEY = 'authToken'

export function getCurrentUser(): UserRecord | null {
  try {
    const storedUser = localStorage.getItem(USER_KEY)
    return storedUser ? (JSON.parse(storedUser) as UserRecord) : null
  } catch {
    localStorage.removeItem(USER_KEY)
    return null
  }
}

export function saveCurrentUser(user: UserRecord) {
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

export function saveAuthSession(token: string, user: UserRecord) {
  localStorage.setItem(TOKEN_KEY, token)
  saveCurrentUser(user)
}

export function getAuthToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export function clearCurrentUser() {
  localStorage.removeItem(USER_KEY)
  localStorage.removeItem(TOKEN_KEY)
}
