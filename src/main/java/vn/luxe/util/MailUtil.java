// Phụ trách: Hoàng Gia Khiêm.
package vn.luxe.util;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.io.IOException;
import java.util.Properties;

/** Gửi email bằng cấu hình máy chủ, không nhận cấu hình SMTP từ form người dùng. */
public final class MailUtil {
  private static final Properties config = new Properties();

  static {
    try (java.io.InputStream in = MailUtil.class.getResourceAsStream("/mail.properties")) {
      if (in != null) config.load(in);
    } catch (IOException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  private static String setting(String key, String env, String fallback) {
    return System.getenv().getOrDefault(env, config.getProperty(key, fallback)).strip();
  }

  public static boolean configured() {
    return !setting("smtp.host", "LUXE_SMTP_HOST", "").isEmpty()
        && !setting("smtp.from", "LUXE_SMTP_FROM", "").isEmpty()
        && (setting("smtp.user", "LUXE_SMTP_USER", "").isEmpty()
            || !setting("smtp.password", "LUXE_SMTP_PASSWORD", "").isEmpty());
  }

  public static void sendPin(String email, String pin) throws MessagingException {
    send(
        email,
        "Mã PIN đặt lại mật khẩu LuxeMotor",
        "Bạn đã yêu cầu đặt lại mật khẩu LuxeMotor.\n\nMã PIN: "
            + pin
            + "\n\n"
            + "Mã có hiệu lực trong 10 phút và chỉ dùng một lần. Nhập PIN trên website để tự đặt"
            + " mật khẩu mới.\n"
            + "Không chia sẻ mã này. Nếu bạn không yêu cầu, hãy bỏ qua email; mật khẩu hiện tại vẫn"
            + " được giữ.");
  }

  public static void sendPassword(String email, String password) throws MessagingException {
    send(
        email,
        "Mật khẩu nhân viên mới LuxeMotor",
        "Bạn đã yêu cầu cấp lại mật khẩu tài khoản nội bộ LuxeMotor.\n\nMật khẩu mới: "
            + password
            + "\n\nĐăng nhập bằng email của bạn và mật khẩu mới này. Mật khẩu cũ đã được thay thế."
            + "\nKhông chia sẻ email này. Nếu bạn không yêu cầu, hãy liên hệ showroom.");
  }

  private static void send(String email, String subject, String body) throws MessagingException {
    if (!configured()) throw new MessagingException("SMTP chưa được cấu hình.");
    Properties props = new Properties();
    props.setProperty("mail.smtp.host", setting("smtp.host", "LUXE_SMTP_HOST", ""));
    props.setProperty("mail.smtp.port", setting("smtp.port", "LUXE_SMTP_PORT", "587"));
    props.setProperty(
        "mail.smtp.starttls.enable", setting("smtp.starttls", "LUXE_SMTP_STARTTLS", "true"));
    props.setProperty(
        "mail.smtp.starttls.required", setting("smtp.starttls", "LUXE_SMTP_STARTTLS", "true"));
    props.setProperty("mail.smtp.ssl.enable", setting("smtp.ssl", "LUXE_SMTP_SSL", "false"));
    props.setProperty("mail.smtp.ssl.checkserveridentity", "true");
    props.setProperty("mail.smtp.connectiontimeout", "6000");
    props.setProperty("mail.smtp.timeout", "6000");
    props.setProperty("mail.smtp.writetimeout", "6000");
    String user = setting("smtp.user", "LUXE_SMTP_USER", "");
    props.setProperty("mail.smtp.auth", Boolean.toString(!user.isEmpty()));
    MimeMessage message = new MimeMessage(Session.getInstance(props));
    message.setFrom(new InternetAddress(setting("smtp.from", "LUXE_SMTP_FROM", ""), true));
    message.setRecipient(Message.RecipientType.TO, new InternetAddress(email, true));
    message.setSubject(subject, "UTF-8");
    message.setText(body, "UTF-8");
    if (user.isEmpty()) Transport.send(message);
    else Transport.send(message, user, setting("smtp.password", "LUXE_SMTP_PASSWORD", ""));
  }
}
