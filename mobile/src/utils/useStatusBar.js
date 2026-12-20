import { useFocusEffect } from '@react-navigation/native'
import { setStatusBarStyle } from 'expo-status-bar'
import { useCallback } from 'react'

/** Ekran odaklandığında durum çubuğu rengini ayarlar ('light' koyu arka plan, 'dark' açık arka plan için). */
export default function useStatusBar(style) {
  useFocusEffect(
    useCallback(() => {
      setStatusBarStyle(style, true)
    }, [style]),
  )
}
