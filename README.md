# CustomerSupportChat

Ứng dụng minh họa cách dùng WebSocket trong Spring Boot để hỗ trợ khách hàng theo thời gian thực. Khách nhập tên và đặt câu hỏi. Nhân viên chọn cuộc trò chuyện để trả lời. Mỗi tin hiển thị người gửi, giờ gửi và nội dung. Tin của người đang sử dụng trang nằm bên phải, tin nhận được nằm bên trái.

## Chạy ứng dụng

Cần JDK 25 và Maven (đã kiểm thử với Maven 3.10.0). Mở terminal tại thư mục chứa `pom.xml`. Lần build đầu cần Internet để Maven tải thư viện, bao gồm cả mã JavaScript được đóng gói dưới dạng WebJars.

```shell
java -version
mvn -v
mvn clean verify
java -jar target/CustomerSupportChat-0.0.1-SNAPSHOT.jar
```

Có thể chạy trực tiếp bằng `mvn spring-boot:run`. Chỉ chạy một bản tại một thời điểm để tránh trùng cổng 8095. Nhấn Ctrl+C trong terminal để dừng bản đang chạy ở đó.

## Kiểm tra trên trình duyệt

1. Mở [trang chủ](http://localhost:8095/) và chọn [Nhân viên hỗ trợ](http://localhost:8095/support) trước. Chờ trạng thái **Đã kết nối**.
2. Trong tab khác, mở [Khách hàng](http://localhost:8095/customer), nhập tên An, nhập câu hỏi và nhấn Enter hoặc **Gửi**. Tên được cố định sau tin đầu tiên.
3. Kiểm tra tin nhắn xuất hiện trên cả hai trang mà không cần tải lại. Nhập câu trả lời bên nhân viên và đối chiếu ở tab An.
4. Mở thêm một tab khách hàng với tên Bình và gửi câu hỏi. Trong hộp thư, chọn Bình rồi trả lời. Kiểm tra tab An không hiển thị câu trả lời dành cho Bình.
5. Để quan sát kết nối, mở DevTools trước khi vào trang chat, chọn Network → WS. Chọn kết nối có đường dẫn kết thúc bằng `/websocket`, kiểm tra HTTP 101 và xem các khung dữ liệu trong Messages khi gửi tin.

`mvn test` chạy hai bài kiểm thử cho việc định tuyến và loại bỏ dữ liệu không hợp lệ. Phần kiểm tra trình duyệt ở trên kiểm tra thêm giao diện và kết nối thật.

## WebSocket hoạt động như thế nào?

WebSocket là giao thức cho phép hai đầu gửi dữ liệu độc lập trên cùng một kết nối lâu dài. Trong ứng dụng này, trình duyệt bắt đầu bằng yêu cầu HTTP Upgrade. Khi máy chủ đồng ý, phản hồi 101 Switching Protocols xác nhận chuyển giao thức. Hai bên sau đó trao đổi các khung dữ liệu cho đến khi đóng hoặc mất kết nối.

| Đặc điểm | HTTP yêu cầu – phản hồi thông thường | WebSocket |
| --- | --- | --- |
| Khởi tạo trao đổi | Trình duyệt gửi yêu cầu, máy chủ trả lời | Sau khi bắt tay, mỗi bên đều có thể gửi trước |
| Kết nối | Có thể tái sử dụng kết nối cho nhiều yêu cầu | Duy trì một kênh hai chiều |
| Khi có tin mới | Nếu dùng polling, trình duyệt phải hỏi định kỳ | Máy chủ gửi ngay tới trình duyệt đang kết nối |
| Trong dự án | Tải trang Thymeleaf, CSS và JavaScript | Truyền tin nhắn và phản hồi |

### STOMP và SockJS

- **STOMP** quy định cấu trúc bản tin và địa chỉ đích. Trình duyệt gửi `CONNECT`, đăng ký nhận bằng `SUBSCRIBE` và gửi nội dung bằng `SEND`. Bộ môi giới tin nhắn (broker) chuyển khung `MESSAGE` đến các bên đăng ký phù hợp.
- **SockJS** cung cấp giao diện kết nối tương tự WebSocket và hỗ trợ nhiều phương thức truyền. Dự án chỉ bật `transports: ['websocket']`. Yêu cầu HTTP ban đầu đến `/ws/info` dùng để lấy thông tin kết nối. Nếu WebSocket bị chặn, ứng dụng thử kết nối lại sau 3 giây và không chuyển sang polling.

## Luồng tin nhắn trong mã nguồn

1. `controller/PageController` trả về trang Thymeleaf theo vai trò. Trong `static/chat.js`, mỗi tab khách tạo một UUID làm mã cuộc trò chuyện.
2. `config/WebSocketConfig` đăng ký điểm kết nối `/ws`. Nhân viên đăng ký `/topic/support`, khách đăng ký `/topic/customer/{uuid}` tương ứng.
3. Khách gửi JSON chứa `room`, `customer`, `content` đến `/app/customer`. Nhân viên gửi đến `/app/support` với mã cuộc trò chuyện đang chọn.
4. `controller/ChatController` loại bỏ tên hoặc nội dung trống, giới hạn tên 50 và nội dung 1.000 ký tự. Máy chủ xác định vai trò theo địa chỉ gửi, gắn thời gian và tạo `model/ChatMessage`.
5. `SimpMessagingTemplate` chuyển tin đến kênh nhân viên và kênh của khách tương ứng thông qua simple broker trong bộ nhớ. Trình duyệt hiển thị tin khi nhận lại từ broker, dùng múi giờ của trình duyệt và hiển thị nội dung dưới dạng văn bản thuần.

## Công nghệ và phạm vi

- Maven, JDK 25, Spring Boot 4.2.0, Spring Web MVC, Spring WebSocket, Thymeleaf.
- HTML, CSS, JavaScript, STOMP.js 7.1.1, SockJS Client 1.6.1.
- Gói Java gốc là `vn.iotstar.customersupportchat`. Cổng được đặt trong `src/main/resources/application.properties`.

Đây là bản thực hành cục bộ. Không có đăng nhập hay phân quyền. Ai truy cập trang nhân viên cũng có thể nhận tin mới của mọi khách. Mã cuộc trò chuyện chỉ dùng để định tuyến. Không dùng dữ liệu nhạy cảm khi thử nghiệm.

Ứng dụng không dùng cơ sở dữ liệu. Lịch sử chỉ tồn tại trong tab hiện tại. Tải lại trang khách sẽ tạo mã mới. Tin gửi khi nhân viên chưa kết nối sẽ không được phát lại. Trạng thái **Đã kết nối** chỉ cho biết trình duyệt đã kết nối với máy chủ.
