package com.hospital.itstore.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class StoreItem {
 @Id
 @GeneratedValue(strategy = GenerationType.IDENTITY)
 private Long id;

 @Column(unique = true, nullable = false)
 private String serialNumber;

 private String itemName;
 private String modelNumber;
 private String sourceStore; // Central Store या General Store
 private String vendorName;
 private LocalDate receiveDate;
 private String remarks;

 // किस एम्प्लॉई ने रिसीव किया (ऑटोमैटिक)
 private String receivedByName;
 private String receivedByEmpId;

 // स्टेटस: "IN_STOCK" या "ISSUED"
 private String status = "IN_STOCK";

 // इशू करने की डिटेल्स
 private String issuedToDepartment;
 private LocalDate issueDate;
 private String issueRemarks;

 // किस एम्प्लॉई ने इशू किया (ऑटोमैटिक)
 private String issuedByName;
 private String issuedByEmpId;

 private LocalDate receiveEntryDate;
 private LocalDate issueEntryDate;

 // Getters and Setters
 public LocalDate getReceiveEntryDate() { return receiveEntryDate; }
 public void setReceiveEntryDate(LocalDate receiveEntryDate) { this.receiveEntryDate = receiveEntryDate; }

 public LocalDate getIssueEntryDate() { return issueEntryDate; }
 public void setIssueEntryDate(LocalDate issueEntryDate) { this.issueEntryDate = issueEntryDate; }

 // Getters and Setters
 public Long getId() { return id; }
 public void setId(Long id) { this.id = id; }
 public String getSerialNumber() { return serialNumber; }
 public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }
 public String getItemName() { return itemName; }
 public void setItemName(String itemName) { this.itemName = itemName; }
 public String getModelNumber() { return modelNumber; }
 public void setModelNumber(String modelNumber) { this.modelNumber = modelNumber; }
 public String getSourceStore() { return sourceStore; }
 public void setSourceStore(String sourceStore) { this.sourceStore = sourceStore; }
 public String getVendorName() { return vendorName; }
 public void setVendorName(String vendorName) { this.vendorName = vendorName; }
 public LocalDate getReceiveDate() { return receiveDate; }
 public void setReceiveDate(LocalDate receiveDate) { this.receiveDate = receiveDate; }
 public String getRemarks() { return remarks; }
 public void setRemarks(String remarks) { this.remarks = remarks; }
 public String getReceivedByName() { return receivedByName; }
 public void setReceivedByName(String receivedByName) { this.receivedByName = receivedByName; }
 public String getReceivedByEmpId() { return receivedByEmpId; }
 public void setReceivedByEmpId(String receivedByEmpId) { this.receivedByEmpId = receivedByEmpId; }
 public String getStatus() { return status; }
 public void setStatus(String status) { this.status = status; }
 public String getIssuedToDepartment() { return issuedToDepartment; }
 public void setIssuedToDepartment(String issuedToDepartment) { this.issuedToDepartment = issuedToDepartment; }
 public LocalDate getIssueDate() { return issueDate; }
 public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }
 public String getIssueRemarks() { return issueRemarks; }
 public void setIssueRemarks(String issueRemarks) { this.issueRemarks = issueRemarks; }
 public String getIssuedByName() { return issuedByName; }
 public void setIssuedByName(String issuedByName) { this.issuedByName = issuedByName; }
 public String getIssuedByEmpId() { return issuedByEmpId; }
 public void setIssuedByEmpId(String issuedByEmpId) { this.issuedByEmpId = issuedByEmpId; }
}