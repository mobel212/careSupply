package ma.caresupply.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    public static String dashboardUrlFor(Authentication authentication) {
        if (authentication == null) {
            return "/login";
        }
        var roles = authentication.getAuthorities();
        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRATEUR"))) {
            return "/admin/tableau-de-bord";
        } else if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ACHETEUR"))) {
            return "/acheteur/tableau-de-bord";
        } else if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_GESTIONNAIRE_DEPOT"))) {
            return "/depot/tableau-de-bord";
        } else if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_RESPONSABLE_QUALITE"))) {
            return "/qualite/tableau-de-bord";
        } else if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_PHARMACIEN"))) {
            return "/pharmacie/tableau-de-bord";
        } else if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_AUDITEUR"))) {
            return "/audit/tableau-de-bord";
        }
        return "/mon-compte";
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/admin/tableau-de-bord", "/admin/**").hasRole("ADMINISTRATEUR")
                        .requestMatchers("/acheteur/**").hasRole("ACHETEUR")
                        .requestMatchers("/alertes-reapprovisionnement", "/alertes-reapprovisionnement/**")
                            .hasAnyRole("ACHETEUR", "GESTIONNAIRE_DEPOT")
                        .requestMatchers("/commandes/nouvelle", "/commandes/ajouter", "/commandes/annuler/**", "/commandes/*/annuler", "/commandes/*/modifier")
                            .hasRole("ACHETEUR")
                        .requestMatchers(HttpMethod.GET, "/commandes/{id}").hasAnyRole("ACHETEUR", "GESTIONNAIRE_DEPOT")
                        .requestMatchers("/commandes/**").hasRole("ACHETEUR")
                        .requestMatchers(HttpMethod.GET, "/stocks").hasAnyRole("GESTIONNAIRE_DEPOT", "ACHETEUR")
                        .requestMatchers("/depot/**", "/receptions/**", "/stocks/**", "/mouvements-stock/**")
                            .hasRole("GESTIONNAIRE_DEPOT")
                        .requestMatchers("/qualite/rapports", "/qualite/rapports/**")
                            .hasAnyRole("RESPONSABLE_QUALITE", "AUDITEUR")
                        .requestMatchers("/qualite/**").hasRole("RESPONSABLE_QUALITE")
                        .requestMatchers("/pharmacie/**").hasRole("PHARMACIEN")
                        .requestMatchers("/audit/**").hasRole("AUDITEUR")
                        .requestMatchers("/transferts/**").hasAnyRole("GESTIONNAIRE_DEPOT", "PHARMACIEN")
                        .requestMatchers("/medicaments/nouveau", "/medicaments/ajouter", "/medicaments/*/modifier",
                                "/produits/nouveau", "/produits/ajouter", "/produits/*/modifier")
                            .hasRole("ADMINISTRATEUR")
                        .requestMatchers("/medicaments/**", "/produits/**").hasAnyRole("ADMINISTRATEUR", "ACHETEUR", "PHARMACIEN")
                        .requestMatchers("/fournisseurs/nouveau", "/fournisseurs/ajouter", "/fournisseurs/modifier/**", "/fournisseurs/supprimer/**")
                            .hasRole("ADMINISTRATEUR")
                        .requestMatchers("/fournisseurs/**").hasAnyRole("ADMINISTRATEUR", "ACHETEUR")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler((request, response, authentication) ->
                                response.sendRedirect(dashboardUrlFor(authentication)))
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .exceptionHandling(exceptions -> exceptions.accessDeniedHandler((request, response, denied) -> {
                    response.setStatus(403);
                    request.setAttribute("jakarta.servlet.error.status_code", 403);
                    request.getRequestDispatcher("/error").forward(request, response);
                }));
        return http.build();
    }
}
