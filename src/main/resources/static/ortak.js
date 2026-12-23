const OTURUM = "ustam-nerede.session";
const adres = new URLSearchParams(location.search);

const DURUMLAR = {
    PENDING: "Onay bekliyor",
    CONFIRMED: "Onaylandı",
    COMPLETED: "Tamamlandı",
    REJECTED: "Reddedildi",
    CANCELLED: "İptal edildi"
};

const ODEMELER = {
    NOT_REQUIRED: "Ödeme yok",
    DEPOSIT_PENDING: "Kapora bekleniyor",
    DEPOSIT_PAID: "Kapora ödendi",
    AWAITING_APPROVAL: "Ücret onayı bekleniyor",
    DISPUTED: "İtiraz edildi",
    PAID: "Ödendi",
    CHARGE_FAILED: "Ödeme alınamadı",
    REFUNDED: "Kapora iade edildi"
};

const BASVURULAR = {
    NOT_SUBMITTED: "Başvuru gönderilmedi",
    PENDING: "Başvuru inceleniyor",
    REJECTED: "Başvuru reddedildi",
    APPROVED: "Onaylandı"
};

const BELGELER = {
    MASTERY_CERTIFICATE: "Ustalık belgesi",
    BUSINESS_DOCUMENT: "İşletme belgesi"
};

const PANELLER = {
    CUSTOMER: ["randevularim.html", "Randevularım"],
    PROVIDER: ["usta-paneli.html", "Usta Paneli"],
    ADMIN: ["yonetim.html", "Admin Paneli"]
};

function oturum() {
    const kayit = JSON.parse(localStorage.getItem(OTURUM) || "null");
    if (!kayit || new Date(kayit.expiresAt) < new Date()) return null;
    return kayit;
}

function oturumAc(sonuc) {
    localStorage.setItem(OTURUM, JSON.stringify(sonuc));
    const donus = adres.get("donus") || "";
    const guvenli = /^[a-z-]+\.html(\?[a-z]+=\d+)?$/.test(donus);
    location.href = guvenli ? donus : PANELLER[sonuc.user.role][0];
}

function cikis() {
    localStorage.removeItem(OTURUM);
    location.href = "index.html";
}

function girisGerekli(rol) {
    const kayit = oturum();
    if (!kayit) {
        const sayfa = location.pathname.split("/").pop() + location.search;
        const giris = rol === "ADMIN" ? "admin-giris.html" : "giris.html";
        location.href = giris + "?donus=" + encodeURIComponent(sayfa);
    } else if (rol && kayit.user.role !== rol) {
        location.href = PANELLER[kayit.user.role][0];
    }
}

async function api(yontem, yol, veri) {
    const dosyaMi = veri instanceof Blob;
    const basliklar = { "Content-Type": dosyaMi ? veri.type : "application/json" };
    const kayit = oturum();
    if (kayit) basliklar.Authorization = "Bearer " + kayit.token;

    const yanit = await fetch("/api" + yol, {
        method: yontem,
        headers: basliklar,
        body: dosyaMi ? veri : veri ? JSON.stringify(veri) : undefined
    });
    const sonuc = await yanit.json().catch(() => null);

    if (yanit.status === 401 && kayit) {
        localStorage.removeItem(OTURUM);
        location.href = "giris.html";
    }
    if (!yanit.ok) {
        const alanlar = Object.values((sonuc && sonuc.fieldErrors) || {});
        throw new Error(alanlar.join(" ") || (sonuc && sonuc.message) || "Bir hata oluştu.");
    }
    return sonuc;
}

function mesaj(yazi, hataMi) {
    const eski = document.getElementById("mesaj");
    if (eski) eski.remove();
    const kutu = document.createElement("p");
    kutu.id = "mesaj";
    kutu.className = hataMi ? "hata" : "mesaj";
    kutu.textContent = yazi;
    document.querySelector(".icerik").prepend(kutu);
    window.scrollTo(0, 0);
}

async function calistir(islem) {
    try {
        await islem();
    } catch (hata) {
        mesaj(hata.message, true);
    }
}

function formGonderilince(id, islem) {
    const form = document.getElementById(id);
    form.addEventListener("submit", async olay => {
        olay.preventDefault();
        const dugme = form.querySelector("button");
        dugme.disabled = true;
        await calistir(() => islem(Object.fromEntries(new FormData(form))));
        dugme.disabled = false;
    });
}

function sifreyiGoster(kutu) {
    document.getElementById("sifre").type = kutu.checked ? "text" : "password";
}

