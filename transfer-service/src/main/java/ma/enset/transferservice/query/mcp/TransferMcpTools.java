package ma.enset.transferservice.query.mcp;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.transferservice.commonapi.enums.TransferStatus;
import ma.enset.transferservice.query.entities.Transfer;
import ma.enset.transferservice.query.repositories.TransferRepository;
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
public class TransferMcpTools {
    private TransferRepository transferRepository;

    @Tool(name = "listerVirements",
            description = "Retourne la liste de tous les virements (id, beneficiaryId, RIB source, montant en DH, description, date, "
                    + "type NORMAL ou INSTANTANE, statut PENDING/EXECUTED/REJECTED/CANCELED).")
    public List<Transfer> listerVirements() {
        log.info("[MCP] listerVirements()");
        return transferRepository.findAll();
    }

    @Tool(name = "chercherVirementParId",
            description = "Retourne le virement correspondant a l'identifiant donne, ou null s'il n'existe pas.")
    public Transfer chercherVirementParId(
            @ToolParam(description = "Identifiant (UUID) du virement") String id) {
        log.info("[MCP] chercherVirementParId({})", id);
        return transferRepository.findById(id).orElse(null);
    }

    @Tool(name = "virementsParBeneficiaire",
            description = "Retourne les virements recus par un beneficiaire a partir de son identifiant (beneficiaryId). "
                    + "Si on ne connait que le nom du beneficiaire, il faut d'abord retrouver son identifiant.")
    public List<Transfer> virementsParBeneficiaire(
            @ToolParam(description = "Identifiant du beneficiaire") String beneficiaryId) {
        log.info("[MCP] virementsParBeneficiaire({})", beneficiaryId);
        return transferRepository.findByBeneficiaryId(beneficiaryId);
    }

    @Tool(name = "virementsParStatut",
            description = "Retourne les virements ayant le statut donne : PENDING (en attente), EXECUTED (execute), "
                    + "REJECTED (rejete) ou CANCELED (annule).")
    public List<Transfer> virementsParStatut(
            @ToolParam(description = "Statut : PENDING, EXECUTED, REJECTED ou CANCELED") TransferStatus status) {
        log.info("[MCP] virementsParStatut({})", status);
        return transferRepository.findByStatus(status);
    }

    @Tool(name = "montantTotalVirements",
            description = "Retourne la somme des montants (en DH) de tous les virements, tous statuts confondus.")
    public double montantTotalVirements() {
        log.info("[MCP] montantTotalVirements()");
        return transferRepository.findAll().stream().mapToDouble(Transfer::getMontant).sum();
    }
}
