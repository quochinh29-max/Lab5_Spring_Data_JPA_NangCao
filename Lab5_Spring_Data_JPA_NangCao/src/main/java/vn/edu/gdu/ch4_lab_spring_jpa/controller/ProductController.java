package vn.edu.gdu.ch4_lab_spring_jpa.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.edu.gdu.ch4_lab_spring_jpa.entity.Product;
import vn.edu.gdu.ch4_lab_spring_jpa.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController // Đây là một annotation đánh dấu một class Java đóng vai trò là một "Người điều khiển" (Controller). Bản chất, @RestController là phiên bản rút gọn, kết hợp của hai annotation khác là @Controller và @ResponseBody.
                // Khi bạn gắn @RestController lên đầu một class, Spring Boot sẽ tự động hiểu rằng class này dùng để nhận các HTTP request (GET, POST, PUT, DELETE...) và trả về dữ liệu thuần túy (thường là định dạng JSON hoặc XML), chứ không phải trả về một trang giao diện (như HTML, JSP hay Thymeleaf).
@RequestMapping("/api/products") //"Tôi quản lý tất cả các yêu cầu nào liên quan đến kho chứa sản phẩm (đường dẫn bắt đầu bằng /api/products)."
public class ProductController {
    private final ProductRepository productRepository;
    // Constructor Injection (tiêm phụ thuộc qua Constructor)
    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    // ── 1. API lấy danh sách tất cả sản phẩm ──
    @GetMapping // là gì? Nó là một annotation để báo hiệu: "Hàm này chuyên dùng để đón các yêu cầu HTTP mang phương thức GET (phương thức chuyên dùng để lấy/đọc dữ liệu)".
    public List<Product> getAllProducts() { // Hàm này khai báo rằng kết quả trả về sẽ là một danh sách (List) chứa các đối tượng sản phẩm (Product).
        return productRepository.findAll();
        // Khi có người truy cập vào API lấy danh sách sản phẩm, Controller sẽ tiếp nhận, gọi Repository
        // xuống database quét toàn bộ sản phẩm lên, và ném trả lại cho người dùng dưới dạng JSON một cách tự động, an toàn và tinh gọn.
    }
    // ── 2. API lấy sản phẩm theo ID ──
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        Optional<Product> product = productRepository.findById(id);
        return product.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    // ── 3. API thêm mới sản phẩm ──
    @PostMapping // gửi thêm mới
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        Product savedProduct = productRepository.save(product); // lưu dữ liệu vào DB
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
        //Frontend gửi yêu cầu: "Ê phục vụ, thêm cho tôi món hàng này: {Tên: Giày, Giá: 500}" (dùng phương thức POST).
        //
        //Controller tiếp nhận: Nhờ @RequestBody, Spring Boot biến chuỗi {Tên: Giày...} kia thành đối tượng Product trong Java.
        //
        //Repository làm việc: Đem đối tượng đó cất vào database. Database cấp cho đôi giày cái mã số ID = 10.
        //
        //Trả kết quả: Phục vụ đóng gói đối tượng Giày (ID=10, Giá=500) vào hộp, dán nhãn màu xanh 201 CREATED và gửi lại cho Frontend. Frontend nhận được sẽ biết mã số thực tế của đôi giày để dùng cho các chức năng khác.
    }
    // ── 4. API cập nhật sản phẩm ──
    @PutMapping("/{id}") // phương thức cập nhật
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id, // @PathVariable Long id: Lấy con số 123 từ URL xuống. Nó giúp anh phục vụ biết khách muốn sửa món hàng nào.
            @RequestBody Product productDetails) { //   @RequestBody Product productDetails: Lấy thông tin mới mà khách muốn cập nhật (thường là một chuỗi JSON như {"name": "Áo mới", "price": 200}). Spring Boot sẽ biến nó thành đối tượng productDetails.
        Optional<Product> existingProduct = productRepository.findById(id);
        if (existingProduct.isPresent()) {
            Product product = existingProduct.get();
            product.setName(productDetails.getName());
            product.setPrice(productDetails.getPrice());
            product.setSku(productDetails.getSku());
            Product updatedProduct = productRepository.save(product);
            return ResponseEntity.ok(updatedProduct);
            // existingProduct.get(): Lôi cái sản phẩm cũ (hiện đang nằm trong database) ra khỏi hộp Optional. Ta gọi nó là product.
            //
            //Quá trình "thay áo mới": Các lệnh .set... sẽ lấy thông tin mới từ productDetails (do khách gửi lên) để đắp đè lên đối tượng product cũ.
            //
            //productRepository.save(product): Lại là hàm save(), nhưng lần này anh thủ kho rất thông minh. Vì đối tượng product này đã có sẵn ID từ trước, hàm save() sẽ tự động hiểu đây là lệnh UPDATE (cập nhật) chứ không phải INSERT (thêm mới) nữa. Nó sẽ ghi đè dữ liệu mới vào đúng vị trí cũ trong database.
        }
        return ResponseEntity.notFound().build();
    }
    // ── 5. API xóa sản phẩm ──
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        if (productRepository.existsById(id)) {
            productRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    // ── 6. API đếm tổng số sản phẩm ──
    @GetMapping("/count")
    public long countProducts() {
        return productRepository.count();
    }

    // ── 7. API Tìm kiếm sản phẩm theo từ khóa tên (Chương 5) ──
    @GetMapping("/search")
    public List<Product> searchProducts(@RequestParam String keyword) {
        return productRepository.findByNameContainingIgnoreCase(keyword);
    }
    // ── 8. API Lọc sản phẩm theo khoảng giá (Chương 5) ──
    @GetMapping("/price-range")
    public List<Product> getProductsByPriceRange(
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max) {
        return productRepository.findByPriceBetween(min, max);
    }
    // ── 9. API Lấy các sản phẩm đắt tiền hơn mức tối thiểu (Chương 5) ──
    @GetMapping("/expensive")
    public List<Product> getExpensiveProducts(@RequestParam BigDecimal minPrice) {
        return productRepository.findExpensiveProducts(minPrice);
    }
    // ── 10. API Lấy Top 3 sản phẩm đắt nhất (Chương 5 - Native SQL) ──
    @GetMapping("/top3")
    public List<Product> getTop3Expensive() {
        return productRepository.findTop3ExpensiveProducts();
    }
    // ── 11. API Cập nhật tăng giá sản phẩm theo tỷ lệ (Chương 5 - Modifying) ──
    @PutMapping("/{id}/increase-price")
    public ResponseEntity<String> increaseProductPrice(
            @PathVariable Long id,
            @RequestParam BigDecimal rate) {
        int updatedRows = productRepository.updateProductPrice(id, rate);
        if (updatedRows > 0) {
            return ResponseEntity.ok("Cập nhật giá thành công cho sản phẩm ID: " +
                    id);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Không tìm thấy sản phẩm ID: " + id);
    }
}
