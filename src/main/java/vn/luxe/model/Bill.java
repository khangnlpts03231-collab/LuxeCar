// Phụ trách: Nguyễn Lâm Phú Khang.
package vn.luxe.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/** Dữ liệu có tên thuộc tính rõ ràng để DAO gán và JSP hiển thị. */
public class Bill {
  private int id;
  private int customerId;
  private int employeeId;
  private int variantId;
  private int variantStock;
  private int chatEmployeeId;
  private int customerReadCount;
  private int employeeReadCount;
  private int chatOwner;
  private int unread;
  private BigDecimal salePrice = BigDecimal.ZERO;
  private BigDecimal requestedDeposit = BigDecimal.ZERO;
  private BigDecimal depositAmount = BigDecimal.ZERO;
  private BigDecimal finalAmount = BigDecimal.ZERO;
  private BigDecimal balance = BigDecimal.ZERO;
  private BigDecimal expectedDeposit = BigDecimal.ZERO;
  private Timestamp createdAt;
  private Timestamp termsAcceptedAt;
  private Timestamp invoiceConfirmedAt;
  private Timestamp transferNotifiedAt;
  private Timestamp depositAt;
  private Timestamp finalAt;
  private String deliveryStatus;
  private String paymentMode;
  private String requestedChannel;
  private String bookingKey;
  private String buyerCccd;
  private String buyerName;
  private String buyerPhone;
  private String buyerAddress;
  private String sellerName;
  private String vehicleLabel;
  private String colorLabel;
  private String categoryLabel;
  private String cancelReason;
  private String conversation;
  private String history;
  private String termsVersion;
  private String invoiceConfirmedBy;
  private String customerName;
  private String phone;
  private String cccd;
  private String employeeName;
  private String vehicle;
  private String brand;
  private String category;
  private String color;
  private String depositChannel;
  private String finalChannel;
  private String depositConfirmer;
  private String finalConfirmer;
  private String dateLine;
  private String statusLabel;
  private String chatName;
  private String invoiceEmployee;
  private String lastMessage;

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public int getCustomerId() {
    return customerId;
  }

  public void setCustomerId(int customerId) {
    this.customerId = customerId;
  }

  public int getEmployeeId() {
    return employeeId;
  }

  public void setEmployeeId(int employeeId) {
    this.employeeId = employeeId;
  }

  public int getVariantId() {
    return variantId;
  }

  public void setVariantId(int variantId) {
    this.variantId = variantId;
  }

  public int getVariantStock() {
    return variantStock;
  }

  public void setVariantStock(int variantStock) {
    this.variantStock = variantStock;
  }

  public int getChatEmployeeId() {
    return chatEmployeeId;
  }

  public void setChatEmployeeId(int chatEmployeeId) {
    this.chatEmployeeId = chatEmployeeId;
  }

  public int getCustomerReadCount() {
    return customerReadCount;
  }

  public void setCustomerReadCount(int customerReadCount) {
    this.customerReadCount = customerReadCount;
  }

  public int getEmployeeReadCount() {
    return employeeReadCount;
  }

  public void setEmployeeReadCount(int employeeReadCount) {
    this.employeeReadCount = employeeReadCount;
  }

  public int getChatOwner() {
    return chatOwner;
  }

  public void setChatOwner(int chatOwner) {
    this.chatOwner = chatOwner;
  }

  public int getUnread() {
    return unread;
  }

  public void setUnread(int unread) {
    this.unread = unread;
  }

  public BigDecimal getSalePrice() {
    return salePrice;
  }

  public void setSalePrice(BigDecimal salePrice) {
    this.salePrice = salePrice;
  }

  public BigDecimal getRequestedDeposit() {
    return requestedDeposit;
  }

  public void setRequestedDeposit(BigDecimal requestedDeposit) {
    this.requestedDeposit = requestedDeposit;
  }

  public BigDecimal getDepositAmount() {
    return depositAmount;
  }

  public void setDepositAmount(BigDecimal depositAmount) {
    this.depositAmount = depositAmount;
  }

  public BigDecimal getFinalAmount() {
    return finalAmount;
  }

  public void setFinalAmount(BigDecimal finalAmount) {
    this.finalAmount = finalAmount;
  }

  public BigDecimal getBalance() {
    return balance;
  }

  public void setBalance(BigDecimal balance) {
    this.balance = balance;
  }

  public BigDecimal getExpectedDeposit() {
    return expectedDeposit;
  }

  public void setExpectedDeposit(BigDecimal expectedDeposit) {
    this.expectedDeposit = expectedDeposit;
  }

  public Timestamp getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(Timestamp createdAt) {
    this.createdAt = createdAt;
  }

  public Timestamp getTermsAcceptedAt() {
    return termsAcceptedAt;
  }

  public void setTermsAcceptedAt(Timestamp termsAcceptedAt) {
    this.termsAcceptedAt = termsAcceptedAt;
  }

  public Timestamp getInvoiceConfirmedAt() {
    return invoiceConfirmedAt;
  }

  public void setInvoiceConfirmedAt(Timestamp invoiceConfirmedAt) {
    this.invoiceConfirmedAt = invoiceConfirmedAt;
  }

  public Timestamp getTransferNotifiedAt() {
    return transferNotifiedAt;
  }

  public void setTransferNotifiedAt(Timestamp transferNotifiedAt) {
    this.transferNotifiedAt = transferNotifiedAt;
  }

  public Timestamp getDepositAt() {
    return depositAt;
  }

