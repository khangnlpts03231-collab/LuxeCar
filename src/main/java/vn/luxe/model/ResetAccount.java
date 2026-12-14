// Phụ trách: Trần Ngọc Diễm Huyền.
package vn.luxe.model;

import java.sql.Timestamp;

/** Dữ liệu có tên thuộc tính rõ ràng để DAO gán và JSP hiển thị. */
public class ResetAccount {
  private int id;
  private int resetAttempts;
  private byte[] resetDigest;
  private Timestamp resetUntil;
  private Timestamp resetSentAt;
  private String table;

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public int getResetAttempts() {
    return resetAttempts;
  }

  public void setResetAttempts(int resetAttempts) {
    this.resetAttempts = resetAttempts;
  }

  public byte[] getResetDigest() {
    return resetDigest;
  }

  public void setResetDigest(byte[] resetDigest) {
    this.resetDigest = resetDigest;
  }

  public Timestamp getResetUntil() {
    return resetUntil;
  }

  public void setResetUntil(Timestamp resetUntil) {
    this.resetUntil = resetUntil;
  }

  public Timestamp getResetSentAt() {
    return resetSentAt;
  }

  public void setResetSentAt(Timestamp resetSentAt) {
    this.resetSentAt = resetSentAt;
  }

  public String getTable() {
    return table;
  }

  public void setTable(String table) {
    this.table = table;
  }
}
