IF DB_ID(N'restaurantdb') IS NULL
BEGIN
    CREATE DATABASE restaurantdb;
END
GO

USE restaurantdb;
GO

IF OBJECT_ID(N'dbo.rating', N'U') IS NOT NULL DROP TABLE dbo.rating;
IF OBJECT_ID(N'dbo.order_detail', N'U') IS NOT NULL DROP TABLE dbo.order_detail;
IF OBJECT_ID(N'dbo.orders', N'U') IS NOT NULL DROP TABLE dbo.orders;
IF OBJECT_ID(N'dbo.dish', N'U') IS NOT NULL DROP TABLE dbo.dish;
IF OBJECT_ID(N'dbo.reservation', N'U') IS NOT NULL DROP TABLE dbo.reservation;
IF OBJECT_ID(N'dbo.restaurant_table', N'U') IS NOT NULL DROP TABLE dbo.restaurant_table;
IF OBJECT_ID(N'dbo.category', N'U') IS NOT NULL DROP TABLE dbo.category;
IF OBJECT_ID(N'dbo.users', N'U') IS NOT NULL DROP TABLE dbo.users;
GO

CREATE TABLE dbo.users (
    id int IDENTITY(1,1) NOT NULL PRIMARY KEY,
    username varchar(50) NOT NULL,
    password varchar(255) NULL,
    first_name nvarchar(50) NOT NULL,
    last_name nvarchar(45) NOT NULL,
    phone varchar(12) NOT NULL,
    avatar varchar(255) NOT NULL,
    user_role varchar(10) NULL,
    active bit NULL CONSTRAINT DF_users_active DEFAULT 0,
    email varchar(255) NOT NULL,
    CONSTRAINT CK_users_user_role CHECK (user_role IN ('ROLE_USER', 'ROLE_ADMIN', 'ROLE_CHEF'))
);

CREATE TABLE dbo.category (
    id int IDENTITY(1,1) NOT NULL PRIMARY KEY,
    name nvarchar(50) NOT NULL
);

CREATE TABLE dbo.restaurant_table (
    id int IDENTITY(1,1) NOT NULL PRIMARY KEY,
    capacity int NULL CONSTRAINT DF_restaurant_table_capacity DEFAULT 2,
    table_number varchar(10) NOT NULL,
    location nvarchar(100) NULL,
    active bit NULL CONSTRAINT DF_restaurant_table_active DEFAULT 1
);

