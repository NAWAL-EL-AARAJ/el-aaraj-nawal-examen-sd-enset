package ma.enset.transferservice.commonapi.dtos;

import ma.enset.transferservice.commonapi.enums.TransferType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTransferRequestDTO {
    private String beneficiaryId;
    private String ribSource;
    private double montant;
    private String description;
    private TransferType type;
}
