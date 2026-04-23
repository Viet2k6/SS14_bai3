

### 1. Phân tích bài toán (Input / Output)

**Input:**
- productId: ID sản phẩm (iPhone 15)
- quantity: số lượng khách muốn mua

**Output:**
- Nếu còn hàng → tạo đơn hàng thành công và trừ tồn kho
- Nếu hết hàng → thông báo "Hết hàng"
- Nếu xảy ra tranh chấp → thông báo "Hệ thống đang bận, vui lòng thử lại sau"

---

### 2. Vấn đề Concurrency (Tranh chấp dữ liệu)

Khi nhiều người dùng cùng truy cập hệ thống tại một thời điểm:
- Nhiều luồng có thể cùng đọc giá trị tồn kho (stock) giống nhau
- Ví dụ: stock = 1 nhưng có 2 người cùng đọc được
- Cả hai đều thực hiện trừ kho → dẫn đến tình trạng bán lố (over-selling)

---

### 3. Giải pháp đề xuất

Sử dụng **Optimistic Locking với @Version**

**Ý tưởng:**
- Thêm một trường version vào Entity Product
- Mỗi lần update, Hibernate sẽ kiểm tra version
- Nếu version bị thay đổi bởi transaction khác → phát sinh lỗi (OptimisticLockException)

**Ưu điểm:**
- Không cần khóa database
- Hiệu năng tốt khi có nhiều người truy cập

---

### 4. Các bước xử lý (Flow)

1. Bắt đầu Transaction
2. Lấy thông tin Product theo productId
3. Kiểm tra tồn kho:
    - Nếu stock < quantity → trả về "Hết hàng"
4. Trừ kho:
    - stock = stock - quantity
5. Tạo Order mới
6. Lưu Product và Order
7. Commit Transaction
8. Nếu xảy ra lỗi concurrency:
    - Rollback Transaction
    - Thông báo "Hệ thống đang bận, vui lòng thử lại sau"