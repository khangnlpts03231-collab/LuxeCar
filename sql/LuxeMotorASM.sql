-- Phụ trách: Nguyễn Thành Đạt.
USE master;
GO
IF DB_ID(N'LuxeMotorASM') IS NULL EXEC(N'CREATE DATABASE LuxeMotorASM');
GO
USE LuxeMotorASM;
GO
SET XACT_ABORT ON;
-- Phần 1: nâng cấp bản ASM cũ. Không xóa khách, hóa đơn hoặc số tồn đã lưu.
IF OBJECT_ID(N'dbo.bills',N'U') IS NOT NULL AND COL_LENGTH('dbo.bills','buyer_cccd') IS NULL
BEGIN
    BEGIN TRY
    BEGIN TRANSACTION;
    IF EXISTS (SELECT 1 FROM dbo.bills b JOIN dbo.customers c ON c.id=b.customer_id
               WHERE c.cccd IS NULL OR LEN(c.cccd)<>12 OR c.cccd LIKE '%[^0-9]%')
        THROW 51003, N'Hoa don cu chua co CCCD hop le. Can bo sung so that truoc khi nang cap.', 1;
    ALTER TABLE dbo.bills ADD buyer_cccd CHAR(12) NULL;
    EXEC(N'UPDATE b SET buyer_cccd=c.cccd FROM dbo.bills b JOIN dbo.customers c ON c.id=b.customer_id');
    EXEC(N'ALTER TABLE dbo.bills ALTER COLUMN buyer_cccd CHAR(12) NOT NULL');
    EXEC(N'ALTER TABLE dbo.bills ADD CHECK (LEN(buyer_cccd)=12 AND buyer_cccd NOT LIKE ''%[^0-9]%'')');
-- Nhận diện ảnh mẫu cũ, không xóa xe có hóa đơn.
UPDATE vehicle_variants SET active=0 WHERE image_key IN (
    N'assets/cars/lex-gx-luxury-moon-roof_msm_moved/1',
    N'assets/cars/lex-gx-luxury-moon-roof_msm_moved/2',
    N'assets/cars/lex-gx-luxury-moon-roof_msm_moved/3',
    N'assets/cars/lex-es-500e-luxury/1',
    N'assets/cars/lex-es-500e-luxury/2',
    N'assets/cars/lex-es-500e-luxury/3',
    N'assets/cars/lex-es-350h-premium/1',
    N'assets/cars/lex-es-350h-premium/2',
    N'assets/cars/lex-es-350h-premium/3',
    N'assets/cars/sg-lc-500h/1',
    N'assets/cars/sg-lc-500h/2',
    N'assets/cars/sg-lc-500h/3',
    N'assets/cars/sz-gsx-r1000rs/1',
    N'assets/cars/sz-gsx-r1000rs/2',
    N'assets/cars/sz-gsx-r1000/1',
    N'assets/cars/sz-gsx-r1000/2',
    N'assets/cars/sz-gsx-8t/1',
    N'assets/cars/sz-gsx-8t/2');
IF NOT EXISTS (SELECT 1 FROM categories WHERE name=N'Siêu xe')
    INSERT INTO categories(name,description,display_order) VALUES(N'Siêu xe',N'Siêu xe và xe thể thao hiệu suất cao.',1);
IF NOT EXISTS (SELECT 1 FROM brands WHERE name=N'Ferrari')
    INSERT INTO brands(name,country) VALUES (N'Ferrari',N'Ý');
IF NOT EXISTS (SELECT 1 FROM vehicles v JOIN brands b ON b.id=v.brand_id WHERE b.name=N'Ferrari' AND v.name=N'Roma')
    INSERT INTO vehicles(brand_id,category_id,name,specification)
    SELECT b.id,c.id,N'Roma',N'Coupé hai cửa với nắp ca-pô dài và lưới tản nhiệt đồng màu thân xe.' FROM brands b CROSS JOIN categories c WHERE b.name=N'Ferrari' AND c.name=N'Siêu xe';
INSERT INTO vehicle_variants(vehicle_id,color,color_hex,model_year,sale_price,stock_quantity,image_key)
SELECT v.id,N'Đỏ Rosso','#a72322',2023,15200000000,3,'assets/cars/roma/1' FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Ferrari' AND v.name=N'Roma' AND NOT EXISTS (
    SELECT 1 FROM vehicle_variants x WHERE x.vehicle_id=v.id AND x.color=N'Đỏ Rosso' AND x.model_year=2023);
INSERT INTO vehicle_variants(vehicle_id,color,color_hex,model_year,sale_price,stock_quantity,image_key)
SELECT v.id,N'Bạc','#bfc3c8',2023,15200000000,3,'assets/cars/roma/2' FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Ferrari' AND v.name=N'Roma' AND NOT EXISTS (
    SELECT 1 FROM vehicle_variants x WHERE x.vehicle_id=v.id AND x.color=N'Bạc' AND x.model_year=2023);
IF NOT EXISTS (SELECT 1 FROM brands WHERE name=N'Jaguar')
    INSERT INTO brands(name,country) VALUES (N'Jaguar',N'Anh');
IF NOT EXISTS (SELECT 1 FROM vehicles v JOIN brands b ON b.id=v.brand_id WHERE b.name=N'Jaguar' AND v.name=N'F-TYPE R')
    INSERT INTO vehicles(brand_id,category_id,name,specification)
    SELECT b.id,c.id,N'F-TYPE R',N'Coupé hai chỗ với đường mui thấp và bốn đầu ống xả.' FROM brands b CROSS JOIN categories c WHERE b.name=N'Jaguar' AND c.name=N'Siêu xe';
INSERT INTO vehicle_variants(vehicle_id,color,color_hex,model_year,sale_price,stock_quantity,image_key)
SELECT v.id,N'Xanh đua','#153e32',2023,8900000000,3,'assets/cars/ftype/1' FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Jaguar' AND v.name=N'F-TYPE R' AND NOT EXISTS (
    SELECT 1 FROM vehicle_variants x WHERE x.vehicle_id=v.id AND x.color=N'Xanh đua' AND x.model_year=2023);
INSERT INTO vehicle_variants(vehicle_id,color,color_hex,model_year,sale_price,stock_quantity,image_key)
SELECT v.id,N'Bạc','#b6bcc0',2023,8900000000,3,'assets/cars/ftype/2' FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Jaguar' AND v.name=N'F-TYPE R' AND NOT EXISTS (
    SELECT 1 FROM vehicle_variants x WHERE x.vehicle_id=v.id AND x.color=N'Bạc' AND x.model_year=2023);
IF NOT EXISTS (SELECT 1 FROM brands WHERE name=N'Porsche')
    INSERT INTO brands(name,country) VALUES (N'Porsche',N'Đức');
IF NOT EXISTS (SELECT 1 FROM vehicles v JOIN brands b ON b.id=v.brand_id WHERE b.name=N'Porsche' AND v.name=N'911 GT3')
    INSERT INTO vehicles(brand_id,category_id,name,specification)
    SELECT b.id,c.id,N'911 GT3',N'Coupé thể thao mang dáng 911 cùng cánh gió cố định phía sau.' FROM brands b CROSS JOIN categories c WHERE b.name=N'Porsche' AND c.name=N'Siêu xe';
INSERT INTO vehicle_variants(vehicle_id,color,color_hex,model_year,sale_price,stock_quantity,image_key)
SELECT v.id,N'Vàng','#e7af20',2024,13500000000,3,'assets/cars/gt3/1' FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Porsche' AND v.name=N'911 GT3' AND NOT EXISTS (
    SELECT 1 FROM vehicle_variants x WHERE x.vehicle_id=v.id AND x.color=N'Vàng' AND x.model_year=2024);
INSERT INTO vehicle_variants(vehicle_id,color,color_hex,model_year,sale_price,stock_quantity,image_key)
SELECT v.id,N'Xám than','#53565b',2024,13500000000,3,'assets/cars/gt3/2' FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Porsche' AND v.name=N'911 GT3' AND NOT EXISTS (
    SELECT 1 FROM vehicle_variants x WHERE x.vehicle_id=v.id AND x.color=N'Xám than' AND x.model_year=2024);
    COMMIT;
    END TRY
    BEGIN CATCH
        IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
        THROW;
    END CATCH
END;
GO
-- Nâng cấp các tài khoản cũ: CCCD chỉ còn là dữ liệu lưu trước đây.
-- Số dùng cho giao dịch mới luôn nằm ở bills.buyer_cccd.
IF OBJECT_ID(N'dbo.customers', N'U') IS NOT NULL
BEGIN
    BEGIN TRY
        BEGIN TRANSACTION;
        DECLARE @dropCccdUnique NVARCHAR(MAX) = N'';
        SELECT @dropCccdUnique = @dropCccdUnique
            + N'ALTER TABLE dbo.customers DROP CONSTRAINT ' + QUOTENAME(k.name) + N';'
        FROM sys.key_constraints k
        JOIN sys.index_columns ic ON ic.object_id = k.parent_object_id AND ic.index_id = k.unique_index_id
        JOIN sys.columns col ON col.object_id = ic.object_id AND col.column_id = ic.column_id
        WHERE k.parent_object_id = OBJECT_ID(N'dbo.customers')
          AND k.type = 'UQ' AND col.name = N'cccd';
        IF LEN(@dropCccdUnique) > 0 EXEC sp_executesql @dropCccdUnique;
        IF EXISTS (SELECT 1 FROM sys.columns
                   WHERE object_id = OBJECT_ID(N'dbo.customers') AND name = N'cccd' AND is_nullable = 0)
            ALTER TABLE dbo.customers ALTER COLUMN cccd CHAR(12) NULL;
        COMMIT TRANSACTION;
    END TRY
    BEGIN CATCH
        IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
        THROW;
    END CATCH
END;
GO
-- Database đã khởi tạo: giữ nguyên dữ liệu và lựa chọn hiển thị của quản lý.
IF OBJECT_ID(N'dbo.employees',N'U') IS NOT NULL RETURN;

BEGIN TRY
    BEGIN TRANSACTION;

CREATE TABLE employees (
    id INT IDENTITY PRIMARY KEY, email VARCHAR(120) NOT NULL UNIQUE, password NVARCHAR(72) NOT NULL,
    full_name NVARCHAR(100) NOT NULL, phone VARCHAR(15) NOT NULL, active BIT NOT NULL DEFAULT 1,
    role VARCHAR(8) NOT NULL CONSTRAINT DF_employees_role DEFAULT 'employee', reset_digest BINARY(32), reset_until DATETIME2
);
CREATE TABLE customers (
    id INT IDENTITY PRIMARY KEY, email VARCHAR(120) NOT NULL UNIQUE, password NVARCHAR(72) NOT NULL,
    full_name NVARCHAR(100) NOT NULL, phone VARCHAR(15) NOT NULL,
    cccd CHAR(12) NULL CHECK (cccd IS NULL OR (LEN(cccd)=12 AND cccd NOT LIKE '%[^0-9]%')),
    address NVARCHAR(255) NOT NULL,
    reset_digest BINARY(32), reset_until DATETIME2
);
CREATE TABLE brands (
    id INT IDENTITY PRIMARY KEY, name NVARCHAR(100) NOT NULL UNIQUE, country NVARCHAR(80),
    description NVARCHAR(255), active BIT NOT NULL DEFAULT 1
);
CREATE TABLE categories (
    id INT IDENTITY PRIMARY KEY, name NVARCHAR(100) NOT NULL UNIQUE, description NVARCHAR(255),
    display_order INT NOT NULL DEFAULT 0 CHECK(display_order>=0), active BIT NOT NULL DEFAULT 1
);
CREATE TABLE vehicles (
    id INT IDENTITY PRIMARY KEY, brand_id INT NOT NULL REFERENCES brands(id), category_id INT NOT NULL REFERENCES categories(id),
    name NVARCHAR(150) NOT NULL, specification NVARCHAR(1500) NOT NULL, UNIQUE(brand_id,name)
);
CREATE TABLE vehicle_variants (
    id INT IDENTITY PRIMARY KEY, vehicle_id INT NOT NULL REFERENCES vehicles(id),
    color NVARCHAR(50) NOT NULL, model_year SMALLINT NOT NULL, sale_price DECIMAL(19,2) NOT NULL CHECK(sale_price>0),
    active BIT NOT NULL DEFAULT 1, stock_quantity INT NOT NULL DEFAULT 0 CHECK(stock_quantity>=0),
    color_hex CHAR(7) NOT NULL, image_key VARCHAR(140) NOT NULL,
    last_import_price DECIMAL(19,2) CHECK(last_import_price>0), UNIQUE(vehicle_id,color,model_year)
);
CREATE TABLE bills (
    id INT IDENTITY PRIMARY KEY, customer_id INT NOT NULL REFERENCES customers(id),
    employee_id INT NOT NULL REFERENCES employees(id), variant_id INT NOT NULL REFERENCES vehicle_variants(id),
    sale_price DECIMAL(19,2) NOT NULL CHECK(sale_price>0), created_at DATETIME2 NOT NULL DEFAULT CURRENT_TIMESTAMP,
    delivery_status VARCHAR(12) NOT NULL DEFAULT 'pending' CHECK(delivery_status IN ('pending','delivered','cancelled')),
    payment_mode VARCHAR(10) NOT NULL CHECK(payment_mode IN ('deposit','full')),
    requested_channel VARCHAR(5) NOT NULL CHECK(requested_channel IN ('cash','qr')),
    buyer_cccd CHAR(12) NOT NULL CHECK (buyer_cccd NOT LIKE '%[^0-9]%' AND LEN(buyer_cccd)=12),
    booking_key VARCHAR(36) NOT NULL UNIQUE, cancel_reason NVARCHAR(255),
    conversation NVARCHAR(MAX) NOT NULL DEFAULT N'[]' CHECK(ISJSON(conversation)=1)
);
CREATE TABLE payments (
    bill_id INT NOT NULL PRIMARY KEY REFERENCES bills(id),
    deposit_amount DECIMAL(19,2) NOT NULL DEFAULT 0 CHECK(deposit_amount>=0), deposit_at DATETIME2,
    final_amount DECIMAL(19,2) NOT NULL DEFAULT 0 CHECK(final_amount>=0), final_at DATETIME2,
    deposit_channel VARCHAR(5) CHECK(deposit_channel IN ('cash','qr')), final_channel VARCHAR(5) CHECK(final_channel IN ('cash','qr')),
    CHECK((deposit_at IS NULL AND deposit_amount=0 AND deposit_channel IS NULL) OR (deposit_at IS NOT NULL AND deposit_amount>0 AND deposit_channel IS NOT NULL)),
    CHECK((final_at IS NULL AND final_amount=0 AND final_channel IS NULL) OR (final_at IS NOT NULL AND final_amount>0 AND final_channel IS NOT NULL))
);
CREATE TABLE refunds (
    id INT IDENTITY PRIMARY KEY, payment_bill_id INT NOT NULL REFERENCES payments(bill_id),
    manager_id INT NOT NULL REFERENCES employees(id), compensation DECIMAL(19,2) NOT NULL DEFAULT 0 CHECK(compensation>=0),
    refund_amount DECIMAL(19,2) NOT NULL DEFAULT 0 CHECK(refund_amount>=0), reason NVARCHAR(255) NOT NULL,
    status VARCHAR(15) NOT NULL CHECK(status IN ('requested','review','approved','rejected','settled')),
    condition_note NVARCHAR(255), returned BIT NOT NULL DEFAULT 0
);
CREATE INDEX IX_bills_employee ON bills(employee_id);
CREATE INDEX IX_refunds_bill ON refunds(payment_bill_id,status);

