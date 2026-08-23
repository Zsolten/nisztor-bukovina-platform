import { createContext, useContext } from 'react'

export type AdminSessionEndReason = 'expired' | 'rejected' | null
export type AuthorizedFetch = (input: RequestInfo | URL, init?: RequestInit) => Promise<Response>

interface AdminAuthContextValue {
  accessToken: string | null
  authorizedFetch: AuthorizedFetch
  clearRejectedSession: () => void
  expiresAt: string | null
  isAuthenticated: boolean
  login: (email: string, password: string) => Promise<void>
  logout: () => Promise<void>
  sessionEndReason: AdminSessionEndReason
}

export const AdminAuthContext = createContext<AdminAuthContextValue | null>(null)

export function useAdminAuth() {
  const context = useContext(AdminAuthContext)
  if (!context) {
    throw new Error('useAdminAuth must be used inside AdminAuthProvider')
  }
  return context
}
