package ma.caresupply.services;

import ma.caresupply.model.approvisionnement.LigneCommande;
import ma.caresupply.repository.LigneCommandeRepository;
import org.springframework.stereotype.Service;


@Service
public class LigneCommandeService {
    private final LigneCommandeRepository ligneCommandeRepository ;

    public LigneCommandeService(LigneCommandeRepository ligneCommandeRepository) {
        this.ligneCommandeRepository = ligneCommandeRepository;
    }

    public int getQuantiteRestante(Long idLigneCommande){

        LigneCommande ligneCommande = ligneCommandeRepository.findAllById(idLigneCommande);
        int qteRestante = ligneCommande.getQuantiteCommandee() - ligneCommande.getQuantiteRecue() ;
        return  qteRestante;

    }

    public void incrementerQteRecueLigneCommande(int qteRecue , Long idLigneCommande){
        ligneCommandeRepository.incrementerQteRecue(qteRecue,idLigneCommande);
    }
}
