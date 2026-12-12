// Phụ trách: Nguyễn Lâm Phú Khang.
package vn.luxe.model;


/** Dữ liệu gửi cho giao diện nhắn tin bằng JSON. */
public class ChatState {
  private int id;
  private int chatOwner;
  private boolean canConfirm;
  private boolean canReply;
  private String status;
  private String chatName;
  private String customerName;
  private String invoiceEmployee;

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public int getChatOwner() {
    return chatOwner;
  }

  public void setChatOwner(int chatOwner) {
    this.chatOwner = chatOwner;
  }

  public boolean isCanConfirm() {
    return canConfirm;
  }

  public void setCanConfirm(boolean canConfirm) {
    this.canConfirm = canConfirm;
  }

  public boolean isCanReply() {
    return canReply;
  }

  public void setCanReply(boolean canReply) {
    this.canReply = canReply;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public String getChatName() {
    return chatName;
  }

  public void setChatName(String chatName) {
    this.chatName = chatName;
  }

  public String getCustomerName() {
    return customerName;
  }

  public void setCustomerName(String customerName) {
    this.customerName = customerName;
  }

  public String getInvoiceEmployee() {
    return invoiceEmployee;
  }

  public void setInvoiceEmployee(String invoiceEmployee) {
    this.invoiceEmployee = invoiceEmployee;
  }
}
