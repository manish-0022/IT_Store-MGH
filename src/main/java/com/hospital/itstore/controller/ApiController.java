package com.hospital.itstore.controller;

import com.hospital.itstore.model.AppUser;
import com.hospital.itstore.model.StoreItem;
import com.hospital.itstore.repository.AppUserRepository;
import com.hospital.itstore.repository.StoreItemRepository;
import com.hospital.itstore.service.StoreService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final StoreService storeService;
    private final StoreItemRepository itemRepo;
    private final AppUserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    public ApiController(StoreService storeService, StoreItemRepository itemRepo,
                         AppUserRepository userRepo, PasswordEncoder passwordEncoder) {
        this.storeService = storeService;
        this.itemRepo = itemRepo;
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    // 1. सभी आइटम देखें
    @GetMapping("/items")
    public List<StoreItem> getAllItems() {
        return itemRepo.findAll();
    }

    // 2. नया आइटम रिसीव करें (Postman JSON से)
    @PostMapping("/items/receive")
    public ResponseEntity<StoreItem> apiReceiveItem(@RequestBody StoreItem item) {
        return ResponseEntity.ok(storeService.receiveItem(item));
    }

    // 3. आइटम इशू करें
    @PostMapping("/items/issue")
    public ResponseEntity<StoreItem> apiIssueItem(@RequestBody Map<String, String> payload) {
        Long itemId = Long.parseLong(payload.get("itemId"));
        String department = payload.get("department");
        LocalDate issueDate = payload.containsKey("issueDate") ? LocalDate.parse(payload.get("issueDate")) : LocalDate.now();
        String remarks = payload.getOrDefault("issueRemarks", "");
        return ResponseEntity.ok(storeService.issueItem(itemId, department, issueDate, remarks));
    }

    // 4. एडमिन: नया यूजर और परमिशन जोड़ें
    @PostMapping("/users")
    public ResponseEntity<AppUser> apiCreateUser(@RequestBody AppUser user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return ResponseEntity.ok(userRepo.save(user));
    }

    // 5. एडमिन: डेली रिपोर्ट देखें
    @GetMapping("/reports/daily")
    public ResponseEntity<?> apiDailyReport(@RequestParam(required = false) LocalDate date) {
        return ResponseEntity.ok(storeService.getDailyReport(date != null ? date : LocalDate.now()));
    }

    @GetMapping("/reports/monthly")
    public ResponseEntity<?> apiMonthlyReport(@RequestParam int year, @RequestParam int month) {
        return ResponseEntity.ok(storeService.getMonthlyReport(year, month));
    }
}