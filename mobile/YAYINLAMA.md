# Ustam Nerede – Google Play'de yayınlama rehberi

Toplam süre yaklaşık **3 hafta**: kurulum 1–2 gün, **zorunlu 14 günlük kapalı test**, üretim incelemesi birkaç gün.
Kapalı test süresi dolmadan herkese açık yayına geçilemez; bu yüzden 1. ve 4. adımları ilk gün bitirmeye çalışın.

Kodda hazır olanlar:
- Uygulama içinden **hesap silme** (Profil → Hesabımı sil) ve backend'de `DELETE /api/users/me`
- Backend'in yayınladığı **gizlilik politikası** (`/gizlilik.html`) ve **hesap silme** (`/hesap-silme.html`) sayfaları
- Android paket kimliği: `com.ustamnerede.app` (Play'e ilk yüklemeden sonra **değiştirilemez**)
- Uygulama ikonları, açılış ekranı, Play ikonu (`store/play-icon-512.png`) ve öne çıkan görsel (`store/feature-graphic-1024x500.png`)
- `eas.json` derleme profilleri, `Dockerfile` (backend için)
- Mağaza metinleri ve form yanıtları: [store/play-store-metinleri.md](store/play-store-metinleri.md)

---

## 0. Önce doldurulacak iki şey

1. `src/main/resources/static/gizlilik.html` ve `hesap-silme.html` dosyalarında **`[İLETİŞİM E-POSTASI]`** yazan yerlere
   kişisel verilerle ilgili taleplerin gönderileceği e-posta adresini yazın (Google bunu zorunlu tutuyor).
2. Bunlar ve backend kodu bir sonraki adımda sunucuya gider.

## 1. Backend (AWS) — kuruldu

Backend AWS'de çalışıyor (Stockholm, eu-north-1): Elastic Beanstalk + RDS MySQL, HTTPS adresi CloudFront'tan.
Ayrıntılar ve güncelleme yükleme: kökteki [AWS-YAYINLAMA.md](../AWS-YAYINLAMA.md).

- Canlı adres: **https://dsc1qfu3sjdl4.cloudfront.net**
- Kontrol: `/api/categories`, `/gizlilik.html`, `/hesap-silme.html`

**Veriler:** Yeni veritabanı boş başlar; tablolar ve 8 kategori otomatik oluşur ama usta yoktur.
Yönetici hesabıyla web panelinden usta onaylayın. Mağaza incelemesinde liste boş görünmesin diye
en az birkaç onaylı usta olması önerilir.

## 2. Mobil uygulamayı canlı sunucuya bağlama

`mobile/eas.json` zaten canlı adrese ayarlı (`EXPO_PUBLIC_API_URL`).

## 3. Android paketini üretme (EAS – bilgisayarda Android Studio gerekmez)

```bash
cd mobile
npx eas-cli@latest init
npx eas-cli@latest build -p android --profile preview
npx eas-cli@latest build -p android --profile production
```

- `init` projeyi Expo hesabınıza (sakamet) bağlar; bir kez yapılır.
- `preview` → doğrudan Android telefona kurulabilen **APK** (test için). Derleme bitince QR/bağlantı verir.
- `production` → Play'e yüklenecek **.aab** dosyası. İmzalama anahtarını sorduğunda **Yes** deyin;
  EAS anahtarı sizin için oluşturup güvenle saklar (bu anahtarı kaybetmek güncellemeyi imkânsız kılar).
- Ücretsiz Expo planında derleme kuyruğu birkaç dakika ile bir saat arası sürebilir.

## 4. Google Play Console hesabı

1. <https://play.google.com/console> → **kişisel** geliştirici hesabı, 25 $ (tek sefer).
2. Kimlik doğrulaması (kimlik kartı) birkaç gün sürebilir.
3. **Önemli:** yeni hesaplarda Play Console mobil uygulaması üzerinden **bir Android cihaza erişim doğrulaması**
   isteniyor. iPhone ile yapılamaz; bir arkadaşın Android telefonunu kullanabilirsiniz.

## 5. Uygulamayı Play Console'da oluşturma

**Uygulama oluştur:** ad "Ustam Nerede", varsayılan dil Türkçe, Uygulama, Ücretsiz.

**Mağaza girişi:** metinler [store/play-store-metinleri.md](store/play-store-metinleri.md) dosyasında hazır.
- Uygulama simgesi: `store/play-icon-512.png`
- Öne çıkan görsel: `store/feature-graphic-1024x500.png`
- En az 2 telefon ekran görüntüsü (en-boy oranı en fazla 2:1 olmalı; iPhone ekran görüntüleri bu oranı aşar, kırpılması gerekir)

**Uygulama içeriği** bölümündeki formlar (yanıtlar metin dosyasında):
gizlilik politikası adresi, uygulama erişimi (inceleme için demo hesap), reklam yok, içerik derecelendirmesi,
hedef kitle (18+), **Veri güvenliği** formu ve **hesap silme** adresi.

## 6. Kapalı test (14 gün – zorunlu)

1. **Test → Kapalı test → Kanal oluştur**, 3. adımdaki `.aab` dosyasını yükleyin (veya `npx eas-cli submit -p android`).
2. **Test kullanıcıları:** en az **12 kişinin** Gmail adresini ekleyin (Android telefonu olan arkadaşlar).
3. Her test kullanıcısı davet bağlantısından "Test kullanıcısı ol"u kabul edip uygulamayı kurmalı ve
   **14 gün boyunca** kurulu tutmalı. Ara sıra açıp kullanmaları ve geri bildirim vermeleri önerilir.
4. 14 gün sonunda **Gösterge paneli → Üretime erişim için başvur** formunu doldurun (test sürecini anlatan kısa yanıtlar).
5. Onay sonrası **Üretim** kanalına aynı paketi yükleyip incelemeye gönderin. İnceleme genelde 1–7 gün sürer.

Hocanıza teslim için: kapalı test sırasında test bağlantısı, onaydan sonra herkese açık Play Store bağlantısı paylaşılabilir.

## Güncelleme yayınlama

Kodu değiştirin → `app.json` içindeki `version` değerini artırın (ör. 1.0.1) →
`npx eas-cli build -p android --profile production` → yeni `.aab`'yi Play Console'a yükleyin.
`versionCode` EAS tarafından otomatik artırılır.
