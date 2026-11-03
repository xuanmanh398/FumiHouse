# -*- coding: utf-8 -*-
import docx
from docx.shared import Pt

doc = docx.Document('E:\\EAUT\\ProjectJava\\DeTaiCNJ18_Nhom7.docx')
body = doc._body._body

start_idx = -1
for i, elem in enumerate(body):
    if elem.tag.endswith('p'):
        p = docx.text.paragraph.Paragraph(elem, doc._body)
        if 'CHƯƠNG 2' in p.text.upper() and i > 50:
            start_idx = i
            break

if start_idx != -1:
    for elem in list(body)[start_idx:]:
        body.remove(elem)

def add_h1(text): doc.add_heading(text, level=1)
def add_h2(text): doc.add_heading(text, level=2)
def add_p(text): 
    p = doc.add_paragraph(text)
    p.paragraph_format.space_after = Pt(6)
    return p
def add_bullet(text): 
    p = doc.add_paragraph(' - ' + text)
    p.paragraph_format.left_indent = Pt(36)
    p.paragraph_format.space_after = Pt(4)

add_h1('Chương 2. Thiết kế và xây dựng chương trình')

# 2.1
add_h2('2.1. Phân tích yêu cầu bài toán')
add_p('- Ví dụ 1: Chức năng Đăng nhập. Chức năng này để xác thực danh tính người dùng. Người dùng nhập username và password vào form, bấm nút Đăng nhập để truy cập hệ thống. Tất cả Admin, Vendor, Customer đều sử dụng.')
add_p('- Ví dụ 2: Chức năng Quản lý Sản phẩm. Chức năng này để thêm, sửa, xóa thông tin hàng hóa trên sàn. Người dùng điền các thông tin mô tả, giá cả và bấm Lưu. Chức năng này do Vendor (người bán) sử dụng.')
add_p('- Ví dụ 3: Chức năng Đặt hàng. Chức năng này để mua sản phẩm. Khách hàng bấm thêm vào giỏ, điền địa chỉ giao hàng và xác nhận thanh toán. Chức năng này do Customer sử dụng.')

# 2.2
add_h2('2.2 Kiến trúc hệ thống')
add_p('Mô tả các lớp bao gồm phương thức, thuộc tính trong hệ thống. Hệ thống có các giao diện (Interface) tối thiểu 5 giao diện như sau:')
add_bullet('1. IUserService: Giao diện chứa phương thức registerUser(), authenticate() dùng để xử lý logic tài khoản.')
add_bullet('2. IProductService: Giao diện chứa phương thức addProduct(), updateProduct(), deleteProduct() dùng để quản lý hàng hóa.')
add_bullet('3. IOrderService: Giao diện chứa phương thức createOrder(), updateOrderStatus() dùng để xử lý hóa đơn.')
add_bullet('4. ICartService: Giao diện chứa phương thức addToCart(), removeFromCart() dùng để xử lý giỏ hàng.')
add_bullet('5. IShopService: Giao diện chứa phương thức registerShop(), approveShop() dùng để quản lý gian hàng.')

add_p('Tối thiểu có ít nhất 3 lớp được kế thừa từ các lớp khác (sử dụng kế thừa Repository trong hệ thống Spring):')
add_bullet('1. ProductRepository kế thừa từ JpaRepository: Thừa hưởng các phương thức findAll(), save(), findById() để truy vấn bảng Products.')
add_bullet('2. OrderRepository kế thừa từ JpaRepository: Thừa hưởng các phương thức tương tác CSDL cho bảng Orders.')
add_bullet('3. UserRepository kế thừa từ JpaRepository: Thừa hưởng phương thức thao tác với bảng Users.')

add_p('Mô tả các lớp thực thể (Entity):')
add_bullet('Lớp Product: Có các thuộc tính (id, name, price, stock). Phương thức: getPrice(), setPrice(), getName().')
add_bullet('Lớp Order: Có các thuộc tính (orderId, totalAmount, status). Phương thức: calculateTotal(), getStatus().')
add_p('[Hình 2.1 Mô hình lớp của hệ thống - Tham khảo bản vẽ thiết kế UML chi tiết đính kèm]')

# 2.3
add_h2('2.3 Thiết kế giao diện')
add_p('Mô tả các thuộc tính, phương thức của các giao diện trong hệ thống (Tối thiểu 5 form/interface):')

def make_table(title, rows_data):
    add_p(title)
    t = doc.add_table(rows=1, cols=5)
    t.style = 'Table Grid'
    hdr = t.rows[0].cells
    hdr[0].text, hdr[1].text, hdr[2].text, hdr[3].text, hdr[4].text = 'STT', 'Tên đối tượng', 'Kiểu', 'Ý nghĩa', 'Ghi chú'
    for item in rows_data:
        r = t.add_row().cells
        for i in range(5): r[i].text = item[i]
    add_p('')

make_table('Bảng 2.1 Mô tả form Đăng nhập (frmLogin)', [
    ('1', 'frmLogin', 'Form', 'Là form chính để đăng nhập', ''),
    ('2', 'txtUsername', 'TextBox', 'Nhập tên đăng nhập', 'Bắt buộc'),
    ('3', 'txtPassword', 'TextBox', 'Nhập mật khẩu', 'Ẩn ký tự'),
    ('4', 'btnLogin', 'Button', 'Thực hiện đăng nhập', '')
])

