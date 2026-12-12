// Phụ trách: Nguyễn Thành Đạt.
package vn.luxe.util;

import jakarta.servlet.ServletContext;
import java.math.BigDecimal;
import java.util.*;
import vn.luxe.model.Bill;

/** Chỉ tạo thông tin chuyển khoản, không kết nối ngân hàng hoặc xác nhận tự động. */
public final class PaymentUtil {
  public static BigDecimal due(Bill b) {
    if (b.getDeliveryStatus().equals("cancelled") || b.getFinalAt() != null) return BigDecimal.ZERO;
    return b.getPaymentMode().equals("deposit") && b.getDepositAt() == null
        ? b.getExpectedDeposit()
        : b.getBalance();
  }

  public static String note(Bill b) {
    return "LM"
        + b.getId()
        + (b.getPaymentMode().equals("deposit") && b.getDepositAt() == null ? " COC" : " TATTOAN");
  }

  private static String field(String tag, String value) {
    return tag + String.format("%02d", value.length()) + value;
  }

  public static String payload(ServletContext context, Bill b) {
    String bin = context.getInitParameter("bankBin"),
        account = context.getInitParameter("bankAccount");
    if (bin == null
        || !bin.matches("[0-9]{6}")
        || account == null
        || !account.matches("[0-9]{6,25}"))
      throw new IllegalArgumentException("Chưa cấu hình tài khoản nhận chuyển khoản.");
    BigDecimal amount = due(b);
    if (amount.signum() <= 0)
      throw new IllegalArgumentException("Hóa đơn không có khoản tiền đang chờ thu.");
    String transfer =
        field("00", "A000000727")
            + field("01", field("00", bin) + field("01", account))
            + field("02", "QRIBFTTA");
    String data =
        field("00", "01")
            + field("01", "12")
            + field("38", transfer)
            + field("53", "704")
            + field("54", amount.setScale(0).toPlainString())
            + field("58", "VN")
            + field("62", field("08", note(b)))
            + "6304";
    int crc = 0xffff;
    for (byte value : data.getBytes(java.nio.charset.StandardCharsets.UTF_8)) {
      crc ^= (value & 255) << 8;
      for (int i = 0; i < 8; i++) crc = (crc & 0x8000) != 0 ? (crc << 1) ^ 0x1021 : crc << 1;
      crc &= 0xffff;
    }
    return data + String.format("%04X", crc);
  }
}
