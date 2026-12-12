package ma.caresupply.services;

import lombok.RequiredArgsConstructor;
import ma.caresupply.model.acteurs.Fournisseur;
import ma.caresupply.repository.FournisseurRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FournisseurService {
    private final FournisseurRepository fournisseurRepository;

    public List<Fournisseur> getListeFournisseurs (){return fournisseurRepository.findAll();}

    public Fournisseur saveFournisseur(Fournisseur fournisseur) { return fournisseurRepository.save(fournisseur);}

    public Fournisseur getById(Long id) {
        return fournisseurRepository.findById(id).orElseThrow(() -> new RuntimeException("Fournisseur introuvable avec l'ID : " + id));
    }
    public void deleteById(Long id) {
        fournisseurRepository.deleteById(id);
    }
}
