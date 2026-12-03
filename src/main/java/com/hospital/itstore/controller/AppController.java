package com.hospital.itstore.controller;

import com.hospital.itstore.model.AppUser;
import com.hospital.itstore.model.Department;
import com.hospital.itstore.model.StoreItem;
import com.hospital.itstore.repository.AppUserRepository;
import com.hospital.itstore.repository.DepartmentRepository;
import com.hospital.itstore.repository.StoreItemRepository;
import com.hospital.itstore.service.StoreService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
public class AppController {

 private final StoreService storeService;
 private final StoreItemRepository itemRepo;
 private final DepartmentRepository deptRepo;
 private final AppUserRepository userRepo;
 private final PasswordEncoder passwordEncoder;

 public AppController(StoreService storeService, StoreItemRepository itemRepo,
                      DepartmentRepository deptRepo, AppUserRepository userRepo,
                      PasswordEncoder passwordEncoder) {
  this.storeService = storeService;
  this.itemRepo = itemRepo;
  this.deptRepo = deptRepo;
  this.userRepo = userRepo;
  this.passwordEncoder = passwordEncoder;
 }

 @GetMapping("/login")
 public String login() { return "login"; }

 @GetMapping("/")
 public String dashboard(Model model) {
  model.addAttribute("currentUser", storeService.getCurrentLoggedInUser());
  model.addAttribute("inStockItems", itemRepo.findByStatus("IN_STOCK"));
  model.addAttribute("issuedItems", itemRepo.findByStatus("ISSUED"));
  return "dashboard";
 }

 // --- RECEIVE ITEM ---
 @GetMapping("/receive")
 public String receivePage(Model model) {
  model.addAttribute("item", new StoreItem());
  model.addAttribute("currentUser", storeService.getCurrentLoggedInUser());
  return "receive";
 }
 // NAYA: Admin dwara galat Received ya Issued item delete karne ke liye
 @PostMapping("/items/delete/{id}")
 public String deleteStoreItem(@PathVariable Long id) {
  itemRepo.deleteById(id);
  return "redirect:/";
 }

@PostMapping("/receive")
public String saveReceivedItem(@ModelAttribute StoreItem item, Model model) {
 try {
  storeService.receiveItem(item);
  return "redirect:/";
 } catch (RuntimeException e) {
  model.addAttribute("errorMessage", e.getMessage());
  model.addAttribute("item", item);
  model.addAttribute("currentUser", storeService.getCurrentLoggedInUser());
  return "receive";
 }
}


 // --- ISSUE ITEM ---
 @GetMapping("/issue")
 public String issuePage(Model model) {
  model.addAttribute("inStockItems", itemRepo.findByStatus("IN_STOCK"));
  model.addAttribute("departments", deptRepo.findAll());
  model.addAttribute("currentUser", storeService.getCurrentLoggedInUser());
  return "issue";
 }

 @PostMapping("/issue")
 public String processIssueItem(@RequestParam Long itemId,
                                @RequestParam String department,
                                @RequestParam LocalDate issueDate,
                                @RequestParam(required = false) String issueRemarks) {
  storeService.issueItem(itemId, department, issueDate, issueRemarks);
  return "redirect:/";
 }

 // --- DEPARTMENTS ---
 @GetMapping("/departments")
 public String departmentsPage(Model model) {
  model.addAttribute("departments", deptRepo.findAll());
  return "departments";
 }

 @PostMapping("/departments")
 public String addDepartment(@RequestParam String name) {
  deptRepo.save(new Department(name));
  return "redirect:/departments";
 }

 // NAYA: Admin dwara Department delete karne ke liye
 @PostMapping("/departments/delete/{id}")
 public String deleteDepartment(@PathVariable Long id) {
  deptRepo.deleteById(id);
  return "redirect:/departments";
 }
 // --- ADMIN ONLY: USER & PERMISSION MANAGEMENT ---
 @GetMapping("/users")
 public String manageUsers(Model model) {
  model.addAttribute("users", userRepo.findAll());
  model.addAttribute("newUser", new AppUser());
  model.addAttribute("currentUser", storeService.getCurrentLoggedInUser());
  return "users";
 }

 @PostMapping("/users/add")
 public String addUser(@ModelAttribute AppUser newUser) {
  newUser.setPassword(passwordEncoder.encode(newUser.getPassword()));
  userRepo.save(newUser);
  return "redirect:/users";
 }

 // NAYA: User Profile & Permissions Edit karne ke liye
 @PostMapping("/users/edit/{id}")
 public String editUser(@PathVariable Long id,
                        @RequestParam String fullName,
                        @RequestParam String employeeId,
                        @RequestParam String username,
                        @RequestParam String role,
                        @RequestParam(required = false) String password,
                        @RequestParam(defaultValue = "false") boolean canReceive,
                        @RequestParam(defaultValue = "false") boolean canIssue) {
  AppUser user = userRepo.findById(id).orElseThrow();
  user.setFullName(fullName);
  user.setEmployeeId(employeeId);
  user.setUsername(username);
  user.setRole(role);
  user.setCanReceive(canReceive);
  user.setCanIssue(canIssue);
  // Agar admin naya password type kare tabhi password update ho, warna purana hi rahe
  if (password != null && !password.trim().isEmpty()) {
   user.setPassword(passwordEncoder.encode(password));
  }
  userRepo.save(user);
  return "redirect:/users";
 }

 // NAYA: User Delete karne ke liye
 @PostMapping("/users/delete/{id}")
 public String deleteUser(@PathVariable Long id) {
  AppUser currentUser = storeService.getCurrentLoggedInUser();
  // Khud ko delete karne se bachane ke liye check
  if (!currentUser.getId().equals(id)) {
   userRepo.deleteById(id);
  }
  return "redirect:/users";
 }

 @PutMapping("/users/{id}")
 public ResponseEntity<AppUser> apiUpdateUser(@PathVariable Long id, @RequestBody AppUser updated) {
  AppUser user = userRepo.findById(id).orElseThrow();
  user.setFullName(updated.getFullName());
  user.setEmployeeId(updated.getEmployeeId());
  user.setRole(updated.getRole());
  user.setCanReceive(updated.isCanReceive());
  user.setCanIssue(updated.isCanIssue());
  if (updated.getPassword() != null && !updated.getPassword().isEmpty()) {
   user.setPassword(passwordEncoder.encode(updated.getPassword()));
  }
  return ResponseEntity.ok(userRepo.save(user));
 }

 @DeleteMapping("/users/{id}")
 public ResponseEntity<String> apiDeleteUser(@PathVariable Long id) {
  userRepo.deleteById(id);
  return ResponseEntity.ok("User deleted successfully");
 }

 // --- ADMIN ONLY: DATE RANGE & PRINTABLE REPORTS ---
 @GetMapping("/reports")
 public String reportsPage(@RequestParam(required = false) LocalDate startDate,
                           @RequestParam(required = false) LocalDate endDate,
                           Model model) {
  boolean isGenerated = (startDate != null && endDate != null);
  LocalDate from = (startDate != null) ? startDate : LocalDate.now().withDayOfMonth(1);
  LocalDate to = (endDate != null) ? endDate : LocalDate.now();

  model.addAttribute("rangeReport", storeService.getDateRangeReport(from, to));
  model.addAttribute("startDate", from);
  model.addAttribute("endDate", to);
  model.addAttribute("generated", isGenerated);
  return "reports";
 }


}