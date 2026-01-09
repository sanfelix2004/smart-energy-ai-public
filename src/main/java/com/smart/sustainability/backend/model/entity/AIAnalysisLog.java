package com.smart.sustainability.backend.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "ai_analysis_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIAnalysisLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime timestamp;

    @Column(nullable = false)
    private String periodType; // day, month, year

    @Column(columnDefinition = "TEXT")
    private String inputContextSummary; // Short summary of data passed to AI (e.g. current watts, total kwh)

    @Column(columnDefinition = "TEXT", nullable = false)
    private String aiResponse;
}
