# LuxeMotor — Lab 6 trên nền ASM 1 và Lab 5

## Lab 6 — cập nhật 03/12/2026

Giữ giao diện hiện có, database **LuxeMotorASM** và 9 bảng. Tham khảo cách code trong 8 slide JAV102; phần Lab 6 theo slide 6. JDK 21, Tomcat 11, Servlet/JSP/JSTL và JDBC; không chuyển sang JPA.

**Cần chạy lại toàn bộ `sql/LuxeMotorASM.sql` trong SSMS trước khi chạy bản này** để tạo/cập nhật hai Stored Procedure. Script hỗ trợ cài mới và nâng cấp, không xóa dữ liệu cũ. Giữ `db.properties`, `mail.properties`, Client ID Google và cấu hình ngân hàng đã điền trên máy nhóm.

- **Bài 1:** `/manager/bills` hiển thị tất cả hóa đơn, tìm/lọc, phân trang 10 dòng; chi tiết có xe, số lượng (1 xe/hóa đơn), đơn giá, tổng tiền, nhân viên, ngày tạo và trạng thái. `BillServlet` → `BillDAO.searchTotals/search/find/requestCancel` → JSP. Nhân viên vẫn dùng `/employee/bills` và chỉ xem đơn phụ trách.
- **Hủy hóa đơn:** chưa thu tiền thì hủy, trả tồn một lần; đã thu tiền thì lập hồ sơ hoàn, duyệt, khách đồng ý và chốt hoàn trước khi chuyển hủy. Chỉ quản lý được khởi tạo hủy đơn đã tất toán. Tiền hoàn = cọc + tất toán − bồi thường; giữ khoản thu gốc và lịch sử. Xe đã giao phải được nhận/kiểm tra; không cộng vào tồn bán nếu chưa đủ điều kiện bán lại.
- **Bài 2:** `BestSellingVehicle` → `StatisticDAO.getTop5BestSellingVehicles` gọi `{CALL dbo.sp_top_5_best_selling_vehicles(?, ?)}`. SQL có SELECT TOP 5, FROM/JOIN, WHERE, GROUP BY và ORDER BY. Gộp các màu cùng mẫu, đếm số hóa đơn vì mỗi đơn mua 1 xe.
- **Bài 3:** `Revenue` → `StatisticDAO.getRevenueByDay` gọi `{CALL dbo.sp_revenue_by_day(?, ?)}`. SQL COUNT số đơn, SUM giá bán trên hóa đơn, nhóm theo CAST(created_at AS DATE); JSP có bảng và biểu đồ cột theo ngày, lọc từ/đến ngày. `StatisticServlet` nhận GET `/manager/reports`, gọi DAO, đặt request attribute và forward JSP.
- **Bài 4:** giảng viên chưa giao thêm; không tự đặt yêu cầu hoặc tự nhận hoàn thành phần này.

**Quy tắc thống kê bán xe:** đơn hoàn tất = `b.delivery_status='delivered'` và `p.final_at IS NOT NULL` (đã bàn giao và tất toán). Lọc theo **ngày lập hóa đơn**, tương ứng ví dụ trong slide; ngày cuối được lấy hết bằng `< DATEADD(DAY,1,@to_date)`. Đơn đã hủy, chưa giao hoặc mới thu cọc không tính. Doanh thu dùng giá chốt `b.sale_price`, không lấy giá hiện tại của xe. Báo cáo là trạng thái hiện tại của các đơn lập trong kỳ; hủy đơn thì doanh thu/top 5 cập nhật theo trạng thái mới.

Hai procedure nhận ngày NULL để có thể thống kê không giới hạn khi gọi DAO/SQL trực tiếp. Trang web mặc định đầu năm đến hôm nay, có các nút tháng này/30 ngày/năm nay và chọn khoảng ngày tối đa 24 tháng. Không có dữ liệu thì bảng rỗng, tổng 0, biểu đồ hiện thông báo.

**Cách chỉ code khi thầy hỏi:** `StatisticDAO.java` là chỗ Java thực hiện lệnh gọi procedure; câu SELECT thật nằm ở cuối `sql/LuxeMotorASM.sql`. Vòng `while (rs.next())` đọc từng dòng, setter gán vào Entity; `StatisticServlet` chuyển List sang `reports.jsp`. BigDecimal dùng cho giá xe lớn và cộng tiền chính xác. PreparedStatement/CallableStatement truyền giá trị qua dấu `?`, không nối ngày người dùng vào SQL.