make_table('Bảng 2.2 Mô tả form Sản phẩm (frmProduct)', [
    ('1', 'frmProduct', 'Form', 'Quản lý thông tin sản phẩm', ''),
    ('2', 'txtProductName', 'TextBox', 'Nhập tên sản phẩm', ''),
    ('3', 'txtPrice', 'TextBox', 'Nhập giá bán', 'Kiểu số'),
    ('4', 'btnSave', 'Button', 'Lưu sản phẩm', '')
])

make_table('Bảng 2.3 Mô tả form Giỏ hàng (frmCart)', [
    ('1', 'frmCart', 'Form', 'Hiển thị giỏ hàng', ''),
    ('2', 'lblTotal', 'Label', 'Hiển thị tổng tiền', ''),
    ('3', 'btnCheckout', 'Button', 'Chuyển sang thanh toán', '')
])

make_table('Bảng 2.4 Mô tả form Đăng ký (frmRegister)', [
    ('1', 'frmRegister', 'Form', 'Đăng ký tài khoản mới', ''),
    ('2', 'txtEmail', 'TextBox', 'Nhập email', 'Kiểm tra định dạng'),
    ('3', 'btnSubmit', 'Button', 'Xác nhận đăng ký', '')
])

make_table('Bảng 2.5 Mô tả form Quản lý Đơn hàng (frmOrder)', [
    ('1', 'frmOrder', 'Form', 'Quản lý danh sách đơn hàng', ''),
    ('2', 'cboStatus', 'ComboBox', 'Chọn trạng thái đơn', ''),
    ('3', 'btnUpdate', 'Button', 'Cập nhật trạng thái', '')
])
add_p('[Các form được vẽ bằng công cụ figma / draw.io và cắt HTML tương ứng]')

# 2.3 (DB)
add_h2('2.3. Thiết kế cơ sở dữ liệu')
add_p('Lược đồ cơ sở dữ liệu quan hệ. Mô hình cơ sở dữ liệu quan hệ, bao gồm bảng, thuộc tính, kiểu dữ liệu:')
add_p('1. Bảng Customers')
add_bullet('customer_id (int) - Khóa chính (PK)')
add_bullet('customer_name (nvarchar(50)) - Tên khách hàng')
add_bullet('customer_address (nvarchar(100)) - Địa chỉ')
add_p('2. Bảng Items')
add_bullet('item_id (int) - Khóa chính (PK)')
add_bullet('item_price (money) - Giá tiền')
add_bullet('item_description (nvarchar(500)) - Mô tả hàng')
add_p('3. Bảng Orders')
add_bullet('order_id (int) - Khóa chính (PK)')
add_bullet('order_date (datetime) - Ngày hóa đơn')
add_bullet('customer_id (int) - Khóa ngoại (FK)')
add_p('4. Bảng OrderDetails')
add_bullet('order_id (int) - Khóa chính, Khóa ngoại (PK, FK)')
add_bullet('item_id (int) - Khóa chính, Khóa ngoại (PK, FK)')
add_bullet('amount (int) - Số lượng')

add_p('[Hình 2.2 Mô hình liên kết thực thể]')
add_p('[Hình 2.3 Mô hình vật lý csdl]')

add_p('Các truy vấn. (Stored Procedured)')
add_p('- Tìm hóa đơn có giá trị cao nhất:')
add_p('SELECT TOP 1 o.order_id, SUM(od.amount * i.item_price) AS Total FROM Orders o JOIN OrderDetails od ON o.order_id = od.order_id JOIN Items i ON od.item_id = i.item_id GROUP BY o.order_id ORDER BY Total DESC;')

add_p('- Tìm hàng bán chạy nhất trong khoảng thời gian:')
add_p("SELECT TOP 1 i.item_id, SUM(od.amount) AS Sold FROM Items i JOIN OrderDetails od ON i.item_id = od.item_id JOIN Orders o ON od.order_id = o.order_id WHERE o.order_date BETWEEN '2023-01-01' AND '2023-12-31' GROUP BY i.item_id ORDER BY Sold DESC;")

add_p('Các cập nhật dữ liệu:')
add_bullet("INSERT INTO Customers(customer_name, customer_address) VALUES ('Nguyen Van A', 'Ha Noi');")
add_bullet("UPDATE Items SET item_price = 500000 WHERE item_id = 1;")
add_bullet("DELETE FROM Orders WHERE order_id = 999;")

# 2.4
add_h2('2.4. Tổ chức dự án, mô tả file mã nguồn')
add_p('Dự án được tổ chức bao gồm các file mã nguồn phân lớp rõ ràng (Entity, Repository, Service, Controller, Views). Mã nguồn được quản lý phiên bản và lưu trữ trong cấu trúc thư mục chuẩn.')

# 2.5
add_h2('2.5 Kết chương.')
add_p('Chương này đã làm rõ thiết kế kiến trúc hệ thống, phân tích các giao diện người dùng và cấu trúc cơ sở dữ liệu quan hệ phục vụ cho ứng dụng.')

doc.save('E:\\EAUT\\ProjectJava\\DeTaiCNJ18_Nhom7.docx')
