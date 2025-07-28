package com.example.outilandecommerce.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.MvcRequestMatcher;
import org.springframework.web.servlet.handler.HandlerMappingIntrospector;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           @Qualifier("mvcHandlerMappingIntrospector") HandlerMappingIntrospector introspector) throws Exception {

        MvcRequestMatcher.Builder mvc = new MvcRequestMatcher.Builder(introspector).servletPath("/");

        http
                .authorizeHttpRequests(auth -> auth
                        // Pages publiques (style Jumia - pas de login requis)
                        .requestMatchers(mvc.pattern("/"), mvc.pattern("/home")).permitAll()
                        .requestMatchers(mvc.pattern("/products/**"), mvc.pattern("/product/**")).permitAll()
                        .requestMatchers(mvc.pattern("/contact"), mvc.pattern("/about")).permitAll()
                        .requestMatchers(mvc.pattern("/test")).permitAll()

                        // Authentification publique
                        .requestMatchers(mvc.pattern("/login"), mvc.pattern("/register")).permitAll()

                        // Ressources statiques (IMPORTANT pour images)
                        .requestMatchers(mvc.pattern("/css/**"), mvc.pattern("/js/**"), mvc.pattern("/images/**"),
                                mvc.pattern("/webjars/**"), mvc.pattern("/static/**"), mvc.pattern("/favicon.ico")).permitAll()

                        // API publique
                        .requestMatchers(mvc.pattern("/api/products/**"), mvc.pattern("/api/categories/**")).permitAll()

                        // Console H2 (développement)
                        .requestMatchers(mvc.pattern("/h2-console/**")).permitAll()

                        // Admin uniquement
                        .requestMatchers(mvc.pattern("/admin/**"), mvc.pattern("/api/admin/**")).hasRole("ADMIN")

                        // Utilisateurs connectés SEULEMENT (pas l'accueil)
                        .requestMatchers(mvc.pattern("/profile"), mvc.pattern("/orders")).authenticated()

                        // PANIER ET CHECKOUT PUBLICS (style Jumia - login au checkout)
                        .requestMatchers(mvc.pattern("/cart"), mvc.pattern("/cart/**")).permitAll()
                        .requestMatchers(mvc.pattern("/checkout")).permitAll()

                        // Tout le reste est public par défaut (style Jumia)
                        .anyRequest().permitAll()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers(mvc.pattern("/api/**"), mvc.pattern("/h2-console/**"))
                )
                .headers(headers -> headers
                        .frameOptions().sameOrigin() // Pour H2 Console
                );

        return http.build();
    }

    // ❌ SUPPRIMÉ - Causait le conflit avec Spring Boot Auto-Configuration
    // @Bean
    // public HandlerMappingIntrospector handlerMappingIntrospector() {
    //     return new HandlerMappingIntrospector();
    // }
}