# Ustam Nerede - canlı sitede yönetici hesabı ve demo ustaları oluşturur
# Şifreler bu bilgisayarda rastgele üretilir ve yalnızca config\canli-hesaplar.txt dosyasına yazılır
# (git'e eklenmez, ekrana basılmaz). Tekrar çalıştırmak güvenlidir: aynı şifreler ve hesaplar kullanılır.
# Çalıştırma:   powershell -ExecutionPolicy Bypass -File .\canli-hesaplar.ps1
# Yerel deneme: ... -File .\canli-hesaplar.ps1 -Yerel   (localhost:8081, AWS'ye dokunmaz)
param([switch]$Yerel)

$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
$aws = 'C:\Program Files\Amazon\AWSCLIV2\aws.exe'
$bolge = 'eu-north-1'
$ortam = 'ustam-nerede-env'
$site = if ($Yerel) { 'http://localhost:8081' } else { 'https://dsc1qfu3sjdl4.cloudfront.net' }
$dosya = Join-Path $PSScriptRoot $(if ($Yerel) { 'config\yerel-hesaplar.txt' } else { 'config\canli-hesaplar.txt' })
$adminEposta = 'yonetici@example.com'

# Kategori numaraları veritabanı göçündeki (Flyway) sırayla aynıdır.
$ustalar = @(
    @{ Ad = 'Ahmet';   Soyad = 'Yılmaz'; Eposta = 'usta.elektrik@example.com'; Kategori = 1; Baslik = 'Elektrik Ustası';      Il = 'İstanbul'; Ilce = 'Kadıköy' }
    @{ Ad = 'Mehmet';  Soyad = 'Demir';  Eposta = 'usta.tesisat@example.com';  Kategori = 2; Baslik = 'Su Tesisatı Ustası';   Il = 'İstanbul'; Ilce = 'Üsküdar' }
    @{ Ad = 'Mustafa'; Soyad = 'Kaya';   Eposta = 'usta.boya@example.com';     Kategori = 3; Baslik = 'Boya Badana Ustası';   Il = 'Ankara';   Ilce = 'Çankaya' }
    @{ Ad = 'Hasan';   Soyad = 'Çelik';  Eposta = 'usta.marangoz@example.com'; Kategori = 4; Baslik = 'Marangoz';             Il = 'İzmir';    Ilce = 'Bornova' }
    @{ Ad = 'Ali';     Soyad = 'Şahin';  Eposta = 'usta.kombi@example.com';    Kategori = 5; Baslik = 'Kombi Servis Ustası';  Il = 'Bursa';    Ilce = 'Nilüfer' }
    @{ Ad = 'Emre';    Soyad = 'Aydın';  Eposta = 'usta.klima@example.com';    Kategori = 6; Baslik = 'Klima Servis Ustası';  Il = 'Antalya';  Ilce = 'Muratpaşa' }
    @{ Ad = 'Ayşe';    Soyad = 'Arslan'; Eposta = 'usta.temizlik@example.com'; Kategori = 7; Baslik = 'Ev ve Ofis Temizliği'; Il = 'İstanbul'; Ilce = 'Beşiktaş' }
    @{ Ad = 'Murat';   Soyad = 'Koç';    Eposta = 'usta.cilingir@example.com'; Kategori = 8; Baslik = 'Çilingir';             Il = 'Ankara';   Ilce = 'Keçiören' }
)

function New-Sifre {
    $harfler = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789'
    $rng = New-Object Security.Cryptography.RNGCryptoServiceProvider
    $bayt = New-Object byte[] 1
    $sonuc = ''
    while ($sonuc.Length -lt 14) {
        $rng.GetBytes($bayt)
        if ($bayt[0] -lt $harfler.Length * 4) { $sonuc += $harfler[$bayt[0] % $harfler.Length] }
    }
    return 'Un7' + $sonuc
}

# Dönüş: @{ Kod; Veri }. HTTP hataları istisna yerine kod olarak döner; bağlantı hatası 0'dır.
function Invoke-Api($yontem, $yol, $govde, $jeton) {
    $p = @{ Uri = "$site/api$yol"; Method = $yontem; UseBasicParsing = $true; TimeoutSec = 30; Headers = @{} }
    if ($jeton) { $p.Headers.Authorization = "Bearer $jeton" }
    if ($govde) {
        $p.ContentType = 'application/json; charset=utf-8'
        $p.Body = [Text.Encoding]::UTF8.GetBytes(($govde | ConvertTo-Json -Depth 5 -Compress))
    }
    try {
        $r = Invoke-WebRequest @p
        return @{ Kod = [int]$r.StatusCode; Veri = ($r.Content | ConvertFrom-Json) }
    } catch {
        $kod = 0
        if ($_.Exception.Response) { $kod = [int]$_.Exception.Response.StatusCode }
        return @{ Kod = $kod; Veri = $null }
    }
}

function Assert-Tamam($sonuc, $islem) {
    if ($sonuc.Kod -lt 200 -or $sonuc.Kod -gt 299) { throw "$islem başarısız (HTTP $($sonuc.Kod))" }
}

