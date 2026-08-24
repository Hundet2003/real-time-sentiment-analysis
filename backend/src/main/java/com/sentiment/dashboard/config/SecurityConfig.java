package com.sentiment.dashboard.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.http.HttpMethod;

import com.sentiment.dashboard.security.JwtAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> {})
            .sessionManagement(session ->
                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            .authorizeHttpRequests(auth -> auth

                    .requestMatchers("/api/auth/**").permitAll()

                    .requestMatchers("/api/client/**").hasRole("CLIENT")

                    .requestMatchers("/api/admin/**").hasRole("ADMIN")

                    .requestMatchers(HttpMethod.PUT, "/api/alerts/threshold")
                    .hasRole("ADMIN")

                    .requestMatchers(HttpMethod.GET, "/api/alerts/**")
                    .hasAnyRole("ADMIN", "CLIENT")

                    .requestMatchers("/api/dashboard/**")
                    .hasAnyRole("ADMIN", "CLIENT")

                    .anyRequest().authenticated()
            )

            .exceptionHandling(exception ->

                    exception.authenticationEntryPoint((request, response, ex) -> {

                        response.setStatus(401);
                        response.setContentType("application/json");

                        response.getWriter().write(
                                "{\"message\":\"Invalid email or password.\"}");
                    })

                    .accessDeniedHandler((request, response, ex) -> {

                        response.setStatus(403);
                        response.setContentType("application/json");

                        response.getWriter().write(
                                "{\"message\":\"Your account has been disabled by the administrator.\"}");
                    })
            )

            .addFilterBefore(
                    jwtAuthenticationFilter,
                    UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationManager authenticationManager(
            AuthenticationConfiguration config)
            throws Exception {

        return config.getAuthenticationManager();
    }
}