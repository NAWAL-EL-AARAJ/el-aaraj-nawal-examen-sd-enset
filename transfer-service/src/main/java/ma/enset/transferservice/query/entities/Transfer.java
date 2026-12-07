package ma.enset.transferservice.query.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.transferservice.commonapi.enums.TransferStatus;
import ma.enset.transferservice.commonapi.enums.TransferType;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transfer {
    @Id
    private String id;
    private String beneficiaryId;
    private String ribSource;
    private double montant;
    private String description;
    private LocalDateTime date;
    @Enumerated(EnumType.STRING)
    private TransferType type;
    @Enumerated(EnumType.STRING)
    private TransferStatus status;
    private String raisonRejet;
}