Phần dòng tiền `ReportDAO` vẫn giữ riêng: thực thu = tiền cọc + tất toán theo ngày nhận; sau hoàn = thực thu − đã hoàn. Đây không phải lợi nhuận và không thay doanh thu hóa đơn hoàn tất của Bài 3. Hai biểu đồ cột thu/hoàn và tròn trạng thái trước đây vẫn còn.

Word nộp Lab 6: `Tai_lieu/Lab6_LuxeMotor.docx`, giữ mẫu trang đầu Lab 5 và thay số Lab. Ảnh trong báo cáo chụp ứng dụng chạy thật bằng dữ liệu kiểm thử riêng, không thêm các hóa đơn kiểm thử vào SQL giao cho nhóm.

Đã biên dịch 64 file Java và đóng gói WAR để chạy trên Tomcat 11. Kiểm tra Lab 6: **68 kiểm tra DAO/SQL + 52 kiểm tra HTTP/trình duyệt đạt**. Đã chạy SQL cài mới và chạy lại nâng cấp; kiểm tra top 5, thứ tự khi bằng số xe, gộp màu, doanh thu theo ngày, đủ ngày cuối, dữ liệu rỗng, phân quyền, phân trang 10, hủy/hoàn tiền và xuất PDF/Word. Ảnh Word dùng dữ liệu kiểm thử riêng. Gmail, Google OAuth và giao dịch ngân hàng thật không nằm trong lần kiểm tra này.

---

## Các chức năng và hướng dẫn đã có từ Lab 5


Bản cập nhật **01/12/2026**. Giữ tên database **LuxeMotorASM**, JDK 21, Tomcat 11 và JDBC. Phần quản lý viết theo cấu trúc tham khảo PolyCoffee: entity → DAO, Servlet có các hàm thao tác riêng, JSP danh sách/form sử dụng JSTL và EL.

## Cách đọc code theo PolyCoffee

- Dữ liệu hóa đơn nằm trong `src/main/java/vn/luxe/model/Bill.java`; DAO trả `Bill` hoặc `List<Bill>`, không trả Map. Các model Customer, VehicleVariant, Refund, Receipt và ReportTotals cũng có thuộc tính/getter/setter rõ ràng.
- `BillDAO.find()` ghép `SELECT ... FROM ... JOIN ... WHERE b.id=?` với điều kiện quyền tài khoản. `findBySql()` gọi `statement.executeQuery()`, vòng `while (rs.next())` gọi `mapBill()` để gán từng cột vào Bill. JSP đọc bằng `${bill.salePrice}`.
- `ReportDAO.sumDeposits()` có `SELECT SUM(deposit_amount) ... WHERE deposit_at>=? AND deposit_at<?`; `sumFinalPayments()` có truy vấn tương tự cho tiền tất toán. `totals()` cộng hai kết quả thành `collected`. Không có dòng thỏa WHERE thì kiểm tra null trong Java và trả 0. Biến ngày kết thúc cộng một ngày để lấy hết ngày cuối.
- `PasswordService.sendEmployeePassword()` tìm nhân viên → `randomPassword()` tạo 12 ký tự → `UserDAO.resetEmployeePassword()` UPDATE với WHERE id → `MailUtil.sendPassword()` gửi thư. Thành công commit; lỗi rollback. PIN khách hàng vẫn là luồng riêng.
- DAO dùng Connection, PreparedStatement, ResultSet; các bước transaction viết trực tiếp bằng try/catch, commit/rollback. Không dùng var, record, stream hoặc JdbcUtil.rows; không dùng COALESCE trong mã Java.
- Tiền xe dùng BigDecimal vì giá có thể vượt giới hạn int; cộng/trừ bằng add/subtract để giữ chính xác số tiền.

## Sửa giá và kiểm tra ngay

Giá nằm trong `vehicle_variants.sale_price`, mỗi màu có thể có giá riêng. Trang chủ / danh sách hiển thị **giá thấp nhất của các màu đang bán**, kèm tên màu; ảnh và đường dẫn mở đúng màu đó. Trang chi tiết mặc định cũng chọn cùng màu. Mỗi lần mở trang đều đọc lại database.

