# BÁO CÁO TỔNG THỂ DỰ ÁN: RIKKEI CINEMA NỀN TẢNG ĐẶT VÉ TOÀN DIỆN

Chào mừng bạn đến với tài liệu báo cáo tổng thể dự án **Rikkei Cinema**. Tài liệu này tổng hợp toàn bộ kết quả thực hiện của dự án qua 3 phần chính bao gồm: **Tái cấu trúc mã nguồn (Refactoring)**, **Bảo mật & Xử lý lỗi hệ thống (Security & Exception Handling)**, và **Phân tích & Thiết kế hệ thống với AI (System Analysis & Design)**.

---

## 📋 MỤC LỤC
1. [Tổng quan cấu trúc thư mục](#-tổng-quan-cấu-trúc-thư-mục)
2. [Phần 1: Tái cấu trúc mã nguồn (Refactoring TicketingService)](#-phần-1-tái-cấu-trúc-mã-nguồn-refactoring-ticketingservice)
   - [Đặt vấn đề & Vi phạm nguyên lý SOLID](#đặt-vấn-đề--vi-phạm-nguyên-lý-solid)
   - [Giải pháp thiết kế & Mẫu thiết kế áp dụng](#giải-pháp-thiết-kế--mẫu-thiết-kế-áp-dụng)
   - [Cấu trúc mã nguồn sau tái cấu trúc](#cấu-trúc-mã-nguồn-sau-tái-cấu-trúc)
   - [So sánh trước và sau khi Refactor](#so-sánh-trước-và-sau-khi-refactor)
3. [Phần 2: Bảo mật & Xử lý Exception JWT tập trung](#-phần-2-bảo-mật--xử-lý-exception-jwt-tập-trung)
   - [Nguyên nhân gây lỗi HTTP 500](#nguyên-nhân-gây-lỗi-http-500)
   - [Giải pháp kiến trúc xử lý lỗi tập trung](#giải-pháp-kiến-trúc-xử-lý-lỗi-tập-trung)
   - [Cấu trúc luồng xử lý của Filter Chain](#cấu-trúc-luồng-xử-lý-của-filter-chain)
4. [Phần 3: Phân tích & Thiết kế hệ thống Rikkei Cinema với AI](#-phần-3-phân-tích--thiết-kế-hệ-thống-rikkei-cinema-với-ai)
   - [Đề xuất giải pháp công nghệ (Tech Stack)](#đề-xuất-giải-pháp-công-nghệ-tech-stack)
   - [Nhận xét & Phản biện giải pháp](#nhận-xét--phản-biện-giải-pháp)
   - [Bóc tách nghiệp vụ & Phân tích thực thể (13 Modules)](#bóc-tách-nghiệp-vụ--phân-tích-thực-thể-13-modules)
   - [Danh sách bản vẽ ERD chi tiết (14 Diagrams)](#danh-sách-bản-vẽ-erd-chi-tiết-14-diagrams)

---

## 📂 TỔNG QUAN CẤU TRÚC THƯ MỤC

Dự án được tổ chức chặt chẽ theo cấu trúc phân mô-đun rõ ràng:

```bash
HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/
├── README.md                      # Báo cáo tổng thể dự án (Tài liệu này)
├── PROMPT_HISTORY.md              # Báo cáo lịch sử prompt và kỹ thuật Prompt Engineering
├── temp.txt                       # Yêu cầu gốc của dự án
├── docs/                          # Thư mục chứa 14 bản vẽ sơ đồ ERD chi tiết dạng ảnh
│   ├── overal-system.png          # Sơ đồ quan hệ thực thể tổng quát hệ thống
│   ├── auth.png                   # Module Xác thực và Người dùng
│   ├── cinema.png                 # Module Rạp chiếu phim
│   ├── movie.png                  # Module Quản lý Phim
│   ├── showtime.png               # Module Lịch chiếu
│   ├── pricing.png                # Module Cấu hình Giá
│   ├── booking.png                # Module Đặt vé
│   ├── food-beverage.png          # Module Combo đồ ăn uống
│   ├── payment.png                # Module Thanh toán
│   ├── promotion.png              # Module Khuyến mãi
│   ├── membership.png             # Module Thành viên & Tích điểm
│   ├── notification.png           # Module Thông báo
│   ├── audit-log.png              # Module Nhật ký hệ thống
│   └── system-config.png          # Module Cấu hình hệ thống
├── prompt-chain/                  # Lưu trữ các prompt tối ưu chuẩn cấu trúc 5 thành phần
│   ├── part-1/
│   │   └── prompt_part-1.txt      # Prompt phục vụ Phần 1 (Refactor Java Class)
│   ├── part-2/
│   │   └── prompt_part-2.txt      # Prompt phục vụ Phần 2 (Spring Security Exception Handling)
│   └── part-3/
│       ├── prompt-1_part-3.txt    # Prompt 3.1: Đề xuất Tech Stack
│       ├── prompt-2_part-3.txt    # Prompt 3.2: Phân tích Thực thể Database
│       └── prompt-3_part-3.txt    # Prompt 3.3: Sinh mã ERD (Mermaid/PlantUML)
└── src/                           # Mã nguồn triển khai dự án
    ├── refactoring/               # Mã nguồn Java sau khi Refactor class TicketingService
    │   ├── discount/              # Interface & Các Class chiến lược khuyến mãi (Strategy)
    │   ├── pricing/               # Interface & Các Class chiến lược định giá ghế (Strategy)
    │   ├── event/                 # Định nghĩa Event và Publisher
    │   ├── listener/              # Các Event Listeners (Observer) xử lý tích điểm, thông báo
    │   ├── registry/              # Bộ đăng ký quản lý động các chiến lược (Registry Pattern)
    │   ├── model/                 # Các thực thể dữ liệu mô phỏng (User, ShowTime, Seat, Ticket...)
    │   ├── TicketingService.java  # Lớp xử lý nghiệp vụ đặt vé chính đã được tinh gọn
    │   └── TicketingServiceTest.java # Bộ kiểm thử JUnit 5 kiểm chứng tất cả kịch bản logic
    ├── security/                  # Mã nguồn xử lý JWT Exception tập trung
    │   ├── ExceptionHandlerFilter.java # Filter bắt ngoại lệ ở đầu chuỗi Filter Chain
    │   ├── JwtAuthenticationEntryPoint.java # Điểm xử lý lỗi xác thực Spring Security
    │   ├── JwtAuthenticationFilter.java     # Filter xác thực JWT chính
    │   └── SecurityConfiguration.java       # Cấu hình Spring Security bảo mật hệ thống
    └── analysis-and-design-system/          # Kết quả phân tích hệ thống tự động từ AI
        ├── solution.txt           # Giải pháp Tech Stack và Lập luận phản biện
        └── entities.txt           # Danh sách thực thể và mô tả quan hệ tổng quát
```

---

## 🛠️ PHẦN 1: TÁI CẤU TRÚC MÃ NGUỒN (REFACTORING TICKETINGSERVICE)

### Đặt vấn đề & Vi phạm nguyên lý SOLID
Mã nguồn Java ban đầu của lớp `TicketingService` chứa một phương thức duy nhất `bookTicket` xử lý toàn bộ các công việc sau:
1. Duyệt qua danh sách ghế và tính toán phụ thu theo loại ghế (VIP, SWEETBOX, Standard) bằng cấu trúc `if-else`.
2. Kiểm tra mã giảm giá và áp dụng chiết khấu (STUDENT, FESTIVAL) bằng cấu trúc `if-else`.
3. Tính toán điểm thưởng tích lũy của người dùng (`loyaltyPoints = total / 10000`).
4. Gửi thông báo đẩy (`System.out.println("Push notification...")`).
5. Tạo và trả về đối tượng `Ticket`.

**Hậu quả thiết kế**:
* **Vi phạm Single Responsibility Principle (SRP)**: Lớp `TicketingService` có quá nhiều lý do để thay đổi (thay đổi giá ghế, thêm loại khuyến mãi mới, đổi cách tích điểm, thay phương thức gửi thông báo).
* **Vi phạm Open/Closed Principle (OCP)**: Cứ mỗi khi rạp bổ sung thêm loại ghế mới (ví dụ ghế giường nằm Couple) hoặc chiến dịch khuyến mãi mới, lập trình viên buộc phải chỉnh sửa trực tiếp vào mã nguồn của lớp `TicketingService`, có nguy cơ phá vỡ các chức năng cũ đang chạy ổn định.
* **Tight Coupling (Liên kết chặt chẽ)**: Việc gọi trực tiếp các dòng lệnh in ra màn hình hoặc thay đổi trực tiếp điểm của `user` khiến lớp khó viết Unit Test độc lập.

### Giải pháp thiết kế & Mẫu thiết kế áp dụng
Để giải quyết triệt để các vấn đề trên, mã nguồn đã được tách biệt thành các thành phần chuyên biệt bằng cách áp dụng 3 mẫu thiết kế (Design Patterns) kinh điển:

1. **Strategy Pattern (Mẫu chiến lược) cho Định giá ghế**:
   Định nghĩa interface `SeatPricingStrategy` và các class hiện thực:
   - `StandardPricingStrategy` (Giá gốc)
   - `VipPricingStrategy` (Giá gốc + 20,000)
   - `SweetboxPricingStrategy` (Giá gốc + 50,000)
2. **Strategy Pattern cho Khuyến mãi**:
   Định nghĩa interface `DiscountStrategy` và các class hiện thực:
   - `NoDiscountStrategy` (Không giảm)
   - `StudentDiscountStrategy` (Giảm 10%)
   - `FestivalDiscountStrategy` (Giảm 40,000)
3. **Registry Pattern (Mẫu đăng ký) để quản lý động các chiến lược**:
   Lớp `StrategyRegistry` chịu trách nhiệm lưu trữ và cung cấp động các Strategy dựa trên mã định danh (Ví dụ: tên loại ghế `"VIP"` hoặc mã giảm giá `"FESTIVAL"`), giúp loại bỏ hoàn toàn các câu lệnh điều kiện `if-else` lồng nhau.
4. **Observer Pattern (Mẫu quan sát) / Event-Driven cho tác vụ phụ trợ**:
   - Khi giao dịch đặt vé thành công, một sự kiện `BookingCompletedEvent` được phát ra thông qua `BookingEventPublisher`.
   - Các lớp lắng nghe sự kiện (`LoyaltyPointsListener` và `PushNotificationListener`) sẽ tự động đón nhận sự kiện này để cộng điểm tích lũy cho người dùng và gửi thông báo, chạy hoàn toàn bất đồng bộ hoặc tách biệt logic khỏi luồng đặt vé chính.

### Cấu trúc mã nguồn sau tái cấu trúc
Chi tiết mã nguồn mới nằm trong [src/refactoring/](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/src/refactoring/):
* **[TicketingService.java](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/src/refactoring/TicketingService.java)**: Chỉ còn chứa các dòng lệnh điều hướng sạch sẽ:
  ```java
  public Ticket bookTicket(User user, ShowTime show, List<Seat> seats, String discountCode) {
      // 1. Tính tổng giá vé cơ sở & phụ thu theo loại ghế bằng dynamic strategies
      double total = seats.stream()
              .mapToDouble(seat -> priceRegistry.getStrategy(seat.getType()).calculatePrice(show.getBasePrice()))
              .sum();
      
      // 2. Áp dụng chiến lược giảm giá dynamic
      DiscountStrategy discountStrategy = discountRegistry.getStrategy(discountCode);
      double finalTotal = discountStrategy.applyDiscount(total);
      
      Ticket ticket = new Ticket(user, show, seats, finalTotal);
      
      // 3. Phát sự kiện đặt vé thành công (Event-Driven)
      eventPublisher.publish(new BookingCompletedEvent(ticket));
      
      return ticket;
  }
  ```
* **[TicketingServiceTest.java](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/src/refactoring/TicketingServiceTest.java)**: Chứa bộ unit test kiểm thử toàn bộ các tình huống nghiệp vụ:
  - **Happy Path**: Đặt ghế Standard/VIP/Sweetbox có hoặc không áp dụng mã giảm giá, kiểm tra tính toán tiền chính xác và điểm tích lũy cộng đúng.
  - **Edge Cases**: Mã giảm giá không tồn tại hoặc rỗng, danh sách đặt ghế trống.
  - **Exception Path**: Xử lý ngoại lệ khi lỗi hệ thống gửi thông báo nhưng không làm ảnh hưởng đến giao dịch ghi nhận vé chính.

### So sánh trước và sau khi Refactor

| Tiêu chí | Trước khi Refactor | Sau khi Refactor |
| :--- | :--- | :--- |
| **Tính tuân thủ SRP** | **Kém**: Một lớp làm cả tính giá, giảm giá, tích điểm và thông báo. | **Tốt**: Mỗi lớp chỉ giữ một trách nhiệm duy nhất. |
| **Tính tuân thủ OCP** | **Vi phạm**: Thêm loại ghế hay khuyến mãi phải sửa đổi mã nguồn chính. | **Đạt**: Thêm chiến lược mới chỉ cần tạo Class mới kế thừa và đăng ký vào Registry mà không chạm vào code lõi. |
| **Tính kết hợp (Coupling)** | **Chặt chẽ (Tight)**: Khó tái sử dụng và kiểm thử độc lập. | **Lỏnglez (Loose)**: Giao tiếp qua Interface và Sự kiện. |
| **Mức độ phức tạp (Cyclomatic Complexity)** | **Cao**: Nhiều cấu trúc `if-else` lồng nhau. | **Thấp**: Không còn `if-else`, code viết dạng declarative/functional. |
| **Khả năng viết Unit Test** | **Khó**: Không thể mock riêng lẻ việc gửi thông báo hay tích lũy điểm. | **Dễ**: Mọi thành phần đều có thể được giả lập (mocked) dễ dàng. |

---

## 🔒 PHẦN 2: BẢO MẬT & XỬ LÝ EXCEPTION JWT TẬP TRUNG

### Nguyên nhân gây lỗi HTTP 500
Trong cấu trúc ứng dụng Spring Boot sử dụng Spring Security, khi Client gửi lên một JWT Token bị sửa đổi hoặc sai chữ ký, thư viện JJWT sẽ ném ra ngoại lệ `io.jsonwebtoken.security.SignatureException` tại lớp filter `JwtAuthenticationFilter`. 

**Tại sao `@ControllerAdvice` không bắt được lỗi này?**
* **Vòng đời Request (Request Lifecycle)**: Filter Chain nằm ở tầng Servlet Container (Tomcat), đứng trước và bao bọc toàn bộ Spring MVC Servlet (`DispatcherServlet`).
* `@ControllerAdvice` và `@ExceptionHandler` là các tính năng của Spring Web MVC, chúng chỉ hoạt động khi Request đã đi qua Filter Chain và vào đến vùng quản lý của `DispatcherServlet`.
* Do ngoại lệ `SignatureException` bị ném ra trước khi request chạm tới `DispatcherServlet`, cơ chế `@ControllerAdvice` hoàn toàn bất lực. Ngoại lệ không được xử lý sẽ bong bóng ngược lên Servlet Container và Tomcat sẽ tự động trả về phản hồi mặc định **HTTP 500 Internal Server Error** kèm log crash hệ thống, để lộ thông tin nhạy cảm.

### Giải pháp kiến trúc xử lý lỗi tập trung
Để giải quyết triệt để và trả về mã lỗi **HTTP 401 Unauthorized** kèm định dạng JSON chuẩn hóa:
`{"error": "UNAUTHORIZED", "message": "<Chi tiết thông báo lỗi>"}`

Dự án đã áp dụng kết hợp 2 giải pháp chuẩn kiến trúc Spring Security:

1. **[ExceptionHandlerFilter.java](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/src/security/ExceptionHandlerFilter.java)**:
   - Filter này được đặt ở đầu chuỗi Filter Chain, ngay trước `JwtAuthenticationFilter`.
   - Nó bao bọc lời gọi `filterChain.doFilter(request, response)` bằng một khối `try-catch`.
   - Khi `JwtAuthenticationFilter` ném ra bất kỳ Exception nào liên quan đến JWT (như `SignatureException`, `ExpiredJwtException`, `MalformedJwtException`), `ExceptionHandlerFilter` sẽ bắt lại và trực tiếp ghi đè đối tượng JSON chuẩn hóa vào `HttpServletResponse`.
2. **[JwtAuthenticationEntryPoint.java](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/src/security/JwtAuthenticationEntryPoint.java)**:
   - Hiện thực interface `AuthenticationEntryPoint` của Spring Security để xử lý các yêu cầu không có quyền truy cập (thiếu Token hoàn toàn) khi truy cập vào các tài nguyên được bảo vệ.
3. **[SecurityConfiguration.java](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/src/security/SecurityConfiguration.java)**:
   - Đăng ký `ExceptionHandlerFilter` đứng trước `JwtAuthenticationFilter`.
   - Cấu hình `.exceptionHandling(ex -> ex.authenticationEntryPoint(jwtAuthenticationEntryPoint))`.

### Cấu trúc luồng xử lý của Filter Chain

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant ExceptionHandlerFilter
    participant JwtAuthenticationFilter
    participant SecurityContextHolder
    participant DispatcherServlet

    Client->>ExceptionHandlerFilter: Gửi Request + JWT Token (Lỗi chữ ký)
    Note over ExceptionHandlerFilter: Bắt đầu try block
    ExceptionHandlerFilter->>JwtAuthenticationFilter: Chuyển tiếp Request (doFilter)
    Note over JwtAuthenticationFilter: Jwts.parser().parseClaimsJws(token)
    Note over JwtAuthenticationFilter: Ném SignatureException!
    JwtAuthenticationFilter-->>ExceptionHandlerFilter: Bong bóng Exception ngược lại
    Note over ExceptionHandlerFilter: Catch SignatureException
    Note over ExceptionHandlerFilter: Định dạng JSON 401 & ghi vào Response
    ExceptionHandlerFilter-->>Client: Trả về HTTP 401 {"error": "UNAUTHORIZED", ...}
    
    Note over Client, DispatcherServlet: Luồng thành công (Token hợp lệ)
    Client->>ExceptionHandlerFilter: Gửi Request + JWT Token (Hợp lệ)
    ExceptionHandlerFilter->>JwtAuthenticationFilter: Chuyển tiếp (doFilter)
    Note over JwtAuthenticationFilter: Xác thực thành công
    JwtAuthenticationFilter->>SecurityContextHolder: Lưu Authentication
    JwtAuthenticationFilter->>DispatcherServlet: Chuyển tiếp vào Controller
    DispatcherServlet-->>Client: Trả về HTTP 200 OK
```

---

## 📊 PHẦN 3: PHÂN TÍCH & THIẾT KẾ HỆ THỐNG RIKKEI CINEMA VỚI AI

### Đề xuất giải pháp công nghệ (Tech Stack)

Để xây dựng một hệ thống bán vé rạp chiếu phim quy mô lớn có tính chất thời gian thực (Real-time) và nhất quán dữ liệu giao dịch cao, bộ Tech Stack đề xuất bao gồm:

* **Backend**: **Java 21** kết hợp **Spring Boot 3** (Lựa chọn hàng đầu cho hệ thống doanh nghiệp, tính ổn định cao, quản lý transaction ACID chặt chẽ).
* **Frontend**: **Next.js 14** + **React** + **Tailwind CSS** (Hỗ trợ Server-Side Rendering (SSR) giúp SEO lịch chiếu tối đa, tối ưu tốc độ load trang).
* **Database**: **PostgreSQL 16** (Cơ sở dữ liệu quan hệ mạnh mẽ, hỗ trợ tốt các ràng buộc khóa ngoại, ACID chuẩn chỉnh cho giao dịch đặt vé).
* **Cache & Distributed Lock**: **Redis Cluster** (Dùng để cache thông tin phim, lịch chiếu và sử dụng **Redis Distributed Lock (Redisson)** để thực hiện việc khóa giữ ghế tạm thời nhanh chóng).
* **Real-time Engine**: **Native WebSocket** kết hợp **Redis Pub/Sub** (Đồng bộ tức thời trạng thái "Đang giữ" của ghế đến màn hình của tất cả các khách hàng khác đang xem cùng suất chiếu với độ trễ <100ms).
* **Message Queue**: **Apache Kafka** (Xử lý bất đồng bộ các tác vụ phụ trợ sau khi đặt vé thành công như gửi email xác nhận vé, gửi push notification, tính điểm loyalty và tạo hóa đơn).
* **DevOps & Infrastructure**: **Docker** + **Kubernetes (AWS EKS)** (Đóng gói ứng dụng và tự động mở rộng quy mô khi có đợt cao điểm mở bán phim bom tấn).

### Nhận xét & Phản biện giải pháp
* **Điểm mạnh**:
  - Việc kết hợp **PostgreSQL** (ACID) cho giao dịch và **Redis** (In-memory) cho các tác vụ khóa ghế tạm thời giúp tối ưu hóa hiệu năng hệ thống. Cơ sở dữ liệu chính không bị nghẽn (bottleneck) khi hàng nghìn người cùng click chọn ghế trong cùng một thời điểm.
  - Sử dụng **WebSocket + Redis Pub/Sub** là giải pháp đồng bộ real-time chuẩn hóa, có thể scale ngang (horizontal scaling) nhiều node server dễ dàng so với giải pháp WebSocket thông thường lưu session tại RAM của một instance đơn lẻ.
* **Điểm cần lưu ý (Phản biện)**:
  - Sự góp mặt của **Kafka** và **Kubernetes** làm tăng đáng kể độ phức tạp trong vận hành hạ tầng (Ops overhead). Đội ngũ phát triển cần có kỹ sư DevOps chuyên sâu để thiết lập và giám sát.
  - Cơ chế Giữ ghế tạm thời (Holding Seat) cần có một thời gian sống nhất định (**TTL - Time To Live**, đề xuất là 5-10 phút). Nếu khách hàng đóng tab hoặc không thanh toán, Redis Lock phải tự động giải phóng ghế để người khác có thể chọn, tránh tình trạng giam giữ ghế ảo phá hoại doanh thu rạp.

### Bóc tách nghiệp vụ & Phân tích thực thể (13 Modules)
Hệ thống được bóc tách toàn diện thành 13 phân hệ dữ liệu nhằm đảm bảo tính chuẩn hóa 3NF:
1. **User & Authentication**: Quản lý người dùng, phân quyền (Roles, Users, UserProfiles, RefreshTokens).
2. **Cinema Management**: Quản lý cụm rạp, phòng chiếu và cơ cấu sơ đồ ghế (CinemaClusters, Cinemas, Rooms, Seats).
3. **Movie Management**: Quản lý phim, thể loại và định dạng chiếu (Movies, Genres, MovieGenres, MovieFormats, MovieFormatPrices).
4. **Showtime Module**: Quản lý lịch chiếu và liên kết trạng thái ghế cụ thể theo từng suất chiếu (Showtimes, ShowSeats).
5. **Pricing Module**: Quản lý quy định giá gốc và phụ phí theo khung giờ vàng (PriceConfigurations, PriceRules).
6. **Promotion Module**: Các chương trình khuyến mãi, điều kiện áp dụng và phần thưởng (Promotions, PromotionConditions, PromotionRewards).
7. **Booking Module**: Xử lý thông tin đặt vé, chi tiết vé (Bookings, BookingSeats, Tickets).
8. **Food & Beverage (F&B)**: Quản lý các combo đồ ăn uống bán kèm (ComboCategories, Combos, ComboItems, BookingCombos).
9. **Payment Module**: Xử lý thanh toán trực tuyến (PaymentMethods, Payments, PaymentTransactions).
10. **Membership Module**: Tích lũy điểm thưởng và nâng cấp hạng thành viên (MembershipLevels, LoyaltyPoints, LoyaltyPointHistories).
11. **Notification Module**: Hệ thống tin nhắn và thông báo đẩy (NotificationTemplates, Notifications, NotificationLogs).
12. **Audit & Logging**: Ghi nhận hoạt động hệ thống nhằm phục vụ đối soát và bảo mật (AuditLogs).
13. **System Configuration**: Cấu hình các tham số vận hành hệ thống (SystemConfigurations).

### Danh sách bản vẽ ERD chi tiết (14 Diagrams)
Các sơ đồ ERD chi tiết cho từng phân hệ được kết xuất và lưu trữ tại thư mục [docs/](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/docs/) bao gồm:

1. **Sơ đồ tổng quan toàn bộ hệ thống**: [overal-system.png](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/docs/overal-system.png)
2. **Module Người dùng & Xác thực**: [auth.png](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/docs/auth.png)
3. **Module Rạp chiếu phim**: [cinema.png](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/docs/cinema.png)
4. **Module Quản lý Phim**: [movie.png](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/docs/movie.png)
5. **Module Lịch chiếu phim**: [showtime.png](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/docs/showtime.png)
6. **Module Đặt vé**: [booking.png](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/docs/booking.png)
7. **Module Quản lý Định giá**: [pricing.png](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/docs/pricing.png)
8. **Module Ưu đãi & Khuyến mãi**: [promotion.png](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/docs/promotion.png)
9. **Module Combo Đồ ăn uống**: [food-beverage.png](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/docs/food-beverage.png)
10. **Module Thanh toán**: [payment.png](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/docs/payment.png)
11. **Module Tích điểm & Thành viên**: [membership.png](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/docs/membership.png)
12. **Module Tin nhắn & Thông báo**: [notification.png](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/docs/notification.png)
13. **Module Ghi nhật ký hệ thống**: [audit-log.png](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/docs/audit-log.png)
14. **Module Cấu hình hệ thống**: [system-config.png](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/docs/system-config.png)

*(Lưu ý: Mối liên kết thực thể được thiết lập chính xác nhằm đảm bảo hiệu năng truy vấn SQL tốt nhất).*

---

Báo cáo này phản ánh toàn bộ tiến trình phân tích khoa học, giải pháp kỹ thuật sạch sẽ và kiến trúc hệ thống hiện đại được phát triển cho dự án **Rikkei Cinema**. Mời bạn tham khảo tiếp file [PROMPT_HISTORY.md](file:///d:/PTIT2024B_EXCERCISE_Rikkei/AI_App_Action/ss9-hackathon/HCM-KSCNTT1-NguyenDuyQuangNhat_Hackathon_AI_DE03/PROMPT_HISTORY.md) để tìm hiểu sâu về kỹ thuật Prompt Engineering nâng cao đã áp dụng để tạo ra kết quả này.
