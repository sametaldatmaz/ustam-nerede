# Ustam Nerede – Mobil (React Native + Expo)

Mevcut Spring Boot backend'ini (`/api/...`) kullanan müşteri mobil uygulaması.
Backend ve web projesine dokunulmaz; tüm veri gerçek API'den gelir.

## Telefonda çalıştırma (Expo Go)

1. Backend'i başlatın (proje kökünde `baslat.bat` veya `mvnw.cmd spring-boot:run`) → `http://localhost:8081`
2. Telefona **Expo Go** uygulamasını kurun (Play Store / App Store).
3. Bilgisayar ve telefon **aynı Wi-Fi ağında** olsun.
4. Bu klasörde:

   ```bash
   npm install      # yalnızca ilk sefer
   npm start        # = npx expo start --port 8082
   ```

5. Terminaldeki QR kodu okutun (Android: Expo Go içinden, iPhone: Kamera uygulamasıyla).

> Metro neden 8082'de? Backend 8081 portunu kullanıyor; Expo'nun varsayılan portu da 8081 olduğu için çakışmasın diye.
> `npx expo start` yazarsanız Expo 8081'in dolu olduğunu söyleyip başka port önerir; `npm start` bunu otomatik yapar.

## Backend adresi (API_BASE_URL) – tek yer

`src/config/env.js`

- Varsayılan: Expo'nun çalıştığı bilgisayarın IP'si otomatik alınır → `http://<bilgisayar-IP>:8081/api`
- Elle vermek için `.env.example` dosyasını `.env` olarak kopyalayın:

  ```
  EXPO_PUBLIC_API_URL=http://192.168.1.20:8081
  ```

  Sonra `npm start -- --clear` ile yeniden başlatın.

Telefondaki `localhost` telefonun kendisidir; bu yüzden hiçbir yerde `localhost` sabit yazılmaz.
Giriş ekranının altındaki **"Bağlantıyı test et"** (yalnızca geliştirmede görünür) hangi adrese
bağlanıldığını ve bağlantının çalışıp çalışmadığını gösterir.

## Telefon backend'e ulaşamıyorsa

1. Bilgisayarda tarayıcıdan `http://<bilgisayar-IP>:8081/api/categories` açılıyor mu? (IP: `ipconfig` → Wi-Fi → IPv4)
2. Telefonun tarayıcısından aynı adresi açın. Açılmıyorsa sorun ağ/firewall'dadır:
   - **Windows Firewall**: Java (backend) ve Node (Expo) için "Özel" ve "Ortak" ağlarda izin verin.
     Gerekirse yönetici PowerShell'de:

     ```powershell
     New-NetFirewallRule -DisplayName "Ustam Nerede Backend 8081" -Direction Inbound -Protocol TCP -LocalPort 8081 -Action Allow -Profile Private,Public
     New-NetFirewallRule -DisplayName "Ustam Nerede Expo 8082" -Direction Inbound -Protocol TCP -LocalPort 8082 -Action Allow -Profile Private,Public
     ```

   - **Yurt / kampüs / misafir Wi-Fi** (ör. KYK/GSB): Bu ağlar cihazların birbirini görmesini engeller (istemci izolasyonu).
     Firewall doğru olsa bile telefon bilgisayara ulaşamaz. Çözüm: telefonun **mobil erişim noktasını (hotspot)** açıp
     bilgisayarı ona bağlayın; IP değişse bile uygulama yeni IP'yi otomatik bulur.
3. QR ile uygulama hiç açılmıyorsa: `npm run tunnel` (Metro'yu internet üzerinden açar). Tünel modunda backend
   adresi otomatik bulunamaz; `.env` içinde `EXPO_PUBLIC_API_URL` verilmeli ve telefon backend'e yine doğrudan ulaşabilmelidir.

CORS: CORS yalnızca tarayıcılar için geçerlidir; Android/iOS uygulaması backend'e doğrudan istek atar,
bu yüzden backend'de CORS değişikliği gerekmez ve yapılmamıştır.

## Yapı

```
App.js                     NavigationContainer + AuthProvider
src/config/env.js          API adresi (tek yer)
src/api/apiClient.js       Axios örneği, JWT ekleme, 401'de oturumu kapatma
src/services/              authService, categoryService, providerService, bookingService, reviewService
src/storage/               Oturum: token expo-secure-store'da, kullanıcı bilgisi AsyncStorage'da
src/context/AuthContext.js Giriş / kayıt / çıkış / açılışta oturumu geri yükleme
src/navigation/            RootNavigator (stack) + MainTabs (alt menü)
src/screens/               Splash, Login, Register, ForgotPassword, Home, Categories, Providers,
                           ProviderDetail, BookingCreate, BookingSuccess, MyBookings, Review, Profile
src/components/            Ortak arayüz bileşenleri
src/theme/                 Renk, boşluk, yazı ve gölge değerleri (web tasarım diliyle uyumlu)
```

## Kullanılan backend uçları

| Ekran | Uç |
|---|---|
| Giriş / Kayıt | `POST /api/auth/login`, `POST /api/auth/register` (role: `CUSTOMER`), `GET /api/users/me` |
| Hesap silme | `DELETE /api/users/me` `{ password }` |
| Kategoriler | `GET /api/categories` |
| Usta listesi / detay | `GET /api/providers?categoryId=`, `GET /api/providers/{id}`, `GET /api/providers/{id}/reviews` |
| Randevu | `POST /api/bookings`, `GET /api/bookings/my`, `PUT /api/bookings/{id}/cancel` |
| Değerlendirme | `POST /api/reviews` (yalnızca `COMPLETED` ve bir kez) |

Randevu durumları backend `BookingStatus` ile aynıdır: `PENDING`, `CONFIRMED`, `REJECTED`, `COMPLETED`, `CANCELLED`.

## Yerel geliştirme test hesabı

Geliştirme sırasında yerel veritabanında oluşturulmuş müşteri hesabı:
`mobil-test@ustamnerede.local` / `MobilTest2026`
