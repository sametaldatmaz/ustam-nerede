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

$musteriler = @(
    @{ Ad = 'Elif'; Soyad = 'Yıldırım'; Eposta = 'musteri.elif@example.com' }
    @{ Ad = 'Can';  Soyad = 'Öztürk';   Eposta = 'musteri.can@example.com' }
)

$adaylar = @(
    @{ Ad = 'Kerem'; Soyad = 'Polat'; Eposta = 'aday.kerem@example.com'; Kategori = 1; Baslik = 'Elektrikçi'; Il = 'İstanbul'; Ilce = 'Şişli';    Isletme = 'Polat Elektrik'; Yil = 7 }
    @{ Ad = 'Deniz'; Soyad = 'Acar';  Eposta = 'aday.deniz@example.com'; Kategori = 2; Baslik = 'Tesisatçı';  Il = 'İstanbul'; Ilce = 'Maltepe';  Isletme = 'Acar Tesisat';   Yil = 10 }
    @{ Ad = 'Fatma'; Soyad = 'Güneş'; Eposta = 'aday.fatma@example.com'; Kategori = 7; Baslik = 'Temizlik';   Il = 'İstanbul'; Ilce = 'Beşiktaş'; Isletme = 'Güneş Temizlik'; Yil = 5 }
)
$epostalar = @($adminEposta) + $ustalar.Eposta + $musteriler.Eposta + $adaylar.Eposta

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

function New-OrnekBelge {
    $yazi = 'BT /F1 22 Tf 60 740 Td (ORNEK BELGE) Tj 0 -36 Td /F1 13 Tf (Ustam Nerede proje sunumu icin hazirlanmistir, gecerli degildir.) Tj ET'
    $nesneler = @(
        '<< /Type /Catalog /Pages 2 0 R >>',
        '<< /Type /Pages /Kids [3 0 R] /Count 1 >>',
        '<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >>',
        "<< /Length $($yazi.Length) >>`nstream`n$yazi`nendstream",
        '<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>')
    $pdf = "%PDF-1.4`n"
    $yerler = @()
    for ($i = 0; $i -lt $nesneler.Count; $i++) {
        $yerler += $pdf.Length
        $pdf += "$($i + 1) 0 obj`n$($nesneler[$i])`nendobj`n"
    }
    $baslangic = $pdf.Length
    $pdf += "xref`n0 6`n0000000000 65535 f `n"
    foreach ($yer in $yerler) { $pdf += ('{0:D10} 00000 n ' -f $yer) + "`n" }
    $pdf += "trailer`n<< /Size 6 /Root 1 0 R >>`nstartxref`n$baslangic`n%%EOF"
    return [Text.Encoding]::ASCII.GetBytes($pdf)
}

function Assert-Tamam($sonuc, $islem) {
    if ($sonuc.Kod -lt 200 -or $sonuc.Kod -gt 299) { throw "$islem başarısız (HTTP $($sonuc.Kod))" }
}

$sifre = @{}
if (Test-Path $dosya) {
    $eski = Get-Content $dosya -Raw -Encoding UTF8
    foreach ($m in [regex]::Matches($eski, 'E-posta:\s+(\S+@\S+)\s+Şifre:\s+(\S+)')) { $sifre[$m.Groups[1].Value] = $m.Groups[2].Value }
    foreach ($e in $epostalar) {
        if ($eski.Contains($e) -and -not $sifre[$e] -and -not $Yerel) { throw "$dosya okunamadı: $e için şifre bulunamadı." }
    }
}
if ($Yerel) {
    $blok = ((Get-Content (Join-Path $PSScriptRoot 'config\application.yml') -Raw -Encoding UTF8) -split '\n  admin:')[1]
    $adminEposta = [regex]::Match($blok, 'email:\s*"?([^"\s]+)').Groups[1].Value
    $epostalar[0] = $adminEposta
    $sifre[$adminEposta] = [regex]::Match($blok, 'password:\s*"?([^"\s]+)').Groups[1].Value
}
foreach ($e in $epostalar) { if (-not $sifre[$e]) { $sifre[$e] = New-Sifre } }
$ad = if ($Yerel) { 'BİLGİSAYARINDAKİ SİTE' } else { 'CANLI SİTE' }
$diger = if ($Yerel) { 'canlı sitede (cloudfront)' } else { 'bilgisayarındaki sitede (localhost)' }
$satirlar = @("USTAM NEREDE - $ad", "Bu şifreler yalnızca $site adresinde çalışır, $diger çalışmaz.",
    'Bu dosyayı kimseyle paylaşma.', '', '===== ADMIN =====', "Giriş: $site/admin-giris.html", '',
    'E-posta:', $adminEposta, 'Şifre:', $sifre[$adminEposta], '', '', '===== MÜŞTERİLER =====', "Giriş: $site/giris.html")
