// Phụ trách: Nguyễn Thành Đạt.
package vn.luxe.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.nio.file.*;
import java.util.UUID;
import javax.imageio.ImageIO;

@WebServlet("/media/*")
public class MediaServlet extends HttpServlet {
  static final Path directory =
      Path.of(
          System.getenv()
              .getOrDefault(
                  "LUXE_MEDIA_DIR", System.getProperty("user.home") + "/LuxeMotor-media"));

  static String upload(Part front, Part back) throws IOException {
    String key = UUID.randomUUID().toString();
    Files.createDirectories(directory);
    try {
      store(front, key + "-1.png");
      store(back, key + "-2.png");
    } catch (IOException | RuntimeException e) {
      Files.deleteIfExists(directory.resolve(key + "-1.png"));
      Files.deleteIfExists(directory.resolve(key + "-2.png"));
      throw e;
    }
    return "media/" + key;
  }

  static void discard(String key) throws IOException {
    if (key == null) return;
    if (key.matches("media/[a-f0-9-]{36}[.]png")) {
      Files.deleteIfExists(directory.resolve(key.substring("media/".length())));
      return;
    }
    if (!key.matches("media/[a-f0-9-]{36}")) return;
    String name = key.substring("media/".length());
    Files.deleteIfExists(directory.resolve(name + "-1.png"));
    Files.deleteIfExists(directory.resolve(name + "-2.png"));
  }

  // Ảnh nội thất/chi tiết có thể có nền, khác hai ảnh xe PNG đã tách nền.
  static String uploadPhoto(Part part) throws IOException {
    if (part == null || part.getSize() == 0 || part.getSize() > 5_000_000)
      throw new IllegalArgumentException("Ảnh chi tiết cần là PNG hoặc JPG dưới 5 MB.");
    try (javax.imageio.stream.ImageInputStream in =
        ImageIO.createImageInputStream(part.getInputStream())) {
      java.util.Iterator<javax.imageio.ImageReader> readers = ImageIO.getImageReaders(in);
      if (!readers.hasNext()) throw new IllegalArgumentException("Ảnh không đọc được.");
      javax.imageio.ImageReader reader = readers.next();
      try {
        reader.setInput(in);
        String format = reader.getFormatName();
        if ((!format.equalsIgnoreCase("png") && !format.equalsIgnoreCase("jpeg"))
            || reader.getWidth(0) > 4000
            || reader.getHeight(0) > 4000)
          throw new IllegalArgumentException("Dùng PNG hoặc JPG tối đa 4000 × 4000.");
        java.awt.image.BufferedImage image = reader.read(0);
        Files.createDirectories(directory);
        String key = "media/" + UUID.randomUUID() + ".png";
        Path file = directory.resolve(key.substring("media/".length()));
        try {
          ImageIO.write(image, "png", file.toFile());
        } catch (IOException e) {
          Files.deleteIfExists(file);
          throw e;
        }
        return key;
      } finally {
        reader.dispose();
      }
    }
  }

  private static void store(Part part, String filename) throws IOException {
    if (part == null || part.getSize() == 0 || part.getSize() > 5_000_000)
      throw new IllegalArgumentException("Mỗi góc cần một PNG dưới 5 MB.");
    try (javax.imageio.stream.ImageInputStream in =
        ImageIO.createImageInputStream(part.getInputStream())) {
      java.util.Iterator<javax.imageio.ImageReader> readers = ImageIO.getImageReaders(in);
      if (!readers.hasNext()) throw new IllegalArgumentException("Ảnh không đọc được.");
      javax.imageio.ImageReader reader = readers.next();
      try {
        reader.setInput(in);
        if (!reader.getFormatName().equalsIgnoreCase("png")
            || reader.getWidth(0) > 4000
            || reader.getHeight(0) > 4000)
          throw new IllegalArgumentException("Dùng PNG trong suốt tối đa 4000 × 4000.");
        java.awt.image.BufferedImage img = reader.read(0);
        boolean clear = false;
        for (int y = 0; y < img.getHeight() && !clear; y += 4)
          for (int x = 0; x < img.getWidth() && !clear; x += 4)
            clear = (img.getRGB(x, y) >>> 24) == 0;
        if (!clear) throw new IllegalArgumentException("Ảnh cần có nền trong suốt.");
        ImageIO.write(img, "png", directory.resolve(filename).toFile());
      } finally {
        reader.dispose();
      }
    }
  }

  static String storeProof(Part part) throws IOException {
    if (part.getSize() > 5000000) throw new IllegalArgumentException("Ảnh tình trạng tối đa 5 MB.");
    try (javax.imageio.stream.ImageInputStream in =
        ImageIO.createImageInputStream(part.getInputStream())) {
      java.util.Iterator<javax.imageio.ImageReader> readers = ImageIO.getImageReaders(in);
      if (!readers.hasNext()) throw new IllegalArgumentException("Ảnh tình trạng không đọc được.");
      javax.imageio.ImageReader reader = readers.next();
      try {
        reader.setInput(in);
        if (reader.getWidth(0) > 4000 || reader.getHeight(0) > 4000)
          throw new IllegalArgumentException("Ảnh tối đa 4000 × 4000.");
        Path folder = directory.resolve("returns");
        Files.createDirectories(folder);
        String name = UUID.randomUUID() + ".png";
        ImageIO.write(reader.read(0), "png", folder.resolve(name).toFile());
        return name;
      } finally {
        reader.dispose();
      }
    }
  }

  @Override
  protected void doGet(HttpServletRequest r, HttpServletResponse s) throws IOException {
    String path = r.getPathInfo();
    if (path == null || !path.matches("/[a-f0-9-]{36}(-[12])?[.]png")) {
      s.sendError(404);
      return;
    }
    Path file = directory.resolve(path.substring(1));
    if (!Files.isRegularFile(file)) {
      s.sendError(404);
      return;
    }
    s.setContentType("image/png");
    Files.copy(file, s.getOutputStream());
  }
}
