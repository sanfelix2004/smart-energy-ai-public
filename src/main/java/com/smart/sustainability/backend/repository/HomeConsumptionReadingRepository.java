package com.smart.sustainability.backend.repository;

import com.smart.sustainability.backend.model.entity.HomeConsumptionReading;
import com.smart.sustainability.backend.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface HomeConsumptionReadingRepository extends JpaRepository<HomeConsumptionReading, Long> {

  @Query("""
          SELECT
            EXTRACT(HOUR FROM r.timestamp),
            SUM(r.energyKwh),
            AVG(r.powerKw)
          FROM HomeConsumptionReading r
          WHERE r.user = :user AND r.timestamp BETWEEN :start AND :end
          GROUP BY EXTRACT(HOUR FROM r.timestamp)
          ORDER BY EXTRACT(HOUR FROM r.timestamp)
      """)
  List<Object[]> aggregateHourly(User user, LocalDateTime start, LocalDateTime end);

  @Query("""
          SELECT
            EXTRACT(DAY FROM r.timestamp),
            SUM(r.energyKwh),
            AVG(r.powerKw)
          FROM HomeConsumptionReading r
          WHERE r.user = :user AND r.timestamp BETWEEN :start AND :end
          GROUP BY EXTRACT(DAY FROM r.timestamp)
          ORDER BY EXTRACT(DAY FROM r.timestamp)
      """)
  List<Object[]> aggregateDaily(User user, LocalDateTime start, LocalDateTime end);

  @Query("""
          SELECT
            EXTRACT(MONTH FROM r.timestamp),
            SUM(r.energyKwh),
            AVG(r.powerKw)
          FROM HomeConsumptionReading r
          WHERE r.user = :user AND r.timestamp BETWEEN :start AND :end
          GROUP BY EXTRACT(MONTH FROM r.timestamp)
          ORDER BY EXTRACT(MONTH FROM r.timestamp)
      """)
  List<Object[]> aggregateMonthly(User user, LocalDateTime start, LocalDateTime end);

  @Query("""
          SELECT
            EXTRACT(YEAR FROM r.timestamp),
            SUM(r.energyKwh),
            AVG(r.powerKw)
          FROM HomeConsumptionReading r
          WHERE r.user = :user
          GROUP BY EXTRACT(YEAR FROM r.timestamp)
          ORDER BY EXTRACT(YEAR FROM r.timestamp)
      """)
  List<Object[]> aggregateYearly(User user);

  List<HomeConsumptionReading> findByUserAndTimestampBetweenOrderByTimestampAsc(
      User user,
      LocalDateTime start,
      LocalDateTime end);

  List<HomeConsumptionReading> findByUserAndTimestamp(User user, LocalDateTime timestamp);
}
