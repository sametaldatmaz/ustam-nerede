import { Ionicons } from '@expo/vector-icons'
import { LinearGradient } from 'expo-linear-gradient'
import { useState } from 'react'
import Constants from 'expo-constants'
import { Alert, Linking, Pressable, RefreshControl, ScrollView, StyleSheet, Text, View } from 'react-native'
import { useSafeAreaInsets } from 'react-native-safe-area-context'
import Avatar from '../components/Avatar'
import { useAuth } from '../context/AuthContext'
import { BACKEND_URL, PRIVACY_URL } from '../config/env'
import { colors, font, radius, shadow, weight } from '../theme'
import confirmAction from '../utils/confirm'
import { formatDate, ROLE_LABELS } from '../utils/format'
import useStatusBar from '../utils/useStatusBar'

export default function ProfileScreen({ navigation }) {
  useStatusBar('light')
  const insets = useSafeAreaInsets()
  const { user, logout, refreshUser } = useAuth()
  const [refreshing, setRefreshing] = useState(false)

  const onRefresh = async () => {
    setRefreshing(true)
    try {
      await refreshUser()
    } catch (e) {
      Alert.alert('Bilgiler yenilenemedi', e.message)
    } finally {
      setRefreshing(false)
    }
  }

  const confirmLogout = () =>
    confirmAction({
      title: 'Çıkış yap',
      message: 'Hesabınızdan çıkış yapmak istediğinize emin misiniz?',
      confirmText: 'Çıkış yap',
      destructive: true,
      onConfirm: logout,
    })

  if (!user) return null

  return (
    <ScrollView
      style={styles.flex}
      contentContainerStyle={{ paddingBottom: 40 }}
      refreshControl={<RefreshControl refreshing={refreshing} onRefresh={onRefresh} tintColor={colors.teal400} />}
    >
      <LinearGradient colors={[colors.navy950, colors.navy800]} style={[styles.hero, { paddingTop: insets.top + 24 }]}>
        <View style={styles.glow} />
        <Avatar firstName={user.firstName} lastName={user.lastName} size={84} style={styles.avatar} />
        <Text style={styles.name}>
          {user.firstName} {user.lastName}
        </Text>
        <View style={styles.role}>
          <Ionicons name="person" size={12} color={colors.teal400} />
          <Text style={styles.roleText}>{ROLE_LABELS[user.role] ?? user.role}</Text>
        </View>
      </LinearGradient>

      <View style={styles.body}>
        <Text style={styles.groupTitle}>Hesap bilgileri</Text>
        <View style={styles.group}>
          <InfoRow icon="person-outline" label="Ad" value={user.firstName} />
          <InfoRow icon="people-outline" label="Soyad" value={user.lastName} />
          <InfoRow icon="mail-outline" label="E-posta" value={user.email} />
          <InfoRow icon="call-outline" label="Telefon" value={user.phone || 'Eklenmemiş'} muted={!user.phone} />
          <InfoRow icon="calendar-outline" label="Üyelik tarihi" value={formatDate(user.createdAt)} last />
        </View>

        <Text style={styles.groupTitle}>Hızlı erişim</Text>
        <View style={styles.group}>
          <LinkRow icon="calendar-clear-outline" label="Randevularım" onPress={() => navigation.navigate('MyBookingsTab')} />
          <LinkRow icon="grid-outline" label="Hizmet kategorileri" onPress={() => navigation.navigate('CategoriesTab')} last />
        </View>

        <Text style={styles.groupTitle}>Gizlilik ve hesap</Text>
        <View style={styles.group}>
          <LinkRow icon="shield-checkmark-outline" label="Gizlilik Politikası" onPress={() => Linking.openURL(PRIVACY_URL)} />
          <LinkRow icon="trash-outline" label="Hesabımı sil" onPress={() => navigation.navigate('DeleteAccount')} last />
        </View>

        <Pressable style={({ pressed }) => [styles.logout, pressed && { opacity: 0.8 }]} onPress={confirmLogout}>
          <Ionicons name="log-out-outline" size={20} color={colors.danger} />
          <Text style={styles.logoutText}>Çıkış yap</Text>
        </Pressable>

        <Text style={styles.dev}>
          Sürüm {Constants.expoConfig?.version ?? ''}
          {__DEV__ ? ` · Backend: ${BACKEND_URL}` : ''}
        </Text>
      </View>
    </ScrollView>
  )
}

