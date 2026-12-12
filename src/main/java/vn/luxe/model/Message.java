// Phụ trách: Nguyễn Lâm Phú Khang.
package vn.luxe.model;

import com.google.gson.annotations.SerializedName;

/** Dữ liệu có tên thuộc tính rõ ràng để DAO gán và JSP hiển thị. */
public class Message {
  private int id;

  @SerializedName("sender_id")
  private int senderId;

  private String sender;

  @SerializedName("sender_name")
  private String senderName;

  private String body;

  @SerializedName("sent_at")
  private String sentAt;

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public int getSenderId() {
    return senderId;
  }

  public void setSenderId(int senderId) {
    this.senderId = senderId;
  }

  public String getSender() {
    return sender;
  }

  public void setSender(String sender) {
    this.sender = sender;
  }

  public String getSenderName() {
    return senderName;
  }

  public void setSenderName(String senderName) {
    this.senderName = senderName;
  }

  public String getBody() {
    return body;
  }

  public void setBody(String body) {
    this.body = body;
  }

  public String getSentAt() {
    return sentAt;
  }

  public void setSentAt(String sentAt) {
    this.sentAt = sentAt;
  }
}
