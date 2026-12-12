// Phụ trách: Nguyễn Lâm Phú Khang.
package vn.luxe.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/** Dữ liệu có tên thuộc tính rõ ràng để DAO gán và JSP hiển thị. */
public class Refund {
  private int id;
  private int paymentBillId;
  private int managerId;
  private BigDecimal compensation = BigDecimal.ZERO;
  private BigDecimal refundAmount = BigDecimal.ZERO;
  private BigDecimal depositAmount = BigDecimal.ZERO;
  private BigDecimal receivedAmount = BigDecimal.ZERO;
  private boolean returned;
  private boolean returnToStock;
  private Timestamp receivedAt;
  private Timestamp approvedAt;
  private Timestamp customerAcceptedAt;
  private Timestamp settledAt;
  private String reason;
  private String status;
  private String conditionNote;
  private String proofFile;
  private String disputeNote;
  private String customerName;
  private String vehicle;
  private String statusLabel;

  public BigDecimal getReceivedAmount() { return receivedAmount; }
  public void setReceivedAmount(BigDecimal receivedAmount) { this.receivedAmount = receivedAmount; }

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public int getPaymentBillId() {
    return paymentBillId;
  }

  public void setPaymentBillId(int paymentBillId) {
    this.paymentBillId = paymentBillId;
  }

  public int getManagerId() {
    return managerId;
  }

  public void setManagerId(int managerId) {
    this.managerId = managerId;
  }

  public BigDecimal getCompensation() {
    return compensation;
  }

  public void setCompensation(BigDecimal compensation) {
    this.compensation = compensation;
  }

  public BigDecimal getRefundAmount() {
    return refundAmount;
  }

  public void setRefundAmount(BigDecimal refundAmount) {
    this.refundAmount = refundAmount;
  }

  public BigDecimal getDepositAmount() {
    return depositAmount;
  }

  public void setDepositAmount(BigDecimal depositAmount) {
    this.depositAmount = depositAmount;
  }

  public boolean isReturned() {
    return returned;
  }

  public void setReturned(boolean returned) {
    this.returned = returned;
  }

  public boolean isReturnToStock() {
    return returnToStock;
  }

  public void setReturnToStock(boolean returnToStock) {
    this.returnToStock = returnToStock;
  }

  public Timestamp getReceivedAt() {
    return receivedAt;
  }

  public void setReceivedAt(Timestamp receivedAt) {
    this.receivedAt = receivedAt;
  }

  public Timestamp getApprovedAt() {
    return approvedAt;
  }

  public void setApprovedAt(Timestamp approvedAt) {
    this.approvedAt = approvedAt;
  }

  public Timestamp getCustomerAcceptedAt() {
    return customerAcceptedAt;
  }

  public void setCustomerAcceptedAt(Timestamp customerAcceptedAt) {
    this.customerAcceptedAt = customerAcceptedAt;
  }

  public Timestamp getSettledAt() {
    return settledAt;
  }

  public void setSettledAt(Timestamp settledAt) {
    this.settledAt = settledAt;
  }

  public String getReason() {
    return reason;
  }

  public void setReason(String reason) {
    this.reason = reason;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public String getConditionNote() {
    return conditionNote;
  }

  public void setConditionNote(String conditionNote) {
    this.conditionNote = conditionNote;
  }

  public String getProofFile() {
    return proofFile;
  }

  public void setProofFile(String proofFile) {
    this.proofFile = proofFile;
  }

  public String getDisputeNote() {
    return disputeNote;
  }

  public void setDisputeNote(String disputeNote) {
    this.disputeNote = disputeNote;
  }

  public String getCustomerName() {
    return customerName;
  }

  public void setCustomerName(String customerName) {
    this.customerName = customerName;
  }

  public String getVehicle() {
    return vehicle;
  }

  public void setVehicle(String vehicle) {
    this.vehicle = vehicle;
  }

  public String getStatusLabel() {
    return statusLabel;
  }

  public void setStatusLabel(String statusLabel) {
    this.statusLabel = statusLabel;
  }
}
