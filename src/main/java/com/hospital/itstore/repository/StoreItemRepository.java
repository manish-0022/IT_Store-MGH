package com.hospital.itstore.repository;

import com.hospital.itstore.model.StoreItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StoreItemRepository extends JpaRepository<StoreItem, Long> {
    List<StoreItem> findByStatus(String status);
    Optional<StoreItem> findBySerialNumber(String serialNumber);

    // Daily Reports के लिए
    List<StoreItem> findByReceiveDate(LocalDate date);
    List<StoreItem> findByIssueDate(LocalDate date);

    // Monthly Reports के लिए
    List<StoreItem> findByReceiveDateBetween(LocalDate startDate, LocalDate endDate);
    List<StoreItem> findByIssueDateBetween(LocalDate startDate, LocalDate endDate);
}