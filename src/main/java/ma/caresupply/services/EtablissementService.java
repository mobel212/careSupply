
package ma.caresupply.services;

import lombok.RequiredArgsConstructor;
import ma.caresupply.dto.EtablissementForm;
import ma.caresupply.model.acteurs.Depot;
import ma.caresupply.model.acteurs.Etablissement;
import ma.caresupply.model.acteurs.Pharmacie;
import ma.caresupply.repository.EtablissementRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EtablissementService {

    private final EtablissementRepository etablissementRepository;

    public List<Etablissement> getAll() {return etablissementRepository.findAll();}
//
//    public Etablissement getById(Long id) {
//        return etablissementRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Etablissement introuvable"));
//    }
//
//    public Etablissement save(Etablissement etablissement) {return etablissementRepository.save(etablissement);}

    public Etablissement creer(EtablissementForm form){
        Etablissement etablissement;

        if("DEPOT".equals(form.getType())){
            Depot depot = new Depot();
            depot.setType((form.getTypeDepot()));
            etablissement = depot ;
        }else if ("PHARMACIE".equals(form.getType())){
            Pharmacie pharmacie = new Pharmacie();
            pharmacie.setNumeroAutorisation(form.getNumeroAutorisation());
            etablissement=pharmacie;
        }else {
            throw new IllegalArgumentException("Type d'établissement invalide");
        }
        etablissement.setNom(form.getNom());
        etablissement.setAdresse(form.getAdresse());

        return etablissementRepository.save(etablissement);
    }
}