EXEC(N'CREATE TRIGGER dbo.bill_creates_payment ON dbo.bills AFTER INSERT AS
BEGIN
    SET NOCOUNT ON;
    INSERT INTO dbo.payments(bill_id) SELECT id FROM inserted;
END');
EXEC(N'CREATE TRIGGER dbo.keep_bill_payment ON dbo.payments AFTER DELETE AS
BEGIN
    IF EXISTS(SELECT 1 FROM deleted d JOIN dbo.bills b ON b.id=d.bill_id)
        THROW 51002, ''Hoa don phai co ho so thanh toan.'', 1;
END');


EXEC(N'INSERT INTO employees(email,password,full_name,phone,active,role) VALUES
    (N''nv1@luxemotor.test'', N''LuxeDemo26'', N''Lý Minh Thư'', N''0901000001'', 1, ''employee''),
    (N''nv2@luxemotor.test'', N''LuxeDemo26'', N''Phạm Gia Bảo'', N''0901000002'', 1, ''employee''),
    (N''nv3@luxemotor.test'', N''LuxeDemo26'', N''Ngô Thu Hà'', N''0901000003'', 1, ''employee''),
    (N''nv4@luxemotor.test'', N''LuxeDemo26'', N''Trần Thanh Sơn'', N''0901000004'', 1, ''employee''),
    (N''nv5@luxemotor.test'', N''LuxeDemo26'', N''Lê Nhật Minh'', N''0901000005'', 1, ''employee''),
    (N''quanly@luxemotor.test'', N''LuxeDemo26'', N''Lê Minh An'', N''0900000001'', 1, ''manager'');');

INSERT INTO customers(email,password,full_name,phone,cccd,address) VALUES
    (N'kh1@luxemotor.test', N'LuxeDemo26', N'Mai Hoài An', N'0902000001', N'000000000001', N'Địa chỉ mẫu 1'),
    (N'kh2@luxemotor.test', N'LuxeDemo26', N'Đỗ Khánh Vy', N'0902000002', N'000000000002', N'Địa chỉ mẫu 2'),
    (N'kh3@luxemotor.test', N'LuxeDemo26', N'Lâm Nhật Nam', N'0902000003', N'000000000003', N'Địa chỉ mẫu 3'),
    (N'kh4@luxemotor.test', N'LuxeDemo26', N'Trần Anh Duy', N'0902000004', N'000000000004', N'Địa chỉ mẫu 4'),
    (N'kh5@luxemotor.test', N'LuxeDemo26', N'Phan Hải Yến', N'0902000005', N'000000000005', N'Địa chỉ mẫu 5');

INSERT INTO brands(name,country,description) VALUES
    (N'Lamborghini', N'Ý', N'Lamborghini'),
    (N'Rolls-Royce', N'Anh', N'Rolls-Royce'),
    (N'McLaren', N'Anh', N'McLaren'),
    (N'Lexus', N'Nhật Bản', N'Lexus'),
    (N'Suzuki', N'Nhật Bản', N'Suzuki');

INSERT INTO categories(name,description,display_order) VALUES
    (N'Siêu xe', N'Siêu xe và xe thể thao hiệu suất cao.', 1),
    (N'Xe sang', N'Sedan, SUV và coupé cao cấp.', 2),
    (N'Mô tô', N'Mô tô thể thao, đường trường và adventure.', 3);

SET IDENTITY_INSERT vehicles ON;

INSERT INTO vehicles(id,brand_id,category_id,name,specification) VALUES
    (101, 1, 1, N'Temerario', N'V8 4.0L tăng áp kép kết hợp ba mô-tơ điện. Hộp số ly hợp kép 8 cấp, dẫn động bốn bánh.'),
    (102, 2, 2, N'Spectre', N'Coupé chạy điện hai cửa, hai mô-tơ và hệ dẫn động bốn bánh.'),
    (106, 3, 1, N'750S', N'Siêu xe hai chỗ sử dụng động cơ V8 tăng áp kép 4.0L và hệ dẫn động cầu sau.'),
    (107, 4, 2, N'NX 350h', N'Phiên bản hybrid thuộc dòng NX của Lexus.'),
    (108, 4, 2, N'GX 550', N'Phiên bản GX 550 thuộc bộ sưu tập xe sang Lexus.'),
    (110, 4, 2, N'LS 500h', N'Phiên bản hybrid thuộc dòng LS của Lexus.'),
    (112, 4, 2, N'ES 350h Luxury', N'Phiên bản hybrid thuộc dòng ES của Lexus.'),
    (114, 4, 2, N'UX 300h', N'Phiên bản hybrid thuộc dòng UX của Lexus.'),
    (115, 4, 2, N'LBX Elegant', N'Phiên bản LBX Elegant thuộc bộ sưu tập xe sang Lexus.'),
    (116, 4, 2, N'IS 300h', N'Phiên bản hybrid thuộc dòng IS của Lexus.'),
    (117, 4, 2, N'LC 500', N'Phiên bản LC 500 thuộc bộ sưu tập xe sang Lexus.'),
    (119, 5, 3, N'GSX-10R', N'Mô tô Suzuki GSX-10R. Thiết kế mô tô đường phố.'),
    (120, 5, 3, N'Hayabusa', N'Mô tô Suzuki Hayabusa. Thuộc dòng mô tô thể thao.'),
    (122, 5, 3, N'GSX-R1000R', N'Mô tô Suzuki GSX-R1000R. Thuộc dòng mô tô thể thao.'),
    (124, 5, 3, N'GSX-8R', N'Mô tô Suzuki GSX-8R. Thuộc dòng mô tô thể thao.'),
    (125, 5, 3, N'GSX-R750', N'Mô tô Suzuki GSX-R750. Thuộc dòng mô tô thể thao.'),
    (126, 5, 3, N'GSX-R600', N'Mô tô Suzuki GSX-R600. Thuộc dòng mô tô thể thao.'),
    (127, 5, 3, N'SV-7S', N'Mô tô Suzuki SV-7S. Thiết kế mô tô đường phố.'),
    (128, 5, 3, N'GSX-8TT', N'Mô tô Suzuki GSX-8TT. Thiết kế mô tô đường phố.'),
    (130, 5, 3, N'GSX-8S', N'Mô tô Suzuki GSX-8S. Thiết kế mô tô đường phố.'),
    (131, 5, 3, N'GSX-S1000GT+', N'Mô tô Suzuki GSX-S1000GT+. Phiên bản đường trường.'),
    (132, 5, 3, N'GSX-S1000', N'Mô tô Suzuki GSX-S1000. Thiết kế mô tô đường phố.'),
    (133, 5, 3, N'V-Strom 800DE', N'Mô tô Suzuki V-Strom 800DE. Dáng adventure, dành cho hành trình đường dài.');

SET IDENTITY_INSERT vehicles OFF;

INSERT INTO vehicle_variants(vehicle_id,color,color_hex,model_year,sale_price,stock_quantity,image_key,last_import_price) VALUES
    (101, N'Vàng', N'#ddae24', 2024, 24000000000, 2, N'assets/cars/temerario/1', 18720000000),
    (101, N'Bạc', N'#a3a7a6', 2024, 24000000000, 3, N'assets/cars/temerario/2', 18720000000),
    (101, N'Xanh lục', N'#37634b', 2024, 24000000000, 4, N'assets/cars/temerario/3', 18720000000),
    (102, N'Xanh bạc', N'#8a9fb3', 2022, 18000000000, 2, N'assets/cars/spectre/1', 14040000000),
    (102, N'Trắng', N'#ebe9e4', 2022, 18000000000, 3, N'assets/cars/spectre/2', 14040000000),
    (102, N'Đồng', N'#927b5d', 2022, 18000000000, 4, N'assets/cars/spectre/3', 14040000000),
    (106, N'Cam', N'#e87014', 2023, 19000000000, 2, N'assets/cars/mclaren/1', 14820000000),
    (106, N'Bạc', N'#a2a3a6', 2023, 19000000000, 3, N'assets/cars/mclaren/2', 14820000000),
    (106, N'Đen', N'#282827', 2023, 19000000000, 4, N'assets/cars/mclaren/3', 14820000000),
    (107, N'Đỏ', N'#DF253C', 2026, 1780000000, 5, N'assets/cars/lex-nx-350h/1', 1352800000),
    (107, N'Đen', N'#000000', 2026, 1780000000, 5, N'assets/cars/lex-nx-350h/2', 1352800000),
    (107, N'Xám', N'#838691', 2026, 1780000000, 5, N'assets/cars/lex-nx-350h/3', 1352800000),
    (108, N'Xanh', N'#0C1F7D', 2026, 1925000000, 2, N'assets/cars/lex-gx-luxury/1', 1463000000),
    (108, N'Đen', N'#222222', 2026, 1925000000, 2, N'assets/cars/lex-gx-luxury/2', 1463000000),
    (108, N'Bạc', N'#C2C3C0', 2026, 1925000000, 2, N'assets/cars/lex-gx-luxury/3', 1463000000),
    (110, N'Trắng', N'#F9FAFE', 2026, 2215000000, 4, N'assets/cars/lex-ls-500h/1', 1683400000),
    (110, N'Bạc', N'#D0D3DC', 2026, 2215000000, 4, N'assets/cars/lex-ls-500h/2', 1683400000),
    (110, N'Bạc Gin-Ei', N'#DADADE', 2026, 2215000000, 4, N'assets/cars/lex-ls-500h/3', 1683400000),
    (112, N'Trắng', N'#F5F6FC', 2026, 2505000000, 2, N'assets/cars/lex-es-350h-luxury/1', 1903800000),
    (112, N'Bạc', N'#C2C3C0', 2026, 2505000000, 2, N'assets/cars/lex-es-350h-luxury/2', 1903800000),
    (112, N'Xám', N'#838691', 2026, 2505000000, 2, N'assets/cars/lex-es-350h-luxury/3', 1903800000),
    (114, N'Đen', N'#000000', 2026, 2795000000, 4, N'assets/cars/sg-ux-300h/1', 2124200000),
    (114, N'Bạc titan', N'#C2C3C0', 2026, 2795000000, 4, N'assets/cars/sg-ux-300h/2', 2124200000),
    (114, N'Đỏ', N'#D82525', 2026, 2795000000, 4, N'assets/cars/sg-ux-300h/3', 2124200000),
    (115, N'Xanh ánh kim', N'#98a3b5', 2026, 2940000000, 5, N'assets/cars/sg-lbx-elegant/1', 2234400000),
    (115, N'Xám crôm', N'#838691', 2026, 2940000000, 5, N'assets/cars/sg-lbx-elegant/3', 2234400000),
    (116, N'Trắng ngọc', N'#F5F6FC', 2026, 3085000000, 2, N'assets/cars/sg-is-300h/1', 2344600000),
    (116, N'Bạc titan', N'#C2C3C0', 2026, 3085000000, 2, N'assets/cars/sg-is-300h/2', 2344600000),
    (116, N'Xám crôm', N'#838691', 2026, 3085000000, 2, N'assets/cars/sg-is-300h/3', 2344600000),
    (117, N'Trắng ngọc', N'#F9FAFE', 2026, 3230000000, 3, N'assets/cars/sg-lc-500/1', 2454800000),
    (117, N'Bạc', N'#DCE0E9', 2026, 3230000000, 3, N'assets/cars/sg-lc-500/2', 2454800000),
    (117, N'Bạc titan', N'#C2C3C0', 2026, 3230000000, 3, N'assets/cars/sg-lc-500/3', 2454800000),
    (119, N'Xanh lam', N'#295ea5', 2027, 239000000, 5, N'assets/cars/sz-gsx-10r/1', 181640000),
    (119, N'Đỏ', N'#a92427', 2027, 239000000, 5, N'assets/cars/sz-gsx-10r/2', 181640000),
    (119, N'Xám', N'#686b69', 2027, 239000000, 5, N'assets/cars/sz-gsx-10r/3', 181640000),
    (120, N'Xanh lam', N'#295ea5', 2027, 263000000, 2, N'assets/cars/sz-hayabusa/1', 199880000),
    (120, N'Đen', N'#272726', 2027, 263000000, 2, N'assets/cars/sz-hayabusa/2', 199880000),
    (122, N'Xanh lam', N'#295ea5', 2027, 311000000, 4, N'assets/cars/sz-gsx-r1000r/1', 236360000),
    (122, N'Đỏ', N'#a92427', 2027, 311000000, 4, N'assets/cars/sz-gsx-r1000r/2', 236360000),
    (124, N'Đen', N'#272726', 2027, 359000000, 2, N'assets/cars/sz-gsx-8r/1', 272840000),
    (124, N'Trắng', N'#eeeae0', 2027, 359000000, 2, N'assets/cars/sz-gsx-8r/2', 272840000),
    (124, N'Cam', N'#d66f28', 2027, 359000000, 2, N'assets/cars/sz-gsx-8r/3', 272840000),
    (125, N'Đen', N'#272726', 2027, 383000000, 3, N'assets/cars/sz-gsx-r750/1', 291080000),
    (125, N'Đỏ', N'#a92427', 2027, 383000000, 3, N'assets/cars/sz-gsx-r750/2', 291080000),
    (126, N'Đỏ', N'#a92427', 2027, 407000000, 4, N'assets/cars/sz-gsx-r600/1', 309320000),
    (126, N'Đen', N'#272726', 2027, 407000000, 4, N'assets/cars/sz-gsx-r600/2', 309320000),
    (127, N'Xanh lam', N'#295ea5', 2027, 431000000, 5, N'assets/cars/sz-sv-7s/1', 327560000),
    (127, N'Bạc', N'#b6b7b1', 2027, 431000000, 5, N'assets/cars/sz-sv-7s/2', 327560000),
    (128, N'Xanh lục', N'#3c7853', 2026, 455000000, 2, N'assets/cars/sz-gsx-8tt/1', 345800000),
    (128, N'Đen', N'#272726', 2026, 455000000, 2, N'assets/cars/sz-gsx-8tt/2', 345800000),
    (130, N'Xanh lam', N'#295ea5', 2027, 503000000, 4, N'assets/cars/sz-gsx-8s/1', 382280000),
    (130, N'Đỏ', N'#a92427', 2027, 503000000, 4, N'assets/cars/sz-gsx-8s/2', 382280000),
    (131, N'Đen', N'#272726', 2027, 527000000, 5, N'assets/cars/sz-gsx-s1000gt-plus/1', 400520000),
    (131, N'Xanh lam', N'#295ea5', 2027, 527000000, 5, N'assets/cars/sz-gsx-s1000gt-plus/2', 400520000),
    (132, N'Đen', N'#272726', 2027, 551000000, 2, N'assets/cars/sz-gsx-s1000/1', 418760000),
    (132, N'Xanh lam', N'#295ea5', 2027, 551000000, 2, N'assets/cars/sz-gsx-s1000/2', 418760000),
    (133, N'Vàng', N'#edb519', 2026, 575000000, 3, N'assets/cars/sz-v-strom-800de/1', 437000000),
    (133, N'Trắng', N'#eeeae0', 2026, 575000000, 3, N'assets/cars/sz-v-strom-800de/2', 437000000);

INSERT INTO bills(customer_id,employee_id,variant_id,sale_price,payment_mode,requested_channel,delivery_status,buyer_cccd,booking_key) VALUES
    (1, 1, 1, 24000000000, N'deposit', N'qr', N'delivered', '000000000001', N'00000000-0000-4000-8000-000000000001');

UPDATE vehicle_variants SET stock_quantity=stock_quantity-1 WHERE id=1;

UPDATE payments SET deposit_amount=4800000000, deposit_at=CURRENT_TIMESTAMP, deposit_channel='qr' WHERE bill_id=1;

INSERT INTO bills(customer_id,employee_id,variant_id,sale_price,payment_mode,requested_channel,delivery_status,buyer_cccd,booking_key) VALUES
    (2, 2, 4, 18000000000, N'full', N'cash', N'delivered', '000000000002', N'00000000-0000-4000-8000-000000000002');

UPDATE vehicle_variants SET stock_quantity=stock_quantity-1 WHERE id=4;

UPDATE payments SET final_amount=18000000000, final_at=CURRENT_TIMESTAMP, final_channel='cash' WHERE bill_id=2;

INSERT INTO bills(customer_id,employee_id,variant_id,sale_price,payment_mode,requested_channel,delivery_status,buyer_cccd,booking_key) VALUES
    (3, 3, 7, 19000000000, N'deposit', N'qr', N'pending', '000000000003', N'00000000-0000-4000-8000-000000000003');

UPDATE vehicle_variants SET stock_quantity=stock_quantity-1 WHERE id=7;
IF NOT EXISTS (SELECT 1 FROM brands WHERE name=N'Ferrari')
    INSERT INTO brands(name,country) VALUES (N'Ferrari',N'Ý');
IF NOT EXISTS (SELECT 1 FROM vehicles v JOIN brands b ON b.id=v.brand_id WHERE b.name=N'Ferrari' AND v.name=N'Roma')
    INSERT INTO vehicles(brand_id,category_id,name,specification)
    SELECT b.id,c.id,N'Roma',N'Coupé hai cửa với nắp ca-pô dài và lưới tản nhiệt đồng màu thân xe.' FROM brands b CROSS JOIN categories c WHERE b.name=N'Ferrari' AND c.name=N'Siêu xe';
INSERT INTO vehicle_variants(vehicle_id,color,color_hex,model_year,sale_price,stock_quantity,image_key)
SELECT v.id,N'Đỏ Rosso','#a72322',2023,15200000000,3,'assets/cars/roma/1' FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Ferrari' AND v.name=N'Roma' AND NOT EXISTS (
    SELECT 1 FROM vehicle_variants x WHERE x.vehicle_id=v.id AND x.color=N'Đỏ Rosso' AND x.model_year=2023);
INSERT INTO vehicle_variants(vehicle_id,color,color_hex,model_year,sale_price,stock_quantity,image_key)
SELECT v.id,N'Bạc','#bfc3c8',2023,15200000000,3,'assets/cars/roma/2' FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Ferrari' AND v.name=N'Roma' AND NOT EXISTS (
    SELECT 1 FROM vehicle_variants x WHERE x.vehicle_id=v.id AND x.color=N'Bạc' AND x.model_year=2023);
IF NOT EXISTS (SELECT 1 FROM brands WHERE name=N'Jaguar')
    INSERT INTO brands(name,country) VALUES (N'Jaguar',N'Anh');
IF NOT EXISTS (SELECT 1 FROM vehicles v JOIN brands b ON b.id=v.brand_id WHERE b.name=N'Jaguar' AND v.name=N'F-TYPE R')
    INSERT INTO vehicles(brand_id,category_id,name,specification)
    SELECT b.id,c.id,N'F-TYPE R',N'Coupé hai chỗ với đường mui thấp và bốn đầu ống xả.' FROM brands b CROSS JOIN categories c WHERE b.name=N'Jaguar' AND c.name=N'Siêu xe';
INSERT INTO vehicle_variants(vehicle_id,color,color_hex,model_year,sale_price,stock_quantity,image_key)
SELECT v.id,N'Xanh đua','#153e32',2023,8900000000,3,'assets/cars/ftype/1' FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Jaguar' AND v.name=N'F-TYPE R' AND NOT EXISTS (
    SELECT 1 FROM vehicle_variants x WHERE x.vehicle_id=v.id AND x.color=N'Xanh đua' AND x.model_year=2023);
