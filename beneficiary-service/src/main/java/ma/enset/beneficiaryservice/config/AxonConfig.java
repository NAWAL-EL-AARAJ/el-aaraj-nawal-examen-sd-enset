package ma.enset.beneficiaryservice.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.axonframework.serialization.Serializer;
import org.axonframework.serialization.json.JacksonSerializer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AxonConfig {

    /**
     * Serializer Jackson des messages (commandes, requetes, reponses) avec "default typing" :
     * permet a Axon de reconstruire une List<Beneficiary> (sinon List<LinkedHashMap>)
     * pour ResponseTypes.multipleInstancesOf(...).
     * On utilise une copie de l'ObjectMapper pour ne pas impacter le JSON des API REST.
     */
    @Bean
    @Qualifier("messageSerializer")
    public Serializer messageSerializer(ObjectMapper objectMapper) {
        return JacksonSerializer.builder()
                .objectMapper(objectMapper.copy())
                .defaultTyping()
                .build();
    }
}
