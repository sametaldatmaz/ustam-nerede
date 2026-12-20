import { NavigationContainer, DefaultTheme } from '@react-navigation/native'
import * as ExpoSplashScreen from 'expo-splash-screen'
import { useEffect } from 'react'
import { SafeAreaProvider } from 'react-native-safe-area-context'
import { AuthProvider } from './src/context/AuthContext'
import RootNavigator from './src/navigation/RootNavigator'
import { colors } from './src/theme'

// Yerel (native) açılış ekranı, JS tarafındaki marka açılış ekranı hazır olunca kapanır.
ExpoSplashScreen.preventAutoHideAsync().catch(() => {})

const navTheme = {
  ...DefaultTheme,
  colors: { ...DefaultTheme.colors, primary: colors.teal500, background: colors.background, card: colors.surface, text: colors.ink, border: colors.line },
}

export default function App() {
  useEffect(() => {
    ExpoSplashScreen.hideAsync().catch(() => {})
  }, [])

  return (
    <SafeAreaProvider>
      <AuthProvider>
        <NavigationContainer theme={navTheme}>
          <RootNavigator />
        </NavigationContainer>
      </AuthProvider>
    </SafeAreaProvider>
  )
}