Muốn đổi giá toàn bộ mẫu: Xe và kho hàng → Chỉnh sửa mẫu → Thông tin chung → chọn **Áp dụng giá mới cho tất cả phiên bản màu**, nhập giá và Lưu thay đổi. Muốn đổi riêng một màu: tab Phiên bản & kho → mở màu đó → sửa Giá bán → Lưu phiên bản. Giá đã chốt trên hóa đơn cũ được giữ nguyên.

Nếu đã chạy bản SQL Lab 5 trước đó thì cập nhật lần này chỉ cần thay code, Maven Update Project, Clean/Publish Tomcat và tải lại trang. Khi thay bản cũ, giữ file db.properties/mail.properties/web.xml đã cấu hình riêng trên máy của nhóm; đặc biệt giữ smtp.password đã điền. SQL, tên database, chín bảng và cấu hình DB/Google/SMTP của bản gốc không thay đổi.

## Chạy trong Eclipse

1. Sao lưu database đang dùng. Mở SSMS, chạy **toàn bộ** `sql/LuxeMotorASM.sql`. Đây là file SQL duy nhất, hỗ trợ cài mới và nâng cấp; không cần xóa database.
2. Eclipse → Import → Existing Maven Projects → chọn thư mục LuxeMotor có pom.xml. Chọn JDK 21 và Tomcat 11.
3. Kiểm tra `src/main/resources/db.properties`: tên database LuxeMotorASM, user sa và mật khẩu trống theo cấu hình nhóm. Sửa host/cổng nếu máy dùng cấu hình khác. Biến môi trường LUXE_DB_URL/USER/PASSWORD được ưu tiên hơn file.
4. Maven → Update Project; Project → Clean; Clean/Publish Tomcat. Đăng xuất rồi đăng nhập lại sau nâng cấp.
5. Mở `http://localhost:8080/LuxeMotor/home`. Nếu context path khác, xem Servers → Tomcat → Modules → Path.

Ảnh tải lên nằm trong thư mục **LuxeMotor-media** của người dùng chạy Tomcat; biến LUXE_MEDIA_DIR cho phép đổi nơi lưu. Giữ thư mục này khi cập nhật code. Ảnh có sẵn của showroom nằm trong src/main/webapp/assets.

Có thể tự đóng gói bằng `mvn clean package` khi máy đã cài Maven/JDK 21; WAR được tạo trong target. Gói gửi lần này là mã nguồn để nhóm mở và sửa trong Eclipse.

## Tài khoản mẫu

| Vai trò | Email | Mật khẩu dữ liệu mẫu |
|---|---|---|
| Quản lý | quanly@luxemotor.test | LuxeDemo26 |
| Nhân viên | nv1@luxemotor.test đến nv5@luxemotor.test | LuxeDemo26 |
| Khách hàng | kh1@luxemotor.test đến kh5@luxemotor.test | LuxeDemo26 |

Đây là dữ liệu thực hành. Mật khẩu và cách lưu được giữ theo bài hiện tại. Tài khoản thật đã đổi mật khẩu không bị đổi về mật khẩu mẫu khi chạy lại SQL.

## Bản cập nhật giao diện và nghiệp vụ Lab 5

**Bài 1 là tìm kiếm và phân trang hóa đơn bán xe.** Không đặt mục Tra cứu xe riêng trong menu quản lý; lọc xe thuộc Xe và kho hàng. Trang chủ có ô tìm xe công khai và nút về trang quản lý/nhân viên ở góc phải khi đã đăng nhập nội bộ.

- **Hóa đơn / thanh toán:** tìm mã LM, tên/email/SĐT/CCCD khách hoặc xe, lọc trạng thái, ngày lập, người phụ trách; 10 hóa đơn/trang. Thanh toán thêm nhóm chưa thu, đã cọc, tất toán và khách báo chuyển khoản, cùng hình thức khách chọn. Phạm vi truy cập lấy từ session; đổi URL không mở rộng quyền nhân viên/khách.
- **Hội thoại:** quản lý xem toàn bộ và biết khách đang trao đổi với ai. Mặc định chỉ xem; trước khi nhắn phải xác nhận đổi người trả lời. Chuyển người chat không đổi người phụ trách hóa đơn. Server chặn gửi khi chưa được giao trả lời; lịch sử ghi tên người gửi và thông báo chuyển giao. Quản lý quan sát không đánh dấu đã đọc hộ nhân viên.
- **Biên tập xe:** bốn tab thông tin, ảnh, thông số/trang bị, phiên bản/kho; nút lưu cố định, xem trước ảnh và các nút thao tác rõ ràng. Upload, giá, màu, số tồn vẫn kiểm tra ở Servlet.
- **Khách hàng:** bộ lọc tên/email/SĐT/CCCD, phân trang 10, mở nhanh lịch sử hóa đơn; giữ quyền chỉ xem.
- **Thống kê:** chọn khoảng ngày; 8 chỉ số, biểu đồ cột thu–hoàn theo tháng, biểu đồ tròn trạng thái, top 5 mẫu xe và bảng nhân viên. Biểu đồ SVG chạy cục bộ, không phụ thuộc CDN. Thực thu theo ngày thu, hoàn theo ngày chốt hoàn; giá trị đơn theo ngày lập. Không gọi thực thu là lợi nhuận.

