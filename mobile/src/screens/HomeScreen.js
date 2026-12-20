import { Ionicons } from '@expo/vector-icons'
import { LinearGradient } from 'expo-linear-gradient'
import { Pressable, RefreshControl, ScrollView, StyleSheet, Text, View } from 'react-native'
import { useSafeAreaInsets } from 'react-native-safe-area-context'
import { CategoryTile } from '../components/CategoryTile'
import { LogoMark } from '../components/Logo'
import ProviderCard from '../components/ProviderCard'
import { EmptyState, ErrorState, LoadingState } from '../components/StateView'
import { useAuth } from '../context/AuthContext'
import { fetchCategories } from '../services/categoryService'
import { fetchProviders } from '../services/providerService'
import { colors, font, radius, shadow, weight } from '../theme'
import useAsync from '../utils/useAsync'
import useStatusBar from '../utils/useStatusBar'

const STEPS = [
  { icon: 'grid-outline', title: 'Hizmeti seç', text: 'İhtiyacın olan kategoriyi bul.' },
  { icon: 'person-circle-outline', title: 'Ustayı incele', text: 'Profil, puan ve yorumlara bak.' },
  { icon: 'calendar-outline', title: 'Randevu al', text: 'Tarih ve saati sen belirle.' },
]

export default function HomeScreen({ navigation }) {
  useStatusBar('light')
  const insets = useSafeAreaInsets()
  const { user } = useAuth()
  const categories = useAsync(fetchCategories)
  const providers = useAsync(() => fetchProviders({ size: 3 }))

  const refreshing = categories.refreshing || providers.refreshing
  const onRefresh = () => {
    categories.refresh()
    providers.refresh()
  }
  const openCategory = (category) => navigation.navigate('Providers', { categoryId: category.id, categoryName: category.name })

  return (
    <ScrollView
      style={styles.flex}
      contentContainerStyle={{ paddingBottom: 32 }}
      refreshControl={<RefreshControl refreshing={refreshing} onRefresh={onRefresh} tintColor={colors.teal400} />}
    >
      <LinearGradient colors={[colors.navy950, colors.navy900, colors.navy800]} style={[styles.hero, { paddingTop: insets.top + 16 }]}>
        <View style={styles.glow} />
        <View style={styles.topBar}>
          <View style={styles.brand}>
            <LogoMark size={30} />
            <Text style={styles.hello}>Merhaba{user?.firstName ? `, ${user.firstName}` : ''} 👋</Text>
          </View>
          <Pressable style={styles.iconBtn} onPress={() => navigation.navigate('MyBookingsTab')} accessibilityLabel="Randevularım">
            <Ionicons name="calendar-clear-outline" size={21} color="#fff" />
          </Pressable>
        </View>
        <Text style={styles.heroTitle}>
          İhtiyacın Olan Usta,{'\n'}
          <Text style={{ color: colors.teal400 }}>Bir Tık Uzağında!</Text>
        </Text>
        <Text style={styles.heroText}>
          İhtiyacınıza uygun ustayı bulun, profilini inceleyin ve doğrudan randevunuzu oluşturun.
        </Text>
        <Pressable style={styles.search} onPress={() => navigation.navigate('CategoriesTab')}>
          <Ionicons name="search" size={19} color={colors.muted} />
          <Text style={styles.searchText}>Hangi hizmete ihtiyacınız var?</Text>
          <View style={styles.searchGo}>
            <Ionicons name="arrow-forward" size={17} color="#fff" />
          </View>
        </Pressable>
      </LinearGradient>

      <View style={styles.section}>
        <View style={styles.sectionHead}>
          <Text style={styles.sectionTitle}>Hizmet kategorileri</Text>
          <Pressable onPress={() => navigation.navigate('CategoriesTab')} hitSlop={8}>
            <Text style={styles.seeAll}>Tümü</Text>
          </Pressable>
        </View>
        {categories.loading ? (
          <LoadingState message="Kategoriler yükleniyor..." />
        ) : categories.error ? (
          <ErrorState message={categories.error.message} onRetry={categories.reload} />
        ) : !categories.data?.length ? (
          <EmptyState icon="grid-outline" title="Henüz kategori bulunmuyor." message="Kategoriler eklendiğinde burada görünecek." />
        ) : (
          <View style={styles.grid}>
            {categories.data.map((c) => (
              <CategoryTile key={c.id} category={c} onPress={() => openCategory(c)} />
            ))}
          </View>
        )}
      </View>

      <View style={styles.section}>
        <Text style={styles.sectionTitle}>Nasıl çalışır?</Text>
        <View style={styles.steps}>
          {STEPS.map((s, i) => (
            <View key={s.title} style={styles.step}>
              <View style={styles.stepIcon}>
                <Ionicons name={s.icon} size={20} color={colors.teal600} />
                <Text style={styles.stepNo}>{i + 1}</Text>
              </View>
              <Text style={styles.stepTitle}>{s.title}</Text>
              <Text style={styles.stepText}>{s.text}</Text>
            </View>
          ))}
        </View>
      </View>

      <View style={styles.section}>
        <View style={styles.sectionHead}>
          <Text style={styles.sectionTitle}>Öne çıkan ustalar</Text>
          <Pressable onPress={() => navigation.navigate('Providers', {})} hitSlop={8}>
            <Text style={styles.seeAll}>Tümü</Text>
          </Pressable>
        </View>
        {providers.loading ? (
          <LoadingState message="Ustalar yükleniyor..." />
        ) : providers.error ? (
          <ErrorState message={providers.error.message} onRetry={providers.reload} />
        ) : !providers.data?.content?.length ? (
          <EmptyState icon="people-outline" title="Henüz kayıt bulunmuyor." message="Onaylı ustalar burada listelenecek." />
        ) : (
          providers.data.content.map((p) => (
            <ProviderCard key={p.id} provider={p} onPress={() => navigation.navigate('ProviderDetail', { providerId: p.id })} />
          ))
        )}
      </View>
    </ScrollView>
  )
}

