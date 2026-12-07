package ma.enset.beneficiaryservice.query.mcp;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.beneficiaryservice.query.entities.Beneficiary;
import ma.enset.beneficiaryservice.query.repositories.BeneficiaryRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Outils MCP exposes au chat-bot : LECTURE SEULE (partie Query du CQRS).
 */
@Component
@AllArgsConstructor
@Slf4j
public class BeneficiaryMcpTools {
    private BeneficiaryRepository beneficiaryRepository;

    @Tool(name = "listerBeneficiaires",
            description = "Retourne la liste de tous les beneficiaires enregistres (id, nom, prenom, RIB, type de personne PHYSIQUE ou MORALE).")
    public List<Beneficiary> listerBeneficiaires() {
        log.info("[MCP] listerBeneficiaires()");
        return beneficiaryRepository.findAll();
    }

    @Tool(name = "chercherBeneficiaireParId",
            description = "Retourne le beneficiaire correspondant a l'identifiant donne, ou null s'il n'existe pas.")
    public Beneficiary chercherBeneficiaireParId(
            @ToolParam(description = "Identifiant (UUID) du beneficiaire") String id) {
        log.info("[MCP] chercherBeneficiaireParId({})", id);
        return beneficiaryRepository.findById(id).orElse(null);
    }

    @Tool(name = "chercherBeneficiairesParNom",
            description = "Recherche les beneficiaires dont le nom ou le prenom contient le texte donne (insensible a la casse). "
                    + "Utile pour retrouver l'identifiant d'un beneficiaire a partir de son nom.")
    public List<Beneficiary> chercherBeneficiairesParNom(
            @ToolParam(description = "Nom ou prenom (ou une partie) du beneficiaire") String nom) {
        log.info("[MCP] chercherBeneficiairesParNom({})", nom);
        return beneficiaryRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(nom, nom);
    }
}
