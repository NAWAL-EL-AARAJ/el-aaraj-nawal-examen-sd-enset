package ma.enset.beneficiaryservice.commonapi.dtos;

import ma.enset.beneficiaryservice.commonapi.enums.TypePersonne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateBeneficiaryRequestDTO {
    private String nom;
    private String prenom;
    private String rib;
    private TypePersonne type;
}
