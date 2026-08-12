package portfolio.container_manager_metrics_service.dto.request;

import java.time.LocalDateTime;

public record MetricRequestDTO(
        Double cpuUsage,
        Double memoryUsage,
        Double diskUsage,
        Double networkUsage,
        Double memoryLimit,
        LocalDateTime timestamp,
        Long nodeId
) {
}
