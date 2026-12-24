package ma.caresupply.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.http.HttpMethod;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http ) throws Exception{
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers("/admin/tableau-de-bord", "/admin/**").hasRole("ADMINISTRATEUR")
                        .requestMatchers("/acheteur/**").hasRole("ACHETEUR")
                        .requestMatchers("/commandes/nouvelle", "/commandes/ajouter", "/commandes/annuler/**").hasRole("ACHETEUR")
                        .requestMatchers(HttpMethod.GET, "/commandes/{id}").hasAnyRole("ACHETEUR", "GESTIONNAIRE_DEPOT")
                        .requestMatchers("/commandes/**").hasRole("ACHETEUR")
                        .requestMatchers("/depot/**", "/receptions/**", "/stocks/**", "/mouvements-stock/**")
                            .hasRole("GESTIONNAIRE_DEPOT")
                        .requestMatchers("/qualite/rapports", "/qualite/rapports/**")
                            .hasAnyRole("RESPONSABLE_QUALITE", "AUDITEUR")
                        .requestMatchers("/qualite/**").hasRole("RESPONSABLE_QUALITE")
                        .requestMatchers("/pharmacie/**").hasRole("PHARMACIEN")
                        .requestMatchers("/audit/**").hasRole("AUDITEUR")
                        .requestMatchers("/transferts/**").hasAnyRole("GESTIONNAIRE_DEPOT", "PHARMACIEN")
                        .requestMatchers("/medicaments/nouveau", "/medicaments/ajouter", "/medicaments/*/modifier")
                            .hasRole("ADMINISTRATEUR")
                        .requestMatchers("/medicaments/**").hasAnyRole("ADMINISTRATEUR", "ACHETEUR", "PHARMACIEN")
                        .requestMatchers("/fournisseurs/nouveau.html", "/fournisseurs/ajouter", "/fournisseurs/modifier/**", "/fournisseurs/supprimer/**")
                            .hasRole("ADMINISTRATEUR")
                        .requestMatchers("/fournisseurs/**").hasAnyRole("ADMINISTRATEUR", "ACHETEUR")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler((request, response, authentication) -> {

                            var roles = authentication.getAuthorities();

                            if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRATEUR"))) {
                                response.sendRedirect("/admin/tableau-de-bord");
                            } else if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ACHETEUR"))) {
                                response.sendRedirect("/acheteur/tableau-de-bord");
                            } else if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_GESTIONNAIRE_DEPOT"))) {
                                response.sendRedirect("/depot/tableau-de-bord");
                            } else if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_RESPONSABLE_QUALITE"))) {
                                response.sendRedirect("/qualite/tableau-de-bord");
                            } else if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_PHARMACIEN"))) {
                                response.sendRedirect("/pharmacie/tableau-de-bord");
                            } else if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_AUDITEUR"))) {
                                response.sendRedirect("/audit/tableau-de-bord");
                            }
                        })
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );
        return http.build();

    }

}

//- @Configuration : classe de configuration Spring.
//- @Bean : met l'objet à disposition de Spring.
//- BCryptPasswordEncoder : permet de hacher les mots de passe et de vérifier leur correspondance lors de la connexion.
