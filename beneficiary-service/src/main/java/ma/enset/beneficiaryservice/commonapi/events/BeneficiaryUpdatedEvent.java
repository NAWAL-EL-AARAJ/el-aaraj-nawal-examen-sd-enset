package ma.enset.beneficiaryservice.commonapi.events;

import ma.enset.beneficiaryservice.commonapi.enums.TypePersonne;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class BeneficiaryUpdatedEvent extends BaseEvent<String> {
    private String nom;
    private String prenom;
    private String rib;
    private TypePersonne type;

    public BeneficiaryUpdatedEvent(String id, String nom, String prenom, String rib, TypePersonne type) {
        super(id);
        this.nom = nom;
        this.prenom = prenom;
        this.rib = rib;
        this.type = type;
    }
}