INSERT INTO vehicle_variants(vehicle_id,color,color_hex,model_year,sale_price,stock_quantity,image_key)
SELECT v.id,N'Bạc','#b6bcc0',2023,8900000000,3,'assets/cars/ftype/2' FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Jaguar' AND v.name=N'F-TYPE R' AND NOT EXISTS (
    SELECT 1 FROM vehicle_variants x WHERE x.vehicle_id=v.id AND x.color=N'Bạc' AND x.model_year=2023);
IF NOT EXISTS (SELECT 1 FROM brands WHERE name=N'Porsche')
    INSERT INTO brands(name,country) VALUES (N'Porsche',N'Đức');
IF NOT EXISTS (SELECT 1 FROM vehicles v JOIN brands b ON b.id=v.brand_id WHERE b.name=N'Porsche' AND v.name=N'911 GT3')
    INSERT INTO vehicles(brand_id,category_id,name,specification)
    SELECT b.id,c.id,N'911 GT3',N'Coupé thể thao mang dáng 911 cùng cánh gió cố định phía sau.' FROM brands b CROSS JOIN categories c WHERE b.name=N'Porsche' AND c.name=N'Siêu xe';
INSERT INTO vehicle_variants(vehicle_id,color,color_hex,model_year,sale_price,stock_quantity,image_key)
SELECT v.id,N'Vàng','#e7af20',2024,13500000000,3,'assets/cars/gt3/1' FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Porsche' AND v.name=N'911 GT3' AND NOT EXISTS (
    SELECT 1 FROM vehicle_variants x WHERE x.vehicle_id=v.id AND x.color=N'Vàng' AND x.model_year=2024);
INSERT INTO vehicle_variants(vehicle_id,color,color_hex,model_year,sale_price,stock_quantity,image_key)
SELECT v.id,N'Xám than','#53565b',2024,13500000000,3,'assets/cars/gt3/2' FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Porsche' AND v.name=N'911 GT3' AND NOT EXISTS (
    SELECT 1 FROM vehicle_variants x WHERE x.vehicle_id=v.id AND x.color=N'Xám than' AND x.model_year=2024);
    COMMIT;
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK;
    THROW;
END CATCH;
GO

-- ASM 1: giữ thông tin đã chốt, xác nhận hóa đơn và tiến trình hoàn cọc.
IF COL_LENGTH('dbo.customers','google_sub') IS NULL
    ALTER TABLE dbo.customers ADD google_sub VARCHAR(255) NULL;
ALTER TABLE dbo.customers ALTER COLUMN password NVARCHAR(72) NULL;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID('dbo.customers') AND name='UQ_customer_google')
    CREATE UNIQUE INDEX UQ_customer_google ON customers(google_sub) WHERE google_sub IS NOT NULL;
GO
BEGIN TRY
BEGIN TRANSACTION;
IF COL_LENGTH('dbo.bills','buyer_name') IS NULL
    ALTER TABLE bills ADD buyer_name NVARCHAR(100),buyer_phone VARCHAR(15),buyer_address NVARCHAR(255),
        seller_name NVARCHAR(100),vehicle_label NVARCHAR(250),color_label NVARCHAR(50),category_label NVARCHAR(100);
IF COL_LENGTH('dbo.bills','requested_deposit') IS NULL
    ALTER TABLE bills ADD requested_deposit DECIMAL(19,2),terms_version VARCHAR(30),terms_accepted_at DATETIME2,
        invoice_confirmed_at DATETIME2,invoice_confirmed_by NVARCHAR(100),transfer_notified_at DATETIME2,
        customer_read_count INT NOT NULL DEFAULT 0,employee_read_count INT NOT NULL DEFAULT 0,
        history NVARCHAR(MAX) NOT NULL DEFAULT N'[]';
IF COL_LENGTH('dbo.payments','deposit_confirmer') IS NULL
    ALTER TABLE payments ADD deposit_confirmer NVARCHAR(100),final_confirmer NVARCHAR(100);
IF COL_LENGTH('dbo.refunds','return_to_stock') IS NULL
    ALTER TABLE refunds ADD return_to_stock BIT NOT NULL DEFAULT 0,proof_file VARCHAR(50),
        received_at DATETIME2,approved_at DATETIME2,customer_accepted_at DATETIME2,settled_at DATETIME2,
        dispute_note NVARCHAR(255);
DECLARE @dropStage NVARCHAR(MAX)=N'';
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name='CK_bill_stage')
BEGIN
    SELECT @dropStage=@dropStage+N'ALTER TABLE bills DROP CONSTRAINT '+QUOTENAME(name)+N';'
    FROM sys.check_constraints WHERE parent_object_id=OBJECT_ID('bills') AND definition LIKE '%delivery_status%';
    EXEC sp_executesql @dropStage;
    DECLARE @stageDefault SYSNAME;
    SELECT @stageDefault=d.name FROM sys.default_constraints d JOIN sys.columns c ON c.object_id=d.parent_object_id AND c.column_id=d.parent_column_id
    WHERE d.parent_object_id=OBJECT_ID('bills') AND c.name='delivery_status';
    IF @stageDefault IS NOT NULL
    BEGIN
        SET @dropStage=N'ALTER TABLE bills DROP CONSTRAINT '+QUOTENAME(@stageDefault);
        EXEC sp_executesql @dropStage;
    END;
    ALTER TABLE bills ADD CONSTRAINT DF_bill_stage DEFAULT 'processing' FOR delivery_status;
    UPDATE bills SET delivery_status='processing' WHERE delivery_status='pending';
    ALTER TABLE bills ADD CONSTRAINT CK_bill_stage CHECK(delivery_status IN ('processing','delivering','delivered','cancelled'));
END;
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name='CK_refund_stage')
BEGIN
    SET @dropStage=N'';
    SELECT @dropStage=@dropStage+N'ALTER TABLE refunds DROP CONSTRAINT '+QUOTENAME(name)+N';'
    FROM sys.check_constraints WHERE parent_object_id=OBJECT_ID('refunds') AND definition LIKE '%status%';
    EXEC sp_executesql @dropStage;
    ALTER TABLE refunds ADD CONSTRAINT CK_refund_stage CHECK(status IN ('requested','waiting_return','review','customer','approved','rejected','settled'));
END;
COMMIT;
END TRY
BEGIN CATCH
    IF @@TRANCOUNT>0 ROLLBACK;
    THROW;
END CATCH;
GO
-- Chỉ bổ sung bản chụp cho đơn cũ chưa có; không ghi đè khi hồ sơ thay đổi.
UPDATE b SET buyer_name=c.full_name,buyer_phone=c.phone,buyer_address=c.address,
    seller_name=e.full_name,vehicle_label=br.name+N' '+v.name,color_label=x.color,category_label=cat.name
FROM bills b JOIN customers c ON c.id=b.customer_id JOIN employees e ON e.id=b.employee_id
JOIN vehicle_variants x ON x.id=b.variant_id JOIN vehicles v ON v.id=x.vehicle_id
JOIN brands br ON br.id=v.brand_id JOIN categories cat ON cat.id=v.category_id
WHERE b.buyer_name IS NULL;
GO



