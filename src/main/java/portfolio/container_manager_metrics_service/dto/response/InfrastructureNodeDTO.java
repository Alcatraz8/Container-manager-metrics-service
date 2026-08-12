package portfolio.container_manager_metrics_service.dto.response;

public record InfrastructureNodeDTO(
        Long id,
        String name,
        String containerId
) {
}