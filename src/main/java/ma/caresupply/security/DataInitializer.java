//
//package ma.caresupply.security;
//
//import lombok.RequiredArgsConstructor;
//import ma.caresupply.model.acteurs.Utilisateur;
//import ma.caresupply.model.enums.Role;
//import ma.caresupply.repository.UtilisateurRepository;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Component;
//
//@Component
//@RequiredArgsConstructor
//public class DataInitializer implements CommandLineRunner {
//
//    private final UtilisateurRepository utilisateurRepository;
//    private final PasswordEncoder passwordEncoder;
//
//    @Override
//    public void run(String... args) {
//
//        creerUtilisateur("Admin", "admin@caresupply.ma", Role.ADMINISTRATEUR);
//        creerUtilisateur("Acheteur", "acheteur@caresupply.ma", Role.ACHETEUR);
//        creerUtilisateur("Gestionnaire", "depot@caresupply.ma", Role.GESTIONNAIRE_DEPOT);
//        creerUtilisateur("Qualite", "qualite@caresupply.ma", Role.RESPONSABLE_QUALITE);
//        creerUtilisateur("Pharmacien", "pharmacien@caresupply.ma", Role.PHARMACIEN);
//        creerUtilisateur("Auditeur", "auditeur@caresupply.ma", Role.AUDITEUR);
//    }
//
//    private void creerUtilisateur(String nom, String email, Role role) {
//
//        if (utilisateurRepository.findByEmail(email).isEmpty()) {
//
//            Utilisateur utilisateur = new Utilisateur();
//            utilisateur.setNom(nom);
//            utilisateur.setEmail(email);
//            utilisateur.setMotDePasseHash(passwordEncoder.encode("test1234"));
//            utilisateur.setRole(role);
//            utilisateur.setActif(true);
//
//            utilisateurRepository.save(utilisateur);
//        }
//    }
//}