Chạy lại toàn bộ file SQL để thêm bills.chat_employee_id và FK tới employees; giữ tên DB LuxeMotorASM, 9 bảng, nhân viên phụ trách và số tồn. NULL nghĩa là người trả lời mặc định trùng nhân viên phụ trách hóa đơn.

## Phần quản lý đã hoàn thiện

- **Nhân viên:** danh sách và form riêng; thêm/sửa, khóa/mở; tìm theo họ tên/email/trạng thái và phân trang 10 người. Mật khẩu trống khi sửa nghĩa là giữ mật khẩu hiện có. Không xóa nhân viên đã gắn hóa đơn; không sửa/khóa dòng quản lý bằng chức năng này. Nhân viên bị khóa mất quyền ở yêu cầu tiếp theo dù đang đăng nhập.
- **Xe:** danh sách có tìm kiếm, lọc hãng/danh mục/trạng thái và phân trang 10 mẫu. Quản lý sửa tên, mô tả, tiêu đề, giới thiệu, thông số kỹ thuật, trang bị, link nguồn, ảnh khoang lái và ảnh chi tiết. Trang khách đọc dữ liệu đã lưu.
- **Phiên bản màu:** thêm/sửa tên màu, mã màu, đời xe, giá, hai ảnh PNG tách nền; nhập tồn và giá nhập ban đầu. Có chức năng nhập kho để cộng số lượng, không ghi đè tồn trong form sửa màu. Không chọn ảnh mới thì giữ ảnh cũ; khi thay ảnh cần đủ hai góc.
- **Xóa/ẩn:** xe hoặc màu đã có hóa đơn chuyển sang ngừng bán để giữ lịch sử. Mẫu/phiên bản chưa có hóa đơn có thể xóa. Trang khách và checkout chặn xe đã ẩn.
- **Hãng và danh mục:** thêm/sửa/xóa khi chưa sử dụng; đã liên kết xe thì ẩn. Quản lý xử lý hóa đơn/thanh toán trên toàn bộ phạm vi; chat cần xác nhận chuyển người trả lời trước khi gửi.

Lưu mẫu xe mới trước, rồi thêm phiên bản màu ngay trong trang chỉnh sửa. Mẫu chưa có màu đang bán chưa xuất hiện trong bộ sưu tập. Ảnh chi tiết dùng JPG/PNG; ảnh màu dùng cặp PNG có nền trong suốt; mỗi ảnh tối đa 5 MB và 4000 × 4000 px.

## Quên mật khẩu tự gửi mail

Trên `/forgot`, chọn đúng loại tài khoản và nhập email đã đăng ký:

- **Nhân viên / quản lý:** random mật khẩu mới 12 ký tự → cập nhật `employees.password` → gửi mật khẩu đó qua email. Đúng Bài 3 Lab 5: dùng mật khẩu mới để đăng nhập. Không cần quản lý chọn nhân viên và không nhập PIN.
- **Khách hàng:** nhận PIN 6 số → xác minh tại `/verify-pin` → tự nhập và xác nhận mật khẩu mới tại `/reset`. Gửi PIN chưa làm đổi mật khẩu; tài khoản chỉ dùng Google tiếp tục đăng nhập Google.

Gmail gửi đã điền sẵn **showroomcskh1@gmail.com**. Tự điền **mật khẩu ứng dụng 16 ký tự** tại `src/main/resources/mail.properties`, dòng `smtp.password=`. Host smtp.gmail.com, port 587, STARTTLS=true.