-- SHOWROOM 24: thông tin xe và ảnh chi tiết
IF COL_LENGTH('dbo.vehicles','headline') IS NULL ALTER TABLE vehicles ADD headline NVARCHAR(160) NULL;
GO
IF COL_LENGTH('dbo.vehicles','story') IS NULL ALTER TABLE vehicles ADD story NVARCHAR(1500) NULL;
GO
IF COL_LENGTH('dbo.vehicles','technical_specs') IS NULL ALTER TABLE vehicles ADD technical_specs NVARCHAR(4000) NULL;
GO
IF COL_LENGTH('dbo.vehicles','equipment') IS NULL ALTER TABLE vehicles ADD equipment NVARCHAR(2000) NULL;
GO
IF COL_LENGTH('dbo.vehicles','cabin_photo') IS NULL ALTER TABLE vehicles ADD cabin_photo VARCHAR(255) NULL;
GO
IF COL_LENGTH('dbo.vehicles','detail_photo') IS NULL ALTER TABLE vehicles ADD detail_photo VARCHAR(255) NULL;
GO
IF COL_LENGTH('dbo.vehicles','source_url') IS NULL ALTER TABLE vehicles ADD source_url NVARCHAR(700) NULL;
GO
UPDATE v SET headline=N'Sức mạnh của một kỷ nguyên mới.',
    story=N'Những đường nét lục giác, thân xe thấp và khoang lái hướng về người điều khiển tạo nên cá tính của Temerario. Hệ truyền động kết hợp V8 tăng áp kép với ba mô-tơ điện mang trải nghiệm siêu xe Lamborghini bước vào thế hệ hybrid.',
    technical_specs=N'Động cơ|V8 4.0L tăng áp kép + 3 mô-tơ điện
Công suất toàn hệ thống|920 CV (677 kW)
Dung tích động cơ xăng|3.995,2 cm³
Mô-men xoắn động cơ xăng|730 Nm
Hộp số|Ly hợp kép 8 cấp
Dẫn động|Bốn bánh
Tăng tốc 0–100 km/h|2,7 giây
Tốc độ tối đa|343 km/h
Chiều dài cơ sở|2.658 mm
Kích thước dài × rộng × cao|4.706 × 1.996 × 1.201 mm (không gương)',
    equipment=N'Hệ truyền động hybrid|V8 và ba mô-tơ điện phối hợp để tạo sức kéo và phản hồi khi tăng tốc.
Khoang lái số|Màn hình và các cụm điều khiển được tổ chức quanh vị trí lái.
Phanh carbon ceramic|Hệ thống CCB Plus sử dụng đĩa carbon ceramic và cùm phanh nhiều piston.',
    cabin_photo=N'assets/details/temerario-1.webp',
    detail_photo=N'assets/details/temerario-2.webp',
    source_url=N'https://www.lamborghini.com/en-en/models/temerario-models/temerario'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Lamborghini' AND v.name=N'Temerario' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Tĩnh lặng, theo cách của Rolls-Royce.',
    story=N'Dáng coupé hai cửa, khoảng không gian rộng và hệ truyền động thuần điện định hình Spectre. Bước vào khoang xe, những bề mặt hoàn thiện thủ công và thiết kế lấy sự thoải mái làm trọng tâm tạo nên một trải nghiệm thư thái.',
    technical_specs=N'Động cơ|Hai mô-tơ điện đồng bộ
Công suất toàn hệ thống|430 kW (584 hp)
Mô-men xoắn toàn hệ thống|900 Nm
Kiểu truyền động|Thuần điện, dẫn động hai cầu
Pin|Lithium-ion 102 kWh
Tăng tốc 0–100 km/h|4,5 giây
Tầm hoạt động công bố|530 km (WLTP)
Sạc nhanh DC 10–80%|Khoảng 34 phút ở 195 kW
Số cửa / số chỗ|2 cửa / 4 chỗ
Chiều dài cơ sở|3.210 mm',
    equipment=N'Không gian Bespoke|Vật liệu, màu sắc và các chi tiết hoàn thiện thể hiện tinh thần cá nhân hóa của Rolls-Royce.
Hệ thống treo Planar|Hệ thống kiểm soát chuyển động thân xe hỗ trợ cảm giác di chuyển êm ái.
Vận hành thuần điện|Hai mô-tơ mang sức kéo lớn với đặc tính vận hành yên tĩnh.',
    cabin_photo=N'assets/details/spectre-1.webp',
    detail_photo=N'assets/details/spectre-2.webp',
    source_url=N'https://newsroom.rolls-roycemotorcars.com/rolls-royce-spectre-the-rolls-royce-that-changes-everything'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Rolls-Royce' AND v.name=N'Spectre' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Chạm gần hơn vào cảm giác lái.',
    story=N'750S đặt người lái vào trung tâm với cấu trúc nhẹ, động cơ đặt giữa và tầm quan sát rộng. Những đường dẫn khí quanh thân xe vừa tạo hình dáng riêng vừa phục vụ khả năng làm mát, trong khi khoang lái tập trung vào các thao tác điều khiển.',
    technical_specs=N'Động cơ|V8 4.0L tăng áp kép, đặt giữa
Công suất cực đại|750 PS
Mô-men xoắn cực đại|800 Nm
Dung tích|3.994 cm³
Hộp số|SSG ly hợp kép 7 cấp
Dẫn động|Cầu sau
Tăng tốc 0–100 km/h|2,8 giây
Tốc độ tối đa|332 km/h
Hệ thống treo|ProActive Chassis Control III',
    equipment=N'Khung carbon|Cấu trúc Monocage II giúp kết hợp độ cứng với mục tiêu giảm khối lượng.
Điều khiển quanh vô-lăng|Cụm hiển thị và các chế độ vận hành nằm gần tầm thao tác của người lái.
Cánh gió chủ động|Cánh gió sau phối hợp chức năng khí động học và hỗ trợ khi phanh.',
    cabin_photo=N'assets/details/mclaren-1.webp',
    detail_photo=N'assets/details/mclaren-2.webp',
    source_url=N'https://www.mclarentampabay.com/static/dealer-18342/Brochures/july_2024/750S_Product_Brochure_2023_EN_GLOBAL.pdf'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'McLaren' AND v.name=N'750S' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Một nhịp sống đậm chất Ý.',
    story=N'Nắp ca-pô dài, những bề mặt liền mạch và dáng coupé 2+ tạo nên vẻ thanh lịch của Roma. Động cơ V8 đặt trước giữa cùng bố cục khoang lái chia hai vùng mang đến một chiếc grand tourer vừa gần gũi với hành trình dài, vừa giàu cá tính.',
    technical_specs=N'Động cơ|V8 90° tăng áp kép
Công suất cực đại|620 CV (456 kW)
Mô-men xoắn cực đại|760 Nm
Dung tích|3.855 cm³
Hộp số|F1 ly hợp kép 8 cấp
Dẫn động|Cầu sau
Tăng tốc 0–100 km/h|3,4 giây
Tốc độ tối đa|Trên 320 km/h
Kích thước dài × rộng × cao|4.656 × 1.974 × 1.301 mm
Chiều dài cơ sở|2.670 mm',
    equipment=N'Khoang lái chia hai vùng|Thiết kế bảng điều khiển tạo không gian riêng cho người lái và hành khách phía trước.
Hộp số F1 DCT|Hộp số ly hợp kép 8 cấp kết nối với động cơ V8 tăng áp.
Thiết kế grand tourer|Đường mui thấp và nắp ca-pô kéo dài tạo tỷ lệ đặc trưng của Roma.',
    cabin_photo=N'assets/details/roma-1.webp',
    detail_photo=N'assets/details/roma-2.webp',
    source_url=N'https://www.ferrari.com/en-EN/auto/ferrari-roma'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Ferrari' AND v.name=N'Roma' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Thanh âm của động cơ V8.',
    story=N'F-TYPE R giữ hình dáng coupé hai chỗ với nắp ca-pô dài và phần đuôi gọn. Động cơ V8 siêu nạp cùng bố cục khoang lái tập trung vào người điều khiển làm nổi bật cá tính thể thao của dòng xe Jaguar này.',
    technical_specs=N'Động cơ|V8 5.0L siêu nạp
Công suất cực đại|575 PS (423 kW)
Mô-men xoắn cực đại|700 Nm
Hộp số|Tự động 8 cấp
Dẫn động|Bốn bánh AWD
Số chỗ|2
Tốc độ tối đa|300 km/h (giới hạn điện tử)',
    equipment=N'Động cơ V8 siêu nạp|Cấu hình P575 đưa đặc tính động cơ V8 lên vị trí trung tâm của trải nghiệm.
Khoang lái thể thao|Ghế và các cụm điều khiển được bố trí quanh người lái.
Ống xả chủ động|Hệ thống ống xả tạo sắc thái âm thanh theo chế độ vận hành.',
    cabin_photo=N'assets/details/ftype-1.webp',
    detail_photo=N'assets/details/ftype-2.webp',
    source_url=N'https://media.jlr.com/archive-jaguar/en-us/news/2023/01/f-type-marks-75-years-jaguar-sports-cars-and-its-final-model-year-update'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Jaguar' AND v.name=N'F-TYPE R' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Tinh thần đường đua, dáng hình 911.',
    story=N'911 GT3 kết hợp đường nét quen thuộc của Porsche với cánh gió sau và các chi tiết phục vụ khí động học. Cấu hình 992.1 sử dụng động cơ boxer hút khí tự nhiên cùng lựa chọn hộp số PDK, tạo nên trải nghiệm đề cao sự kết nối với người lái.',
    technical_specs=N'Động cơ|Boxer 6 xi-lanh 4.0L, hút khí tự nhiên
Công suất cực đại|510 PS (375 kW)
Mô-men xoắn cực đại|470 Nm (GT3 992.1)
Hộp số tham khảo|PDK ly hợp kép 7 cấp; có tùy chọn số sàn 6 cấp
Dẫn động|Cầu sau
Tăng tốc 0–100 km/h|3,4 giây với PDK
Vòng tua tối đa|9.000 vòng/phút
Hệ thống treo trước|Tay đòn kép
Đĩa phanh trước / sau|408 / 380 mm, cấu hình phanh tiêu chuẩn',
    equipment=N'Động cơ hút khí tự nhiên|Động cơ boxer có khả năng vận hành ở vòng tua cao.
Khí động học GT3|Cánh gió sau và các bề mặt dẫn khí định hình cá tính của phiên bản.
Khung gầm thể thao|Hệ thống PASM và cấu hình treo phục vụ phản hồi khi điều khiển.',
    cabin_photo=N'assets/details/gt3-1.webp',
    detail_photo=N'assets/details/gt3-2.webp',
    source_url=N'https://newsroom.porsche.com/dam/jcr%3Afb50dab0-0b3d-4b2d-b4d7-70e42fc381cf/PAG_992_GT3_EN.pdf'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Porsche' AND v.name=N'911 GT3' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Êm ái cho nhịp sống mỗi ngày.',
    story=N'NX 350h mang hệ truyền động hybrid vào một chiếc SUV gọn gàng cho sinh hoạt hằng ngày. Khoang lái và các hỗ trợ an toàn được bố trí để người lái dễ làm quen trước mỗi hành trình.',
    technical_specs=N'Động cơ|Hybrid 2.5L, 4 xi-lanh thẳng hàng (A25A-FXS)
Dung tích|2,487 CC
Công suất động cơ xăng|140 kW (188 HP) / 6,000 vòng/phút
Mô-men xoắn động cơ xăng|239 Nm / 4,300 - 4,500 vòng/phút
Hộp số|CVT
Dẫn động|AWD
Tăng tốc 0–100 km/h|7.7 giây
Dài × rộng × cao|4,660 × 1,865 × 1,670 mm
Chiều dài cơ sở|2,690 mm
Khoang hành lý|520 L
Bình nhiên liệu|55 L',
    equipment=N'Hiển thị trên kính lái|Thông tin vận hành được đưa vào tầm quan sát phía trước người lái.
Kết nối điện thoại|Hệ thống hỗ trợ kết nối điện thoại theo cấu hình công bố của hãng.
Cảnh báo điểm mù|Trang bị hỗ trợ người lái quan sát khi chuyển làn và di chuyển.',
    cabin_photo=N'assets/details/nx-1.webp',
    detail_photo=N'assets/details/nx-2.webp',
    source_url=N'https://www.lexus.com.vn/vn/models/nx/nx-350h.html'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Lexus' AND v.name=N'NX 350h' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Mạnh mẽ trên từng hành trình.',
    story=N'Những đường thân xe vuông vức và không gian SUV rộng rãi tạo nên phong thái của GX 550. Động cơ V6 tăng áp và khoang xe được hoàn thiện theo hướng thoải mái là những điểm đáng khám phá khi xem xe.',
    technical_specs=N'Động cơ|V6 tăng áp kép V35A-FTS
Dung tích|3,445 CC
Công suất động cơ|260 kW (349 HP) / 4,800 - 5,200 vòng/phút
Mô-men xoắn|650 Nm / 2,000 - 3,600 vòng/phút
Hộp số|Tự động
Tăng tốc 0–100 km/h|7 giây
Dài × rộng × cao|4,960 × 1,980 × 1,935 mm
Chiều dài cơ sở|2,850 mm',
    equipment=N'Hiển thị trên kính lái|Thông tin vận hành được đưa vào tầm quan sát phía trước người lái.
Kết nối điện thoại|Hệ thống hỗ trợ kết nối điện thoại theo cấu hình công bố của hãng.
Cảnh báo điểm mù|Trang bị hỗ trợ người lái quan sát khi chuyển làn và di chuyển.',
    cabin_photo=N'assets/details/gx-1.webp',
    detail_photo=N'assets/details/gx-2.webp',
    source_url=N'https://www.lexus.com.vn/vn/models/gx/gx-luxury.html'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Lexus' AND v.name=N'GX 550' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Khoảng lặng giữa nhịp thành phố.',
    story=N'LS 500h là một chiếc sedan cỡ lớn với hệ truyền động hybrid và không gian ưu tiên sự thư thái. Từ khu vực điều khiển đến các bề mặt trong khoang xe, từng chi tiết hướng đến trải nghiệm di chuyển thoải mái.',
    technical_specs=N'Động cơ|Hybrid, động cơ xăng 8GR-FXS
Dung tích|3456 cm³
Công suất động cơ xăng|295 hp/6600 vòng/phút
Mô-men xoắn động cơ xăng|350Nm / 5100 vòng/phút
Hộp số|Multi stage HV - 10 cấp
Dẫn động|Hệ thống dẫn động cầu sau
Tăng tốc 0–100 km/h|5.4 giây (0-100 km/h)
Dài × rộng × cao|5,235 × 1,900 × 1,450 mm
Khoang hành lý|440L
Bình nhiên liệu|82L',
    equipment=N'Hiển thị trên kính lái|Thông tin vận hành được đưa vào tầm quan sát phía trước người lái.