foreach ($m in $musteriler) {
    $satirlar += @('', "--- $($m.Ad) $($m.Soyad) ---", 'E-posta:', $m.Eposta, 'Şifre:', $sifre[$m.Eposta])
}
$satirlar += @('', '', '===== USTALAR =====', "Giriş: $site/giris.html")
foreach ($u in $ustalar) {
    $satirlar += @('', "--- $($u.Ad) $($u.Soyad), $($u.Baslik) ---", 'E-posta:', $u.Eposta, 'Şifre:', $sifre[$u.Eposta])
}
$satirlar += @('', '', '===== ONAY BEKLEYEN USTALAR =====', 'Admin Paneli > Yeni Usta Başvuruları bölümünden onaylanır.')
foreach ($u in $adaylar) {
    $satirlar += @('', "--- $($u.Ad) $($u.Soyad), $($u.Baslik) ---", 'E-posta:', $u.Eposta, 'Şifre:', $sifre[$u.Eposta])
}
$satirlar | Set-Content $dosya -Encoding UTF8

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

$jeton = $admin.Veri.token
foreach ($u in $ustalar) {
    $kisi = "$($u.Ad) $($u.Soyad)"
    $r = Invoke-Api POST '/auth/register' @{ firstName = $u.Ad; lastName = $u.Soyad; email = $u.Eposta
        password = $sifre[$u.Eposta]; role = 'PROVIDER'; city = $u.Il; district = $u.Ilce }
    $yeni = $r.Kod -eq 201
    if ($r.Kod -eq 409) { $r = Invoke-Api POST '/auth/login' @{ email = $u.Eposta; password = $sifre[$u.Eposta] } }
    Assert-Tamam $r "$kisi hesabı"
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
foreach ($m in $musteriler) {
    $r = Invoke-Api POST '/auth/register' @{ firstName = $m.Ad; lastName = $m.Soyad; email = $m.Eposta
        password = $sifre[$m.Eposta]; role = 'CUSTOMER' }
    if ($r.Kod -eq 409) { $r = Invoke-Api POST '/auth/login' @{ email = $m.Eposta; password = $sifre[$m.Eposta] } }
    Assert-Tamam $r "$($m.Ad) $($m.Soyad) hesabı"
    Write-Host "Hazır: $($m.Ad) $($m.Soyad) - Müşteri"
}
[byte[]]$belge = New-OrnekBelge
foreach ($u in $adaylar) {
    $kisi = "$($u.Ad) $($u.Soyad)"
    $r = Invoke-Api POST '/auth/register' @{ firstName = $u.Ad; lastName = $u.Soyad; email = $u.Eposta
        password = $sifre[$u.Eposta]; role = 'PROVIDER'; city = $u.Il; district = $u.Ilce }
    if ($r.Kod -eq 409) { $r = Invoke-Api POST '/auth/login' @{ email = $u.Eposta; password = $sifre[$u.Eposta] } }
    Assert-Tamam $r "$kisi hesabı"
    $basvuru = Invoke-Api GET '/providers/me/application' $null $r.Veri.token
    Assert-Tamam $basvuru "$kisi başvurusu"
    if ($basvuru.Veri.status -eq 'NOT_SUBMITTED') {
        foreach ($tur in 'MASTERY_CERTIFICATE', 'BUSINESS_DOCUMENT') {
            Invoke-WebRequest -Uri "$site/api/providers/me/documents/$tur" -Method PUT -Body $belge -ContentType 'application/pdf' `
                -Headers @{ Authorization = "Bearer $($r.Veri.token)" } -UseBasicParsing -TimeoutSec 30 | Out-Null
        }
        $basvuru = Invoke-Api PUT '/providers/me/application' @{ businessName = $u.Isletme; businessAddress = "$($u.Ilce) / $($u.Il)"
            taxNumber = $null; experienceYears = $u.Yil; categoryIds = @($u.Kategori) } $r.Veri.token
        Assert-Tamam $basvuru "$kisi başvurusu"
    }
    Write-Host "Başvuru: $kisi - $($basvuru.Veri.status)"
}
Write-Host "Bitti. Giriş bilgileri: $dosya"
