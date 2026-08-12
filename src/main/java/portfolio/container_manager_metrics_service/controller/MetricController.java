package portfolio.container_manager_metrics_service.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import portfolio.container_manager_metrics_service.dto.response.MetricResponseDTO;
import portfolio.container_manager_metrics_service.service.MetricService;

import java.util.List;

@RestController
@RequestMapping("/metrics")
public class MetricController {

    @Autowired
    private MetricService service;

    @GetMapping
    public ResponseEntity<List<MetricResponseDTO>> findAll() {

        return ResponseEntity.ok(
                service.findAll()
        );
    }

    @GetMapping("/{metricId}")
    public ResponseEntity<MetricResponseDTO> findById(
            @PathVariable Long metricId
    ) {

        return ResponseEntity.ok(
                service.findById(metricId)
        );
    }

    @GetMapping("/node/{nodeId}/last")
    public ResponseEntity<MetricResponseDTO> getLast(
            @PathVariable Long nodeId
    ) {

        return ResponseEntity.ok(
                service.getLastMetric(nodeId)
        );
    }

    @PostMapping("/collect/{nodeId}")
    public ResponseEntity<MetricResponseDTO> collect(
            @PathVariable Long nodeId,
            @RequestHeader("Authorization") String authorization
    ) {

        String token = authorization
                .replace("Bearer ", "")
                .trim();

        return ResponseEntity.ok(
                service.collectMetric(nodeId, token)
        );
    }

    @DeleteMapping("/node/{nodeId}")
    public ResponseEntity<Void> deleteByNodeId(
            @PathVariable Long nodeId
    ) {

        service.deleteByNodeId(nodeId);

        return ResponseEntity
                .noContent()
                .build();
    }
}