  public void setDepositAt(Timestamp depositAt) {
    this.depositAt = depositAt;
  }

  public Timestamp getFinalAt() {
    return finalAt;
  }

  public void setFinalAt(Timestamp finalAt) {
    this.finalAt = finalAt;
  }

  public String getDeliveryStatus() {
    return deliveryStatus;
  }

  public void setDeliveryStatus(String deliveryStatus) {
    this.deliveryStatus = deliveryStatus;
  }

  public String getPaymentMode() {
    return paymentMode;
  }

  public void setPaymentMode(String paymentMode) {
    this.paymentMode = paymentMode;
  }

  public String getRequestedChannel() {
    return requestedChannel;
  }

  public void setRequestedChannel(String requestedChannel) {
    this.requestedChannel = requestedChannel;
  }

  public String getBookingKey() {
    return bookingKey;
  }

  public void setBookingKey(String bookingKey) {
    this.bookingKey = bookingKey;
  }

  public String getBuyerCccd() {
    return buyerCccd;
  }

  public void setBuyerCccd(String buyerCccd) {
    this.buyerCccd = buyerCccd;
  }

  public String getBuyerName() {
    return buyerName;
  }

  public void setBuyerName(String buyerName) {
    this.buyerName = buyerName;
  }

  public String getBuyerPhone() {
    return buyerPhone;
  }

  public void setBuyerPhone(String buyerPhone) {
    this.buyerPhone = buyerPhone;
  }

  public String getBuyerAddress() {
    return buyerAddress;
  }

  public void setBuyerAddress(String buyerAddress) {
    this.buyerAddress = buyerAddress;
  }

  public String getSellerName() {
    return sellerName;
  }

  public void setSellerName(String sellerName) {
    this.sellerName = sellerName;
  }

  public String getVehicleLabel() {
    return vehicleLabel;
  }

  public void setVehicleLabel(String vehicleLabel) {
    this.vehicleLabel = vehicleLabel;
  }

  public String getColorLabel() {
    return colorLabel;
  }

  public void setColorLabel(String colorLabel) {
    this.colorLabel = colorLabel;
  }

  public String getCategoryLabel() {
    return categoryLabel;
  }

  public void setCategoryLabel(String categoryLabel) {
    this.categoryLabel = categoryLabel;
  }

  public String getCancelReason() {
    return cancelReason;
  }

  public void setCancelReason(String cancelReason) {
    this.cancelReason = cancelReason;
  }

  public String getConversation() {
    return conversation;
  }

  public void setConversation(String conversation) {
    this.conversation = conversation;
  }

  public String getHistory() {
    return history;
  }

  public void setHistory(String history) {
    this.history = history;
  }

  public String getTermsVersion() {
    return termsVersion;
  }

  public void setTermsVersion(String termsVersion) {
    this.termsVersion = termsVersion;
  }

  public String getInvoiceConfirmedBy() {
    return invoiceConfirmedBy;
  }

  public void setInvoiceConfirmedBy(String invoiceConfirmedBy) {
    this.invoiceConfirmedBy = invoiceConfirmedBy;
  }

  public String getCustomerName() {
    return customerName;
  }

  public void setCustomerName(String customerName) {
    this.customerName = customerName;
  }

  public String getPhone() {
    return phone;
  }

  public void setPhone(String phone) {
    this.phone = phone;
  }

  public String getCccd() {
    return cccd;
  }

  public void setCccd(String cccd) {
    this.cccd = cccd;
  }

  public String getEmployeeName() {
    return employeeName;
  }

  public void setEmployeeName(String employeeName) {
    this.employeeName = employeeName;
  }

  public String getVehicle() {
    return vehicle;
  }

  public void setVehicle(String vehicle) {
    this.vehicle = vehicle;
  }

  public String getBrand() {
    return brand;
  }

  public void setBrand(String brand) {
    this.brand = brand;
  }

  public String getCategory() {
    return category;
  }

  public void setCategory(String category) {
    this.category = category;
  }

  public String getColor() {
    return color;
  }

  public void setColor(String color) {
    this.color = color;
  }

  public String getDepositChannel() {
    return depositChannel;
  }

  public void setDepositChannel(String depositChannel) {
    this.depositChannel = depositChannel;
  }

  public String getFinalChannel() {
    return finalChannel;
  }

  public void setFinalChannel(String finalChannel) {
    this.finalChannel = finalChannel;
  }

  public String getDepositConfirmer() {
    return depositConfirmer;
  }

  public void setDepositConfirmer(String depositConfirmer) {
    this.depositConfirmer = depositConfirmer;
  }

  public String getFinalConfirmer() {
    return finalConfirmer;
  }

  public void setFinalConfirmer(String finalConfirmer) {
    this.finalConfirmer = finalConfirmer;
  }

  public String getDateLine() {
    return dateLine;
  }

  public void setDateLine(String dateLine) {
    this.dateLine = dateLine;
  }

  public String getStatusLabel() {
    return statusLabel;
  }

  public void setStatusLabel(String statusLabel) {
    this.statusLabel = statusLabel;
  }

  public String getChatName() {
    return chatName;
  }

  public void setChatName(String chatName) {
    this.chatName = chatName;
  }

  public String getInvoiceEmployee() {
    return invoiceEmployee;
  }

  public void setInvoiceEmployee(String invoiceEmployee) {
    this.invoiceEmployee = invoiceEmployee;
  }

  public String getLastMessage() {
    return lastMessage;
  }

  public void setLastMessage(String lastMessage) {
    this.lastMessage = lastMessage;
  }
}
