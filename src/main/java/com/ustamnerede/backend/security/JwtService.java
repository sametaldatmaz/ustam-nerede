package com.ustamnerede.backend.security;

import com.ustamnerede.backend.config.AppProperties;
import com.ustamnerede.backend.entity.Kullanici;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final AppProperties ayarlar;
    private final Clock saat;

    public IssuedToken tokenUret(Kullanici kullanici) {
        Instant simdi = saat.instant();
        Instant expiresAt = simdi.plus(ayarlar.jwt().expiration());
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(SecurityConfig.ISSUER)
                .issuedAt(simdi)
                .expiresAt(expiresAt)
                .subject(String.valueOf(kullanici.getId()))
                .claim("role", kullanici.getRole().name())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new IssuedToken(token, expiresAt);
    }

    public record IssuedToken(String value, Instant expiresAt) {
    }
}
