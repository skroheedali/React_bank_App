package com.alibank.banking.repository;

import com.alibank.banking.entity.BankTransaction;
import com.alibank.banking.enums.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BankTransactionRepository extends JpaRepository<BankTransaction, Long> {
    List<BankTransaction> findByAccountIdOrderByDateDesc(Long accountId);

    List<BankTransaction> findAllByOrderByDateDesc();

    long countByDateBetween(LocalDateTime start, LocalDateTime end);

    List<BankTransaction> findByStatusOrderByDateDesc(TransactionStatus status);

    @Query("select t from BankTransaction t where (:status is null or t.status = :status) and (:fromDate is null or t.date >= :fromDate) and (:toDate is null or t.date <= :toDate)")
    List<BankTransaction> search(@Param("status") TransactionStatus status,
                                 @Param("fromDate") LocalDateTime fromDate,
                                 @Param("toDate") LocalDateTime toDate);

    long countByAccountIdAndDateAfter(Long accountId, LocalDateTime after);

    List<BankTransaction> findTop20ByStatusOrderByDateDesc(TransactionStatus status);

    List<BankTransaction> findByAccountCustomerIdOrderByDateDesc(Long customerId);

    @Query("select t from BankTransaction t where (:status is null or t.status = :status) and (:fromDate is null or t.date >= :fromDate) and (:toDate is null or t.date <= :toDate) and (:customerId is null or t.account.customer.id = :customerId) and (:minAmount is null or t.amount >= :minAmount) and (:maxAmount is null or t.amount <= :maxAmount) order by t.date desc")
    List<BankTransaction> searchAdvanced(@Param("status") TransactionStatus status,
                                         @Param("fromDate") LocalDateTime fromDate,
                                         @Param("toDate") LocalDateTime toDate,
                                         @Param("customerId") Long customerId,
                                         @Param("minAmount") BigDecimal minAmount,
                                         @Param("maxAmount") BigDecimal maxAmount);

    Optional<BankTransaction> findFirstByAccountIdAndReferenceAccountNumberAndAmountOrderByDateDesc(Long accountId,
                                                                                                      String referenceAccountNumber,
                                                                                                      BigDecimal amount);
}
