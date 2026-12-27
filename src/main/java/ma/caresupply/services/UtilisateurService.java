
package ma.caresupply.services;

import lombok.RequiredArgsConstructor;
import ma.caresupply.dto.UtilisateurForm;
import ma.caresupply.model.acteurs.Utilisateur;
import ma.caresupply.model.acteurs.Etablissement;
import ma.caresupply.repository.UtilisateurRepository;
import ma.caresupply.repository.EtablissementRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final EtablissementRepository etablissementRepository;
    private final PasswordEncoder passwordEncoder;

    public Utilisateur trouverParAuthentication(Authentication authentication) {
        String email = authentication.getName();
        return   trouverParEmail(email);
    }

    public List<Utilisateur> trouverTous() {
        return utilisateurRepository.findAll();
    }

    public Utilisateur trouverParId(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Utilisateur introuvable"));
    }

    public Utilisateur trouverParEmail(String email) {
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Utilisateur introuvable"));
    }

    public Utilisateur ajouter(UtilisateurForm form) {

        if (utilisateurRepository.existsByEmail(form.getEmail())) {
            throw new RuntimeException("Cet email existe déjà");
        }

        Utilisateur utilisateur = new Utilisateur();

        utilisateur.setNom(form.getNom());
        utilisateur.setEmail(form.getEmail());
        utilisateur.setRole(form.getRole());

        utilisateur.setMotDePasseHash(
                passwordEncoder.encode(form.getMotDePasse())
        );

        if (form.getEtablissementId() != null) {
            Etablissement etablissement = etablissementRepository
                    .findById(form.getEtablissementId())
                    .orElseThrow(() ->
                            new RuntimeException("Établissement introuvable"));

            utilisateur.setEtablissement(etablissement);
        }

        return utilisateurRepository.save(utilisateur);
    }

    public Utilisateur modifier(Long id, UtilisateurForm form) {

        Utilisateur utilisateur = trouverParId(id);

        utilisateurRepository.findByEmail(form.getEmail())
                .ifPresent(existant -> {
                    if (!existant.getId().equals(id)) {
                        throw new RuntimeException("Cet email existe déjà");
                    }
                });

        utilisateur.setNom(form.getNom());
        utilisateur.setEmail(form.getEmail());
        utilisateur.setRole(form.getRole());

        if (form.getMotDePasse() != null
                && !form.getMotDePasse().isBlank()) {
            utilisateur.setMotDePasseHash(
                    passwordEncoder.encode(form.getMotDePasse())
            );
        }

        if (form.getEtablissementId() != null) {
            Etablissement etablissement = etablissementRepository
                    .findById(form.getEtablissementId())
                    .orElseThrow(() ->
                            new RuntimeException("Établissement introuvable"));

            utilisateur.setEtablissement(etablissement);
        } else {
            utilisateur.setEtablissement(null);
        }

        return utilisateurRepository.save(utilisateur);
    }

    public void desactiver(Long id) {
        Utilisateur utilisateur = trouverParId(id);
        utilisateur.setActif(false);
        utilisateurRepository.save(utilisateur);
    }

    public void activer(Long id) {
        Utilisateur utilisateur = trouverParId(id);
        utilisateur.setActif(true);
        utilisateurRepository.save(utilisateur);
    }

    public void supprimer(Long id, String currentUserEmail) {
        Utilisateur utilisateur = trouverParId(id);
        if (utilisateur.getEmail() != null && utilisateur.getEmail().equalsIgnoreCase(currentUserEmail)) {
            throw new IllegalStateException("Vous ne pouvez pas supprimer votre propre compte connecté.");
        }
        utilisateurRepository.delete(utilisateur);
    }
}
