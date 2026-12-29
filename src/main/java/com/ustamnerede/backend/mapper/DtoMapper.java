package com.ustamnerede.backend.mapper;

import com.ustamnerede.backend.dto.response.AdminUstaCevabi;
import com.ustamnerede.backend.dto.response.RandevuCevabi;
import com.ustamnerede.backend.dto.response.KategoriCevabi;
import com.ustamnerede.backend.dto.response.KategoriOzeti;
import com.ustamnerede.backend.dto.response.UstaCevabi;
import com.ustamnerede.backend.dto.response.YorumCevabi;
import com.ustamnerede.backend.dto.response.KullaniciCevabi;
import com.ustamnerede.backend.entity.Randevu;
import com.ustamnerede.backend.entity.Kategori;
import com.ustamnerede.backend.entity.Usta;
import com.ustamnerede.backend.entity.Yorum;
import com.ustamnerede.backend.entity.Kullanici;
import com.ustamnerede.backend.entity.enums.RandevuDurumu;

import java.util.List;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

public final class DtoMapper {

    private static final Set<RandevuDurumu> ILETISIMI_GORUNENLER = EnumSet.of(RandevuDurumu.CONFIRMED, RandevuDurumu.COMPLETED);

    public enum Goruntuleyen { CUSTOMER, PROVIDER, ADMIN }

    private DtoMapper() {
    }

    public static KullaniciCevabi kullaniciCevabi(Kullanici kullanici, Long ustaProfilId) {
        return new KullaniciCevabi(kullanici.getId(), kullanici.getFirstName(), kullanici.getLastName(), kullanici.getEmail(), kullanici.getPhone(),
                kullanici.getRole(), kullanici.isEnabled(), kullanici.getCreatedAt(), ustaProfilId);
    }

    public static KategoriCevabi kategoriCevabi(Kategori kategori) {
        return new KategoriCevabi(kategori.getId(), kategori.getName(), kategori.getDescription(),
                kategori.getIconUrl(), kategori.isActive());
    }

    public static KategoriOzeti kategoriOzeti(Kategori kategori) {
        return new KategoriOzeti(kategori.getId(), kategori.getName());
    }

    public static UstaCevabi ustaCevabi(Usta usta) {
        Kullanici kullanici = usta.getUser();
        return new UstaCevabi(usta.getId(), kullanici.getFirstName(), kullanici.getLastName(), usta.getHeadline(),
                usta.getPhotoUrl(), usta.getBio(), usta.getCity(), usta.getDistrict(),
                usta.getExperienceYears(), usta.getAverageRating(), usta.getReviewCount(),
                usta.isAvailable(),
                usta.getCategories().stream()
                        .filter(Kategori::isActive)
                        .sorted(Comparator.comparing(Kategori::getName))
                        .map(DtoMapper::kategoriOzeti)
                        .toList());
    }

    public static AdminUstaCevabi adminUstaCevabi(Usta usta) {
        Kullanici kullanici = usta.getUser();
        return new AdminUstaCevabi(ustaCevabi(usta), kullanici.getId(), kullanici.getEmail(), kullanici.getPhone(),
                usta.isApproved(), kullanici.isEnabled(), usta.getCreatedAt());
    }

    public static YorumCevabi yorumCevabi(Yorum yorum) {
        Kullanici musteri = yorum.getCustomer();
        return new YorumCevabi(yorum.getId(), yorum.getBooking().getId(), yorum.getRating(), yorum.getComment(),
                kisaAd(musteri), yorum.getCreatedAt());
    }

    public static RandevuCevabi randevuCevabi(Randevu randevu, Goruntuleyen goruntuleyen, boolean reviewed) {
        boolean iletisimGorunur = goruntuleyen == Goruntuleyen.ADMIN || ILETISIMI_GORUNENLER.contains(randevu.getStatus());
        Usta usta = randevu.getProvider();
        Kullanici providerUser = usta.getUser();
        Kullanici musteri = randevu.getCustomer();

        RandevuCevabi.Party providerParty = new RandevuCevabi.Party(usta.getId(), tamAd(providerUser),
                usta.getHeadline(), usta.getPhotoUrl(),
                goruntuleyen == Goruntuleyen.PROVIDER || iletisimGorunur ? providerUser.getPhone() : null);

        RandevuCevabi.Party customerParty = new RandevuCevabi.Party(musteri.getId(),
                goruntuleyen == Goruntuleyen.CUSTOMER || iletisimGorunur ? tamAd(musteri) : kisaAd(musteri), null, null,
                goruntuleyen == Goruntuleyen.CUSTOMER || iletisimGorunur ? musteri.getPhone() : null);

        RandevuCevabi.Address adres = new RandevuCevabi.Address(randevu.getAddressCity(), randevu.getAddressDistrict(),
                goruntuleyen == Goruntuleyen.CUSTOMER || iletisimGorunur ? randevu.getAddressLine() : null);

        return new RandevuCevabi(randevu.getId(), randevu.getStatus(), randevu.getScheduledAt(), randevu.getDescription(),
                randevu.getCancelReason(), randevu.getCreatedAt(), randevu.getCancelledAt(), randevu.getCompletedAt(),
                kategoriOzeti(randevu.getCategory()), providerParty, customerParty, adres, reviewed,
                odemeBilgisi(randevu));
    }

    private static RandevuCevabi.PaymentInfo odemeBilgisi(Randevu randevu) {
        List<RandevuCevabi.PriceItem> kalemler = randevu.getPriceItems().stream()
                .map(kalem -> new RandevuCevabi.PriceItem(kalem.getDescription(), kalem.getAmount()))
                .toList();
        return new RandevuCevabi.PaymentInfo(randevu.getPaymentStatus(), randevu.getDepositAmount(),
                randevu.getTotalAmount(), randevu.kalanTutar(), kalemler, randevu.getChargeDueAt(),
                randevu.getPaidAt(), randevu.getPaymentNote(), randevu.getCardToken() != null);
    }

    private static String tamAd(Kullanici kullanici) {
        return kullanici.getFirstName() + " " + kullanici.getLastName();
    }

    public static String kisaAd(Kullanici kullanici) {
        String last = kullanici.getLastName();
        String initial = last == null || last.isBlank() ? "" : " " + last.substring(0, 1).toUpperCase(Locale.forLanguageTag("tr")) + ".";
        return kullanici.getFirstName() + initial;
    }
}
