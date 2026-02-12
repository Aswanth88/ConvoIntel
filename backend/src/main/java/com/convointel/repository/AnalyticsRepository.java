package com.convointel.repository;

import com.convointel.model.AnalyticsSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AnalyticsRepository extends JpaRepository<AnalyticsSnapshot, Long> {
    Optional<AnalyticsSnapshot> findTopByOrderBySnapshotAtDesc();
}
