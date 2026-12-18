# Danh sách Test Case — EV Bike Mini (SOF309)

## 1. Bảng tổng hợp
| Bộ kiểm thử | Số lượng yêu cầu | Số lượng thực hiện | Pass | Fail | Ghi chú |
| :--- | :---: | :---: | :---: | :---: | :--- |
| JUnit 5 (`com.demo.junit`) | ≥ 12 | 12 TC / 127 ca | 126 ca | 1 ca | `AuthService`, `BikeService`, `TripFeeService` |
| TestNG (`com.demo.testng`) | ≥ 8 (≥ 3 `smoke`) | 14 TC | 13 TC | 1 TC | Servlet + Mockito, 3 TC smoke |
| Selenium POM (`com.demo.selenium`) | ≥ 8 | 10 TC | Chưa chạy | Chưa chạy | E2E UI + Screenshot |
| **Tổng cộng** | **≥ 28** | **36 TC** | **139** | **2** | Fail là lỗi có chủ đích trong DEV (Bug #1, Bug #2) |

Ghi chú: "TC" là test case theo ID trong tài liệu. "ca" là một lần chạy cụ thể (một tham số trong `@ParameterizedTest` hoặc `@DataProvider`).

---

## 2. JUnit 5 Test Cases (`AuthService`, `BikeService`, `TripFeeService`)

Lệnh chạy: `mvn clean test -Pjunit`. Kết quả thực tế: **127 ca, 126 Pass, 1 Fail**.

| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Đăng nhập thành công | `admin/Admin123`, `staff/Staff123`, username viết hoa, có khoảng trắng hai đầu | Trả về `User` đúng username và role (`ADMIN`/`USER`), `active=true` | 4/4 ca Pass | Pass |
| TC_JU_02 | Đăng nhập thất bại trả về null | Username null/rỗng/khoảng trắng; password null/rỗng; tài khoản không tồn tại; sai mật khẩu, sai hoa/thường, có khoảng trắng | Trả về `null`, không ném ngoại lệ | 9/9 ca Pass | Pass |
| TC_JU_03 | Tài khoản bị khóa | `locked/Locked123` (kể cả viết hoa, có khoảng trắng); `locked/Wrong123` | Đúng mật khẩu: ném `IllegalStateException` chứa "khóa"; sai mật khẩu: trả về `null` | 4/4 ca Pass | Pass |
| TC_JU_04 | Đăng ký hợp lệ tại biên | Username 3 và 20 ký tự; password 6 và 32 ký tự; username/email có khoảng trắng | Tạo `User` role `USER`, `active=true`, username/email đã trim; đăng nhập được ngay | 4/4 ca Pass | Pass |
| TC_JU_05 | Username/email không hợp lệ | Username null, rỗng, 2 ký tự, 21 ký tự, có `-` hoặc khoảng trắng, trùng `admin`/`ADMIN`; email null, rỗng, thiếu `@`, thiếu dấu chấm, có khoảng trắng, trùng | Ném `IllegalArgumentException`; không lưu user mới | 15/15 ca Pass | Pass |
| TC_JU_06 | Mật khẩu và xác nhận không hợp lệ | Password null, rỗng, 5 ký tự, 33 ký tự, toàn chữ, toàn số, có space, có tab; confirm null, confirm khác password | Ném `IllegalArgumentException`; `isValidPassword` trả về `false`; không lưu user | 10/10 ca Pass | Pass |
| TC_JU_07 | Mã xe (code) | Hợp lệ: `ab1`, 15 ký tự, `ev-99`, `  bk-010  `. Không hợp lệ: null, rỗng, 2 ký tự, 16 ký tự, `_`, khoảng trắng, `@`, `.`; trùng mã khác hoa/thường | Hợp lệ: chuẩn hóa in hoa, trim. Không hợp lệ hoặc trùng: ném `IllegalArgumentException`, số xe không đổi | 14/14 ca Pass | Pass |
| TC_JU_08 | Biên name, hourlyRate, batteryLevel, station | Name: 2, 100 ký tự (hợp lệ); null, rỗng, 1, 101 ký tự (không hợp lệ). Rate: 0.01, 5.000.000 (hợp lệ); 0, −1, 5.000.000.5 (không hợp lệ). Pin: 0, 100 (hợp lệ); −1, 101 (không hợp lệ). Station: 2, 50 ký tự (hợp lệ); null, rỗng, 1, 51 ký tự (không hợp lệ) | Giá trị trong biên được chấp nhận; ngoài biên ném `IllegalArgumentException` | 22/22 ca Pass | Pass |
| TC_JU_09 | CRUD và tìm kiếm xe | Tạo rồi tìm theo id; cập nhật giữ nguyên mã (khác hoa thường); cập nhật sang mã của xe khác; cập nhật/xóa id không tồn tại; keyword null/rỗng/khoảng trắng; tìm theo tên, mã, trạm, không khớp | Create/update/delete đúng; mã trùng bị từ chối; keyword rỗng trả toàn bộ; tìm không phân biệt hoa/thường | 15/15 ca Pass | Pass |
| TC_JU_10 | Giảm giá theo thời lượng | `hourlyRate=100.000` với hours 1, 3, 4, 7, 8, 72; `hourlyRate=10.001`, hours 1 (làm tròn) | Giảm 0% (1–3 giờ), 10% (4–7 giờ), 15% (8–72 giờ); kết quả làm tròn | 7/7 ca Pass | Pass |
| TC_JU_11 | Mã thẻ GREEN15 và CAMPUS25 | Không có mã; CAMPUS25 (1 giờ, 5.000.000 × 8 giờ cạnh trần); GREEN15 ở các mức 578.000, 6.500.000, 425.000; GREEN15 dưới ngưỡng; **GREEN15 với hourlyRate=65.000, hours=8 (subtotal 520.000, afterDuration 442.000)** | Không mã: không giảm thêm. CAMPUS25: giảm 25%, trần 600.000. GREEN15: ngưỡng xét trên afterDuration ≥ 500.000, giảm 15%, trần 300.000. Ca BUG: kỳ vọng **442.000** | 10/11 ca Pass. **Ca `green15ThresholdMustUseAfterDuration` Fail: kỳ vọng 442.000, thực tế 375.700** | **Fail (Bug #1)** |
| TC_JU_12 | Đầu vào calculateFee và mã thẻ sai | hourlyRate 0, −1, −100.000; hours 0, −1, 73; hours 1 và 72 (hợp lệ); passCode `XYZ`, `GREEN16`, `CAMPUS`, `GREEN 15` | Rate ≤ 0 hoặc hours ngoài [1, 72]: ném `IllegalArgumentException`; hours 1 và 72 hợp lệ; mã thẻ sai ném `IllegalArgumentException` chứa "không hợp lệ" | 12/12 ca Pass | Pass |

Chi tiết Bug #1: với hourlyRate 65.000, hours 8, passCode GREEN15: subtotal = 520.000, afterDuration = 442.000. Theo BR-FEE-03, afterDuration < 500.000 nên không giảm thêm, kết quả đúng là 442.000. Code hiện tại trả về 375.700 vì kiểm tra ngưỡng trên subtotal.

---

## 3. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `BikeServlet`)

Lệnh chạy: `mvn test -Ptestng` (kết quả thực tế: **14 TC, 13 Pass, 1 Fail**). Smoke: `mvn test -Ptestng -Dgroups=smoke` (**chưa chạy**).

| ID | Group | Tên Test Case | Điều kiện / Mock | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_NG_01_01 | `regression` | `LoginServlet.doGet` khi chưa đăng nhập | `session == null` | Forward `/WEB-INF/views/login.jsp` | Pass | Pass |
| TC_NG_01_02 | `regression` | `LoginServlet.doGet` khi đã đăng nhập | `session.currentUser` có giá trị | Redirect `/bikes` | Pass | Pass |
| TC_NG_01_03 | `smoke`, `regression` | `LoginServlet.doPost` đúng `admin/Admin123` | Param username, password hợp lệ | Lưu `currentUser` vào session; redirect `/bikes` | Pass | Pass |
| TC_NG_01_04 | `regression` | `LoginServlet.doPost` sai mật khẩu | `admin/Wrong123` | Attribute `error` được đặt; forward `login.jsp`; không có `currentUser` | Pass | Pass |
| TC_NG_01_05 | `regression` | `LoginServlet.doPost` tài khoản bị khóa | `locked/Locked123` | Attribute `error` được đặt; forward `login.jsp`; không có `currentUser` | Pass | Pass |
| TC_NG_02_01 | `regression` | `RegisterServlet.doGet` | Không có param | Forward `/WEB-INF/views/register.jsp` | Pass | Pass |
| TC_NG_02_02 | `smoke`, `regression` | `RegisterServlet.doPost` dữ liệu hợp lệ | username `rider_ng`, email hợp lệ, password và confirm khớp | Redirect `/login?registered=true`; user được lưu vào `DataStore` | Pass | Pass |
| TC_NG_02_03 | `regression` | `RegisterServlet.doPost` username trùng `admin` | Data provider | Attribute `error`; forward `register.jsp` | Pass | Pass |
| TC_NG_02_04 | `regression` | `RegisterServlet.doPost` email sai định dạng | `userevbike.vn` | Attribute `error`; forward `register.jsp` | Pass | Pass |
| TC_NG_02_05 | `regression` | `RegisterServlet.doPost` xác nhận mật khẩu không khớp | `Pass123` / `Pass999` | Attribute `error`; forward `register.jsp` | Pass | Pass |
| TC_NG_03_01 | `regression` | `LogoutServlet.doGet` có session | Mock `session` | Gọi `session.invalidate()`; redirect `/login` | Pass | Pass |
| TC_NG_04_01 | `smoke`, `regression` | `BikeServlet.doGet` chưa đăng nhập | `session == null` | Redirect `/login`; không forward `bikes.jsp` | Pass | Pass |
| TC_NG_04_02 | `regression` | `BikeServlet.doPost` chưa đăng nhập | `session == null`, action `create` | Redirect `/login`; không xử lý dữ liệu | Servlet vẫn xử lý, không redirect (không có `sendRedirect`) | **Fail (Bug #2)** |
| TC_NG_04_03 | `regression` | `BikeServlet.doGet` đã đăng nhập | `session.currentUser` có giá trị | Forward `/WEB-INF/views/bikes.jsp` | Pass | Pass |

---

## 4. Selenium POM Test Cases (`login.jsp`, `register.jsp`, `bikes.jsp`)

Lệnh chạy: `mvn test -Pselenium -Dheadless=true`. Trạng thái: **chưa chạy**.

Các id `#bike-id`, `#btn-save`, `#btn-edit-{id}` lấy từ BUSINESS_RULES. Các id khác (`#btn-login`, `#welcome-user`, ...) **phải đối chiếu với các file JSP trước khi chạy** và sẽ được sửa nếu khác.

| ID | Tên Test Case | Các bước thực hiện | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng ký thành công với dữ liệu sinh theo timestamp | Mở `/register`; nhập username `se_<timestamp>`, email `se_<timestamp>@evbike.vn`, password `Pass123`, confirm `Pass123`; bấm nút đăng ký | Chuyển hướng `/login?registered=true`; hiển thị thông báo đăng ký thành công | Chưa chạy | Chưa chạy |
| TC_SE_02 | Đăng ký với username đã tồn tại | Mở `/register`; nhập username `admin`, email mới hợp lệ, password `Pass123`, confirm `Pass123`; bấm nút đăng ký | Ở lại `/register`; hiển thị lỗi "Tên đăng nhập đã tồn tại" | Chưa chạy | Chưa chạy |
| TC_SE_03 | Đăng nhập thành công | Mở `/login`; nhập `admin` / `Admin123`; bấm `#btn-login` | Chuyển hướng `/bikes`; hiển thị tên người dùng trên trang | Chưa chạy | Chưa chạy |
| TC_SE_04 | Đăng nhập sai mật khẩu | Mở `/login`; nhập `admin` / `Wrong123`; bấm `#btn-login` | Ở lại `/login`; hiển thị lỗi "Tên đăng nhập hoặc mật khẩu không đúng" | Chưa chạy | Chưa chạy |
| TC_SE_05 | Đăng nhập tài khoản bị khóa | Mở `/login`; nhập `locked` / `Locked123`; bấm `#btn-login` | Ở lại `/login`; hiển thị thông báo tài khoản bị khóa | Chưa chạy | Chưa chạy |
| TC_SE_06 | Chưa đăng nhập truy cập `/bikes` | Xóa cookie; mở trực tiếp `/bikes` | Chuyển hướng `/login` | Chưa chạy | Chưa chạy |
| TC_SE_07 | Thêm xe mới với mã sinh theo timestamp | Đăng nhập admin; mở `/bikes`; nhập mã `BK-<6 số cuối timestamp>`, tên, giá > 0, pin 0–100, trạm; bấm `#btn-save` | Xe mới xuất hiện trong bảng; có thông báo thêm thành công | Chưa chạy | Chưa chạy |
| TC_SE_08 | Sửa đúng bản ghi | Đăng nhập admin; bấm `#btn-edit-{id}` của một xe; kiểm tra `#bike-id` có đúng id đó; sửa tên; bấm `#btn-save` | Bảng hiển thị tên mới cho đúng xe; không tạo thêm dòng | Chưa chạy | Chưa chạy |
| TC_SE_09 | Xóa xe | Đăng nhập admin; xóa một xe vừa tạo | Xe biến mất khỏi bảng; có thông báo xóa thành công | Chưa chạy | Chưa chạy |
| TC_SE_10 | Tìm kiếm theo từ khóa | Đăng nhập admin; nhập một phần tên hoặc trạm của xe có sẵn; gửi tìm kiếm | Chỉ hiển thị xe khớp từ khóa, không phân biệt hoa/thường | Chưa chạy | Chưa chạy |

Ghi chú bộ Selenium:
- TC_SE_01 và TC_SE_07 dùng dữ liệu theo timestamp, chạy lại nhiều lần không bị trùng.
- Screenshot được chụp khi test fail và tại các bước quan trọng, lưu vào `target/screenshots/`.
- Đạt yêu cầu tối thiểu: Register 2 TC (01, 02), Login 3 TC (03, 04, 05), CRUD + tìm kiếm 4 TC (07, 08, 09, 10), và TC_SE_06 bổ sung.

---

## 5. Kết luận
- **Đã đạt:** JUnit (12 TC, 127 ca), TestNG (14 TC, 3 smoke).
- **Lỗi có chủ đích được phát hiện:** Bug #1 (TC_JU_11), Bug #2 (TC_NG_04_02). Ghi trong `docs/BugReport.md`.
- **Chưa hoàn thành:** chạy smoke TestNG, Selenium (chờ đối chiếu JSP), CI, các docs còn lại.