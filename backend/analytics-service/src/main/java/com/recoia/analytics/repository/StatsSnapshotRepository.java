package com.recoia.analytics.repository;

import com.recoia.analytics.entity.StatsSnapshot;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StatsSnapshotRepository extends JpaRepository<StatsSnapshot, Long> {

    List<StatsSnapshot> findByCapturedAtAfterOrderByCapturedAt(Instant after);
}
