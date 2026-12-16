package ma.caresupply.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http ) throws Exception{
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login","/css/","/js/","/images/**").permitAll()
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
