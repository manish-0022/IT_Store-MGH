package com.hospital.itstore.service;

import com.hospital.itstore.model.AppUser;
import com.hospital.itstore.model.StoreItem;
import com.hospital.itstore.repository.AppUserRepository;
import com.hospital.itstore.repository.StoreItemRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StoreService {

    private final StoreItemRepository itemRepo;
    private final AppUserRepository userRepo;

    public StoreService(StoreItemRepository itemRepo, AppUserRepository userRepo) {
        this.itemRepo = itemRepo;
        this.userRepo = userRepo;
    }

    public AppUser getCurrentLoggedInUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepo.findByUsername(username).orElseThrow(() -> new RuntimeException("Logged-in user not found"));
    }

//    public StoreItem receiveItem(StoreItem item) {
//        AppUser currentUser = getCurrentLoggedInUser();
//        if (item.getReceiveDate() == null) {
//            item.setReceiveDate(LocalDate.now());
//        }
//        item.setStatus("IN_STOCK");
//        // ऑटोमैटिक एम्प्लॉई नाम और आईडी
//        item.setReceivedByName(currentUser.getFullName());
//        item.setReceivedByEmpId(currentUser.getEmployeeId());
//        return itemRepo.save(item);
//    }
public StoreItem receiveItem(StoreItem item) {
    if (itemRepo.findBySerialNumber(item.getSerialNumber().trim()).isPresent()) {
        throw new RuntimeException("Serial Number '" + item.getSerialNumber() + "' already exists in the system!");
    }
    AppUser currentUser = getCurrentLoggedInUser();
    if (item.getReceiveDate() == null) {
        item.setReceiveDate(LocalDate.now());
    }
    item.setSerialNumber(item.getSerialNumber().trim());
    item.setStatus("IN_STOCK");
    item.setReceiveEntryDate(LocalDate.now()); // Aaj ki actual system entry date
    item.setReceivedByName(currentUser.getFullName());
    item.setReceivedByEmpId(currentUser.getEmployeeId());
    return itemRepo.save(item);
}


    public StoreItem issueItem(Long itemId, String department, LocalDate issueDate, String issueRemarks) {
        AppUser currentUser = getCurrentLoggedInUser();
        StoreItem item = itemRepo.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found with ID: " + itemId));

        if (!"IN_STOCK".equals(item.getStatus())) {
            throw new RuntimeException("This item has Been already issued");
        }

        item.setStatus("ISSUED");
        item.setIssueEntryDate(LocalDate.now()); // Aaj ki actual system entry date
        item.setIssuedToDepartment(department);
        item.setIssueDate(issueDate != null ? issueDate : LocalDate.now());
        item.setIssueRemarks(issueRemarks);
        // ऑटोमैटिक एम्प्लॉई नाम और आईडी
        item.setIssuedByName(currentUser.getFullName());
        item.setIssuedByEmpId(currentUser.getEmployeeId());

        return itemRepo.save(item);
    }

    public Map<String, Object> getDailyReport(LocalDate date) {
        Map<String, Object> report = new HashMap<>();
        List<StoreItem> received = itemRepo.findByReceiveDate(date);
        List<StoreItem> issued = itemRepo.findByIssueDate(date);
        report.put("date", date);
        report.put("receivedCount", received.size());
        report.put("issuedCount", issued.size());
        report.put("receivedItems", received);
        report.put("issuedItems", issued);
        return report;
    }

    public Map<String, Object> getMonthlyReport(int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        Map<String, Object> report = new HashMap<>();
        List<StoreItem> received = itemRepo.findByReceiveDateBetween(start, end);
        List<StoreItem> issued = itemRepo.findByIssueDateBetween(start, end);
        report.put("month", ym.toString());
        report.put("receivedCount", received.size());
        report.put("issuedCount", issued.size());
        report.put("receivedItems", received);
        report.put("issuedItems", issued);
        return report;
    }

    public Map<String, Object> getDateRangeReport(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> report = new HashMap<>();
        List<StoreItem> received = itemRepo.findByReceiveDateBetween(startDate, endDate);
        List<StoreItem> issued = itemRepo.findByIssueDateBetween(startDate, endDate);
        report.put("startDate", startDate);
        report.put("endDate", endDate);
        report.put("receivedCount", received.size());
        report.put("issuedCount", issued.size());
        report.put("receivedItems", received);
        report.put("issuedItems", issued);
        return report;
    }
}