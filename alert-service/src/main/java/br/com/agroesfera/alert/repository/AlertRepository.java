package br.com.agroesfera.alert.repository;

import br.com.agroesfera.alert.model.Alert;
import br.com.agroesfera.alert.model.Alert.AlertSeverity;
import br.com.agroesfera.alert.model.Alert.AlertStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {

    List<Alert> findByStatusOrderByCreatedAtDesc(AlertStatus status);

    List<Alert> findBySeverityOrderByCreatedAtDesc(AlertSeverity severity);

    List<Alert> findBySensorIdOrderByCreatedAtDesc(String sensorId);

    List<Alert> findByLocationOrderByCreatedAtDesc(String location);

    long countByStatus(AlertStatus status);
}
