package com.minimarket.security.config;

import com.minimarket.security.filter.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .headers(headers -> headers.frameOptions(frame -> frame.disable()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, authException) -> {
                            if (Boolean.TRUE.equals(request.getAttribute("jwtAuthenticated"))) {
                                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                                return;
                            }
                            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                response.sendError(HttpServletResponse.SC_FORBIDDEN)))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/auth/login",
                                "/public/**",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/h2-console/**"
                        ).permitAll()
                        .requestMatchers(GET, "/api/productos/**", "/api/categorias/**").hasAnyRole("ADMIN", "CAJERO", "CLIENTE")
                        .requestMatchers(GET, "/api/carrito/**").hasAnyRole("ADMIN", "CAJERO", "CLIENTE")
                        .requestMatchers(POST, "/api/carrito/**").hasAnyRole("ADMIN", "CAJERO", "CLIENTE")
                        .requestMatchers(PUT, "/api/carrito/**").hasAnyRole("ADMIN", "CAJERO", "CLIENTE")
                        .requestMatchers(GET, "/api/ventas/**", "/api/detalle-ventas/**").hasAnyRole("ADMIN", "CAJERO")
                        .requestMatchers(POST, "/api/ventas/**", "/api/detalle-ventas/**").hasAnyRole("ADMIN", "CAJERO")
                        .requestMatchers(GET, "/api/inventario/**").hasAnyRole("ADMIN", "CAJERO")
                        .requestMatchers(POST, "/api/inventario/**").hasAnyRole("ADMIN", "CAJERO")
                        .requestMatchers(PUT, "/api/inventario/**").hasAnyRole("ADMIN", "CAJERO")
                        .requestMatchers("/api/usuarios/**").hasRole("ADMIN")
                        .requestMatchers(POST, "/api/productos/**", "/api/categorias/**").hasRole("ADMIN")
                        .requestMatchers(PUT, "/api/productos/**", "/api/categorias/**").hasRole("ADMIN")
                        .requestMatchers(DELETE, "/api/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form.disable())
                .logout(logout -> logout.disable())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(JwtAuthenticationFilter filter) {
        FilterRegistrationBean<JwtAuthenticationFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // Configuración de encriptación de contraseñas
    }
}
