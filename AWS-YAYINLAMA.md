# Ustam Nerede — AWS kurulumu

**Canlı adres: https://dsc1qfu3sjdl4.cloudfront.net**

| Sayfa | Adres |
|---|---|
| Web sitesi | https://dsc1qfu3sjdl4.cloudfront.net/ |
| API örneği | https://dsc1qfu3sjdl4.cloudfront.net/api/categories |
| Gizlilik (Google Play) | https://dsc1qfu3sjdl4.cloudfront.net/gizlilik.html |
| Hesap silme (Google Play) | https://dsc1qfu3sjdl4.cloudfront.net/hesap-silme.html |
| Sağlık kontrolü | https://dsc1qfu3sjdl4.cloudfront.net/actuator/health |

## Mimari

```
Telefon (mobil uygulama) ─┐
Tarayıcı (web sitesi) ────┴─► CloudFront  (HTTPS, dağıtım E23CB5WILM8NLY)
                                   │
                                   ▼
                     Elastic Beanstalk  ustam-nerede-env  (Java 21 / Corretto, t3.micro, tek sunucu)
                       ustam-nerede.jar = Spring Boot API + React web sitesi
                                   │  yalnızca ustam-app-sg grubundan 3306
                                   ▼
                     RDS MySQL 8.4  ustam-db  (db.t4g.micro, 20 GB, dışarıya kapalı)
```

- **Bölge:** Europe (Stockholm) **eu-north-1**. Hesabın kuruluş politikası başka bölgelere izin vermiyor;
  konsolda sağ üstten bu bölgeyi seçin, yoksa kaynakları göremezsiniz.
- Web sitesi jar'ın içinde gelir: `/` ve sayfa yolları siteyi, `/api/...` API'yi açar.
- CloudFront, Beanstalk'ın düz HTTP adresine HTTPS ekler (Android uygulaması HTTP'ye bağlanmaz).
  Önbellek kapalıdır (CachingDisabled), tüm başlıklar (Authorization dahil) uygulamaya iletilir.

| Kaynak | Ad / kimlik |
|---|---|
| Beanstalk uygulaması / ortamı | `ustam-nerede` / `ustam-nerede-env` (`ustam-nerede.eu-north-1.elasticbeanstalk.com`) |
| RDS | `ustam-db`, veritabanı `ustam_nerede`, kullanıcı `ustam_app` |
| Güvenlik grupları | `ustam-app-sg` (sunucu), `ustam-db-sg` (veritabanı, yalnızca ustam-app-sg'den 3306) |
| IAM rolleri | `aws-elasticbeanstalk-ec2-role`, `aws-elasticbeanstalk-service-role` |
| CLI kullanıcısı | `ustam-deploy` (AdministratorAccess, erişim anahtarıyla) |
| S3 | `elasticbeanstalk-eu-north-1-423714263646` (jar sürümleri) |

**Gizli değerler** (veritabanı şifresi, JWT_SECRET) `config/aws-gizli.env` dosyasında ve Beanstalk ortam
değişkenlerindedir. Bu dosya git'e eklenmez; paylaşmayın.

## Yeni sürüm yükleme

Kodu değiştirdikten sonra proje klasöründe:

```powershell
powershell -ExecutionPolicy Bypass -File .\aws-guncelle.ps1
```

Web sitesini ve backend'i derler, S3'e yükler ve ortamı yeni sürüme geçirir (birkaç dakika).
Yalnızca jar üretmek için: `aws-paket.ps1` (çıktı `aws\ustam-nerede.jar`).

## Yönetici hesabı

İlk yönetici hesabı için Beanstalk ortam değişkenlerine `ADMIN_EMAIL` ve `ADMIN_PASSWORD` eklenir;
uygulama açılırken o e-postayla hesap yoksa bir kez oluşturur.
Konsol: **Elastic Beanstalk → ustam-nerede-env → Configuration → Updates, monitoring, and logging → Edit →
Environment properties** → iki değeri ekleyin → Apply.

## Sorun giderme

**Elastic Beanstalk → ustam-nerede-env → Logs → Request logs → Last 100 lines**, `web.stdout.log`:

| Logdaki ifade | Sebep |
|---|---|
| `Communications link failure` / timeout | Sunucu `ustam-app-sg` grubunda değil ya da `ustam-db-sg` kuralı silinmiş |
| `Access denied for user` | `DB_USERNAME` / `DB_PASSWORD` hatalı |
| `app.jwt.secret en az 32 karakter olmalı` | `JWT_SECRET` eksik ya da kısa |
| CloudFront 502/504 | Beanstalk ortamı kırmızı ya da yeniden başlıyor; birkaç dakika bekleyin |

## Ödev bittikten sonra (ücret çıkmaması için)

> Google Play'de uygulama yayında kalacaksa backend de açık kalmalıdır; kapatmadan önce bunu düşünün.

1. **CloudFront** → dağıtım → **Disable**, birkaç dakika sonra **Delete**
2. **Elastic Beanstalk** → ustam-nerede-env → Actions → **Terminate environment**
3. **RDS** → `ustam-db` → Actions → **Delete** (final snapshot gerekmez)
4. **IAM → Users → ustam-deploy** → erişim anahtarını ve kullanıcıyı silin
5. Billing sayfasında aktif bir şey kalmadığını kontrol edin
