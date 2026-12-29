# Ustam Nerede – Mobil

Müşteriler için React Native (Expo) uygulaması. Web sitesiyle aynı Spring Boot API'sini kullanır.

## Telefonda çalıştırma

1. Telefona **Expo Go** uygulamasını kurun.
2. Bilgisayar ve telefon aynı Wi-Fi ağında olsun.
3. Bu klasörde:

   ```bash
   npm install
   npm start
   ```

4. Terminaldeki QR kodu okutun (Android: Expo Go içinden, iPhone: Kamera ile).

Telefon bilgisayara ulaşamıyorsa (yurt, kampüs ağı): `npm run tunnel`

## Backend adresi

Uygulama varsayılan olarak canlı sunucuya bağlanır, bilgisayarda backend çalıştırmak gerekmez.
Yereldeki backend için `.env.example` dosyasını `.env` olarak kopyalayıp bilgisayarın IP adresini yazın.

## Yapı

```
App.js                              Ekranlar arası geçiş, giriş yapan kişi
src/api.js                          Bütün istekler ve oturum
src/oturum.js                       Giriş yapan kişiyi ekranlara ulaştırır
src/parcalar.js                     Düğme, yazı alanı, renkler
src/yardimci.js                     Tarih, para, durum adları
src/ekranlar/GirisEkrani.js         POST /api/auth/login
src/ekranlar/KayitEkrani.js         POST /api/auth/register
src/ekranlar/UstalarEkrani.js       GET /api/categories, GET /api/providers
src/ekranlar/UstaEkrani.js          GET /api/providers/{id}, GET /api/providers/{id}/reviews
src/ekranlar/RandevuAlEkrani.js     POST /api/bookings
src/ekranlar/RandevularimEkrani.js  GET /api/bookings/my, iptal, ödeme, itiraz, yorum
src/ekranlar/ProfilEkrani.js        Çıkış, DELETE /api/users/me
```
