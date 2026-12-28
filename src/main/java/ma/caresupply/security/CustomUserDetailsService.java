package ma.caresupply.security;

import lombok.RequiredArgsConstructor;
import ma.caresupply.repository.UtilisateurRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        var utilisateur = utilisateurRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("utilisateur introuvable"));
        return User.builder()
                .username(utilisateur.getEmail())
                .password(utilisateur.getMotDePasseHash())
                .authorities(List.of(
                        new SimpleGrantedAuthority("ROLE_" +
                                utilisateur.getRole().name())
                ))
                .disabled(!utilisateur.isActif())
                .build();
    }

    public Long getIdByUsername(String email){
        return utilisateurRepository.findByEmail(email).get().getId();
    }

    public String getFullName(String email){
        return utilisateurRepository.findByEmail(email).get().getNom();
    }


}