const styles = StyleSheet.create({
  flex: { flex: 1, backgroundColor: colors.background },
  hero: {
    paddingHorizontal: 20,
    paddingBottom: 28,
    borderBottomLeftRadius: 30,
    borderBottomRightRadius: 30,
    overflow: 'hidden',
  },
  glow: {
    position: 'absolute',
    right: -80,
    top: 30,
    width: 260,
    height: 260,
    borderRadius: 130,
    backgroundColor: 'rgba(20,184,166,0.16)',
  },
  topBar: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between' },
  brand: { flexDirection: 'row', alignItems: 'center', gap: 10 },
  hello: { color: 'rgba(255,255,255,0.85)', fontSize: font.md, fontWeight: weight.semibold },
  iconBtn: {
    width: 42,
    height: 42,
    borderRadius: 14,
    backgroundColor: 'rgba(255,255,255,0.1)',
    alignItems: 'center',
    justifyContent: 'center',
  },
  heroTitle: { color: '#fff', fontSize: 29, fontWeight: weight.heavy, lineHeight: 36, marginTop: 26, letterSpacing: -0.6 },
  heroText: { color: 'rgba(255,255,255,0.72)', fontSize: font.md, lineHeight: 22, marginTop: 10 },
  search: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
    backgroundColor: '#fff',
    borderRadius: radius.lg,
    paddingLeft: 16,
    paddingRight: 6,
    height: 56,
    marginTop: 22,
    ...shadow.lg,
  },
  searchText: { flex: 1, color: colors.muted, fontSize: font.md },
  searchGo: {
    width: 44,
    height: 44,
    borderRadius: 14,
    backgroundColor: colors.teal500,
    alignItems: 'center',
    justifyContent: 'center',
  },
  section: { paddingHorizontal: 16, marginTop: 26 },
  sectionHead: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', marginBottom: 14 },
  sectionTitle: { fontSize: font.xl, fontWeight: weight.heavy, color: colors.ink, letterSpacing: -0.3 },
  seeAll: { color: colors.teal600, fontWeight: weight.bold, fontSize: font.sm },
  grid: { flexDirection: 'row', flexWrap: 'wrap', justifyContent: 'space-between' },
  steps: { flexDirection: 'row', gap: 10, marginTop: 14 },
  step: { flex: 1, backgroundColor: colors.surface, borderRadius: radius.lg, padding: 12, ...shadow.sm },
  stepIcon: {
    width: 40,
    height: 40,
    borderRadius: 13,
    backgroundColor: colors.teal50,
    alignItems: 'center',
    justifyContent: 'center',
    marginBottom: 10,
  },
  stepNo: {
    position: 'absolute',
    top: -6,
    right: -6,
    backgroundColor: colors.navy900,
    color: '#fff',
    fontSize: 10,
    fontWeight: weight.heavy,
    width: 18,
    height: 18,
    borderRadius: 9,
    textAlign: 'center',
    lineHeight: 18,
    overflow: 'hidden',
  },
  stepTitle: { fontSize: font.sm, fontWeight: weight.bold, color: colors.ink },
  stepText: { fontSize: 11.5, color: colors.muted, marginTop: 3, lineHeight: 16 },
})