function InfoRow({ icon, label, value, muted, last }) {
  return (
    <View style={[styles.row, !last && styles.rowBorder]}>
      <View style={styles.rowIcon}>
        <Ionicons name={icon} size={18} color={colors.teal600} />
      </View>
      <Text style={styles.rowLabel}>{label}</Text>
      <Text style={[styles.rowValue, muted && { color: colors.subtle }]} numberOfLines={1}>
        {value}
      </Text>
    </View>
  )
}

function LinkRow({ icon, label, onPress, last }) {
  return (
    <Pressable style={({ pressed }) => [styles.row, !last && styles.rowBorder, pressed && { opacity: 0.7 }]} onPress={onPress}>
      <View style={styles.rowIcon}>
        <Ionicons name={icon} size={18} color={colors.teal600} />
      </View>
      <Text style={[styles.rowLabel, { flex: 1, color: colors.ink, fontWeight: weight.semibold }]}>{label}</Text>
      <Ionicons name="chevron-forward" size={18} color={colors.subtle} />
    </Pressable>
  )
}

const styles = StyleSheet.create({
  flex: { flex: 1, backgroundColor: colors.background },
  hero: { alignItems: 'center', paddingBottom: 30, borderBottomLeftRadius: 30, borderBottomRightRadius: 30, overflow: 'hidden' },
  glow: { position: 'absolute', left: -70, bottom: -90, width: 240, height: 240, borderRadius: 120, backgroundColor: 'rgba(20,184,166,0.16)' },
  avatar: { borderWidth: 3, borderColor: 'rgba(45,212,191,0.5)' },
  name: { color: '#fff', fontSize: font.xxl, fontWeight: weight.heavy, marginTop: 14 },
  role: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 5,
    marginTop: 8,
    paddingHorizontal: 12,
    paddingVertical: 5,
    borderRadius: radius.pill,
    backgroundColor: 'rgba(45,212,191,0.14)',
  },
  roleText: { color: colors.teal400, fontSize: font.xs, fontWeight: weight.bold },
  body: { padding: 16 },
  groupTitle: { fontSize: font.sm, fontWeight: weight.bold, color: colors.muted, marginTop: 10, marginBottom: 8, marginLeft: 4, textTransform: 'uppercase', letterSpacing: 0.6 },
  group: { backgroundColor: colors.surface, borderRadius: radius.lg, paddingHorizontal: 14, marginBottom: 14, ...shadow.sm },
  row: { flexDirection: 'row', alignItems: 'center', gap: 12, paddingVertical: 14 },
  rowBorder: { borderBottomWidth: 1, borderBottomColor: colors.line },
  rowIcon: { width: 34, height: 34, borderRadius: 10, backgroundColor: colors.teal50, alignItems: 'center', justifyContent: 'center' },
  rowLabel: { fontSize: font.sm, color: colors.muted },
  rowValue: { flex: 1, textAlign: 'right', fontSize: font.md, color: colors.ink, fontWeight: weight.semibold },
  logout: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 8,
    height: 54,
    borderRadius: radius.md,
    backgroundColor: colors.dangerSoft,
    marginTop: 6,
  },
  logoutText: { color: colors.danger, fontSize: font.md, fontWeight: weight.bold },
  dev: { textAlign: 'center', fontSize: font.xs, color: colors.subtle, marginTop: 18 },
})
