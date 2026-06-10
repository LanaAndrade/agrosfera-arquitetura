package br.com.agroesfera.sensor.repository;

import br.com.agroesfera.sensor.model.SensorReading;
import br.com.agroesfera.sensor.model.SensorReading.SensorStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SensorReadingRepository extends JpaRepository<SensorReading, Long> {

    List<SensorReading> findBySensorIdOrderByRecordedAtDesc(String sensorId);

    List<SensorReading> findByLocationOrderByRecordedAtDesc(String location);

    List<SensorReading> findByStatusOrderByRecordedAtDesc(SensorStatus status);

    List<SensorReading> findByRecordedAtBetweenOrderByRecordedAtDesc(
            LocalDateTime start, LocalDateTime end);

    @Query("SELECT r FROM SensorReading r WHERE r.status IN ('WARNING','CRITICAL') ORDER BY r.recordedAt DESC")
    List<SensorReading> findAnomalies();

    @Query("SELECT r FROM SensorReading r WHERE r.sensorId = :sensorId ORDER BY r.recordedAt DESC LIMIT 1")
    java.util.Optional<SensorReading> findLatestBySensorId(String sensorId);
}
