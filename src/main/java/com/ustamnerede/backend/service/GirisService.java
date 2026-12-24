package com.ustamnerede.backend.service;

import com.ustamnerede.backend.dto.request.HesapGuncellemeIstegi;
import com.ustamnerede.backend.dto.request.GirisIstegi;
import com.ustamnerede.backend.dto.request.KayitIstegi;
import com.ustamnerede.backend.dto.response.GirisCevabi;
import com.ustamnerede.backend.dto.response.KullaniciCevabi;
import com.ustamnerede.backend.entity.Usta;
import com.ustamnerede.backend.entity.Kullanici;
import com.ustamnerede.backend.entity.enums.Rol;
import com.ustamnerede.backend.exception.ApiHatasi;
import com.ustamnerede.backend.mapper.DtoMapper;
import com.ustamnerede.backend.repository.UstaRepository;
import com.ustamnerede.backend.repository.KullaniciRepository;
import com.ustamnerede.backend.security.AktifKullaniciService;
import com.ustamnerede.backend.security.JwtService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class GirisService {

    private final KullaniciRepository kullaniciRepository;
    private final UstaRepository ustaRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AktifKullaniciService aktifKullaniciService;

    private final String dummyHash;

    public GirisService(KullaniciRepository kullaniciRepository, UstaRepository ustaRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService, AktifKullaniciService aktifKullaniciService) {
        this.kullaniciRepository = kullaniciRepository;
        this.ustaRepository = ustaRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.aktifKullaniciService = aktifKullaniciService;
        this.dummyHash = passwordEncoder.encode("ustam-nerede-dummy-password");
    }

    @Transactional
    public GirisCevabi kayitOl(KayitIstegi istek) {
        if (istek.role() == Rol.ADMIN) {
            throw ApiHatasi.gecersizIstek("role", "Yönetici hesabı kayıt yoluyla oluşturulamaz.");
        }
        String eposta = GirdiDuzenleyici.epostaDuzenle(istek.email());
        if (kullaniciRepository.existsByEmail(eposta)) {
            throw ApiHatasi.cakisma("email", "Bu e-posta adresiyle kayıtlı bir hesap zaten var.");
        }
        String telefon = GirdiDuzenleyici.telefonDuzenle(istek.phone());
        if (telefon != null && kullaniciRepository.existsByPhone(telefon)) {
            throw ApiHatasi.cakisma("phone", "Bu telefon numarasıyla kayıtlı bir hesap zaten var.");
        }
        String il = GirdiDuzenleyici.metinDuzenle(istek.city());
        if (istek.role() == Rol.PROVIDER && il == null) {
            throw ApiHatasi.gecersizIstek("city", "Usta hesabı için hizmet verdiğiniz ili seçin.");
        }

        Kullanici kullanici = new Kullanici();
        kullanici.setFirstName(istek.firstName().trim());
        kullanici.setLastName(istek.lastName().trim());
        kullanici.setEmail(eposta);
        kullanici.setPhone(telefon);
        kullanici.setPasswordHash(passwordEncoder.encode(istek.password()));
        kullanici.setRole(istek.role());

        Long ustaProfilId = null;
        try {
            kullaniciRepository.saveAndFlush(kullanici);
            if (istek.role() == Rol.PROVIDER) {
                Usta profil = new Usta();
                profil.setUser(kullanici);
                profil.setCity(il);
                profil.setDistrict(GirdiDuzenleyici.metinDuzenle(istek.district()));
                ustaProfilId = ustaRepository.saveAndFlush(profil).getId();
            }
        } catch (DataIntegrityViolationException ex) {
            throw ApiHatasi.cakisma("email", "Bu e-posta veya telefonla kayıtlı bir hesap zaten var.");
        }
        return tokenVer(kullanici, ustaProfilId);
    }

    @Transactional(readOnly = true)
    public GirisCevabi girisYap(GirisIstegi istek) {
        Optional<Kullanici> bulunan = kullaniciRepository.findByEmail(GirdiDuzenleyici.epostaDuzenle(istek.email()));
        boolean sifreDogru = passwordEncoder.matches(istek.password(),
                bulunan.map(Kullanici::getPasswordHash).orElse(dummyHash));
        if (bulunan.isEmpty() || !sifreDogru) {
            throw ApiHatasi.girisGerekli("E-posta veya şifre hatalı.");
        }
        Kullanici kullanici = bulunan.get();
        if (!kullanici.isEnabled()) {
            throw ApiHatasi.yetkiYok("Hesabınız yönetici tarafından devre dışı bırakıldı.");
        }
        return tokenVer(kullanici, ustaIdBul(kullanici));
    }

    @Transactional(readOnly = true)
    public KullaniciCevabi bilgilerim() {
        Kullanici kullanici = aktifKullaniciService.kullaniciGetir();
        return DtoMapper.kullaniciCevabi(kullanici, ustaIdBul(kullanici));
    }

    @Transactional
    public KullaniciCevabi bilgilerimiGuncelle(HesapGuncellemeIstegi istek) {
        Kullanici kullanici = aktifKullaniciService.kullaniciGetir();
        String telefon = GirdiDuzenleyici.telefonDuzenle(istek.phone());
        if (telefon != null && !telefon.equals(kullanici.getPhone()) && kullaniciRepository.existsByPhone(telefon)) {
            throw ApiHatasi.cakisma("phone", "Bu telefon numarasıyla kayıtlı bir hesap zaten var.");
        }
        kullanici.setFirstName(istek.firstName().trim());
        kullanici.setLastName(istek.lastName().trim());
        kullanici.setPhone(telefon);
        return DtoMapper.kullaniciCevabi(kullanici, ustaIdBul(kullanici));
    }

    private GirisCevabi tokenVer(Kullanici kullanici, Long ustaProfilId) {
        JwtService.IssuedToken token = jwtService.tokenUret(kullanici);
        return GirisCevabi.bearer(token.value(), token.expiresAt(), DtoMapper.kullaniciCevabi(kullanici, ustaProfilId));
    }

    private Long ustaIdBul(Kullanici kullanici) {
        if (kullanici.getRole() != Rol.PROVIDER) {
            return null;
        }
        return ustaRepository.findByUserId(kullanici.getId()).map(Usta::getId).orElse(null);
    }
}
