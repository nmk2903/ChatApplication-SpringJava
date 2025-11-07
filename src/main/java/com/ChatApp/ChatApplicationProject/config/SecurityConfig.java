package com.ChatApp.ChatApplicationProject.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.spec.SecretKeySpec;

//https://docs.spring.io/spring-security/reference/servlet/architecture.html

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final String[] PUBLIC_URL =
            {"/users", "/auth/token", "/auth/login", "/ws/**", "/ws/info/**", "/topic"};

    @Value("${jwt.key}")
    private String CHU_KY;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {
        httpSecurity
                .cors(Customizer.withDefaults())
                //.cors(cors -> cors.configure(httpSecurity))
                .authorizeHttpRequests(request ->
                        request
                                .requestMatchers("/ws/**", "/ws/info/**", "/topic/**").permitAll()
                                .requestMatchers(HttpMethod.POST, PUBLIC_URL).permitAll()
                                .anyRequest().authenticated());


        //Cau hinh cho cai @PreAuthorize("hasAuthority('CREATE_POST')")
        httpSecurity.oauth2ResourceServer(oauth2 ->
                oauth2.jwt(jwtConfigurer ->
                                jwtConfigurer.decoder(jwtDecoder())
                                        .jwtAuthenticationConverter(jwtAuthenticationConverter()))
                        .authenticationEntryPoint(new JwtAuthEntryPoint())
        );

        httpSecurity.csrf(httpCsrf -> httpCsrf.disable());

        return httpSecurity.build();
    }

    //Override setting prefix theo y cua minh
    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {

        //Build cai @PreAuthorize("hasAuthority('CREATE_POST')")
        JwtGrantedAuthoritiesConverter jwtGrantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        jwtGrantedAuthoritiesConverter.setAuthorityPrefix("");

        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(jwtGrantedAuthoritiesConverter);

        return jwtAuthenticationConverter;
    }

    @Bean
    JwtDecoder jwtDecoder() {
        SecretKeySpec secretKey = new SecretKeySpec(CHU_KY.getBytes(), "HS512");

        return NimbusJwtDecoder.withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS512)
                .build();
    }

    //Đánh dấu @Bean thì sẽ được sử dụng ở nơi khác
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(5);
    }
}