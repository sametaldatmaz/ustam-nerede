import { Ionicons } from '@expo/vector-icons'
import { useState } from 'react'
import { Pressable, StyleSheet, Text, View } from 'react-native'
import apiClient from '../api/apiClient'
import { BACKEND_URL } from '../config/env'
import { colors, font, radius, weight } from '../theme'

/**
 * Yalnızca geliştirme sırasında görünür: uygulamanın hangi backend adresine bağlandığını
 * gösterir ve herkese açık GET /api/categories ile bağlantıyı test eder.
 */
export default function ConnectionCheck() {
  const [state, setState] = useState({ status: 'idle', message: '' })
  if (!__DEV__) return null

  const test = async () => {
    setState({ status: 'checking', message: '' })
    try {
      const { data } = await apiClient.get('/categories', { timeout: 6000 })
      setState({ status: 'ok', message: `Bağlantı başarılı · ${data.length} kategori` })
    } catch (error) {
      setState({ status: 'fail', message: error.message })
    }
  }

  const color = state.status === 'ok' ? colors.success : state.status === 'fail' ? colors.danger : colors.muted
  return (
    <View style={styles.box}>
      <View style={styles.row}>
        <Ionicons name="server-outline" size={14} color={colors.muted} />
        <Text style={styles.url} numberOfLines={1}>
          {BACKEND_URL}
        </Text>
        <Pressable onPress={test} hitSlop={8} disabled={state.status === 'checking'}>
          <Text style={styles.link}>{state.status === 'checking' ? 'Deneniyor...' : 'Bağlantıyı test et'}</Text>
        </Pressable>
      </View>
      {state.message ? <Text style={[styles.msg, { color }]}>{state.message}</Text> : null}
    </View>
  )
}

const styles = StyleSheet.create({
  box: {
    marginTop: 22,
    alignSelf: 'stretch',
    padding: 10,
    borderRadius: radius.sm,
    borderWidth: 1,
    borderStyle: 'dashed',
    borderColor: colors.line,
  },
  row: { flexDirection: 'row', alignItems: 'center', gap: 6 },
  url: { flex: 1, fontSize: font.xs, color: colors.muted },
  link: { fontSize: font.xs, color: colors.teal600, fontWeight: weight.bold },
  msg: { fontSize: font.xs, marginTop: 6, lineHeight: 17 },
})
