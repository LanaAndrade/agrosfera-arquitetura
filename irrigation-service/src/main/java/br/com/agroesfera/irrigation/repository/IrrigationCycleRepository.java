package br.com.agroesfera.irrigation.repository;

import br.com.agroesfera.irrigation.model.IrrigationCycle;
import br.com.agroesfera.irrigation.model.IrrigationCycle.CycleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IrrigationCycleRepository extends JpaRepository<IrrigationCycle, Long> {

    List<IrrigationCycle> findByZoneIdOrderByCreatedAtDesc(String zoneId);

    List<IrrigationCycle> findByStatusOrderByCreatedAtDesc(CycleStatus status);

    Optional<IrrigationCycle> findFirstByZoneIdAndStatus(String zoneId, CycleStatus status);
}