Hai luồng giới hạn gửi lại sau 60 giây. PIN khách có hạn 10 phút, sai tối đa 5 lần, dùng một lần; quyền đặt mật khẩu có hạn 5 phút và gắn với session. Mật khẩu nhân viên chỉ được commit nếu SMTP gửi thành công; lỗi gửi thư rollback và giữ mật khẩu cũ. Email không tồn tại, sai loại tài khoản hoặc nhân viên bị khóa không được đổi mật khẩu/gửi thư.

Biến môi trường LUXE_SMTP_HOST/PORT/FROM/USER/PASSWORD/STARTTLS/SSL ưu tiên hơn file. Cần restart/Clean Publish Tomcat sau khi cập nhật cấu hình. Bản ZIP để trống app password; đã thử bằng SMTP cục bộ, chưa gửi Gmail thật.

## Các luồng ASM 1 được giữ

Trang chủ hiện trực tiếp ba xe mỗi danh mục. Trang chi tiết có ảnh lớn đổi màu/góc, thông số và trang bị riêng của mẫu. Một hóa đơn mua một xe; thông tin người mua tự điền từ hồ sơ và được sửa trước khi lưu. CCCD chỉ nhập khi lập hóa đơn, không bắt buộc khi đăng ký.

Khách chọn cọc 50–70% hoặc trả thẳng. Nhân viên xác nhận hóa đơn, thu tiền qua hai bước xác nhận và cập nhật bàn giao. QR điền sẵn thông tin chuyển khoản; nhân viên đối chiếu khoản tiền thực nhận. Tự xác nhận ngân hàng vẫn thuộc phạm vi phát triển sau.

Nhắn tin theo hóa đơn tự làm mới; hóa đơn có bản in, PDF và Word. Hủy/hoàn cọc giữ quy trình nhân viên tiếp nhận, quản lý duyệt, khách xác nhận và nhân viên chốt hoàn tiền. Xe chỉ được cộng tồn lại khi đủ điều kiện bán.

## Tài khoản, ERD và JSTL

Chỉ có hai bảng tài khoản: customers và employees. employees.role phân biệt manager/employee; ràng buộc SQL giữ đúng một quản lý hoạt động. Tổng cộng **9 bảng**; refunds.manager_id tham chiếu employees.id. Dữ liệu nhân viên và hóa đơn được giữ khi nâng cấp từ ASM 1.

Lab 5 có vehicles.active để ẩn mẫu, reset_attempts/reset_sent_at cho khôi phục mật khẩu, và bills.chat_employee_id cho người trả lời hội thoại. ERD Level 1, Level 2 và file drawio trong **Tai_lieu_cap_nhat** đã cập nhật theo schema chạy thật. Database Diagram để nhóm chụp trực tiếp từ SSMS, một hình đầy đủ bảng.

Mọi JSP dùng pageEncoding=UTF-8. tags.jspf khai báo Jakarta JSTL và locale vi_VN; web.xml áp dụng include-prelude và cấm Java scriptlet. JSP hiển thị bằng c:if/c:choose/c:forEach/c:out và fmt:formatNumber. Phân quyền vẫn do AuthFilter/DAO kiểm tra trên máy chủ.

## Google và cấu hình khác

Giữ nguyên Google Client ID và thông tin QR trong bản nhóm đã gửi. Client ID có thể đặt trong tham số googleClientId ở web.xml hoặc LUXE_GOOGLE_CLIENT_ID. Authorized JavaScript origins phải khớp origin chạy thật, ví dụ http://localhost:8080, không kèm tên dự án. GoogleServlet tiếp tục xác minh token; form hoàn thiện Google không bắt nhập mật khẩu.

Không ghi đè DB/ngân hàng/Google của nhóm bằng cấu hình kiểm thử. Showroom đọc contactPhone/contactAddress/contactHours trong web.xml.

## Tài liệu

Báo cáo và phân công nằm trong Tai_lieu/Lab5_LuxeMotor.docx. Nguồn ảnh được giữ trong NGUON_ANH.md.

Bản 01/12 đã kiểm tra biên dịch 60 file Java, 46 kiểm tra DAO trên SQL Server và 86 kiểm tra HTTP/JSP/mail/trình duyệt: giá mới trên trang chủ/danh sách/chi tiết/checkout; giữ giá hóa đơn cũ; phân quyền; thu/hoàn tiền; chuyển người trả lời; xuất PDF/Word; mật khẩu random và PIN qua SMTP cục bộ; biểu đồ cột/tròn và giao diện 390px; không có lỗi JavaScript. Chưa thử Gmail, Google OAuth hoặc chuyển tiền thật.