Kết nối điện thoại|Hệ thống hỗ trợ kết nối điện thoại theo cấu hình công bố của hãng.
Cảnh báo điểm mù|Trang bị hỗ trợ người lái quan sát khi chuyển làn và di chuyển.',
    cabin_photo=N'assets/details/ls-1.webp',
    detail_photo=N'assets/details/ls-2.webp',
    source_url=N'https://www.lexus.com.vn/vn/models/ls/ls-500h.html'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Lexus' AND v.name=N'LS 500h' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Rộng mở một chuẩn mực thoải mái.',
    story=N'ES 350h Luxury mang dáng sedan dài, không gian hành khách rộng và hệ truyền động hybrid. Khoang lái số cùng những trang bị hỗ trợ hành trình là các phần nên trải nghiệm trực tiếp khi đến showroom.',
    technical_specs=N'Động cơ|Hybrid 2.5L, 4 xi-lanh thẳng hàng
Dung tích|2,487 CC
Công suất động cơ xăng|139kW / 6,000 vòng/phút
Mô-men xoắn động cơ xăng|237 Nm / 3,600 – 5,000 vòng/phút
Hộp số|CVT
Tăng tốc 0–100 km/h|7.7 giây
Dài × rộng × cao|5,140 × 1,920 × 1,555 mm
Chiều dài cơ sở|2,950 mm
Khoang hành lý|0.493 m3',
    equipment=N'Hiển thị trên kính lái|Thông tin vận hành được đưa vào tầm quan sát phía trước người lái.
Kết nối điện thoại|Hệ thống hỗ trợ kết nối điện thoại theo cấu hình công bố của hãng.
Cảnh báo điểm mù|Trang bị hỗ trợ người lái quan sát khi chuyển làn và di chuyển.',
    cabin_photo=N'assets/details/es-1.webp',
    detail_photo=N'assets/details/es-2.webp',
    source_url=N'https://www.lexus.com.vn/vn/models/es/es-350h-luxury.html'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Lexus' AND v.name=N'ES 350h Luxury' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Nhẹ nhàng giữa nhịp đô thị.',
    story=N'UX 300h kết hợp vóc dáng crossover với hệ truyền động hybrid. Kích thước gọn, vị trí điều khiển dễ tiếp cận và thiết kế khoang xe là những yếu tố đáng cân nhắc cho việc di chuyển trong thành phố.',
    technical_specs=N'Động cơ|Hybrid 2.0L, 4 xi-lanh thẳng hàng
Công suất toàn hệ thống|146 kW (196 bhp)
Dung tích động cơ xăng|1.987 cm³
Hộp số|Vô cấp điện tử E-CVT
Chiều dài cơ sở|2.640 mm',
    equipment=N'Thiết kế khoang lái|Không gian UX 300h được tổ chức theo bố cục người lái của dòng xe.
Tiện nghi trên hành trình|Các vật liệu và khu vực điều khiển tạo điểm nhấn cho trải nghiệm trong xe.
Hỗ trợ an toàn|Đối chiếu gói hỗ trợ người lái và trang bị theo cấu hình khi xem xe.',
    cabin_photo=N'assets/details/ux-1.webp',
    detail_photo=N'assets/details/ux-2.webp',
    source_url=N'https://media.lexus.co.uk/wp-content/uploads/sites/3/pdf/260217-UX-300h-Press-Pack.pdf'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Lexus' AND v.name=N'UX 300h' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Nhỏ gọn, tinh tế đến từng chi tiết.',
    story=N'LBX Elegant mang phong cách Lexus vào một chiếc crossover nhỏ gọn. Hệ truyền động hybrid và cách tổ chức không gian trong xe phù hợp với người tìm một lựa chọn linh hoạt cho những hành trình thường ngày.',
    technical_specs=N'Động cơ|Hybrid 1.5L, 3 xi-lanh
Dung tích|1,490 CC
Công suất động cơ xăng|67 kW / 5,500 vòng/phút
Mô-men xoắn động cơ xăng|120 Nm / 3,800 - 4,800 vòng/phút
Hộp số|CVT
Tăng tốc 0–100 km/h|9.6 giây
Dài × rộng × cao|4,190 × 1,825 × 1,560 with 17-inch wheels, 1,550 with 18-inch wheels mm
Chiều dài cơ sở|2,580 mm
Khoang hành lý|402 L',
    equipment=N'Hiển thị trên kính lái|Thông tin vận hành được đưa vào tầm quan sát phía trước người lái.
Kết nối điện thoại|Hệ thống hỗ trợ kết nối điện thoại theo cấu hình công bố của hãng.
Cảnh báo điểm mù|Trang bị hỗ trợ người lái quan sát khi chuyển làn và di chuyển.',
    cabin_photo=N'assets/details/lbx-1.webp',
    detail_photo=N'assets/details/lbx-2.webp',
    source_url=N'https://www.lexus.com.sg/en/models/lbx/lbx-elegant.html'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Lexus' AND v.name=N'LBX Elegant' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Sedan dành cho người thích cầm lái.',
    story=N'IS 300h có dáng sedan thấp và bố cục dẫn động cầu sau. Hệ truyền động hybrid kết hợp với khoang lái hướng về người điều khiển tạo nên cách tiếp cận riêng trong bộ sưu tập Lexus.',
    technical_specs=N'Động cơ|Hybrid 2.5L, 4 xi-lanh thẳng hàng
Dung tích|2,494cc
Công suất hệ hybrid|219 bhp
Mô-men xoắn động cơ xăng|221Nm / 4,200 - 5,400rpm
Hộp số|E-CVT
Dẫn động|Cầu sau
Tăng tốc 0–100 km/h|8.5 giây
Dài × rộng × cao|4,710 × 1,840 × 1,435 mm
Chiều dài cơ sở|2,800 mm
Khoang hành lý|450L
Bình nhiên liệu|66 L',
    equipment=N'Thiết kế khoang lái|Không gian IS 300h được tổ chức theo bố cục người lái của dòng xe.
Kết nối điện thoại|Hệ thống hỗ trợ kết nối điện thoại theo cấu hình công bố của hãng.
Cảnh báo điểm mù|Trang bị hỗ trợ người lái quan sát khi chuyển làn và di chuyển.',
    cabin_photo=N'assets/details/is-1.webp',
    detail_photo=N'assets/details/is-2.webp',
    source_url=N'https://www.lexus.com.sg/en/models/is/is-300h.html'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Lexus' AND v.name=N'IS 300h' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Những đường cong biết kể chuyện.',
    story=N'LC 500 gây chú ý qua đường mui thấp và hình dáng coupé. Động cơ V8 hút khí tự nhiên, hộp số tự động 10 cấp và không gian nội thất được hoàn thiện tỉ mỉ tạo nên cá tính của mẫu grand tourer này.',
    technical_specs=N'Động cơ|V8 5.0L, 32 van DOHC
Dung tích|4,969 cc
Công suất động cơ|470 bhp / 7100 rpm
Mô-men xoắn|540 Nm / 4,800 rpm
Hộp số|Tự động 10 cấp
Dẫn động|Cầu sau
Tăng tốc 0–100 km/h|4.7 giây
Dài × rộng × cao|4,770 × 1,920 × 1,345 mm
Chiều dài cơ sở|2,870 mm
Khoang hành lý|197 L
Bình nhiên liệu|82 L',
    equipment=N'Thiết kế khoang lái|Không gian LC 500 được tổ chức theo bố cục người lái của dòng xe.
Tiện nghi trên hành trình|Các vật liệu và khu vực điều khiển tạo điểm nhấn cho trải nghiệm trong xe.
Cảnh báo điểm mù|Trang bị hỗ trợ người lái quan sát khi chuyển làn và di chuyển.',
    cabin_photo=N'assets/details/lc-1.webp',
    detail_photo=N'assets/details/lc-2.webp',
    source_url=N'https://www.lexus.com.sg/en/models/lc/lc-500.html'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Lexus' AND v.name=N'LC 500' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Đường nét sắc sảo, chất thể thao rõ ràng.',
    story=N'GSX-10R kết hợp thân xe thể thao với động cơ 4 xi-lanh và gói điện tử hỗ trợ người lái. Khám phá phần đầu xe, khu vực điều khiển và hệ thống phanh để hiểu rõ cấu hình trước khi lựa chọn.',
    technical_specs=N'Động cơ|999cc, 4 kỳ, làm mát bằng dung dịch, 4 xi-lanh, DOHC
Dung tích|999 cm³
Hộp số|6 cấp ăn khớp thường xuyên
Ly hợp|Wet, multi-plate SCAS type
Truyền động cuối|Chain, RK525GSH, 525 x 116 links
Phanh trước|Brembo, 4 piston, đĩa đôi, có ABS
Phanh sau|Nissin, 1 piston, đĩa đơn, có ABS
Hệ thống treo trước|Phuộc ống lồng ngược, lò xo cuộn, giảm chấn dầu
Hệ thống treo sau|Liên kết, giảm xóc đơn, lò xo cuộn, giảm chấn dầu
Chiều cao yên|810 mm (31.8 in.)
Bình nhiên liệu|18.0 L (4.7 US gal.)
Chiều dài cơ sở|1455 mm (57.2 in.)',
    equipment=N'Phanh trước|Brembo, 4 piston, đĩa đôi, có ABS
Hệ thống treo trước|Phuộc ống lồng ngược, lò xo cuộn, giảm chấn dầu
Chiều cao yên|810 mm (31.8 in.). Nên thử tư thế ngồi để chọn xe phù hợp.',
    cabin_photo=N'assets/details/gsx-10r-1.webp',
    detail_photo=N'assets/details/gsx-10r-2.webp',
    source_url=N'https://suzukicycles.com/sportbike/2027/gsx-10r'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Suzuki' AND v.name=N'GSX-10R' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Một biểu tượng của những hành trình tốc độ.',
    story=N'Hayabusa có thân xe khí động học đặc trưng và động cơ 1.340 cm³. Từ khu vực đồng hồ đến hệ thống phanh và tư thế ngồi, mỗi phần đều thể hiện cá tính của dòng sportbike đường trường này.',
    technical_specs=N'Động cơ|1340cc, 4 kỳ, làm mát bằng dung dịch, 4 xi-lanh, DOHC
Dung tích|1340 cm³
Hộp số|6 cấp ăn khớp thường xuyên
Ly hợp|Wet, multi-plate type, SCAS-equipped
Truyền động cuối|Truyền xích, RK GB50GSVZ5, 114L
Phanh trước|Brembo Stylema, 4 piston, đĩa đôi, có ABS
Phanh sau|Nissin, 1 piston, đĩa đơn, có ABS
Hệ thống treo trước|Phuộc ống lồng ngược, lò xo cuộn, giảm chấn dầu
Hệ thống treo sau|Liên kết, giảm xóc đơn, lò xo cuộn, giảm chấn dầu
Chiều cao yên|800 mm (31.5 in.)
Bình nhiên liệu|20.0 L (5.3 US gal.)
Chiều dài cơ sở|1480 mm (58.3 in.)',
    equipment=N'Phanh trước|Brembo Stylema, 4 piston, đĩa đôi, có ABS
Hệ thống treo trước|Phuộc ống lồng ngược, lò xo cuộn, giảm chấn dầu
Chiều cao yên|800 mm (31.5 in.). Nên thử tư thế ngồi để chọn xe phù hợp.',
    cabin_photo=N'assets/cars/sz-hayabusa/1-2.webp',
    detail_photo=N'assets/cars/sz-hayabusa/1-1.webp',
    source_url=N'https://suzukicycles.com/sportbike/2027/hayabusa'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Suzuki' AND v.name=N'Hayabusa' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'DNA đường đua trong từng chuyển động.',
    story=N'GSX-R1000R thể hiện hướng phát triển thể thao của Suzuki qua động cơ 4 xi-lanh và các chi tiết khung gầm. Tìm hiểu cấu hình phanh, hệ thống treo và các bộ phận điều khiển trước khi trải nghiệm xe.',
    technical_specs=N'Động cơ|999.8cc, 4 kỳ, làm mát bằng dung dịch, 4 xi-lanh, DOHC
Dung tích|999.8 cm³
Hộp số|6 cấp ăn khớp thường xuyên
Ly hợp|Wet, multi-plate type, SCAS-equipped
Truyền động cuối|Chain, DID 525HV3, 120 links
Phanh trước|Brembo Monobloc, 4 piston, đĩa đôi, có ABS
Phanh sau|Nissin, 1 piston, đĩa đơn, có ABS
Hệ thống treo trước|Phuộc ống lồng ngược, lò xo cuộn, giảm chấn dầu
Hệ thống treo sau|Liên kết, giảm xóc đơn, lò xo cuộn, giảm chấn dầu
Chiều cao yên|825 mm (32.5 in.)
Bình nhiên liệu|16 L (4.2 US gal.)
Chiều dài cơ sở|1420 mm (55.9 in.)',
    equipment=N'Phanh trước|Brembo Monobloc, 4 piston, đĩa đôi, có ABS
Hệ thống treo trước|Phuộc ống lồng ngược, lò xo cuộn, giảm chấn dầu
Chiều cao yên|825 mm (32.5 in.). Nên thử tư thế ngồi để chọn xe phù hợp.',
    cabin_photo=N'assets/details/gsx-r1000r-1.webp',
    detail_photo=N'assets/details/gsx-r1000r-2.webp',
    source_url=N'https://suzukicycles.com/sportbike/2027/gsx-r1000r'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Suzuki' AND v.name=N'GSX-R1000R' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Thể thao, theo nhịp của bạn.',
    story=N'GSX-8R kết hợp kiểu dáng có quây với động cơ hai xi-lanh song song 776 cm³. Vị trí điều khiển, phanh và hệ thống treo là những yếu tố nên xem trực tiếp để tìm hiểu cảm giác sử dụng.',
    technical_specs=N'Động cơ|776cc, 4 kỳ, làm mát bằng dung dịch, DOHC 2 xi-lanh song song
