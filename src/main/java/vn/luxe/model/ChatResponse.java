// Phụ trách: Nguyễn Lâm Phú Khang.
package vn.luxe.model;

import java.util.List;

/** Dữ liệu gửi cho giao diện nhắn tin bằng JSON. */
public class ChatResponse {
  private List<Message> messages;
  private List<Bill> inbox;
  private ChatState bill;
  private int page;
  private int pages;
  private int total;
  private String error;
  private boolean ok;

  public List<Message> getMessages() {
    return messages;
  }

  public void setMessages(List<Message> messages) {
    this.messages = messages;
  }

  public List<Bill> getInbox() {
    return inbox;
  }

  public void setInbox(List<Bill> inbox) {
    this.inbox = inbox;
  }

  public ChatState getBill() {
    return bill;
  }

  public void setBill(ChatState bill) {
    this.bill = bill;
  }

  public int getPage() {
    return page;
  }

  public void setPage(int page) {
    this.page = page;
  }

  public int getPages() {
    return pages;
  }

  public void setPages(int pages) {
    this.pages = pages;
  }

  public int getTotal() {
    return total;
  }

  public void setTotal(int total) {
    this.total = total;
  }

  public String getError() {
    return error;
  }

  public void setError(String error) {
    this.error = error;
  }

  public boolean isOk() {
    return ok;
  }

  public void setOk(boolean ok) {
    this.ok = ok;
  }

  public ChatResponse() {}

  public ChatResponse(String error) {
    this.error = error;
  }

  public ChatResponse(boolean ok) {
    this.ok = ok;
  }
}
