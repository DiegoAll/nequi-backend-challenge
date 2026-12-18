package com.diegoall.franchises.api.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.DispatcherType;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.time.Duration;
import java.util.List;

/**
 * Cadena de seguridad de la API: cada petición pasa por aquí antes de llegar a un controller.
 *
 * El token es un JWT HS256 que emite la propia API (POST /api/v1/auth/token). Spring lo valida con el
 * JwtDecoder (firma, expiración, issuer y audience) y convierte el claim scope en autoridades SCOPE_*,
 * que son las que se exigen por ruta. Sin sesiones ni cookies: cada petición trae su token.
 */
@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(AuthProperties.class)
public class SecurityConfig {

    static final String TOKEN_PATH = "/api/v1/auth/token";

    private static final String READ = "SCOPE_franchises:read";
    private static final String WRITE = "SCOPE_franchises:write";
    private static final String INVENTORY = "SCOPE_inventory:admin";

    /** Tolerancia para diferencias de reloj entre quien emite y quien valida. */
    private static final Duration CLOCK_SKEW = Duration.ofSeconds(30);

    @Bean
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http, ProblemDetailsSecurityHandler problemHandler)
            throws Exception {
        http
                // API sin estado con bearer token: no hay cookie de sesión que proteger con CSRF.
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.POST, TOKEN_PATH).permitAll()
                        // Health check del NLB
                        .requestMatchers(HttpMethod.GET, "/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/franchises/**").hasAuthority(READ)
                        // Las reglas de inventario van antes que las genéricas de escritura: gana la primera que coincide.
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/franchises/*/branches/*/products/*/stock")
                        .hasAuthority(INVENTORY)
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/franchises/*/branches/*/products/*")
                        .hasAuthority(INVENTORY)
                        .requestMatchers(HttpMethod.POST, "/api/v1/franchises/**").hasAuthority(WRITE)
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/franchises/**").hasAuthority(WRITE)
                        // Lo que no está declarado arriba se niega (deny by default).
                        .anyRequest().denyAll())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(Customizer.withDefaults())
                        .authenticationEntryPoint(problemHandler)
                        .accessDeniedHandler(problemHandler))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(problemHandler)
                        .accessDeniedHandler(problemHandler));
        return http.build();
    }

    @Bean
    public JwtEncoder jwtEncoder(AuthProperties properties) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(properties.jwt().secretKey()));
    }

    @Bean
    public JwtDecoder jwtDecoder(AuthProperties properties) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(properties.jwt().secretKey())
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        String audience = properties.jwt().audience();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                new JwtTimestampValidator(CLOCK_SKEW),
                new JwtIssuerValidator(properties.jwt().issuer()),
                new JwtClaimValidator<List<String>>(JwtClaimNames.AUD,
                        aud -> aud != null && aud.contains(audience))));
        return decoder;
    }

    /** Lee el prefijo del secreto guardado ({bcrypt}, {noop}) y compara con el algoritmo correspondiente. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
