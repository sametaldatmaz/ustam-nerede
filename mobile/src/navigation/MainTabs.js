import { Ionicons } from '@expo/vector-icons'
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs'
import { StyleSheet, View } from 'react-native'
import { useSafeAreaInsets } from 'react-native-safe-area-context'
import CategoriesScreen from '../screens/CategoriesScreen'
import HomeScreen from '../screens/HomeScreen'
import MyBookingsScreen from '../screens/MyBookingsScreen'
import ProfileScreen from '../screens/ProfileScreen'
import { colors, weight } from '../theme'

const Tab = createBottomTabNavigator()

const ICONS = {
  HomeTab: 'home',
  CategoriesTab: 'grid',
  MyBookingsTab: 'calendar-clear',
  ProfileTab: 'person',
}

/** Alt menü: Ana Sayfa · Kategoriler · Randevularım · Profil. Aktif sekme turkuaz hap ile vurgulanır. */
export default function MainTabs() {
  const insets = useSafeAreaInsets()
  return (
    <Tab.Navigator
      screenOptions={({ route }) => ({
        headerShown: false,
        tabBarActiveTintColor: colors.teal600,
        tabBarInactiveTintColor: colors.subtle,
        tabBarLabelStyle: styles.label,
        tabBarStyle: [styles.bar, { height: 68 + Math.max(insets.bottom, 6), paddingBottom: Math.max(insets.bottom, 8) }],
        tabBarIcon: ({ focused, color }) => (
          <View style={[styles.iconWrap, focused && styles.iconActive]}>
            <Ionicons name={focused ? ICONS[route.name] : `${ICONS[route.name]}-outline`} size={22} color={color} />
          </View>
        ),
      })}
    >
      <Tab.Screen name="HomeTab" component={HomeScreen} options={{ title: 'Ana Sayfa' }} />
      <Tab.Screen name="CategoriesTab" component={CategoriesScreen} options={{ title: 'Kategoriler' }} />
      <Tab.Screen name="MyBookingsTab" component={MyBookingsScreen} options={{ title: 'Randevularım' }} />
      <Tab.Screen name="ProfileTab" component={ProfileScreen} options={{ title: 'Profil' }} />
    </Tab.Navigator>
  )
}

const styles = StyleSheet.create({
  bar: {
    backgroundColor: colors.surface,
    borderTopColor: colors.line,
    paddingTop: 6,
    elevation: 12,
    shadowColor: colors.navy800,
    shadowOpacity: 0.08,
    shadowRadius: 12,
    shadowOffset: { width: 0, height: -4 },
  },
  label: { fontSize: 11, fontWeight: weight.bold, marginTop: 2 },
  iconWrap: { width: 52, height: 30, borderRadius: 15, alignItems: 'center', justifyContent: 'center' },
  iconActive: { backgroundColor: colors.teal50 },
})
