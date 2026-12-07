package com.medina.fragrances.fragrance_app.security;

import com.medina.fragrances.fragrance_app.model.Usuario;
import com.medina.fragrances.fragrance_app.dao.UsuarioDao;
import com.medina.fragrances.fragrance_app.service.AppUserService;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(AppUserService appUserService,
                                                            BCryptPasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(appUserService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   DaoAuthenticationProvider authenticationProvider,
                                                   AuthenticationSuccessHandler authenticationSuccessHandler,
                                                   LogoutSuccessHandler logoutSuccessHandler) throws Exception {
        return http
                .authenticationProvider(authenticationProvider)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.ignoringRequestMatchers(new AntPathRequestMatcher("/h2-console/**")))
                .authorizeHttpRequests(auth -> auth
        .requestMatchers(
                "/",
                "/index.html",
                "/catalogo/**",
                "/catalogo.html",
                "/catalogo-dinamico",
                "/catalogo-estatico",
                "/marcas",
                "/marcas.html",
                "/decants",
                "/decants.html",
                "/contacto",
                "/contacto.html",
                "/contacto/enviar",
                "/registro",
                "/login",
                "/auth/registrar",
                "/login.html",
                "/registro.html",
                "/error",
                "/actuator/health/**",
                "/privacidad",
                "/privacidad.html",
                "/terminos",
                "/terminos.html",
                "/css/**",
                "/img/**",
                "/main/**",
                "/h2-console/**"
        ).permitAll()
        .requestMatchers(HttpMethod.GET, "/api/productos/**").permitAll()
        .requestMatchers(HttpMethod.POST, "/api/productos/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.PUT, "/api/productos/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.DELETE, "/api/productos/**").hasRole("ADMIN")
        .requestMatchers("/actuator/**").hasRole("ADMIN")
        .requestMatchers("/checkout/**").hasAnyRole("CLIENTE", "ADMIN")
        .requestMatchers("/carrito", "/carrito.html").hasAnyRole("CLIENTE", "ADMIN")
        .requestMatchers("/admin/**").hasRole("ADMIN") // El resto de /admin sí requiere protección
        .anyRequest().authenticated()
)

                .formLogin(login -> login
                        .loginPage("/login")
                        .loginProcessingUrl("/auth/ingresar")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .successHandler(authenticationSuccessHandler)
                        .failureHandler((request, response, ex) -> {
                            log.warn("Inicio de sesion fallido desde ip={}", request.getRemoteAddr());
                            response.sendRedirect(request.getContextPath() + "/login?error=true");
                        })
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutRequestMatcher(new AntPathRequestMatcher("/cerrar-sesion", "GET"))
                        .logoutSuccessHandler(logoutSuccessHandler)
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .permitAll()
                )
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin())
                        .contentSecurityPolicy(csp -> csp
                                .policyDirectives(
                                        "default-src 'self'; " +
                                        "script-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net https://cdnjs.cloudflare.com; " +
                                        "style-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net https://cdnjs.cloudflare.com https://fonts.googleapis.com; " +
                                        "img-src 'self' data: blob: https:; " +
                                        "font-src 'self' data: https://fonts.gstatic.com https://cdnjs.cloudflare.com https://cdn.jsdelivr.net; " +
                                        "connect-src 'self'; " +
                                        "object-src 'none'; " +
                                        "base-uri 'self'; " +
                                        "form-action 'self'; " +
                                        "frame-ancestors 'self';"
                                )
                        )
                )
                .build();
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler(UsuarioDao usuarioRepository) {
        return (request, response, authentication) -> {
            log.info("Inicio de sesion correcto");
            Usuario usuario = usuarioRepository.findByEmail(authentication.getName()).orElse(null);
            if (usuario != null) {
                HttpSession session = request.getSession();
                session.setAttribute("usuarioId", usuario.getId());
                session.setAttribute("nombreUsuario", usuario.getNombre());
                session.setAttribute("rolUsuario", usuario.getRol());
                session.setAttribute("adminAutenticado", "ADMIN".equals(usuario.getRol()));

                if ("ADMIN".equals(usuario.getRol())) {
                    response.sendRedirect(request.getContextPath() + "/admin");
                    return;
                }
            }

            String redirect = request.getParameter("redirect");
            if (redirect != null && redirect.startsWith("/") && !redirect.startsWith("//")) {
                response.sendRedirect(request.getContextPath() + redirect);
                return;
            }

            response.sendRedirect(request.getContextPath() + "/");
        };
    }

    @Bean
    public LogoutSuccessHandler logoutSuccessHandler() {
        return (request, response, authentication) -> response.sendRedirect(request.getContextPath() + "/login?logout=true");
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("*"));
        configuration.setAllowedMethods(List.of("GET", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }
}
