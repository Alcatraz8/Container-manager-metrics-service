package portfolio.container_manager_metrics_service.dto.response;

import java.time.LocalDateTime;

public record MetricResponseDTO(
        Long id,
        Double cpuUsage,
        Double memoryUsage,
        Double diskUsage,
        Double networkUsage,
        Double memoryLimit,
        LocalDateTime timestamp,
        Long nodeId
) {
}