Dung tích|776 cm³
Hộp số|6 cấp ăn khớp thường xuyên
Ly hợp|Wet, multi-plate type
Truyền động cuối|O-ring style drive chain, 525 x 118L
Phanh trước|NISSIN, gắn xuyên tâm 4 piston cùm phanh, đĩa đôi, có ABS
Phanh sau|NISSIN, 1 piston cùm phanh, đĩa đơn, có ABS
Hệ thống treo trước|Phuộc ngược SHOWA, lò xo cuộn, giảm chấn dầu
Hệ thống treo sau|SHOWA link type, giảm xóc đơn, lò xo cuộn, giảm chấn dầu
Chiều cao yên|810 mm (31.9 in.)
Bình nhiên liệu|14.0 L (3.7 US gal.)
Chiều dài cơ sở|1465 mm (57.7 in.)',
    equipment=N'Phanh trước|NISSIN, gắn xuyên tâm 4 piston cùm phanh, đĩa đôi, có ABS
Hệ thống treo trước|Phuộc ngược SHOWA, lò xo cuộn, giảm chấn dầu
Chiều cao yên|810 mm (31.9 in.). Nên thử tư thế ngồi để chọn xe phù hợp.',
    cabin_photo=N'assets/details/gsx-8r-1.webp',
    detail_photo=N'assets/details/gsx-8r-2.webp',
    source_url=N'https://suzukicycles.com/street/2027/gsx-8r'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Suzuki' AND v.name=N'GSX-8R' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Cá tính riêng của dòng 750.',
    story=N'GSX-R750 giữ cấu hình động cơ 4 xi-lanh 750 cm³ trong dáng sportbike. Tỷ lệ thân xe, cụm điều khiển và các chi tiết phanh treo tạo nên phong cách của mẫu xe này.',
    technical_specs=N'Động cơ|750cc, 4 kỳ, làm mát bằng dung dịch, 4 xi-lanh, DOHC
Dung tích|750 cm³
Hộp số|6 cấp ăn khớp thường xuyên
Ly hợp|Wet, multi-plate type
Truyền động cuối|Chain, RK525ROZ5Y, 116 links
Phanh trước|Brembo, 4 piston, đĩa đôi
Phanh sau|Nissin, 1 piston, đĩa đơn
Hệ thống treo trước|Phuộc ống lồng ngược, lò xo cuộn, giảm chấn dầu
Hệ thống treo sau|Liên kết, giảm xóc đơn, lò xo cuộn, giảm chấn dầu
Chiều cao yên|810 mm (31.9 in.)
Bình nhiên liệu|17.0 L (4.5 US gal.) / 16.0 L (4.2 US gal.) CA model
Chiều dài cơ sở|1390 mm (54.7 in.)',
    equipment=N'Phanh trước|Brembo, 4 piston, đĩa đôi
Hệ thống treo trước|Phuộc ống lồng ngược, lò xo cuộn, giảm chấn dầu
Chiều cao yên|810 mm (31.9 in.). Nên thử tư thế ngồi để chọn xe phù hợp.',
    cabin_photo=N'assets/cars/sz-gsx-r750/1-2.webp',
    detail_photo=N'assets/cars/sz-gsx-r750/1-1.webp',
    source_url=N'https://suzukicycles.com/sportbike/2027/gsx-r750'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Suzuki' AND v.name=N'GSX-R750' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Nhịp đập của một chiếc supersport.',
    story=N'GSX-R600 là mẫu sportbike 4 xi-lanh với dung tích 599 cm³. Khám phá tư thế lái và các bộ phận phanh, treo để hình dung sự khác biệt so với những chiếc mô tô đô thị.',
    technical_specs=N'Động cơ|599cc, 4 kỳ, làm mát bằng dung dịch, 4 xi-lanh, DOHC
Dung tích|599 cm³
Hộp số|6 cấp ăn khớp thường xuyên
Ly hợp|Wet, multi-plate type
Truyền động cuối|Chain, RK525SMOZ8, 114 links
Phanh trước|Brembo, 4 piston, đĩa đôi
Phanh sau|Nissin, 1 piston, đĩa đơn
Hệ thống treo trước|Phuộc ống lồng ngược, lò xo cuộn, giảm chấn dầu
Hệ thống treo sau|Liên kết, giảm xóc đơn, lò xo cuộn, giảm chấn dầu
Chiều cao yên|810 mm (31.9 in.)
Bình nhiên liệu|17.0 L (4.5 US gal.) / 16.0 L (4.2 US gal.) CA model
Chiều dài cơ sở|1385 mm (54.5 in.)',
    equipment=N'Phanh trước|Brembo, 4 piston, đĩa đôi
Hệ thống treo trước|Phuộc ống lồng ngược, lò xo cuộn, giảm chấn dầu
Chiều cao yên|810 mm (31.9 in.). Nên thử tư thế ngồi để chọn xe phù hợp.',
    cabin_photo=N'assets/cars/sz-gsx-r600/1-2.webp',
    detail_photo=N'assets/cars/sz-gsx-r600/1-1.webp',
    source_url=N'https://suzukicycles.com/sportbike/2027/gsx-r600'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Suzuki' AND v.name=N'GSX-R600' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Hành trình thoải mái, dấu ấn V-twin.',
    story=N'SV-7S kết hợp động cơ V-twin 645 cm³ với cách bố trí thiên về việc sử dụng trên đường. Phần bảo vệ phía trước và tư thế ngồi là những điểm nên trải nghiệm khi đến showroom.',
    technical_specs=N'Động cơ|645cc, 4 kỳ, làm mát bằng dung dịch, DOHC, V-twin 90°
Dung tích|645 cm³
Hộp số|6 cấp, ăn khớp thường xuyên
Ly hợp|Wet, multi-plate SACS-type
Truyền động cuối|Chain, DID 520V0, 112 links
Phanh trước|Tokico, 4 piston, đĩa đôi, có ABS
Phanh sau|Nissin, 1 piston, đĩa đơn, có ABS
Hệ thống treo trước|Phuộc ống lồng, lò xo cuộn, giảm chấn dầu
Hệ thống treo sau|Liên kết, giảm xóc đơn, lò xo cuộn, giảm chấn dầu
Chiều cao yên|785 mm (30.9 in.)
Bình nhiên liệu|14 L (3.7 US gal.)
Chiều dài cơ sở|1445 mm (56.9 in.)',
    equipment=N'Phanh trước|Tokico, 4 piston, đĩa đôi, có ABS
Hệ thống treo trước|Phuộc ống lồng, lò xo cuộn, giảm chấn dầu
Chiều cao yên|785 mm (30.9 in.). Nên thử tư thế ngồi để chọn xe phù hợp.',
    cabin_photo=N'assets/details/sv-7s-1.webp',
    detail_photo=N'assets/details/sv-7s-2.webp',
    source_url=N'https://suzukicycles.com/street/2027/sv-7s'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Suzuki' AND v.name=N'SV-7S' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Dấu ấn cổ điển, nền tảng hiện đại.',
    story=N'GSX-8TT kết hợp đèn tròn và phần ốp đầu xe gợi phong cách cổ điển với động cơ hai xi-lanh song song. Các chi tiết thiết kế và vị trí điều khiển tạo nên một lựa chọn có cá tính riêng.',
    technical_specs=N'Động cơ|776cc, 4 kỳ, làm mát bằng dung dịch, DOHC 2 xi-lanh song song
Dung tích|776 cm³
Hộp số|6 cấp ăn khớp thường xuyên
Ly hợp|Wet, multi-plate type
Truyền động cuối|O-ring style drive chain, 525 x 118L
Phanh trước|NISSIN, gắn xuyên tâm 4 piston cùm phanh, đĩa đôi, có ABS
Phanh sau|NISSIN, 1 piston cùm phanh, đĩa đơn, có ABS
Hệ thống treo trước|Phuộc ống lồng ngược, lò xo cuộn, giảm chấn dầu
Hệ thống treo sau|Liên kết, giảm xóc đơn, lò xo cuộn, giảm chấn dầu
Chiều cao yên|810 mm (31.9 in.)
Bình nhiên liệu|16.5 L (4.3 US gal.)
Chiều dài cơ sở|1465 mm (57.7 in.)',
    equipment=N'Phanh trước|NISSIN, gắn xuyên tâm 4 piston cùm phanh, đĩa đôi, có ABS
Hệ thống treo trước|Phuộc ống lồng ngược, lò xo cuộn, giảm chấn dầu
Chiều cao yên|810 mm (31.9 in.). Nên thử tư thế ngồi để chọn xe phù hợp.',
    cabin_photo=N'assets/details/gsx-8tt-1.webp',
    detail_photo=N'assets/details/gsx-8tt-2.webp',
    source_url=N'https://suzukicycles.com/street/2026/gsx-8tt'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Suzuki' AND v.name=N'GSX-8TT' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Tự do trong từng nhịp ga.',
    story=N'GSX-8S mang kiểu dáng naked bike, để lộ nhiều chi tiết cơ khí và khung xe. Động cơ hai xi-lanh song song cùng khu vực điều khiển gọn là điểm khởi đầu để khám phá mẫu xe này.',
    technical_specs=N'Động cơ|776cc, 4 kỳ, làm mát bằng dung dịch, DOHC 2 xi-lanh song song
Dung tích|776 cm³
Hộp số|6 cấp ăn khớp thường xuyên
Ly hợp|Wet, multi-plate type
Truyền động cuối|O-ring style drive chain, 525 x 118L
Phanh trước|NISSIN, gắn xuyên tâm 4 piston cùm phanh, đĩa đôi, có ABS
Phanh sau|NISSIN, 1 piston cùm phanh, đĩa đơn, có ABS
Hệ thống treo trước|Phuộc ống lồng ngược, lò xo cuộn, giảm chấn dầu
Hệ thống treo sau|Liên kết, giảm xóc đơn, lò xo cuộn, giảm chấn dầu
Chiều cao yên|810 mm (31.9 in.)
Bình nhiên liệu|14.0 L (3.7 US gal.)
Chiều dài cơ sở|1465 mm (57.7 in.)',
    equipment=N'Phanh trước|NISSIN, gắn xuyên tâm 4 piston cùm phanh, đĩa đôi, có ABS
Hệ thống treo trước|Phuộc ống lồng ngược, lò xo cuộn, giảm chấn dầu
Chiều cao yên|810 mm (31.9 in.). Nên thử tư thế ngồi để chọn xe phù hợp.',
    cabin_photo=N'assets/details/gsx-8s-1.webp',
    detail_photo=N'assets/details/gsx-8s-2.webp',
    source_url=N'https://suzukicycles.com/street/2027/gsx-8s'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Suzuki' AND v.name=N'GSX-8S' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Mở rộng những cung đường phía trước.',
    story=N'GSX-S1000GT+ kết hợp động cơ 4 xi-lanh với định hướng sport touring. Phần quây bảo vệ, khu vực điều khiển và trang bị phục vụ hành trình dài tạo nên phong cách riêng của phiên bản GT+.',
    technical_specs=N'Động cơ|999cc, 4 kỳ, làm mát bằng dung dịch, 4 xi-lanh, DOHC
Dung tích|999 cm³
Hộp số|6 cấp ăn khớp thường xuyên
Ly hợp|Wet, multi-plate SCAS type
Truyền động cuối|Chain, RK525GSH, 525 x 116 links
Phanh trước|Brembo, 4 piston, đĩa đôi, có ABS
Phanh sau|Nissin, 1 piston, đĩa đơn, có ABS
Hệ thống treo trước|Phuộc ống lồng ngược, lò xo cuộn, giảm chấn dầu
Hệ thống treo sau|Liên kết, giảm xóc đơn, lò xo cuộn, giảm chấn dầu
Chiều cao yên|810 mm (31.9 in.)
Bình nhiên liệu|19.0 L (5.0 US gal.)
Chiều dài cơ sở|1460 mm (57.5 in.)',
    equipment=N'Phanh trước|Brembo, 4 piston, đĩa đôi, có ABS
Hệ thống treo trước|Phuộc ống lồng ngược, lò xo cuộn, giảm chấn dầu
Chiều cao yên|810 mm (31.9 in.). Nên thử tư thế ngồi để chọn xe phù hợp.',
    cabin_photo=N'assets/details/gsx-s1000gt-plus-1.webp',
    detail_photo=N'assets/details/gsx-s1000gt-plus-2.webp',
    source_url=N'https://suzukicycles.com/street/2027/gsx-s1000gt-plus'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Suzuki' AND v.name=N'GSX-S1000GT+' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Cảm hứng thể thao cho đường phố.',
    story=N'GSX-S1000 đưa động cơ 4 xi-lanh 999 cm³ vào dáng naked bike. Phần đầu xe, hệ thống phanh và tư thế ngồi là những chi tiết thể hiện sự khác biệt trong bộ sưu tập Suzuki.',
    technical_specs=N'Động cơ|999cc, 4 kỳ, làm mát bằng dung dịch, 4 xi-lanh, DOHC
Dung tích|999 cm³
Hộp số|6 cấp ăn khớp thường xuyên
Ly hợp|Wet, multi-plate SCAS type
Truyền động cuối|Chain, RK525GSH, 525 x 116 links
Phanh trước|Brembo, 4 piston, đĩa đôi, có ABS
Phanh sau|Nissin, 1 piston, đĩa đơn, có ABS
Hệ thống treo trước|Phuộc ống lồng ngược, lò xo cuộn, giảm chấn dầu
Hệ thống treo sau|Liên kết, giảm xóc đơn, lò xo cuộn, giảm chấn dầu
Chiều cao yên|810 mm (31.9 in.)
Bình nhiên liệu|19.0 L (5.0 US gal.)
Chiều dài cơ sở|1460 mm (57.5 in.)',
    equipment=N'Phanh trước|Brembo, 4 piston, đĩa đôi, có ABS
Hệ thống treo trước|Phuộc ống lồng ngược, lò xo cuộn, giảm chấn dầu
Chiều cao yên|810 mm (31.9 in.). Nên thử tư thế ngồi để chọn xe phù hợp.',
    cabin_photo=N'assets/cars/sz-gsx-s1000/1-2.webp',
    detail_photo=N'assets/cars/sz-gsx-s1000/1-1.webp',
    source_url=N'https://suzukicycles.com/street/2027/gsx-s1000'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Suzuki' AND v.name=N'GSX-S1000' AND v.technical_specs IS NULL;
GO
UPDATE v SET headline=N'Thêm một lý do để lên đường.',
    story=N'V-Strom 800DE có dáng adventure và động cơ hai xi-lanh song song 776 cm³. Chiều cao yên, hệ thống treo và các chi tiết phanh là những thông tin quan trọng để cân nhắc cho hành trình của bạn.',
    technical_specs=N'Động cơ|776cc, 4 kỳ, làm mát bằng dung dịch, DOHC 2 xi-lanh song song
