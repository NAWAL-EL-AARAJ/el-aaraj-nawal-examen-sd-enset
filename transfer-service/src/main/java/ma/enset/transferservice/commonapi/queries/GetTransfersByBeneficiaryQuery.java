package ma.enset.transferservice.commonapi.queries;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetTransfersByBeneficiaryQuery {
    private String beneficiaryId;
}
