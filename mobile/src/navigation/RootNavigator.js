import { createNativeStackNavigator } from '@react-navigation/native-stack'
import { useEffect, useState } from 'react'
import { useAuth } from '../context/AuthContext'
import BookingCreateScreen from '../screens/BookingCreateScreen'
import BookingSuccessScreen from '../screens/BookingSuccessScreen'
import DeleteAccountScreen from '../screens/DeleteAccountScreen'
import ForgotPasswordScreen from '../screens/ForgotPasswordScreen'
import LoginScreen from '../screens/LoginScreen'
import ProviderDetailScreen from '../screens/ProviderDetailScreen'
import ProvidersScreen from '../screens/ProvidersScreen'
import RegisterScreen from '../screens/RegisterScreen'
import ReviewScreen from '../screens/ReviewScreen'
import SplashScreen from '../screens/SplashScreen'
import { colors, weight } from '../theme'
import MainTabs from './MainTabs'

const Stack = createNativeStackNavigator()

const MIN_SPLASH_MS = 1200

const stackHeader = {
  headerTintColor: colors.navy900,
  headerTitleStyle: { fontWeight: weight.heavy, color: colors.ink },
  headerStyle: { backgroundColor: colors.background },
  headerShadowVisible: false,
  headerBackButtonDisplayMode: 'minimal',
  contentStyle: { backgroundColor: colors.background },
}

/**
 * Oturum yoksa: Giriş · Kayıt · Şifremi unuttum
 * Oturum varsa: Alt menülü ana ekranlar + usta listesi, usta detay, randevu ve değerlendirme ekranları
 */
export default function RootNavigator() {
  const { status } = useAuth()
  const [minTimePassed, setMinTimePassed] = useState(false)

  useEffect(() => {
    const t = setTimeout(() => setMinTimePassed(true), MIN_SPLASH_MS)
    return () => clearTimeout(t)
  }, [])

  if (status === 'restoring' || !minTimePassed) return <SplashScreen />

  return (
    <Stack.Navigator screenOptions={stackHeader}>
      {status === 'authenticated' ? (
        <>
          <Stack.Screen name="Main" component={MainTabs} options={{ headerShown: false }} />
          <Stack.Screen name="Providers" component={ProvidersScreen} options={{ title: 'Ustalar' }} />
          <Stack.Screen name="ProviderDetail" component={ProviderDetailScreen} options={{ headerShown: false }} />
          <Stack.Screen name="BookingCreate" component={BookingCreateScreen} options={{ title: 'Randevu Oluştur' }} />
          <Stack.Screen
            name="BookingSuccess"
            component={BookingSuccessScreen}
            options={{ headerShown: false, gestureEnabled: false, animation: 'fade' }}
          />
          <Stack.Screen name="Review" component={ReviewScreen} options={{ title: 'Değerlendir', presentation: 'modal' }} />
          <Stack.Screen name="DeleteAccount" component={DeleteAccountScreen} options={{ title: 'Hesap silme' }} />
        </>
      ) : (
        <>
          <Stack.Screen name="Login" component={LoginScreen} options={{ headerShown: false }} />
          <Stack.Screen name="Register" component={RegisterScreen} options={{ headerShown: false }} />
          <Stack.Screen name="ForgotPassword" component={ForgotPasswordScreen} options={{ headerShown: false }} />
        </>
      )}
    </Stack.Navigator>
  )
}
