package com.finledger.model;

import com.finledger.model.enums.ReconStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "reconciliation_report")
public class ReconciliationReport {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "recon_gen")
    @SequenceGenerator(name = "recon_gen", sequenceName = "recon_seq", allocationSize = 1)
    private Long id;

    @Column(name = "period_start", nullable = false)
    private LocalDateTime periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDateTime periodEnd;

    @Column(name = "total_matched")
    private Integer totalMatched;

    @Column(name = "total_unmatched")
    private Integer totalUnmatched;

    @Column(name = "discrepancy_amount", precision = 19, scale = 4)
    private BigDecimal discrepancyAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReconStatus status;

    @Column(name = "generated_at")
    private LocalDateTime generatedAt;

    public ReconciliationReport() {
    }

    // --- Getters and Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getPeriodStart() {
        return periodStart;
    }

    public void setPeriodStart(LocalDateTime periodStart) {
        this.periodStart = periodStart;
    }

    public LocalDateTime getPeriodEnd() {
        return periodEnd;
    }

    public void setPeriodEnd(LocalDateTime periodEnd) {
        this.periodEnd = periodEnd;
    }

    public Integer getTotalMatched() {
        return totalMatched;
    }

    public void setTotalMatched(Integer totalMatched) {
        this.totalMatched = totalMatched;
    }

    public Integer getTotalUnmatched() {
        return totalUnmatched;
    }

    public void setTotalUnmatched(Integer totalUnmatched) {
        this.totalUnmatched = totalUnmatched;
    }

    public BigDecimal getDiscrepancyAmount() {
        return discrepancyAmount;
    }

    public void setDiscrepancyAmount(BigDecimal discrepancyAmount) {
        this.discrepancyAmount = discrepancyAmount;
    }

    public ReconStatus getStatus() {
        return status;
    }

    public void setStatus(ReconStatus status) {
        this.status = status;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    @PrePersist
    protected void onCreate() {
        if (generatedAt == null) {
            generatedAt = LocalDateTime.now();
        }
        if (status == null) {
            status = ReconStatus.GENERATED;
        }
        if (totalMatched == null) {
            totalMatched = 0;
        }
        if (totalUnmatched == null) {
            totalUnmatched = 0;
        }
        if (discrepancyAmount == null) {
            discrepancyAmount = BigDecimal.ZERO;
        }
    }
}
