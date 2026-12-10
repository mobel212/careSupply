package ma.caresupply.services;

import lombok.RequiredArgsConstructor;
import ma.caresupply.model.acteurs.Depot;
import ma.caresupply.model.acteurs.Fournisseur;
import ma.caresupply.model.approvisionnement.Commande;
import ma.caresupply.repository.CommandeRepository;
import ma.caresupply.repository.DepotRepository;
import ma.caresupply.repository.FournisseurRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommandeService {
    private final CommandeRepository commandeRepository ;
    private final FournisseurRepository fournisseurRepository ;
    private final DepotRepository depotRepository ;
    public List<Commande> getListeCommandes(){
        return commandeRepository.findAll() ;
    }

    public List<Fournisseur> getListeFournisseurs(){
        return fournisseurRepository.findAll();
    }
    public List<Depot> getListeDepots(){
        return depotRepository.findAll();
    }

    public Commande save(Commande commande){
        return commandeRepository.save(commande);
    }

    public Commande getById(Long id){
        return commandeRepository.getById(id);
    }


    public void annulerById(Long id) {
        commandeRepository.annulerById(id);
    }
}
