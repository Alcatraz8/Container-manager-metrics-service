package portfolio.container_manager_metrics_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import portfolio.container_manager_metrics_service.entities.Metric;

import java.util.List;
import java.util.Optional;

public interface MetricRepository extends JpaRepository<Metric, Long> {

    List<Metric> findByNodeIdOrderByTimestampDesc(Long nodeId);

    Optional<Metric> findTopByNodeIdOrderByTimestampDesc(Long nodeId);

    void deleteByNodeId(Long nodeId);

}