CREATE TABLE dbo.reservation (
    id int IDENTITY(1,1) NOT NULL PRIMARY KEY,
    user_id int NULL,
    table_id int NULL,
    start_time datetime2(0) NULL CONSTRAINT DF_reservation_start_time DEFAULT SYSDATETIME(),
    end_time datetime2(0) NULL CONSTRAINT DF_reservation_end_time DEFAULT SYSDATETIME(),
    created_at datetime2(0) NULL CONSTRAINT DF_reservation_created_at DEFAULT SYSDATETIME(),
    number_people int NOT NULL,
    status varchar(9) NULL,
    customer_name nvarchar(100) NULL,
    CONSTRAINT CK_reservation_status CHECK (status IN ('RESERVED', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT FK_reservation_table FOREIGN KEY (table_id) REFERENCES dbo.restaurant_table(id),
    CONSTRAINT FK_reservation_user FOREIGN KEY (user_id) REFERENCES dbo.users(id)
);

CREATE TABLE dbo.dish (
    id int IDENTITY(1,1) NOT NULL PRIMARY KEY,
    user_id int NULL,
    category_id int NULL,
    name nvarchar(100) NOT NULL,
    description nvarchar(max) NOT NULL,
    image varchar(255) NOT NULL,
    price int NULL CONSTRAINT DF_dish_price DEFAULT 0,
    time_prepare int NOT NULL,
    material nvarchar(max) NOT NULL,
    active bit NULL CONSTRAINT DF_dish_active DEFAULT 1,
    CONSTRAINT FK_dish_user FOREIGN KEY (user_id) REFERENCES dbo.users(id),
    CONSTRAINT FK_dish_category FOREIGN KEY (category_id) REFERENCES dbo.category(id)
);

CREATE TABLE dbo.orders (
    id int IDENTITY(1,1) NOT NULL PRIMARY KEY,
    user_id int NULL,
    reservation_id int NULL,
    created_at datetime2(0) NULL CONSTRAINT DF_orders_created_at DEFAULT SYSDATETIME(),
    payment_method varchar(8) NULL,
    total_price int NULL CONSTRAINT DF_orders_total_price DEFAULT 0,
    status_pay varchar(9) NULL,
    status_order varchar(9) NULL,
    transaction_id varchar(45) NULL,
    CONSTRAINT UQ_orders_reservation_id UNIQUE (reservation_id),
    CONSTRAINT CK_orders_payment_method CHECK (payment_method IN ('MOMO', 'ZALO_PAY', 'CASH')),
    CONSTRAINT CK_orders_status_pay CHECK (status_pay IN ('CANCELED', 'PENDING', 'COMPLETED')),
    CONSTRAINT CK_orders_status_order CHECK (status_order IN ('PENDING', 'COMPLETED')),
    CONSTRAINT FK_orders_user FOREIGN KEY (user_id) REFERENCES dbo.users(id),
    CONSTRAINT FK_orders_reservation FOREIGN KEY (reservation_id) REFERENCES dbo.reservation(id)
);

CREATE TABLE dbo.order_detail (
    id int IDENTITY(1,1) NOT NULL PRIMARY KEY,
    order_id int NULL,
    dish_id int NULL,
    quantity int NULL CONSTRAINT DF_order_detail_quantity DEFAULT 1,
    unit_price int NOT NULL,
    CONSTRAINT FK_order_detail_order FOREIGN KEY (order_id) REFERENCES dbo.orders(id),
    CONSTRAINT FK_order_detail_dish FOREIGN KEY (dish_id) REFERENCES dbo.dish(id)
);

CREATE TABLE dbo.rating (
    id int IDENTITY(1,1) NOT NULL PRIMARY KEY,
    user_id int NULL,
    dish_id int NULL,
    point int NOT NULL,
    created_at datetime2(0) NULL CONSTRAINT DF_rating_created_at DEFAULT SYSDATETIME(),
    content nvarchar(max) NULL,
    CONSTRAINT FK_rating_user FOREIGN KEY (user_id) REFERENCES dbo.users(id),
    CONSTRAINT FK_rating_dish FOREIGN KEY (dish_id) REFERENCES dbo.dish(id)
);
GO

CREATE INDEX IX_reservation_table_id ON dbo.reservation(table_id);
CREATE INDEX IX_reservation_user_id ON dbo.reservation(user_id);
CREATE INDEX IX_dish_user_id ON dbo.dish(user_id);
CREATE INDEX IX_dish_category_id ON dbo.dish(category_id);
CREATE INDEX IX_orders_user_id ON dbo.orders(user_id);
CREATE INDEX IX_order_detail_order_id ON dbo.order_detail(order_id);
CREATE INDEX IX_order_detail_dish_id ON dbo.order_detail(dish_id);
CREATE INDEX IX_rating_user_id ON dbo.rating(user_id);
CREATE INDEX IX_rating_dish_id ON dbo.rating(dish_id);
GO

SET IDENTITY_INSERT dbo.users ON;
INSERT INTO dbo.users (id, username, password, first_name, last_name, phone, avatar, user_role, active, email) VALUES
(1,'admin','$2a$10$ZI1RXsvWPp.uM/y2JvwsB.B2OAaXW2Hl9tPqEsnL3rCtV6iFCTVEK',N'Nguyễn',N'Quản Trị','0901234567','https://res.cloudinary.com/dpl8syyb9/image/upload/v1774107595/dqu87moys1yoyhvmcjkp.png','ROLE_ADMIN',0,''),
(2,'khach1','$2a$10$ZI1RXsvWPp.uM/y2JvwsB.B2OAaXW2Hl9tPqEsnL3rCtV6iFCTVEK',N'Trần',N'Khách Một','0902345678','https://res.cloudinary.com/dpl8syyb9/image/upload/v1774107595/dqu87moys1yoyhvmcjkp.png','ROLE_CHEF',1,''),
(3,'khach2','$2a$10$ZI1RXsvWPp.uM/y2JvwsB.B2OAaXW2Hl9tPqEsnL3rCtV6iFCTVEK',N'Lê',N'Khách Hai','0903456789','https://res.cloudinary.com/dpl8syyb9/image/upload/v1774107595/dqu87moys1yoyhvmcjkp.png','ROLE_CHEF',1,''),
(4,'bep1','$2a$10$ZI1RXsvWPp.uM/y2JvwsB.B2OAaXW2Hl9tPqEsnL3rCtV6iFCTVEK',N'Phạm',N'Đầu Bếp Nhất','0904567890','https://res.cloudinary.com/dpl8syyb9/image/upload/v1774107595/dqu87moys1yoyhvmcjkp.png','ROLE_CHEF',1,''),
(5,'bep2','$2a$10$ZI1RXsvWPp.uM/y2JvwsB.B2OAaXW2Hl9tPqEsnL3rCtV6iFCTVEK',N'Vũ',N'Đầu Bếp Nhì','0905678901','https://res.cloudinary.com/dpl8syyb9/image/upload/v1774107595/dqu87moys1yoyhvmcjkp.png','ROLE_CHEF',0,''),
(6,'canh','$2a$10$ZI1RXsvWPp.uM/y2JvwsB.B2OAaXW2Hl9tPqEsnL3rCtV6iFCTVEK',N'canh',N'huynh','0969293472','https://res.cloudinary.com/dpl8syyb9/image/upload/v1775355990/l5gfpdyfajuzf1xdacoe.png','ROLE_USER',0,''),
(7,'khach3','$2a$10$ZI1RXsvWPp.uM/y2JvwsB.B2OAaXW2Hl9tPqEsnL3rCtV6iFCTVEK',N'Đinh',N'Khách Ba','0911111111','https://res.cloudinary.com/demo/image.png','ROLE_USER',1,''),
(8,'khach4','$2a$10$ZI1RXsvWPp.uM/y2JvwsB.B2OAaXW2Hl9tPqEsnL3rCtV6iFCTVEK',N'Lý',N'Khách Bốn','0922222222','https://res.cloudinary.com/demo/image.png','ROLE_USER',1,''),
(9,'khach5','$2a$10$ZI1RXsvWPp.uM/y2JvwsB.B2OAaXW2Hl9tPqEsnL3rCtV6iFCTVEK',N'Vương',N'Khách Năm','0933333333','https://res.cloudinary.com/demo/image.png','ROLE_USER',1,''),
(10,'khach6','$2a$10$ZI1RXsvWPp.uM/y2JvwsB.B2OAaXW2Hl9tPqEsnL3rCtV6iFCTVEK',N'Mai',N'Khách Sáu','0944444444','https://res.cloudinary.com/demo/image.png','ROLE_USER',1,''),
(11,'khach7','$2a$10$ZI1RXsvWPp.uM/y2JvwsB.B2OAaXW2Hl9tPqEsnL3rCtV6iFCTVEK',N'Châu',N'Khách Bảy','0955555555','https://res.cloudinary.com/demo/image.png','ROLE_USER',1,''),
(12,'khach8','$2a$10$ZI1RXsvWPp.uM/y2JvwsB.B2OAaXW2Hl9tPqEsnL3rCtV6iFCTVEK',N'Bùi',N'Khách Tám','0966666666','https://res.cloudinary.com/demo/image.png','ROLE_USER',1,''),
(13,'khach9','$2a$10$ZI1RXsvWPp.uM/y2JvwsB.B2OAaXW2Hl9tPqEsnL3rCtV6iFCTVEK',N'Dương',N'Khách Chín','0977777777','https://res.cloudinary.com/demo/image.png','ROLE_USER',1,''),
(14,'khach10','$2a$10$ZI1RXsvWPp.uM/y2JvwsB.B2OAaXW2Hl9tPqEsnL3rCtV6iFCTVEK',N'Đỗ',N'Khách Mười','0988888888','https://res.cloudinary.com/demo/image.png','ROLE_USER',1,''),
(15,'bep3','$2a$10$ZI1RXsvWPp.uM/y2JvwsB.B2OAaXW2Hl9tPqEsnL3rCtV6iFCTVEK',N'Trịnh',N'Đầu Bếp Ba','0999999999','https://res.cloudinary.com/demo/image.png','ROLE_CHEF',1,''),
(16,'bep4','$2a$10$ZI1RXsvWPp.uM/y2JvwsB.B2OAaXW2Hl9tPqEsnL3rCtV6iFCTVEK',N'Hồ',N'Đầu Bếp Bốn','0900000000','https://res.cloudinary.com/demo/image.png','ROLE_CHEF',1,'');
SET IDENTITY_INSERT dbo.users OFF;

SET IDENTITY_INSERT dbo.category ON;
INSERT INTO dbo.category (id, name) VALUES
(1,N'Món Chính'),(2,N'Tráng Miệng'),(3,N'Nước Uống');
SET IDENTITY_INSERT dbo.category OFF;

SET IDENTITY_INSERT dbo.restaurant_table ON;
INSERT INTO dbo.restaurant_table (id, capacity, table_number, location, active) VALUES
(1,2,'T01',NULL,1),(2,4,'T02',NULL,1),(3,6,'T03',NULL,1),(4,2,'T04',NULL,1),(5,4,'T05',NULL,1),(6,8,'T06',NULL,1),(7,2,'T07',NULL,1),(8,4,'T08',NULL,1),(9,10,'VIP01',N'Tầng 2',1),(10,10,'VIP02',N'Tầng 2',1),(11,6,'T09',NULL,1),(12,6,'T10',NULL,1),(13,2,'T11',NULL,1);
SET IDENTITY_INSERT dbo.restaurant_table OFF;

SET IDENTITY_INSERT dbo.reservation ON;
INSERT INTO dbo.reservation (id, user_id, table_id, start_time, end_time, created_at, number_people, status, customer_name) VALUES
(1,2,1,'2026-04-10 18:00:00','2026-04-10 20:00:00','2026-04-04 21:39:23',2,'COMPLETED',NULL),
(2,3,2,'2026-04-11 19:00:00','2026-04-11 21:00:00','2026-04-04 21:39:23',4,'COMPLETED',NULL),
(3,NULL,2,'2026-05-30 15:34:33','2026-05-30 17:34:33','2026-05-30 15:34:33',1,'COMPLETED',N'Cong'),
(4,NULL,1,'2026-05-30 15:35:34','2026-05-30 17:35:34','2026-05-30 15:35:34',1,'COMPLETED',N'1'),
(6,NULL,1,'2026-05-30 15:44:54','2026-05-30 17:44:54','2026-05-30 15:44:54',2,'COMPLETED',N'Cozg'),
(7,NULL,1,'2026-05-30 15:45:21','2026-05-30 17:45:21','2026-05-30 15:45:21',1,'COMPLETED',N'2'),
(8,NULL,1,'2026-05-30 15:45:30','2026-05-30 17:45:30','2026-05-30 15:45:30',1,'COMPLETED',N'3');
SET IDENTITY_INSERT dbo.reservation OFF;

SET IDENTITY_INSERT dbo.dish ON;
INSERT INTO dbo.dish (id, user_id, category_id, name, description, image, price, time_prepare, material, active) VALUES
(1,4,1,N'Bò Bít Tết',N'Thăn ngoại bò tươi','https://res.cloudinary.com/dpl8syyb9/image/upload/q_auto/f_auto/v1775356448/Screenshot_2026-04-05_093350_kggvyu.png',250000,20,N'Thịt bò, muối, tiêu, bơ',1),
(2,5,2,N'Bánh Flan',N'Bánh mềm béo ngậy','https://res.cloudinary.com/dpl8syyb9/image/upload/q_auto/f_auto/v1775356448/Screenshot_2026-04-05_093338_rnktnb.png',35000,10,N'Trứng, sữa, caramel',1),
(3,4,3,N'Nước Ép Cam',N'Cam vắt tươi','https://res.cloudinary.com/dpl8syyb9/image/upload/q_auto/f_auto/v1775356448/Screenshot_2026-04-05_093324_u5pfqp.png',40000,5,N'Cam tươi, đường',1),
(4,4,1,N'Gỏi Ngó Sen',N'Khai vị nhẹ nhàng, thanh mát','https://res.cloudinary.com/dddils3j0/image/upload/v1780201517/Screenshot_2026-05-31_112443_el80je.png',85000,10,N'Ngó sen, tôm, thịt ba chỉ, đậu phộng',1),
(5,5,1,N'Tôm Hùm Nướng Bơ Tỏi',N'Tôm hùm tươi sống nướng bơ tỏi','https://res.cloudinary.com/dddils3j0/image/upload/v1780201517/Screenshot_2026-05-31_112424_qxvzux.png',850000,25,N'Tôm hùm, bơ, tỏi',1),
(6,4,1,N'Đậu Hũ Tứ Xuyên',N'Đậu hũ non sốt cay','https://res.cloudinary.com/dddils3j0/image/upload/v1780201517/Screenshot_2026-05-31_112402_p5fjrv.png',55000,15,N'Đậu hũ non, nấm, sa tế',1),
(7,5,1,N'Lẩu Thái Tomyum',N'Lẩu chua cay hải sản','https://res.cloudinary.com/dddils3j0/image/upload/v1780201518/Screenshot_2026-05-31_112341_gfriq5.png',350000,20,N'Hải sản, nấm, nước cốt dừa, lá chanh',1),
(8,4,1,N'Sườn Nướng BBQ',N'Sườn heo nướng sốt BBQ','https://res.cloudinary.com/dddils3j0/image/upload/v1780201517/Screenshot_2026-05-31_112316_fnrotg.png',180000,20,N'Sườn non, sốt BBQ',1),
(9,5,1,N'Salad Cá Hồi',N'Salad cá hồi hun khói sốt chanh dây','https://res.cloudinary.com/dddils3j0/image/upload/v1780201517/Screenshot_2026-05-31_112301_wbh3t9.png',120000,10,N'Cá hồi, xà lách, cà chua bi, chanh dây',1),
(10,4,1,N'Mực Xào Sa Tế',N'Mực ống tươi xào cay','https://res.cloudinary.com/dddils3j0/image/upload/v1780201517/Screenshot_2026-05-31_112241_ptrown.png',140000,15,N'Mực, sa tế, hành tây',1),
(11,5,1,N'Canh Tom Yum',N'Canh chua cay kiểu Thái','https://res.cloudinary.com/dddils3j0/image/upload/v1780201517/Screenshot_2026-05-31_112220_lqdggb.png',95000,15,N'Tôm, nấm rơm, sả, ớt',1),
(12,4,3,N'Bia Heineken',N'Bia chai ướp lạnh','https://res.cloudinary.com/dddils3j0/image/upload/v1780201516/Screenshot_2026-05-31_112200_xwybsv.png',25000,2,N'Bia',1),
(13,5,2,N'Chè Khúc Bạch',N'Chè thanh mát giải nhiệt','https://res.cloudinary.com/dddils3j0/image/upload/v1780201517/Screenshot_2026-05-31_112141_-_Copy_uhi3ic.png',45000,5,N'Sữa tươi, phô mai, hạnh nhân, nhãn',1);
SET IDENTITY_INSERT dbo.dish OFF;

SET IDENTITY_INSERT dbo.orders ON;
INSERT INTO dbo.orders (id, user_id, reservation_id, created_at, payment_method, total_price, status_pay, status_order, transaction_id) VALUES
(1,2,1,'2026-04-04 21:39:23','MOMO',290000,'COMPLETED','COMPLETED',NULL),
(2,3,2,'2026-04-04 21:39:23','CASH',70000,'COMPLETED','PENDING',NULL),
(3,6,NULL,'2026-05-31 10:39:38','MOMO',75000,'COMPLETED',NULL,NULL),
(4,6,NULL,'2026-05-31 10:43:56','MOMO',75000,'CANCELED',NULL,'4754065079'),
(5,5,NULL,'2026-05-31 11:03:33','CASH',75000,'COMPLETED',NULL,NULL),
(6,4,NULL,'2026-05-31 11:33:45','CASH',275000,'COMPLETED',NULL,NULL);
SET IDENTITY_INSERT dbo.orders OFF;

SET IDENTITY_INSERT dbo.order_detail ON;
INSERT INTO dbo.order_detail (id, order_id, dish_id, quantity, unit_price) VALUES
(1,1,1,1,250000),(2,1,3,1,40000),(3,2,2,2,35000),(4,3,3,1,40000),(5,3,2,1,35000),(6,4,3,1,40000),(7,4,2,1,35000),(8,5,3,1,40000),(9,5,2,1,35000),(10,6,10,1,140000),(11,6,11,1,95000),(12,6,3,1,40000);
SET IDENTITY_INSERT dbo.order_detail OFF;

SET IDENTITY_INSERT dbo.rating ON;
INSERT INTO dbo.rating (id, user_id, dish_id, point, created_at, content) VALUES
(1,2,1,5,'2026-04-04 21:39:23',N'Bò mềm, sốt ngon'),
(2,3,2,4,'2026-04-04 21:39:23',N'Bánh hơi ngọt');
SET IDENTITY_INSERT dbo.rating OFF;
GO
