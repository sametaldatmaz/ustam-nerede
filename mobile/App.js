import { Ionicons } from '@expo/vector-icons'
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs'
import { NavigationContainer } from '@react-navigation/native'
import { createNativeStackNavigator } from '@react-navigation/native-stack'
import { StatusBar } from 'expo-status-bar'
import { useEffect, useState } from 'react'
import { oturumBitinceCalistir, oturumKaydet, oturumOku, oturumSil } from './src/api'
import GirisEkrani from './src/ekranlar/GirisEkrani'
import KayitEkrani from './src/ekranlar/KayitEkrani'
import ProfilEkrani from './src/ekranlar/ProfilEkrani'
import RandevuAlEkrani from './src/ekranlar/RandevuAlEkrani'
import RandevularimEkrani from './src/ekranlar/RandevularimEkrani'
import UstaEkrani from './src/ekranlar/UstaEkrani'
import UstalarEkrani from './src/ekranlar/UstalarEkrani'
import { OturumContext } from './src/oturum'

const Stack = createNativeStackNavigator()
const Tab = createBottomTabNavigator()

const simge = ad => ({ color, size }) => <Ionicons name={ad} color={color} size={size} />

function AltMenu() {
  return (
    <Tab.Navigator>
      <Tab.Screen name="Ustalar" component={UstalarEkrani} options={{ title: 'Ustalar', tabBarIcon: simge('search') }} />
      <Tab.Screen name="Randevularim" component={RandevularimEkrani} options={{ title: 'Randevularım', tabBarIcon: simge('calendar') }} />
      <Tab.Screen name="Profil" component={ProfilEkrani} options={{ title: 'Profilim', tabBarIcon: simge('person') }} />
    </Tab.Navigator>
  )
}

export default function App() {
  const [hazir, setHazir] = useState(false)
  const [kisi, setKisi] = useState(null)

  async function girisTamam(sonuc) {
    await oturumKaydet(sonuc)
    setKisi(sonuc.user)
  }

  async function cikis() {
    await oturumSil()
    setKisi(null)
  }

  useEffect(() => {
    oturumBitinceCalistir(cikis)
    oturumOku().then(kayitliKisi => {
      setKisi(kayitliKisi)
      setHazir(true)
    })
  }, [])

  if (!hazir) return null

  return (
    <OturumContext.Provider value={{ kisi, girisTamam, cikis }}>
      <StatusBar style="dark" />
      <NavigationContainer>
        <Stack.Navigator>
          {kisi ? (
            <>
              <Stack.Screen name="Ana" component={AltMenu} options={{ headerShown: false }} />
              <Stack.Screen name="Usta" component={UstaEkrani} options={{ title: 'Usta' }} />
              <Stack.Screen name="RandevuAl" component={RandevuAlEkrani} options={{ title: 'Randevu Al' }} />
            </>
          ) : (
            <>
              <Stack.Screen name="Giris" component={GirisEkrani} options={{ title: 'Ustam Nerede?' }} />
              <Stack.Screen name="Kayit" component={KayitEkrani} options={{ title: 'Üye Ol' }} />
            </>
          )}
        </Stack.Navigator>
      </NavigationContainer>
    </OturumContext.Provider>
  )
}