# 1) Şifreler: önceki çalıştırmadan varsa aynıları, yoksa yenileri. Hesaplardan ÖNCE dosyaya yazılır.
$sifre = @{}
if (Test-Path $dosya) {
    foreach ($satir in Get-Content $dosya -Encoding UTF8) {
        if ($satir -match '^\s*(\S+@\S+)\s+\|\s+(\S+)') { $sifre[$Matches[1]] = $Matches[2] }
    }
}
if ($Yerel) {
    $blok = ((Get-Content (Join-Path $PSScriptRoot 'config\application.yml') -Raw -Encoding UTF8) -split '\n  admin:')[1]
    $adminEposta = [regex]::Match($blok, 'email:\s*"?([^"\s]+)').Groups[1].Value
    $sifre[$adminEposta] = [regex]::Match($blok, 'password:\s*"?([^"\s]+)').Groups[1].Value
}
foreach ($e in @($adminEposta) + $ustalar.Eposta) { if (-not $sifre[$e]) { $sifre[$e] = New-Sifre } }
$satirlar = @("USTAM NEREDE - GİRİŞ BİLGİLERİ (kimseyle paylaşmayın)", "Giriş sayfası: $site/giris", '', 'YÖNETİCİ',
    "$adminEposta | $($sifre[$adminEposta])", '', 'USTALAR')
foreach ($u in $ustalar) { $satirlar += "$($u.Eposta) | $($sifre[$u.Eposta]) | $($u.Ad) $($u.Soyad), $($u.Baslik)" }
$satirlar | Set-Content $dosya -Encoding UTF8

# 2) Yönetici: uygulama açılışta ADMIN_EMAIL / ADMIN_PASSWORD ayarlarından hesabı kendisi oluşturur.
$giris = @{ email = $adminEposta; password = $sifre[$adminEposta] }
$admin = Invoke-Api POST '/auth/login' $giris
if ($admin.Kod -eq 0 -or $admin.Kod -ge 500) { throw "Site cevap vermiyor: $site (HTTP $($admin.Kod))" }
if ($admin.Kod -ne 200 -and -not $Yerel) {
    $durum = & $aws elasticbeanstalk describe-environments --region $bolge --environment-names $ortam --query 'Environments[0].Status' --output text
    if ($durum -ne 'Ready') { throw "AWS ortamı şu an hazır değil ($durum). Birkaç dakika sonra tekrar çalıştırın." }
    Write-Host 'Yönetici hesabı AWS ayarlarına ekleniyor...'
    $ad = 'Namespace=aws:elasticbeanstalk:application:environment,OptionName='
    & $aws elasticbeanstalk update-environment --region $bolge --environment-name $ortam --query 'Status' --output text `
        --option-settings "${ad}ADMIN_EMAIL,Value=$adminEposta" "${ad}ADMIN_PASSWORD,Value=$($sifre[$adminEposta])" | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'AWS ayarı güncellenemedi' }
    Write-Host 'Uygulama yeniden başlıyor (birkaç dakika)...'
    for ($i = 0; $i -lt 40; $i++) {
        Start-Sleep -Seconds 10
        $admin = Invoke-Api POST '/auth/login' $giris
        if ($admin.Kod -eq 200) { break }
    }
}
if ($admin.Kod -ne 200) { throw "Yönetici girişi yapılamadı (HTTP $($admin.Kod))." }
Write-Host 'Yönetici hesabı hazır.'

# 3) Ustalar: kayıt (varsa giriş), profil, yönetici onayı.
$jeton = $admin.Veri.token
foreach ($u in $ustalar) {
    $kisi = "$($u.Ad) $($u.Soyad)"
    $r = Invoke-Api POST '/auth/register' @{ firstName = $u.Ad; lastName = $u.Soyad; email = $u.Eposta
        password = $sifre[$u.Eposta]; role = 'PROVIDER'; city = $u.Il; district = $u.Ilce }
    $yeni = $r.Kod -eq 201
    if ($r.Kod -eq 409) { $r = Invoke-Api POST '/auth/login' @{ email = $u.Eposta; password = $sifre[$u.Eposta] } }
    Assert-Tamam $r "$kisi hesabı"
    # Var olan ustanın sonradan düzenlediği profilin üzerine yazılmaz.
    $benim = Invoke-Api GET '/providers/me' $null $r.Veri.token
    Assert-Tamam $benim "$kisi profili"
    if ($yeni -or @($benim.Veri.profile.categories).Count -eq 0) {
        Assert-Tamam (Invoke-Api PUT '/providers/me' @{ headline = $u.Baslik; photoUrl = $null
            bio = 'Demo hesabı: Ustam Nerede projesinin tanıtımı için oluşturulmuş örnek usta profilidir.'
            experienceYears = $null; city = $u.Il; district = $u.Ilce; available = $true; categoryIds = @($u.Kategori) } $r.Veri.token) "$kisi profili"
    }
    if (-not $benim.Veri.approved) {
        Assert-Tamam (Invoke-Api PUT "/admin/providers/$($benim.Veri.profile.id)/approval" @{ value = $true } $jeton) "$kisi onayı"
    }
    Write-Host "Hazır: $kisi - $($u.Baslik)"
}
Write-Host "Bitti. Giriş bilgileri: $dosya"
