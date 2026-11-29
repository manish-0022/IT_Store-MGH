# IT Store Management (Starter)
Spring Boot 3 / Java 21 / MongoDB / Thymeleaf

## Requirements
- Java 21 JDK
- Maven (or use IntelliJ Maven integration)
- MongoDB Community Server running locally on port 27017

## Run
1. Start MongoDB service.
2. Open this folder in IntelliJ IDEA as a Maven project.
3. Wait for dependencies to load.
4. Run `ItStoreApplication.java`.
5. Open http://localhost:8080

Demo logins (temporary in-memory accounts):
- Admin: `admin` / `Admin@123`
- User: `user` / `User@123`

## Features
- Login, role-restricted department master (admin only)
- Receiving records (one serialized unit per entry), receiving username and date
- Issue available serialized items to departments, issue username and date
- Stock and reports; browser print
- Deactivate record instead of deleting

## Important starter limitations
- Demo accounts are in-memory and fixed. User-management CRUD and password changes are not implemented yet.
- Authentication is session-based; production deployment needs stronger configuration, HTTPS, backup, account-management, audit, validation, and authorization testing.
- The receiving entry does not represent a vendor bill workflow; all records are intended for non-billed/untracked bill items as this starter.
- Serial numbers are checked in controller but not yet protected by a unique database index; concurrent duplicate submissions need database constraints before production.
- Departments are added from the Departments page; currently any logged-in role can access it through links, but Spring Security restricts department routes to Admin.
