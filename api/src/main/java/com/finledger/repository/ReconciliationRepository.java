package com.finledger.repository;

import com.finledger.model.ReconciliationReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReconciliationRepository extends JpaRepository<ReconciliationReport, Long> {

    List<ReconciliationReport> findAllByOrderByGeneratedAtDesc();
}