Dung tích|776 cm³
Hộp số|6 cấp ăn khớp thường xuyên
Ly hợp|Wet, multi-plate type
Truyền động cuối|O-ring style chain, D.I.D. 525 x 126L
Phanh trước|Nissin, 2 piston cùm phanh, hai đĩa 310 mm, điều chỉnh có ABS
Phanh sau|Nissin, 1 piston, đĩa đơn, điều chỉnh có ABS
Hệ thống treo trước|Phuộc ống lồng ngược, lò xo cuộn, giảm chấn dầu
Hệ thống treo sau|Liên kết, giảm xóc đơn, lò xo cuộn, giảm chấn dầu
Chiều cao yên|855 mm (33.7 in.)
Bình nhiên liệu|20.0 L (5.3 US gal.)
Chiều dài cơ sở|1570 mm (61.8 in.)',
    equipment=N'Phanh trước|Nissin, 2 piston cùm phanh, hai đĩa 310 mm, điều chỉnh có ABS
Hệ thống treo trước|Phuộc ống lồng ngược, lò xo cuộn, giảm chấn dầu
Chiều cao yên|855 mm (33.7 in.). Nên thử tư thế ngồi để chọn xe phù hợp.',
    cabin_photo=N'assets/details/v-strom-800de-1.webp',
    detail_photo=N'assets/details/v-strom-800de-2.webp',
    source_url=N'https://suzukicycles.com/adventure/2026/v-strom-800de'
