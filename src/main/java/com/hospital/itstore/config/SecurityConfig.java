package com.hospital.itstore.config;

import com.hospital.itstore.model.AppUser;
import com.hospital.itstore.model.Department;
import com.hospital.itstore.repository.AppUserRepository;
import com.hospital.itstore.repository.DepartmentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class SecurityConfig {

 @Bean
 public PasswordEncoder passwordEncoder() {
  return new BCryptPasswordEncoder();
 }

 @Bean
 public UserDetailsService userDetailsService(AppUserRepository userRepo) {
  return username -> {
   AppUser appUser = userRepo.findByUsername(username)
           .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

   List<GrantedAuthority> authorities = new ArrayList<>();
   authorities.add(new SimpleGrantedAuthority("ROLE_" + appUser.getRole()));
   if (appUser.isCanReceive()) {
    authorities.add(new SimpleGrantedAuthority("PERM_RECEIVE"));
   }
   if (appUser.isCanIssue()) {
    authorities.add(new SimpleGrantedAuthority("PERM_ISSUE"));
   }

   return new User(appUser.getUsername(), appUser.getPassword(), authorities);
  };
 }

 @Bean
 public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
  http
          .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**", "/h2-console/**"))
          .headers(headers -> headers.frameOptions(frame -> frame.disable()))
          .authorizeHttpRequests(auth -> auth
                  .requestMatchers("/login", "/css/**", "/js/**", "/images/**", "/*.jpg", "/*.png", "/h2-console/**").permitAll()
                  // केवल ADMIN ही यूजर बना सकता है और रिपोर्ट्स देख सकता है
                  .requestMatchers("/users/**", "/reports/**", "/departments/delete/**", "/items/delete/**", "/api/users/**", "/api/reports/**").hasRole("ADMIN")
                  // परमिशन के आधार पर Receive और Issue की सुरक्षा
                  .requestMatchers("/receive/**", "/api/items/receive").hasAnyAuthority("ROLE_ADMIN", "PERM_RECEIVE")
                  .requestMatchers("/issue/**", "/api/items/issue").hasAnyAuthority("ROLE_ADMIN", "PERM_ISSUE")
                  .anyRequest().authenticated()
          )
          .formLogin(form -> form
                  .loginPage("/login")
                  .defaultSuccessUrl("/", true)
                  .permitAll()
          )
          .httpBasic(Customizer.withDefaults()) // Postman से टेस्टिंग के लिए Basic Auth
          .logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll());

  return http.build();
 }

 // पहली बार एप्लीकेशन चलने पर डिफ़ॉल्ट Admin यूजर और कुछ डिपार्टमेंट्स बनाने के लिए
 @Bean
 public CommandLineRunner initData(AppUserRepository userRepo, DepartmentRepository deptRepo, PasswordEncoder encoder) {
  return args -> {
   // 1. Main Hospital Admin
   if (userRepo.findByUsername("admin").isEmpty()) {
    AppUser admin = new AppUser();
    admin.setUsername("admin");
    admin.setPassword(encoder.encode("admin123"));
    admin.setFullName("IT System Admin");
    admin.setEmployeeId("EMP001");
    admin.setRole("ADMIN");
    admin.setCanReceive(true);
    admin.setCanIssue(true);
    userRepo.save(admin);
   }

   // 2. Developer Master Recovery Admin (Aapke liye backup)
   if (userRepo.findByUsername("devadmin").isEmpty()) {
    AppUser devAdmin = new AppUser();
    devAdmin.setUsername("devadmin");
    devAdmin.setPassword(encoder.encode("Dev@1234")); // Apna strong password rakhein
    devAdmin.setFullName("Manish Goyal (IT Dev)");
    devAdmin.setEmployeeId("MGU07624");
    devAdmin.setRole("ADMIN");
    devAdmin.setCanReceive(true);
    devAdmin.setCanIssue(true);
    userRepo.save(devAdmin);
   }

   // 3. Emergency Password Reset (Sirf tab uncomment karein jab main admin password bhool jaye)

//        userRepo.findByUsername("admin").ifPresent(u -> {
//            u.setPassword(encoder.encode("admin123"));
//            userRepo.save(u);
//        });


   if (deptRepo.count() == 0) {
    deptRepo.save(new Department("OPD"));
    deptRepo.save(new Department("Emergency"));
    deptRepo.save(new Department("Radiology"));
    deptRepo.save(new Department("Billing & Accounts"));
   }
  };
 }
}