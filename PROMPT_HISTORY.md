# BÁO CÁO LỊCH SỬ VÀ PHÂN TÍCH THIẾT KẾ PROMPT (PROMPT ENGINEERING REPORT)

Tài liệu này ghi nhận chi tiết lịch sử thiết kế prompt, các kỹ thuật Prompt Engineering nâng cao đã được sử dụng và chuỗi liên kết prompt (Prompt Chain) để giải quyết các bài toán trong dự án **Rikkei Cinema**.

---

## 📋 MỤC LỤC
1. [Nguyên tắc thiết kế cấu trúc Prompt tiêu chuẩn](#1-nguyên-tắc-thiết-kế-cấu-trúc-prompt-tiêu-chuẩn)
2. [Các kỹ thuật Prompt Engineering nâng cao áp dụng](#2-các-kỹ-thuật-prompt-engineering-nâng-cao-áp-dụng)
3. [Chi tiết Lịch sử Prompt từng phần](#3-chi-tiết-lịch-sử-prompt-từng-phần)
   - [Phần 1: Tái cấu trúc Java class TicketingService](#phần-1-tái-cấu-trúc-java-class-ticketingservice)
   - [Phần 2: Xử lý JWT Exception tập trung Spring Security](#phần-2-xử-lý-jwt-exception-tập-trung-spring-security)
   - [Phần 3: Chuỗi Prompt thiết kế hệ thống Rikkei Cinema (Prompt Chain)](#phần-3-chuỗi-prompt-thiết-kế-hệ-thống-rikkei-cinema-prompt-chain)
4. [Đúc rút kinh nghiệm & Bài học thực tiễn](#4-đúc-rút-kinh nghiệm--bài-học-thực-tiễn)

---

## 1. NGUYÊN TẮC THIẾT KẾ CẤU TRÚC PROMPT TIÊU CHUẨN

Mỗi prompt trong dự án này được thiết kế và tối ưu hóa nghiêm ngặt theo cấu trúc **5 thành phần bắt buộc**, giúp định hình tư duy của AI và kiểm soát định dạng đầu ra tốt nhất:

1. **`[Role]` (Vai trò chuyên gia)**: Định nghĩa một cá tính chuyên môn cao, đặt AI vào góc nhìn của một chuyên gia hàng đầu (ví dụ: Senior Software Architect, Lead Database Architect). Điều này giúp AI kích hoạt vùng kiến thức sâu sắc nhất về lĩnh vực đó.
2. **`[Goal]` (Mục tiêu cốt lõi)**: Phát biểu rõ ràng, đo lường được kết quả đầu ra cần đạt được. AI sẽ bám sát mục tiêu này để tránh đưa ra các thông tin lan man.
3. **`[Context]` (Bối cảnh & Dữ liệu đầu vào)**: Cung cấp toàn bộ mã nguồn cũ, lỗi hệ thống, hoặc các yêu cầu nghiệp vụ thực tế của khách hàng. Đây là "nguyên liệu" để AI xử lý.
4. **`[Constraint]` (Các ràng buộc nghiêm ngặt)**: Thiết lập biên giới kỹ thuật (độ phức tạp thuật toán, các tiêu chuẩn clean code, các thư viện/framework chỉ định, tránh dùng mã giả - pseudo code).
5. **`[Format]` (Định dạng đầu ra)**: Yêu cầu định dạng cấu trúc bằng Markdown, khối code cụ thể, hoặc bảng so sánh để người dùng dễ dàng đọc vị và sao chép sử dụng ngay.

---

## 2. CÁC KỸ THUẬT PROMPT ENGINEERING NÂNG CAO ÁP DỤNG

Để giải quyết các bài toán lập trình và kiến trúc hệ thống phức tạp, các kỹ thuật nâng cao sau đã được tích hợp linh hoạt:

* **Chain of Thought (CoT - Chuỗi suy luận)**: Ép AI thực hiện suy nghĩ, bóc tách logic từng bước một trước khi viết code hoặc đưa ra giải pháp cuối cùng. Kỹ thuật này giúp giảm thiểu lỗi logic (hallucination) của mô hình ngôn ngữ lớn.
* **Assumption & Comparison (Phân tích giả định & So sánh)**: Yêu cầu AI đưa ra các giả định ngầm định về tải hệ thống, đồng thời bắt buộc phải lập bảng so sánh ưu/nhược điểm giữa các giải pháp công nghệ thay thế để tìm ra phương án tối ưu nhất.
* **Iterative Prompting (Vòng lặp cải tiến)**: Thiết lập phần hướng dẫn phản hồi ở cuối mỗi prompt. Điều này định hướng cho lập trình viên cách tiếp tục hội thoại với AI để làm mịn mã nguồn theo nhu cầu thực tế (ví dụ: đổi phiên bản framework, thêm trường dữ liệu).
* **Prompt Chaining (Liên kết chuỗi prompt)**: Trong Phần 3, thay vì gom tất cả yêu cầu thiết kế hệ thống vào một prompt khổng lồ khiến AI bị quá tải ngữ cảnh, tác vụ được chia nhỏ thành 3 prompt liên kết logic: **Tech Stack -> Phân tích Entity -> Vẽ sơ đồ ERD**. Đầu ra của prompt trước trở thành ngữ cảnh đầu vào của prompt sau.

---

## 3. CHI TIẾT LỊCH SỬ PROMPT TỪNG PHẦN

### PHẦN 1: TÁI CẤU TRÚC JAVA CLASS TICKETINGSERVICE
* **File lưu trữ mẫu**: `prompt-chain/part-1/prompt_part-1.txt`
* **Mục đích**: Chuyển đổi mã nguồn Java vi phạm nguyên lý SOLID thành mã nguồn sạch áp dụng các mẫu thiết kế Strategy và Observer.

#### Nội dung Prompt tối ưu:
```markdown
### Role
Bạn là một Software Architect và Senior Java Developer chuyên nghiệp, có chuyên môn sâu về Clean Code, Design Patterns (đặc biệt là SOLID Principles) và thiết kế hệ thống có tính mở rộng cao.

### Goal
Tái cấu trúc (Refactor) class `TicketingService` viết bằng Java để loại bỏ sự phụ thuộc chặt chẽ (tight coupling) và tuân thủ nghiêm ngặt nguyên lý SOLID, đặc biệt là Open/Closed Principle (OCP) và Single Responsibility Principle (SRP). 
Mục tiêu cuối cùng là đảm bảo rằng việc thêm một loại ghế mới, thêm một chiến lược khuyến mãi mới, hoặc thay đổi cơ chế thông báo/tích điểm sẽ hoàn toàn độc lập và không cần sửa đổi mã nguồn của hàm tính toán cốt lõi.

### Context
Hệ thống đặt vé hiện tại đang thực hiện quá nhiều nhiệm vụ trong một hàm duy nhất (`bookTicket`), bao gồm tính toán giá ghế theo loại, áp dụng khuyến mãi, tích lũy điểm thưởng và gửi thông báo. Điều này làm vi phạm nguyên lý Single Responsibility Principle (SRP) và Open/Closed Principle (OCP). Cứ mỗi khi có sự thay đổi về nghiệp vụ (như thêm ghế mới, thêm mã giảm giá mới trong các dịp lễ Tết, thay đổi cơ chế tích điểm hay thông báo), hệ thống lại phải sửa code cốt lõi và bảo trì server.

Đây là mã nguồn Java hiện tại cần refactoring:
[Mã nguồn Java cũ vi phạm SOLID...]

### Constraint
1. Ngôn ngữ: Toàn bộ mã nguồn mới phải được viết bằng Java, tuân thủ Java Coding Conventions và viết code sạch (Clean Code), có comment giải thích rõ ràng các quyết định thiết kế.
2. Logic nghiệp vụ: Giữ nguyên logic tính toán ban đầu (giá ghế VIP = base + 20,000, SWEETBOX = base + 50,000; discount STUDENT giảm 10%, FESTIVAL giảm 40,000; loyalty points = total / 10,000; gửi thông báo đặt vé thành công). Tuyệt đối không làm thay đổi kết quả logic nghiệp vụ cũ.
3. Tính mở rộng (Extensibility): Không được phép hardcode các loại ghế hay loại khuyến mãi mới trong hàm cốt lõi. Phải sử dụng các Design Pattern phù hợp (như Strategy Pattern cho giá ghế và khuyến mãi, Observer Pattern hoặc Event Publisher cho thông báo và tích điểm) để tách biệt các mối quan tâm.
4. Suy luận từng bước (Chain of Thought - CoT): Trước khi cung cấp mã nguồn cuối cùng, hãy suy nghĩ từng bước để bóc tách các thành phần logic ra thành các cấu trúc/interface linh hoạt. Trình bày rõ ràng quá trình bóc tách này thành các bước nhỏ để người dùng dễ theo dõi và hiểu lý do đằng sau các thiết kế mới.
5. Phân tích giả định & So sánh: Hãy liệt kê các giả định ngầm định trong thiết kế mới và so sánh ưu/nhược điểm giữa các giải pháp thiết kế (ví dụ: dùng Strategy Pattern thuần túy vs. Factory Pattern kết hợp Spring DI). Đưa ra các tùy chọn giải pháp kèm tiêu chí đánh giá để người dùng dễ dàng lựa chọn.

### Format
Đầu ra phải được cấu trúc rõ ràng bằng Markdown với các phần sau:
1. Phân tích và Bóc tách từng bước (CoT): Trình bày chi tiết quá trình bóc tách 4 thành phần (Tính giá ghế, Áp dụng khuyến mãi, Tích điểm loyalty, Gửi thông báo) thành các Interface và Class riêng lẻ.
2. Phân tích giải pháp thiết kế & So sánh:
   - Liệt kê các giả định ngầm định
   - Bảng so sánh các phương án thiết kế đề xuất (Option A: Strategy thuần túy, Option B: Spring-based/Factory để quản lý động các Strategy)
3. Mã nguồn chi tiết sau khi tái cấu trúc:
   - Cung cấp code Java hoàn chỉnh cho các Interface mới.
   - Cung cấp code Java hoàn chỉnh cho các Class triển khai (Concrete Strategies, Event Listeners/Observers,....)
   - Cung cấp code Java mới của `TicketingService` sau khi đã clean và tinh gọn.
4. Kịch bản kiểm thử (Test Cases):
   - Thiết kế các Test Cases chi tiết bao gồm: Happy Path (đặt vé thành công với các loại ghế và khuyến mãi khác nhau), Edge Cases (discountCode không hợp lệ, danh sách ghế trống), và Exception Path (lỗi hệ thống khi gửi thông báo, ......)
5. Bảng so sánh trước và sau khi tái cấu trúc: Tóm tắt sự thay đổi về độ phức tạp, khả năng bảo trì, và tính mở rộng.

### Vòng lặp cải tiến
Nếu bạn muốn điều chỉnh thiết kế theo cấu trúc dự án thực tế của mình hoặc muốn tối ưu sâu hơn, hãy phản hồi lại cho tôi theo các hướng dẫn sau:
- Để thay đổi cơ chế load động các loại khuyến mãi/ghế từ Database thay vì khai báo cứng trong code, hãy cung cấp thêm thông tin về công nghệ ORM hoặc Database bạn đang dùng.
- Để tích hợp với các Framework cụ thể như Spring Boot (sử dụng ApplicationEventPublisher cho cơ chế Event/Listener), hãy chỉ rõ phiên bản Spring Boot của bạn.
```

---

### PHẦN 2: XỬ LÝ JWT EXCEPTION TẬP TRUNG SPRING SECURITY
* **File lưu trữ mẫu**: `prompt-chain/part-2/prompt_part-2.txt`
* **Mục đích**: Giải quyết tận gốc vấn đề lỗi HTTP 500 khi ném ngoại lệ ở tầng Filter của Spring Security, đưa cơ chế xử lý lỗi về một điểm tập trung trả về HTTP 401 Unauthorized.

#### Nội dung Prompt tối ưu:
```markdown
[Role]
Bạn là một Chuyên gia Kiến trúc Phần mềm Java (Java/Spring Security Architect) và Senior Backend Engineer với nhiều năm kinh nghiệm thiết kế, xây dựng hệ thống bảo mật ứng dụng sử dụng Spring Boot và Spring Security.

[Goal]
1. Phân tích nguyên nhân gốc rễ tại sao hệ thống Spring Boot trả về lỗi HTTP 500 Internal Server Error và bị crash log khi gặp ngoại lệ `SignatureException` trong quá trình xác thực JWT (thay vì trả về mã HTTP 401 Unauthorized kèm JSON thông báo lỗi chuẩn mực).
2. Thiết kế và triển khai một giải pháp xử lý ngoại lệ tập trung (centralized exception handling) ở tầng Spring Security Filter Chain. Đảm bảo tất cả các lỗi liên quan đến xác thực JWT (bao gồm sai chữ ký token, token hết hạn, token không hợp lệ hoặc thiếu token) đều được xử lý thống nhất và trả về mã trạng thái HTTP 401 Unauthorized với định dạng JSON như sau:
   `{"error": "UNAUTHORIZED", "message": "<Chi tiết thông báo lỗi>"}`
3. Đưa ra lập luận kỹ thuật và giải thích chi tiết tại sao việc sử dụng khối try-catch đơn thuần ngay trong phương thức `doFilterInternal` của `JwtAuthenticationFilter` để ghi đè dữ liệu ra response là một giải pháp không tối ưu (anti-pattern) và khó mở rộng trong kiến trúc Spring Security.
4. Cung cấp mã nguồn giải pháp hoàn chỉnh, sạch sẽ, có comment giải thích chi tiết và tuân thủ các chuẩn mực thiết kế của Spring Security (sử dụng Spring Boot 3.x và thư viện JJWT mới nhất nếu có thể).

[Context]
[Mã nguồn cấu hình Filter bảo mật hiện tại gặp lỗi...]

[Constraint]
1. Giải pháp đề xuất phải tuân thủ đúng nguyên lý thiết kế của Spring Security Filter Chain. Tránh việc xử lý cục bộ (hardcode ghi đè trực tiếp response) ngay trong `JwtAuthenticationFilter` trừ khi đó là giải pháp tối ưu duy nhất và có giải thích kiến trúc đi kèm. Khuyến khích sử dụng cơ chế của `AuthenticationEntryPoint` hoặc thiết lập một Filter điều phối lỗi chuyên dụng (ví dụ: `ExceptionHandlerFilter`) đứng trước `JwtAuthenticationFilter`.
2. Định dạng đầu ra JSON bắt buộc phải khớp chính xác cấu trúc: `{"error": "UNAUTHORIZED", "message": "..."}`.
3. Phân tích phải làm rõ sự khác biệt trong vòng đời của Request giữa Filter Chain (Servlet Container) và Interceptor/Controller (Spring MVC) để giải thích tại sao `@ControllerAdvice` thông thường không thể tự động bắt được ngoại lệ ném ra từ Filter.

[Format]
Kết quả đầu ra của bạn phải định dạng bằng Markdown với cấu trúc phân cấp rõ ràng gồm các phần sau:
1. Phân tích nguyên nhân gốc rễ (Root Cause Analysis): Giải thích vòng đời Request phát sinh ngoại lệ và lý do `@ControllerAdvice` thất bại.
2. Đánh giá giải pháp cục bộ (try-catch trong Filter): Chỉ rõ rủi ro kiến trúc nếu chỉ xử lý thủ công tại chỗ.
3. Mã nguồn giải pháp tối ưu: Triển khai các file cấu hình và lớp xử lý cụ thể.
4. Kịch bản kiểm thử (Test Cases): Định dạng bảng chi tiết các case Happy Path, Edge Cases, Exception Path.

[Vòng lặp cải tiến]
- Nếu dự án của bạn đã có sẵn một cấu trúc Custom Error Response hoặc muốn bổ sung thêm các trường thông tin khác vào JSON (ví dụ: timestamp, path), hãy cung cấp cấu trúc đó để tôi điều chỉnh mã nguồn tương thích.
```

---

### PHẦN 3: CHUỖI PROMPT THIẾT KẾ HỆ THỐNG RIKKEI CINEMA (PROMPT CHAIN)
* **Mục đích**: Phân tích giải pháp công nghệ thời gian thực và thiết kế sơ đồ cơ sở dữ liệu quan hệ hoàn chỉnh của một dự án lớn bằng kỹ thuật tách chuỗi (Prompt Chaining).

#### 3.1 Prompt Nhiệm vụ 1: Đề xuất giải pháp công nghệ (Tech Stack)
* **File lưu trữ**: `prompt-chain/part-3/prompt-1_part-3.txt`
* **Đặc trưng nâng cao**: Tích hợp phân tích đồng thời cao (High Concurrency) và so sánh chuyên sâu các giải pháp WebSockets, SSE, Redis Pub/Sub và Firebase để đưa ra kiến trúc real-time tối ưu.

#### 3.2 Prompt Nhiệm vụ 2: Phân tích Thực thể Database (Entity Analysis)
* **File lưu trữ**: `prompt-chain/part-3/prompt-2_part-3.txt`
* **Đặc trưng nâng cao**: Đưa ra ràng buộc chuẩn hóa dữ liệu tối thiểu 3NF và giải quyết triệt để vấn đề lưu vết lịch sử giá (Price History) khi các cấu hình định giá hoặc khuyến mãi biến động theo thời gian.

#### 3.3 Prompt Nhiệm vụ 3: Thiết kế sơ đồ quan hệ thực thể (ERD)
* **File lưu trữ**: `prompt-chain/part-3/prompt-3_part-3.txt`
* **Đặc trưng nâng cao**: Chỉ định cú pháp Mermaid ERD chuẩn hóa để có thể kết xuất trực tiếp ra sơ đồ trực quan mà không bị lỗi biên dịch cú pháp. Loại bỏ các ký tự có dấu hoặc khoảng trắng để đảm bảo tính ổn định của mã vẽ.

---

## 4. ĐÚC RÚT KINH NGHIỆM & BÀI HỌC THỰC TIỄN

Qua quá trình thực thi dự án này, một số kinh nghiệm quý báu về Prompt Engineering được rút ra như sau:

1. **Khống chế ngữ cảnh (Context Control)**: Đối với các bài toán có nhiều quy tắc nghiệp vụ lắt léo (như tính phụ phí giờ vàng, giảm giá combo đồ ăn kèm theo), việc ghi rõ ràng và chi tiết bối cảnh nghiệp vụ vào mục `[Context]` giúp AI không bỏ sót bất kỳ chi tiết tính toán nào khi thiết kế logic hay cấu trúc bảng.
2. **Loại bỏ sự mơ hồ bằng Constraint**: Việc ghi rõ ràng ràng buộc "Không dùng mã giả (pseudo-code)" ở mục `[Constraint]` buộc AI phải cung cấp các đoạn mã nguồn Java chạy được ngay, tiết kiệm hàng giờ đồng hồ rà soát và chỉnh sửa mã nguồn cho lập trình viên.
3. **Mô hình hóa trước khi mã hóa**: Việc yêu cầu AI suy luận từng bước thông qua kỹ thuật CoT giúp chất lượng thiết kế cơ sở dữ liệu được nâng cao rõ rệt. AI biết tự phân tích bảng trung gian như `ShowSeats` để chứa thông tin trạng thái ghế theo suất chiếu thay vì liên kết trực tiếp một cách sai lầm giữa bảng `Seats` và `Showtimes`.
4. **Vòng lặp hội thoại mở**: Mục `[Vòng lặp cải tiến]` hoạt động giống như một chiếc cầu nối giúp kỹ sư và AI có thể tiếp tục trao đổi sâu hơn về các vấn đề kỹ thuật nâng cao (ví dụ: tích hợp thanh toán, tối ưu hóa câu lệnh SQL) thay vì phải bắt đầu viết lại prompt từ đầu.