function temizle(yazi) {
    const kutu = document.createElement("div");
    kutu.textContent = yazi == null ? "" : yazi;
    return kutu.innerHTML.replace(/"/g, "&quot;");
}

function goster(id, html) {
    document.getElementById(id).innerHTML = html;
}

function para(tutar) {
    return Number(tutar).toLocaleString("tr-TR", { style: "currency", currency: "TRY" });
}

function tarih(deger) {
    return new Date(deger).toLocaleString("tr-TR", { dateStyle: "medium", timeStyle: "short" });
}

function puan(usta) {
    return usta.reviewCount ? `★ ${usta.averageRating} (${usta.reviewCount} yorum)` : '<span class="soluk">Henüz yorum yok</span>';
}

function kategoriSecenekleri(kategoriler) {
    goster("kategori", '<option value="">Tümü</option>'
        + kategoriler.map(k => `<option value="${k.id}">${temizle(k.name)}</option>`).join(""));
}

function ustaFotografi(u) {
    if (u.photoUrl) {
        return `<img class="fotograf" src="${temizle(u.photoUrl)}" alt="${temizle(u.firstName)} ${temizle(u.lastName)}">`;
    }
    return `<div class="fotograf">${temizle(u.firstName.charAt(0) + u.lastName.charAt(0))}</div>`;
}

const KATEGORI_FOTOGRAFLARI = {
    "Elektrikçi": "1758101755915-462eddc23f57",
    "Tesisatçı": "1676210134188-4c05dd172f89",
    "Boyacı": "1574359411659-15573a27fd0c",
    "Marangoz": "1659930087003-2d64e33181f7",
    "Kombi Servisi": "1669725341213-7379ff6c90d5",
    "Klima Servisi": "1762341123870-d706f257a12e",
    "Temizlik": "1758273238415-01ec03d9ef27",
    "Çilingir": "1759452003649-552896c8ed63"
};

function kategoriKarti(k) {
    const foto = KATEGORI_FOTOGRAFLARI[k.name] || "1621905251189-08b45d6a269e";
    return `
        <a class="kart" href="ustalar.html?kategori=${k.id}">
            <img class="kapak" src="https://images.unsplash.com/photo-${foto}?auto=format&fit=crop&w=480&h=300&q=70" alt="">
            <h3>${temizle(k.name)}</h3>
            <p class="soluk">${temizle(k.description)}</p>
        </a>`;
}

function ustaKarti(u) {
    return `
        <a class="kart" href="usta.html?id=${u.id}">
            ${ustaFotografi(u)}
            <h3>${temizle(u.firstName)} ${temizle(u.lastName)}</h3>
            <span class="etiket">${temizle(u.headline || "Usta")}</span>
            <p class="soluk">${temizle(u.city)} / ${temizle(u.district)}</p>
            <p>${puan(u)}</p>
            <span class="btn">İncele ve Randevu Al</span>
        </a>`;
}

function randevuKutusu(r, kisi, dugmeler) {
    const o = r.payment;
    let odeme = "";
    if (o && o.status !== "NOT_REQUIRED") {
        odeme = `<p><b>Ödeme:</b> ${ODEMELER[o.status]} · Kapora ${para(o.depositAmount)}`;
        if (o.totalAmount) odeme += ` · Toplam ${para(o.totalAmount)}`;
        odeme += "</p>";
        if (o.items && o.items.length) {
            odeme += "<ul>" + o.items.map(k => `<li>${temizle(k.description)}: ${para(k.amount)}</li>`).join("") + "</ul>";
        }
        if (o.note && oturum().user.role !== "PROVIDER") odeme += `<p class="soluk">${temizle(o.note)}</p>`;
    }
    return `
        <div class="kutu">
            <h3>#${r.id} ${temizle(kisi.fullName)} <span class="etiket">${DURUMLAR[r.status]}</span></h3>
            <p>${temizle(r.category.name)} · ${tarih(r.scheduledAt)}</p>
            <p>${temizle(r.description)}</p>
            <p class="soluk">${temizle(r.address.addressLine)} ${temizle(r.address.district)} / ${temizle(r.address.city)}${kisi.phone ? " · Tel: " + temizle(kisi.phone) : ""}</p>
            ${odeme}
            ${dugmeler}
        </div>`;
}

async function resimAc(dosya) {
    try {
        return await createImageBitmap(dosya);
    } catch {
        throw new Error("Bu dosya açılamadı. JPG veya PNG bir resim seç.");
    }
}

function jpegYap(resim, x, y, en, boy, yeniEn, yeniBoy) {
    const tuval = document.createElement("canvas");
    tuval.width = yeniEn;
    tuval.height = yeniBoy;
    const cizim = tuval.getContext("2d");
    cizim.fillStyle = "white";
    cizim.fillRect(0, 0, yeniEn, yeniBoy);
    cizim.drawImage(resim, x, y, en, boy, 0, 0, yeniEn, yeniBoy);
    return new Promise(bitti => tuval.toBlob(bitti, "image/jpeg", 0.8));
}

function menuYaz() {
    const kayit = oturum();
    let html = '<a href="ustalar.html">Usta Bul</a>';
    if (kayit) {
        const [sayfa, ad] = PANELLER[kayit.user.role];
        html += `<a href="${sayfa}">${ad}</a><a href="hesabim.html">Profilim</a><a href="#" onclick="cikis(); return false">Çıkış</a>`;
    } else {
        html += '<a href="giris.html">Giriş Yap</a><a href="kayit.html">Üye Ol</a><a href="usta-kayit.html">Usta Kayıt</a><a class="adminLink" href="admin-giris.html">Admin Girişi</a>';
    }
    goster("menu", html);
}

menuYaz();
