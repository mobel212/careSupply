package ma.caresupply.controller.users;

import ma.caresupply.model.acteurs.Utilisateur;
import ma.caresupply.repository.UtilisateurRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAdvice {

    private final UtilisateurRepository utilisateurRepository;

    public GlobalModelAdvice(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @ModelAttribute("currentUser")
    public Utilisateur currentUser(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return null;
        return utilisateurRepository.findByEmail(auth.getName()).orElse(null);
    }
}