package com.hospital.itstore.controller;

import com.hospital.itstore.model.AppUser;
import com.hospital.itstore.model.Department;
import com.hospital.itstore.model.StoreItem;
import com.hospital.itstore.repository.AppUserRepository;
import com.hospital.itstore.repository.DepartmentRepository;
import com.hospital.itstore.repository.StoreItemRepository;
import com.hospital.itstore.service.StoreService;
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

 @PostMapping("/receive")
 public String saveReceivedItem(@ModelAttribute StoreItem item) {
  storeService.receiveItem(item);
  return "redirect:/";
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

 // --- ADMIN ONLY: USER & PERMISSION MANAGEMENT ---
 @GetMapping("/users")
 public String manageUsers(Model model) {
  model.addAttribute("users", userRepo.findAll());
  model.addAttribute("newUser", new AppUser());
  return "users";
 }

 @PostMapping("/users/add")
 public String addUser(@ModelAttribute AppUser newUser) {
  newUser.setPassword(passwordEncoder.encode(newUser.getPassword()));
  userRepo.save(newUser);
  return "redirect:/users";
 }

 @PostMapping("/users/permissions/{id}")
 public String updatePermissions(@PathVariable Long id,
                                 @RequestParam(defaultValue = "false") boolean canReceive,
                                 @RequestParam(defaultValue = "false") boolean canIssue) {
  AppUser user = userRepo.findById(id).orElseThrow();
  user.setCanReceive(canReceive);
  user.setCanIssue(canIssue);
  userRepo.save(user);
  return "redirect:/users";
 }



 // --- ADMIN ONLY: DAILY & MONTHLY REPORTS ---
 @GetMapping("/reports")
 public String reportsPage(@RequestParam(required = false) LocalDate date,
                           @RequestParam(required = false) Integer year,
                           @RequestParam(required = false) Integer month,
                           Model model) {
  LocalDate targetDate = (date != null) ? date : LocalDate.now();
  int targetYear = (year != null) ? year : LocalDate.now().getYear();
  int targetMonth = (month != null) ? month : LocalDate.now().getMonthValue();

  model.addAttribute("dailyReport", storeService.getDailyReport(targetDate));
  model.addAttribute("monthlyReport", storeService.getMonthlyReport(targetYear, targetMonth));
  model.addAttribute("selectedDate", targetDate);
  model.addAttribute("selectedYear", targetYear);
  model.addAttribute("selectedMonth", targetMonth);
  return "reports";
 }
}