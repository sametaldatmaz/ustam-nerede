package com.ustamnerede.backend.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.ustamnerede.backend.config.AppProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * Durumsuz (stateless) JWT güvenliği. Token'ı JwtService üretir; gelen istekteki
 * "Authorization: Bearer ..." başlığını Spring Security'nin resource-server desteği doğrular.
 * CSRF kapalıdır: kimlik çerezle değil başlıktaki token ile taşınır.
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    static final String ISSUER = "ustam-nerede";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JsonSecurityErrorHandler errorHandler)
            throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
                        // Ustanın kendi profili, herkese açık /api/providers/* kuralından önce gelmeli.
                        .requestMatchers("/api/providers/me").hasRole("PROVIDER")
                        .requestMatchers(HttpMethod.GET,
                                "/api/categories", "/api/categories/*",
                                "/api/providers", "/api/providers/*", "/api/providers/*/reviews").permitAll()
                        .requestMatchers("/api/categories/**", "/api/admin/**").hasRole("ADMIN")
                        // Ödeme: ayarlar herkese açık; iyzico dönüşü kimliksiz gelir (ödeme kaydı tahmin edilemeyen
                        // bir numarayla bulunur, sonuç iyzico'dan sorgulanır).
                        .requestMatchers(HttpMethod.GET, "/api/payments/config").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/payments/callback/*").permitAll()
                        // Herkese açık statik sayfalar (Google Play gizlilik ve hesap silme bağlantıları) ve sağlık kontrolü.
                        .requestMatchers(HttpMethod.GET, "/gizlilik.html", "/hesap-silme.html", "/sayfa.css",
                                "/actuator/health").permitAll()
                        .requestMatchers("/error").permitAll()
                        // Web sitesinin kendisi (index.html, JS/CSS, React sayfa yolları) herkese açık;
                        // /api ve /actuator altı yukarıdaki kurallara tabidir.
                        .requestMatchers(request -> HttpMethod.GET.matches(request.getMethod())
                                && !request.getRequestURI().startsWith("/api/")
                                && !request.getRequestURI().startsWith("/actuator")).permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                        .authenticationEntryPoint(errorHandler)
                        .accessDeniedHandler(errorHandler))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(errorHandler)
                        .accessDeniedHandler(errorHandler));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecretKey jwtSigningKey(AppProperties properties) {
        String secret = properties.jwt().secret();
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "app.jwt.secret en az 32 karakter olmalı (JWT_SECRET ortam değişkeni veya config/application.yml).");
        }
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSigningKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSigningKey));
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtSigningKey) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtSigningKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(ISSUER));
        return decoder;
    }

    /** Token'daki "role" claim'i Spring yetkisine çevrilir: PROVIDER -> ROLE_PROVIDER. */
    private JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("role");
        authorities.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }
}
