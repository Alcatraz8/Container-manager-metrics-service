package portfolio.container_manager_metrics_service.service;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import portfolio.container_manager_metrics_service.dto.response.InfrastructureNodeDTO;
import portfolio.container_manager_metrics_service.dto.response.MetricResponseDTO;
import portfolio.container_manager_metrics_service.entities.Metric;
import portfolio.container_manager_metrics_service.exception.ResourceNotFoundException;
import portfolio.container_manager_metrics_service.repository.MetricRepository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MetricService {

    @Autowired
    private MetricRepository repository;

    @Autowired
    private InfrastructureClient infrastructureClient;

    public MetricResponseDTO collectMetric(
            Long nodeId,
            String token
    ) {

        InfrastructureNodeDTO node =
                infrastructureClient.getNodeById(
                        nodeId,
                        token
                );

        if (node == null) {
            throw new ResourceNotFoundException(
                    "Node not found"
            );
        }

        String statsJson =
                infrastructureClient.getNodeStats(
                        nodeId,
                        token
                );

        if (statsJson == null || statsJson.isBlank()) {
            throw new RuntimeException(
                    "Container stats not found for node "
                            + nodeId
            );
        }

        try {

            ObjectMapper mapper = new ObjectMapper();

            JsonNode json =
                    mapper.readTree(statsJson);

            Metric metric = new Metric();

            metric.setCpuUsage(
                    parsePercent(
                            json.get("CPUPerc").asText()
                    )
            );

            metric.setMemoryUsage(
                    parsePercent(
                            json.get("MemPerc").asText()
                    )
            );

            metric.setDiskUsage(
                    parseSize(
                            json.get("BlockIO").asText()
                    )
            );

            metric.setNetworkUsage(
                    parseSize(
                            json.get("NetIO").asText()
                    )
            );

            metric.setMemoryLimit(
                    extractMemoryLimit(
                            json.get("MemUsage").asText()
                    )
            );

            metric.setTimestamp(
                    LocalDateTime.now()
            );

            metric.setNodeId(nodeId);

            Metric savedMetric =
                    repository.save(metric);

            return toResponseDTO(savedMetric);

        } catch (Exception e) {

            throw new RuntimeException(
                    "Error parsing docker stats",
                    e
            );
        }
    }

    public List<MetricResponseDTO> findAll() {

        return repository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public MetricResponseDTO findById(Long id) {

        Metric metric =
                repository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Metric not found"
                                )
                        );

        return toResponseDTO(metric);
    }

    public List<MetricResponseDTO> findByNodeId(
            Long nodeId
    ) {

        return repository
                .findByNodeIdOrderByTimestampDesc(nodeId)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public MetricResponseDTO getLastMetric(
            Long nodeId
    ) {

        Metric metric =
                repository
                        .findTopByNodeIdOrderByTimestampDesc(nodeId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "No metrics found for node "
                                                + nodeId
                                )
                        );

        return toResponseDTO(metric);
    }

    public void deleteMetric(Long id) {

        Metric metric =
                repository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Metric not found"
                                )
                        );

        repository.delete(metric);
    }

    private MetricResponseDTO toResponseDTO(
            Metric metric
    ) {

        return new MetricResponseDTO(
                metric.getId(),
                metric.getCpuUsage(),
                metric.getMemoryUsage(),
                metric.getDiskUsage(),
                metric.getNetworkUsage(),
                metric.getMemoryLimit(),
                metric.getTimestamp(),
                metric.getNodeId()
        );
    }

    private Double parsePercent(String value) {

        if (value == null || value.isBlank()) {
            return 0.0;
        }

        try {

            return Double.parseDouble(
                    value
                            .replace("%", "")
                            .trim()
            );

        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private Double parseSize(String value) {

        if (value == null || value.isBlank()) {
            return 0.0;
        }

        String firstPart =
                value.split("/")[0]
                        .trim()
                        .replace("KiB", "")
                        .replace("MiB", "")
                        .replace("GiB", "")
                        .replace("kB", "")
                        .replace("MB", "")
                        .replace("GB", "")
                        .replace("B", "")
                        .trim();

        try {

            return Double.parseDouble(
                    firstPart
            );

        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private Double extractMemoryLimit(
            String memUsage
    ) {

        if (memUsage == null || memUsage.isBlank()) {
            return 0.0;
        }

        String[] parts =
                memUsage.split("/");

        if (parts.length < 2) {
            return 0.0;
        }

        String limit =
                parts[1]
                        .trim()
                        .replace("KiB", "")
                        .replace("MiB", "")
                        .replace("GiB", "")
                        .replace("kB", "")
                        .replace("MB", "")
                        .replace("GB", "")
                        .replace("B", "")
                        .trim();

        try {

            return Double.parseDouble(limit);

        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    @Transactional
    public void deleteByNodeId(Long nodeId) {
        repository.deleteByNodeId(nodeId);
    }
}