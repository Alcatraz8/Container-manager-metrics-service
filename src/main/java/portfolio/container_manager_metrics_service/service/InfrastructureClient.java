package portfolio.container_manager_metrics_service.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import portfolio.container_manager_metrics_service.dto.response.InfrastructureNodeDTO;

@Service
public class InfrastructureClient {

    private final RestClient restClient;


    @Value("${services.infrastructure.url}")
    private String infrastructureUrl;

    public InfrastructureClient(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    public InfrastructureNodeDTO getNodeById(
            Long nodeId,
            String token
    ) {

        return restClient
                .get()
                .uri(infrastructureUrl + "/node/" + nodeId)
                .header(
                        "Authorization",
                        "Bearer " + token
                )
                .retrieve()
                .body(InfrastructureNodeDTO.class);
    }

    public String getNodeStats(
            Long nodeId,
            String token
    ) {

        return restClient
                .get()
                .uri(infrastructureUrl + "/node/" + nodeId + "/stats")
                .header(
                        "Authorization",
                        "Bearer " + token
                )
                .retrieve()
                .body(String.class);
    }
}