package com.vsk.roadmap.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.*;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Arrays;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
  @Value("${app.supabase.issuer}") private String issuer;
  @Value("${app.supabase.jwks-uri}") private String jwksUri;
  @Value("${app.supabase.audience:authenticated}") private String audience;
  @Value("${app.frontend-origin}") private String frontendOrigin;

  @Bean
  JwtDecoder jwtDecoder(){
    if(issuer==null||issuer.isBlank()||jwksUri==null||jwksUri.isBlank())
      throw new IllegalStateException("SUPABASE_JWT_ISSUER and SUPABASE_JWKS_URI must be configured.");
    NimbusJwtDecoder decoder=NimbusJwtDecoder.withJwkSetUri(jwksUri)
      .jwsAlgorithm(SignatureAlgorithm.ES256)
      .build();
    OAuth2TokenValidator<Jwt> issuerValidator=JwtValidators.createDefaultWithIssuer(issuer);
    OAuth2TokenValidator<Jwt> audienceValidator=token -> token.getAudience().contains(audience)
      ? OAuth2TokenValidatorResult.success()
      : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token","Required audience is missing.",""));
    decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(issuerValidator,audienceValidator));
    return decoder;
  }

  @Bean
  Converter<Jwt, ? extends AbstractAuthenticationToken> jwtAuthenticationConverter(){
    JwtAuthenticationConverter converter=new JwtAuthenticationConverter();
    converter.setJwtGrantedAuthoritiesConverter(jwt -> {
      Map<String,Object> metadata=jwt.getClaimAsMap("app_metadata");
      Object roleValue=metadata==null?null:metadata.get("vsk_role");
      String role=roleValue instanceof String value?value:"";
      if(!Set.of("VSK","FATHER").contains(role))
        return List.of(new SimpleGrantedAuthority("ROLE_UNASSIGNED"));
      return List.of(new SimpleGrantedAuthority("ROLE_"+role));
    });
    return converter;
  }

  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http,
      Converter<Jwt, ? extends AbstractAuthenticationToken> jwtAuthenticationConverter) throws Exception {
    return http.csrf(AbstractHttpConfigurer::disable)
      .cors(Customizer.withDefaults())
      .sessionManagement(s->s.sessionCreationPolicy(org.springframework.security.config.http.SessionCreationPolicy.STATELESS))
      .authorizeHttpRequests(a->a.requestMatchers("/actuator/health","/actuator/health/**").permitAll()
        .requestMatchers("/api/**").hasAnyAuthority("ROLE_VSK","ROLE_FATHER")
        .anyRequest().authenticated())
      .oauth2ResourceServer(o->o.jwt(jwt->jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)))
      .build();
  }

  @Bean
  CorsConfigurationSource corsConfigurationSource(){
    CorsConfiguration config=new CorsConfiguration();
    config.setAllowedOrigins(Arrays.stream(frontendOrigin.split(",")).map(String::trim).filter(v->!v.isBlank()).toList());
    config.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));
    config.setAllowedHeaders(List.of("Authorization","Content-Type","Accept"));
    config.setExposedHeaders(List.of("Location"));
    config.setAllowCredentials(false);
    UrlBasedCorsConfigurationSource source=new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/api/**",config);
    return source;
  }
}
