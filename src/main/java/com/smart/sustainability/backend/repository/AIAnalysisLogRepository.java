package com.smart.sustainability.backend.repository;

import com.smart.sustainability.backend.model.entity.AIAnalysisLog;
import com.smart.sustainability.backend.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AIAnalysisLogRepository extends JpaRepository<AIAnalysisLog, Long> {
    List<AIAnalysisLog> findByUserOrderByTimestampDesc(User user);
}
