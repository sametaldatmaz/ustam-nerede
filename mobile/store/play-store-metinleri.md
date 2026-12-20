# Play Store metinleri ve form yanıtları

## Mağaza girişi

**Uygulama adı (en fazla 30):**
Ustam Nerede

**Kısa açıklama (en fazla 80):**
Güvenilir ustayı bul, profilini incele ve doğrudan randevunu oluştur.

**Tam açıklama (en fazla 4000):**

İhtiyacın olan usta, bir tık uzağında!

Ustam Nerede, evindeki veya iş yerindeki tamir ve bakım işleri için doğru ustayı bulmanı ve doğrudan randevu almanı sağlar. Teklif toplamakla, telefonla tek tek aramakla uğraşma: ustayı seç, uygun gün ve saati belirle, talebini gönder.

Neler yapabilirsin?
• Elektrikçi, tesisatçı, boyacı, marangoz, kombi ve klima servisi, temizlik ve çilingir kategorilerinde usta ara
• Ustanın deneyimini, hizmet bölgesini, puanını ve müşteri yorumlarını incele
• Tarih, saat ve adres seçerek doğrudan randevu talebi oluştur
• Randevularının durumunu (onay bekliyor, onaylandı, tamamlandı) tek ekrandan takip et
• Gerekirse randevunu iptal et
• Tamamlanan işler için ustayı 1–5 yıldızla değerlendir ve yorum bırak

Gizliliğine önem veriyoruz
• Telefon numaran ve açık adresin yalnızca usta randevunu onayladıktan sonra o ustayla paylaşılır.
• Yorumların adın kısaltılarak gösterilir.
• Hesabını istediğin zaman uygulama içinden silebilirsin.
• Konum, kamera, rehber gibi izinler istenmez; reklam ve takip aracı kullanılmaz.

Ustam Nerede bir üniversite proje çalışması olarak geliştirilmiştir.

**Uygulama kategorisi:** Ev ve Ev Ürünleri (House & Home)
**Etiketler:** Ev hizmetleri, Tamir

---

## Uygulama içeriği formları

**Gizlilik politikası:** `https://<BACKEND-ADRESI>/gizlilik.html`

**Uygulama erişimi:** "Tüm işlevler veya bazı işlevler kısıtlı" → giriş bilgisi verin.
İnceleme ekibi için canlı sunucuda bir müşteri hesabı açın ve e-posta/şifresini buraya yazın.
Not: "Uygulamayı açtıktan sonra 'Kayıt olun' ile yeni hesap da oluşturulabilir."

**Reklamlar:** Hayır, uygulamada reklam yok.

**İçerik derecelendirmesi:** Kategori "Yardımcı Program / Diğer". Şiddet, cinsellik, kumar vb. tüm sorulara **Hayır**.
Kullanıcılar arası etkileşim: **Evet** (kullanıcılar yorum yazabiliyor ve usta ile randevu bilgisi paylaşılıyor).

**Hedef kitle:** 18 yaş ve üzeri. Çocuklara yönelik değil.

**Haber uygulaması:** Hayır. **Sağlık / finans / devlet uygulaması:** Hayır.

**Hesap silme:**
- Uygulama hesap oluşturmaya izin veriyor mu? **Evet**
- Hesap silme bağlantısı: `https://<BACKEND-ADRESI>/hesap-silme.html`

### Veri güvenliği formu

- Uygulama kullanıcı verisi topluyor veya paylaşıyor mu? **Evet**
- Aktarım sırasında veriler şifreleniyor mu? **Evet** (HTTPS)
- Kullanıcılar verilerinin silinmesini isteyebilir mi? **Evet** (uygulama içinden ve web sayfasından)

| Veri türü | Toplanıyor | Paylaşılıyor* | Zorunlu mu | Amaç |
|---|---|---|---|---|
| Kişisel bilgiler → Ad | Evet | Hayır | Zorunlu | Uygulama işlevselliği, Hesap yönetimi |
| Kişisel bilgiler → E-posta adresi | Evet | Hayır | Zorunlu | Hesap yönetimi |
| Kişisel bilgiler → Telefon numarası | Evet | Hayır | İsteğe bağlı | Uygulama işlevselliği |
| Kişisel bilgiler → Adres | Evet | Hayır | Zorunlu (randevu için) | Uygulama işlevselliği |
| Uygulama etkinliği → Diğer kullanıcı içerikleri (yorum, puan) | Evet | Hayır | İsteğe bağlı | Uygulama işlevselliği |

\* Google'ın tanımına göre, kullanıcının kendi başlattığı işlem için hizmet sağlayıcıya (ustaya) aktarım "paylaşım" sayılmaz.

Toplanmayanlar: konum, finansal bilgi, sağlık, fotoğraf/video, ses, rehber, takvim, cihaz kimlikleri, uygulama etkinliği/analiz, tarama geçmişi.
