package com.finledger.repository;

import com.finledger.model.Transaction;
import com.finledger.model.enums.Channel;
import com.finledger.model.enums.TransactionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByAccountId(Long accountId);

    Page<Transaction> findByAccountId(Long accountId, Pageable pageable);

    List<Transaction> findByStatus(TransactionStatus status);

    Optional<Transaction> findByReferenceNumber(String referenceNumber);

    List<Transaction> findByPostedAtBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT t FROM Transaction t WHERE t.status = :status " +
           "AND t.postedAt BETWEEN :start AND :end")
    List<Transaction> findPendingInPeriod(
            @Param("status") TransactionStatus status,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    @Query("SELECT t.channel, COUNT(t), SUM(t.amount) FROM Transaction t " +
           "WHERE t.postedAt BETWEEN :start AND :end " +
           "GROUP BY t.channel ORDER BY COUNT(t) DESC")
    List<Object[]> findVolumeByChannel(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    @Query("SELECT t FROM Transaction t WHERE " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:channel IS NULL OR t.channel = :channel) AND " +
           "(:start IS NULL OR t.postedAt >= :start) AND " +
           "(:end IS NULL OR t.postedAt <= :end)")
    Page<Transaction> findWithFilters(
            @Param("status") TransactionStatus status,
            @Param("channel") Channel channel,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            Pageable pageable);
}