FROM vehicles v JOIN brands b ON b.id=v.brand_id
WHERE b.name=N'Suzuki' AND v.name=N'V-Strom 800DE' AND v.technical_specs IS NULL;
GO
-- Phần cuối: chỉ hai bảng tài khoản customers và employees (bao gồm quản lý).
-- Chạy toàn bộ file. Đoạn đầu giữ tương thích bản cũ; đoạn này chuyển dữ liệu, không xóa đơn.
SET XACT_ABORT ON;
BEGIN TRY
    BEGIN TRANSACTION;
    IF COL_LENGTH('dbo.employees','role') IS NULL
        EXEC(N'ALTER TABLE dbo.employees ADD role VARCHAR(8) NOT NULL CONSTRAINT DF_employees_role DEFAULT ''employee''');
    IF OBJECT_ID(N'dbo.managers',N'U') IS NOT NULL
    BEGIN
        EXEC(N'
        IF (SELECT COUNT(*) FROM dbo.managers)<>1
            THROW 51010, N''Can dung mot tai khoan quan ly truoc khi chuyen.'', 1;
        IF EXISTS(SELECT 1 FROM dbo.employees e JOIN dbo.managers m ON e.email=m.email)
            THROW 51011, N''Email quan ly trung nhan vien. Can doi chieu truoc khi chuyen.'', 1;
        IF EXISTS(SELECT 1 FROM dbo.employees WHERE role=''manager'')
            THROW 51012, N''Da co quan ly trong employees, khong tu dong gop trung.'', 1;
        INSERT INTO dbo.employees(email,password,full_name,phone,active,reset_digest,reset_until,role,manager_id)
        SELECT email,password,full_name,phone,active,reset_digest,reset_until,''manager'',id FROM dbo.managers;
        ');
        -- Bỏ khóa cũ trước khi ánh xạ manager_id. Không thay ID nhân viên hoặc hóa đơn.
        DECLARE @dropFK NVARCHAR(MAX)=N'';
        SELECT @dropFK=@dropFK+N'ALTER TABLE '+QUOTENAME(OBJECT_SCHEMA_NAME(parent_object_id))+N'.'
             +QUOTENAME(OBJECT_NAME(parent_object_id))+N' DROP CONSTRAINT '+QUOTENAME(name)+N';'
        FROM sys.foreign_keys WHERE referenced_object_id=OBJECT_ID(N'dbo.managers');
        EXEC sp_executesql @dropFK;
        EXEC(N'UPDATE f SET manager_id=e.id FROM dbo.refunds f
               JOIN dbo.managers m ON m.id=f.manager_id
               JOIN dbo.employees e ON e.email=m.email AND e.role=''manager'';');
        IF COL_LENGTH('dbo.employees','manager_id') IS NOT NULL
            ALTER TABLE dbo.employees DROP COLUMN manager_id;
        DROP TRIGGER IF EXISTS dbo.keep_manager;
        DROP TABLE dbo.managers;
    END;
    IF NOT EXISTS(SELECT 1 FROM sys.check_constraints WHERE name='CK_employees_role')
        EXEC(N'ALTER TABLE dbo.employees ADD CONSTRAINT CK_employees_role CHECK(role IN (''manager'',''employee''))');
    IF NOT EXISTS(SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID(N'dbo.employees') AND name='UX_employees_one_manager')
        EXEC(N'CREATE UNIQUE INDEX UX_employees_one_manager ON dbo.employees(role) WHERE role=''manager''');
    EXEC(N'IF (SELECT COUNT(*) FROM dbo.employees WHERE role=''manager'' AND active=1)<>1
               THROW 51013, N''He thong can dung mot quan ly dang hoat dong.'', 1;');
    IF NOT EXISTS(SELECT 1 FROM sys.foreign_key_columns WHERE parent_object_id=OBJECT_ID(N'dbo.refunds') AND parent_column_id=COLUMNPROPERTY(OBJECT_ID(N'dbo.refunds'),'manager_id','ColumnId'))
        ALTER TABLE dbo.refunds ADD CONSTRAINT FK_refunds_manager_employee FOREIGN KEY(manager_id) REFERENCES dbo.employees(id);
    EXEC(N'CREATE OR ALTER TRIGGER dbo.keep_one_manager ON dbo.employees AFTER INSERT,UPDATE,DELETE AS
    BEGIN
        SET NOCOUNT ON;
        IF (SELECT COUNT(*) FROM dbo.employees WHERE role=''manager'' AND active=1)<>1
            THROW 51014, N''Khong duoc xoa, khoa hoac bo vai tro quan ly duy nhat.'', 1;
        IF EXISTS(SELECT 1 FROM dbo.refunds f JOIN dbo.employees e ON e.id=f.manager_id WHERE e.role<>''manager'')
            THROW 51015, N''Nguoi phu trach hoan tien phai la quan ly.'', 1;
    END');
    EXEC(N'CREATE OR ALTER TRIGGER dbo.refund_manager_role ON dbo.refunds AFTER INSERT,UPDATE AS
    BEGIN
        SET NOCOUNT ON;
        IF EXISTS(SELECT 1 FROM inserted f JOIN dbo.employees e ON e.id=f.manager_id WHERE e.role<>''manager'')
            THROW 51015, N''Nguoi phu trach hoan tien phai la quan ly.'', 1;
    END');
    COMMIT;
END TRY
BEGIN CATCH
    IF @@TRANCOUNT>0 ROLLBACK;
    THROW;
END CATCH;
GO

-- Lab 5: trạng thái mẫu xe, độc lập trạng thái của từng màu. Không đổi tên database.
IF COL_LENGTH('dbo.vehicles','active') IS NULL
    ALTER TABLE dbo.vehicles ADD active BIT NOT NULL CONSTRAINT DF_vehicles_active DEFAULT 1;
GO

-- Quên mật khẩu bằng PIN: giữ 9 bảng, thêm dữ liệu chống đoán PIN và gửi lặp.
IF COL_LENGTH('dbo.employees','reset_attempts') IS NULL
    ALTER TABLE dbo.employees ADD reset_attempts TINYINT NOT NULL CONSTRAINT DF_employees_reset_attempts DEFAULT 0;
IF COL_LENGTH('dbo.employees','reset_sent_at') IS NULL
    ALTER TABLE dbo.employees ADD reset_sent_at DATETIME2 NULL;
IF COL_LENGTH('dbo.customers','reset_attempts') IS NULL
    ALTER TABLE dbo.customers ADD reset_attempts TINYINT NOT NULL CONSTRAINT DF_customers_reset_attempts DEFAULT 0;
IF COL_LENGTH('dbo.customers','reset_sent_at') IS NULL
    ALTER TABLE dbo.customers ADD reset_sent_at DATETIME2 NULL;
GO

-- Lab 5: người trả lời hội thoại độc lập nhân viên phụ trách hóa đơn; giữ 9 bảng.
IF COL_LENGTH('dbo.bills','chat_employee_id') IS NULL
    ALTER TABLE dbo.bills ADD chat_employee_id INT NULL;
GO
IF NOT EXISTS(SELECT 1 FROM sys.foreign_keys WHERE name='FK_bills_chat_employee')
    ALTER TABLE dbo.bills ADD CONSTRAINT FK_bills_chat_employee FOREIGN KEY(chat_employee_id) REFERENCES dbo.employees(id);
IF NOT EXISTS(SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID('dbo.bills') AND name='IX_bills_chat_employee')
    CREATE INDEX IX_bills_chat_employee ON dbo.bills(chat_employee_id);
GO

-- Hồ sơ cá nhân: thêm ảnh đại diện và tiểu sử cho nhân viên/quản lý và khách hàng; giữ nguyên 9 bảng.
IF COL_LENGTH('dbo.employees','avatar') IS NULL
    ALTER TABLE dbo.employees ADD avatar VARCHAR(255) NULL;
IF COL_LENGTH('dbo.employees','bio') IS NULL
    ALTER TABLE dbo.employees ADD bio NVARCHAR(500) NULL;
IF COL_LENGTH('dbo.customers','avatar') IS NULL
    ALTER TABLE dbo.customers ADD avatar VARCHAR(255) NULL;
IF COL_LENGTH('dbo.customers','bio') IS NULL
    ALTER TABLE dbo.customers ADD bio NVARCHAR(500) NULL;
GO

-- LAB 6: thống kê theo Stored Procedure, tham khảo slide 6 trang 27 và 29.
-- Không thêm bảng, không xóa hóa đơn và không sửa giá đã chốt.
-- Đơn hoàn tất của showroom: đã bàn giao và đã tất toán.
-- Lọc theo ngày LẬP hóa đơn như bài mẫu; tiền thực thu có thống kê riêng.
GO
IF OBJECT_ID(N'dbo.sp_top_5_best_selling_vehicles', N'P') IS NOT NULL
    DROP PROCEDURE dbo.sp_top_5_best_selling_vehicles;
GO
CREATE PROCEDURE dbo.sp_top_5_best_selling_vehicles
    @from_date DATE = NULL,
    @to_date DATE = NULL
AS
BEGIN
    SET NOCOUNT ON;
    SELECT TOP 5
        v.id AS vehicle_id,
        v.name AS vehicle_name,
        br.name AS brand_name,
        COUNT(b.id) AS total_quantity_sold,
        SUM(b.sale_price) AS total_revenue
    FROM bills b
    JOIN payments p ON p.bill_id = b.id
    JOIN vehicle_variants x ON x.id = b.variant_id
    JOIN vehicles v ON v.id = x.vehicle_id
    JOIN brands br ON br.id = v.brand_id
    WHERE b.delivery_status = 'delivered'
      AND p.final_at IS NOT NULL
      AND (@from_date IS NULL OR b.created_at >= @from_date)
      AND (@to_date IS NULL OR b.created_at < DATEADD(DAY, 1, @to_date))
    GROUP BY v.id, v.name, br.name
    ORDER BY total_quantity_sold DESC, total_revenue DESC, v.id ASC;
END;
GO
IF OBJECT_ID(N'dbo.sp_revenue_by_day', N'P') IS NOT NULL
    DROP PROCEDURE dbo.sp_revenue_by_day;
GO
CREATE PROCEDURE dbo.sp_revenue_by_day
    @from_date DATE = NULL,
    @to_date DATE = NULL
AS
BEGIN
    SET NOCOUNT ON;
    SELECT
        CAST(b.created_at AS DATE) AS revenue_date,
        COUNT(b.id) AS total_bills,
        SUM(b.sale_price) AS total_revenue
    FROM bills b
    JOIN payments p ON p.bill_id = b.id
    WHERE b.delivery_status = 'delivered'
      AND p.final_at IS NOT NULL
      AND (@from_date IS NULL OR b.created_at >= @from_date)
      AND (@to_date IS NULL OR b.created_at < DATEADD(DAY, 1, @to_date))
    GROUP BY CAST(b.created_at AS DATE)
    ORDER BY revenue_date ASC;
END;
GO

-- Dữ liệu mẫu mở rộng (an toàn chạy lại nhiều lần nhờ IF NOT EXISTS theo email / booking_key).
-- 1) Cập nhật tiểu sử mẫu cho nhân viên & quản lý nếu chưa có.
UPDATE dbo.employees SET bio = N'Quản lý điều hành showroom LuxeMotor, phụ trách duyệt hoàn tiền và phân công đội ngũ tư vấn.' WHERE email = 'quanly@luxemotor.test' AND bio IS NULL;
UPDATE dbo.employees SET bio = N'Chuyên viên tư vấn dòng siêu xe Ý & Đức với 5 năm kinh nghiệm chăm sóc khách hàng VIP.' WHERE email = 'nv1@luxemotor.test' AND bio IS NULL;
UPDATE dbo.employees SET bio = N'Chuyên viên tư vấn xe sang và hỗ trợ thủ tục bàn giao, đăng kiểm trọn gói.' WHERE email = 'nv2@luxemotor.test' AND bio IS NULL;
UPDATE dbo.employees SET bio = N'Phụ trách tư vấn phối màu, cấu hình cá nhân hóa và lịch lái thử tại showroom.' WHERE email = 'nv3@luxemotor.test' AND bio IS NULL;
UPDATE dbo.employees SET bio = N'Chuyên viên tư vấn mô tô phân khối lớn và xe thể thao hiệu suất cao.' WHERE email = 'nv4@luxemotor.test' AND bio IS NULL;
UPDATE dbo.employees SET bio = N'Chuyên viên chăm sóc hậu mãi, hỗ trợ thanh toán và bàn giao xe toàn quốc.' WHERE email = 'nv5@luxemotor.test' AND bio IS NULL;

-- 2) Bổ sung thêm khách hàng mẫu.
IF NOT EXISTS (SELECT 1 FROM dbo.customers WHERE email = 'kh6@luxemotor.test')
    INSERT INTO dbo.customers(email,password,full_name,phone,cccd,address,bio)
    VALUES('kh6@luxemotor.test','123456',N'Võ Minh Quân','0908123456','079201001122',N'45 Nguyễn Huệ, Quận 1, TP.HCM',N'Yêu thích dòng siêu xe động cơ hút khí tự nhiên.');
IF NOT EXISTS (SELECT 1 FROM dbo.customers WHERE email = 'kh7@luxemotor.test')
    INSERT INTO dbo.customers(email,password,full_name,phone,cccd,address,bio)
    VALUES('kh7@luxemotor.test','123456',N'Nguyễn Ngọc Thảo Vy','0912345678','079302003344',N'18 Thảo Điền, TP. Thủ Đức, TP.HCM',N'Quan tâm các mẫu xe sang phục vụ gia đình và công việc.');
IF NOT EXISTS (SELECT 1 FROM dbo.customers WHERE email = 'kh8@luxemotor.test')
    INSERT INTO dbo.customers(email,password,full_name,phone,cccd,address,bio)
    VALUES('kh8@luxemotor.test','123456',N'Trương Hoàng Phúc','0938777888','001099005566',N'88 Lý Thường Kiệt, Hoàn Kiếm, Hà Nội',N'Sưu tầm xe thể thao hai cửa.');
IF NOT EXISTS (SELECT 1 FROM dbo.customers WHERE email = 'kh9@luxemotor.test')
    INSERT INTO dbo.customers(email,password,full_name,phone,cccd,address,bio)
    VALUES('kh9@luxemotor.test','123456',N'Đặng Quốc Hưng','0987654321','048095007788',N'120 Bạch Đằng, Hải Châu, Đà Nẵng',N'Tìm kiếm mẫu coupé cá tính và mạnh mẽ.');

-- 3) Thêm / nâng cấp 1 xe mẫu giá 10.000 đ chuyên dùng test thanh toán/QR SePay lúc bảo vệ Final.
UPDATE dbo.vehicles
SET name = N'Roma Test Final (10.000 đ)',
    specification = N'Phiên bản kiểm thử thanh toán thực tế 10.000 đ qua SePay dành cho buổi bảo vệ Final.',
    headline = N'Phiên bản kiểm thử quy trình đặt mua & thanh toán 10.000 đ',
    story = N'Mẫu xe chuyên dụng dùng để kiểm thử lập hóa đơn, quét mã QR thanh toán 10.000 đồng tự động duyệt SePay, duyệt tồn kho và bàn giao xe.'
WHERE name = N'Roma Test Final (1 đ)';

IF NOT EXISTS (SELECT 1 FROM dbo.vehicles v JOIN dbo.brands b ON b.id=v.brand_id WHERE b.name=N'Ferrari' AND v.name=N'Roma Test Final (10.000 đ)')
    INSERT INTO dbo.vehicles(brand_id,category_id,name,specification,headline,story,active)
    SELECT b.id,c.id,N'Roma Test Final (10.000 đ)',N'Phiên bản kiểm thử thanh toán thực tế 10.000 đ qua SePay dành cho buổi bảo vệ Final.',
           N'Phiên bản kiểm thử quy trình đặt mua & thanh toán 10.000 đ',
           N'Mẫu xe chuyên dụng dùng để kiểm thử lập hóa đơn, quét mã QR thanh toán 10.000 đồng tự động duyệt SePay, duyệt tồn kho và bàn giao xe.',1
    FROM dbo.brands b CROSS JOIN dbo.categories c WHERE b.name=N'Ferrari' AND c.name=N'Siêu xe';

UPDATE x SET x.sale_price = 10000
FROM dbo.vehicle_variants x
JOIN dbo.vehicles v ON v.id = x.vehicle_id
WHERE v.name = N'Roma Test Final (10.000 đ)' AND x.color = N'Đỏ Test Final' AND x.sale_price = 1;

IF NOT EXISTS (
    SELECT 1 FROM dbo.vehicle_variants x
    JOIN dbo.vehicles v ON v.id=x.vehicle_id
    WHERE v.name=N'Roma Test Final (10.000 đ)' AND x.color=N'Đỏ Test Final'
)
    INSERT INTO dbo.vehicle_variants(vehicle_id,color,color_hex,model_year,sale_price,stock_quantity,image_key,active)
    SELECT v.id,N'Đỏ Test Final','#b81d24',2026,10000,10,'assets/cars/roma/1',1
    FROM dbo.vehicles v WHERE v.name=N'Roma Test Final (10.000 đ)';
GO

-- 4) Bổ sung hóa đơn mẫu phong phú (1 đơn test 10.000 đ + 10 đơn đa dạng ngày & trạng thái cho báo cáo Lab 6).
DECLARE @billId INT;

UPDATE dbo.bills
SET sale_price = 10000,
    vehicle_label = N'Ferrari Roma Test Final (10.000 đ)'
WHERE booking_key = 'SEED-FINAL-TEST-1VND' AND sale_price = 1;

-- Đơn test 10.000 đ (chờ duyệt, trả thẳng QR)
IF NOT EXISTS (SELECT 1 FROM dbo.bills WHERE booking_key = 'SEED-FINAL-TEST-1VND')
BEGIN
    INSERT INTO dbo.bills(customer_id,employee_id,variant_id,sale_price,payment_mode,requested_channel,
        booking_key,buyer_cccd,buyer_name,buyer_phone,buyer_address,seller_name,vehicle_label,color_label,
        category_label,requested_deposit,terms_version,terms_accepted_at,created_at,delivery_status)
    SELECT TOP 1 c.id, e.id, x.id, 10000, 'full', 'qr',
        'SEED-FINAL-TEST-1VND', '079201001122', c.full_name, c.phone, c.address, e.full_name,
        N'Ferrari Roma Test Final (10.000 đ)', x.color, N'Siêu xe', 0, 'ASM1-2026-11',
        '2026-12-08 09:00:00', '2026-12-08 09:00:00', 'processing'
    FROM dbo.customers c
    CROSS JOIN dbo.employees e
    JOIN dbo.vehicle_variants x ON x.color = N'Đỏ Test Final' AND x.sale_price = 10000
    WHERE c.email = 'kh1@luxemotor.test' AND e.email = 'nv1@luxemotor.test';
END;

-- Các đơn đã bàn giao & tất toán (trải đều 09/2026 - 12/2026) để báo cáo doanh thu và Top 5 phong phú
DECLARE @seed TABLE (
    bkey VARCHAR(40), cust_email VARCHAR(120), emp_email VARCHAR(120),
    v_name NVARCHAR(150), cccd CHAR(12), pmode VARCHAR(10), pchan VARCHAR(10),
    created_dt DATETIME2, dep_dt DATETIME2, fin_dt DATETIME2, dstatus VARCHAR(15)
);
INSERT INTO @seed VALUES
('SEED-RICH-01','kh6@luxemotor.test','nv1@luxemotor.test',N'Temerario','079201001122','full','qr','2026-09-14 10:15:00',NULL,'2026-09-15 14:00:00','delivered'),
('SEED-RICH-02','kh7@luxemotor.test','nv2@luxemotor.test',N'Spectre','079302003344','deposit','qr','2026-09-25 11:30:00','2026-09-25 15:00:00','2026-09-28 16:20:00','delivered'),
('SEED-RICH-03','kh8@luxemotor.test','nv3@luxemotor.test',N'750S','001099005566','full','cash','2026-10-08 09:40:00',NULL,'2026-10-09 10:00:00','delivered'),
('SEED-RICH-04','kh9@luxemotor.test','nv4@luxemotor.test',N'NX 350h','048095007788','deposit','qr','2026-10-19 14:20:00','2026-10-19 16:00:00','2026-10-22 11:10:00','delivered'),
('SEED-RICH-05','kh1@luxemotor.test','nv5@luxemotor.test',N'Roma','079201001122','full','qr','2026-11-05 15:00:00',NULL,'2026-11-06 09:30:00','delivered'),
('SEED-RICH-06','kh2@luxemotor.test','nv1@luxemotor.test',N'911 GT3','079302003344','deposit','qr','2026-11-16 10:10:00','2026-11-16 13:00:00','2026-11-20 17:00:00','delivered'),
('SEED-RICH-07','kh3@luxemotor.test','nv2@luxemotor.test',N'Roma','001099005566','full','qr','2026-12-01 09:20:00',NULL,'2026-12-02 10:45:00','delivered'),
('SEED-RICH-08','kh4@luxemotor.test','nv3@luxemotor.test',N'F-TYPE R','048095007788','deposit','cash','2026-12-04 13:50:00','2026-12-04 15:30:00','2026-12-06 16:00:00','delivered'),
('SEED-RICH-09','kh5@luxemotor.test','nv4@luxemotor.test',N'Temerario','079201001122','deposit','qr','2026-12-07 10:00:00','2026-12-07 11:30:00',NULL,'delivering'),
('SEED-RICH-10','kh6@luxemotor.test','nv5@luxemotor.test',N'Spectre','079302003344','deposit','qr','2026-12-07 16:30:00','2026-12-07 17:15:00',NULL,'delivering');

DECLARE @bkey VARCHAR(40), @cEmail VARCHAR(120), @eEmail VARCHAR(120), @vName NVARCHAR(150),
        @cccd CHAR(12), @pmode VARCHAR(10), @pchan VARCHAR(10),
        @cDt DATETIME2, @dDt DATETIME2, @fDt DATETIME2, @dst VARCHAR(15);

DECLARE cur CURSOR LOCAL FAST_FORWARD FOR
    SELECT bkey, cust_email, emp_email, v_name, cccd, pmode, pchan, created_dt, dep_dt, fin_dt, dstatus FROM @seed;
OPEN cur;
FETCH NEXT FROM cur INTO @bkey, @cEmail, @eEmail, @vName, @cccd, @pmode, @pchan, @cDt, @dDt, @fDt, @dst;
WHILE @@FETCH_STATUS = 0
BEGIN
    IF NOT EXISTS (SELECT 1 FROM dbo.bills WHERE booking_key = @bkey)
    BEGIN
        INSERT INTO dbo.bills(customer_id,employee_id,variant_id,sale_price,payment_mode,requested_channel,
            booking_key,buyer_cccd,buyer_name,buyer_phone,buyer_address,seller_name,vehicle_label,color_label,
            category_label,requested_deposit,terms_version,terms_accepted_at,created_at,delivery_status,
            invoice_confirmed_at,invoice_confirmed_by,transfer_notified_at)
        SELECT TOP 1 c.id, e.id, x.id, x.sale_price, @pmode, @pchan,
            @bkey, @cccd, c.full_name, c.phone, c.address, e.full_name,
            br.name + N' ' + v.name, x.color, cat.name,
            CASE WHEN @pmode='deposit' THEN ROUND(x.sale_price * 0.5, 0) ELSE 0 END,
            'ASM1-2026-11', @cDt, @cDt, @dst,
            DATEADD(HOUR, 1, @cDt), e.full_name,
            CASE WHEN @bkey = 'SEED-RICH-09' THEN DATEADD(HOUR, 3, @cDt) ELSE NULL END
        FROM dbo.customers c
        JOIN dbo.employees e ON e.email = @eEmail
        JOIN dbo.vehicles v ON v.name = @vName AND v.active = 1
        JOIN dbo.brands br ON br.id = v.brand_id
        JOIN dbo.categories cat ON cat.id = v.category_id
        JOIN dbo.vehicle_variants x ON x.vehicle_id = v.id AND x.active = 1
        WHERE c.email = @cEmail
        ORDER BY x.id;

        SELECT @billId = id FROM dbo.bills WHERE booking_key = @bkey;
        IF @billId IS NOT NULL
        BEGIN
            IF @pmode = 'deposit' AND @dDt IS NOT NULL AND @fDt IS NOT NULL
                UPDATE p SET
                    deposit_amount = b.requested_deposit, deposit_at = @dDt, deposit_channel = @pchan, deposit_confirmer = b.seller_name,
                    final_amount = b.sale_price - b.requested_deposit, final_at = @fDt, final_channel = @pchan, final_confirmer = b.seller_name
                FROM dbo.payments p JOIN dbo.bills b ON b.id = p.bill_id WHERE p.bill_id = @billId;
            ELSE IF @pmode = 'full' AND @fDt IS NOT NULL
                UPDATE p SET
                    final_amount = b.sale_price, final_at = @fDt, final_channel = @pchan, final_confirmer = b.seller_name
                FROM dbo.payments p JOIN dbo.bills b ON b.id = p.bill_id WHERE p.bill_id = @billId;
            ELSE IF @pmode = 'deposit' AND @dDt IS NOT NULL
                UPDATE p SET
                    deposit_amount = b.requested_deposit, deposit_at = @dDt, deposit_channel = @pchan, deposit_confirmer = b.seller_name
                FROM dbo.payments p JOIN dbo.bills b ON b.id = p.bill_id WHERE p.bill_id = @billId;
        END;
    END;
    FETCH NEXT FROM cur INTO @bkey, @cEmail, @eEmail, @vName, @cccd, @pmode, @pchan, @cDt, @dDt, @fDt, @dst;
END;
CLOSE cur;
DEALLOCATE cur;

-- Tạo 1 hồ sơ hoàn tiền mẫu (chờ quản lý xem xét) gắn với đơn SEED-RICH-10 để mục Duyệt hoàn tiền có dữ liệu thực tế
IF EXISTS (SELECT 1 FROM dbo.bills WHERE booking_key = 'SEED-RICH-10')
   AND NOT EXISTS (SELECT 1 FROM dbo.refunds r JOIN dbo.bills b ON b.id = r.payment_bill_id WHERE b.booking_key = 'SEED-RICH-10')
BEGIN
    INSERT INTO dbo.refunds(payment_bill_id,manager_id,compensation,refund_amount,reason,status,condition_note,return_to_stock)
    SELECT b.id, m.id, 0, p.deposit_amount, N'Khách muốn đổi sang phiên bản màu khác, đề nghị hoàn cọc.', 'review',
           N'Xe chưa bàn giao; không có hư hỏng phát sinh.', 1
    FROM dbo.bills b
    JOIN dbo.payments p ON p.bill_id = b.id
    CROSS JOIN dbo.employees m
    WHERE b.booking_key = 'SEED-RICH-10' AND m.role = 'manager' AND m.active = 1;
END;
GO
