import { createContext, useContext } from 'react'

export const OturumContext = createContext(null)

export function useOturum() {
  return useContext(OturumContext)
}
