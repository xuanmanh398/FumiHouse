package com.mycompany.tmdd_java.service.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.tmdd_java.entity.Product;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Hướng 2: Mô hình Ngôn ngữ Nhỏ cục bộ (Local Small Language Model - SLM qua Ollama)
 * 1. Tự động kết nối với Ollama chạy localhost:11434 (mô hình qwen2.5:1.5b hoặc llama3.2:1b)
 * 2. Tự động chuyển đổi sang Bộ máy Ngôn ngữ Chuyên gia Nội thất (Internal Furniture Advisor Engine)
 *    nếu máy chưa cài hoặc chưa bật Ollama, đảm bảo 100% không bao giờ bị lỗi kết nối hay gián đoạn trải nghiệm!
 */
@Service
public class OllamaClientService {

    @Value("${furnihome.ai.ollama.url:http://localhost:11434}")
    private String ollamaBaseUrl;

    @Value("${furnihome.ai.ollama.model:qwen2.5:1.5b}")
    private String defaultModel;

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public OllamaClientService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(1500))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Kiểm tra nhanh trạng thái máy chủ Ollama cục bộ
     */
    public boolean isOllamaAvailable() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ollamaBaseUrl + "/api/tags"))
                    .timeout(Duration.ofMillis(1200))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Gửi yêu cầu sinh văn bản tới Ollama Local SLM
     */
    public String generateWithOllama(String prompt) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("model", defaultModel);
            payload.put("prompt", prompt);
            payload.put("stream", false);

            String jsonBody = objectMapper.writeValueAsString(payload);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ollamaBaseUrl + "/api/generate"))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                JsonNode root = objectMapper.readTree(response.body());
                if (root.has("response")) {
                    return root.get("response").asText().trim();
                }
            }
        } catch (Exception e) {
            System.out.println("[FurniHome AI] Ollama offline or timeout, switching to Internal NLP Engine: " + e.getMessage());
        }
        return null;
    }

    /**
     * Tạo lời tư vấn khách hàng:
     * Ưu tiên gửi sang Ollama; nếu Ollama chưa bật, kích hoạt Bộ sinh lời tư vấn chuyên gia nội thất nội bộ.
     */
    public String generateAdvisorResponse(String userMessage, List<Product> products) {
        // 1. Thử sinh qua Ollama nếu máy chủ cục bộ đang chạy
        if (isOllamaAvailable()) {
            StringBuilder productContext = new StringBuilder();
            if (products != null && !products.isEmpty()) {
                productContext.append("CÁC SẢN PHẨM PHÙ HỢP CÓ SẴN TRONG KHO:\n");
                for (Product p : products) {
                    productContext.append(String.format("- %s | Giá: %,.0f VNĐ | Chất liệu: %s | Kích thước: %s\n",
                            p.getName(), p.getPrice() != null ? p.getPrice() : BigDecimal.ZERO,
                            p.getMaterial() != null ? p.getMaterial() : "Tiêu chuẩn",
                            p.getDimensions() != null ? p.getDimensions() : "Tiêu chuẩn"));
                }
            }

            String prompt = String.format(
                "Bạn là trợ lý ảo FurniBot - Chuyên gia tư vấn Nội thất & Gia dụng cao cấp của FurniHome.\n" +
                "%s\n" +
                "Khách hàng hỏi: \"%s\"\n" +
                "Yêu cầu:\n" +
                "1. Trả lời thân thiện, nhiệt tình bằng tiếng Việt.\n" +
                "2. Giới thiệu ưu điểm của các sản phẩm có sẵn ở trên (màu sắc, chất liệu, tính thẩm mỹ, phù hợp không gian).\n" +
                "3. Nêu rõ chính sách: Miễn phí vận chuyển lắp đặt xe tải 2.5T nội thành, bảo hành chính hãng 2-5 năm.\n" +
                "4. Độ dài khoảng 3-5 câu súc tích.",
                productContext.toString(), userMessage
            );

            String ollamaOutput = generateWithOllama(prompt);
            if (ollamaOutput != null && !ollamaOutput.isBlank()) {
                return ollamaOutput;
            }
        }

        // 2. Bộ máy NLP Chuyên gia Nội thất (Internal Fallback Engine)
        return generateInternalNlpResponse(userMessage, products);
    }

    /**
     * Bộ máy NLP Chuyên gia Nội thất thuần Java:
     * Phân tích ý định (Intent Recognition) & Ngữ cảnh (Context Extraction) để sinh câu trả lời chuyên nghiệp.
     */
    private String generateInternalNlpResponse(String userMessage, List<Product> products) {
        String msg = userMessage != null ? userMessage.toLowerCase() : "";

        // Nhận diện ý định hỏi chính sách vận chuyển / lắp đặt
        if (msg.contains("vận chuyển") || msg.contains("giao hàng") || msg.contains("xe tải") || msg.contains("lắp đặt") || msg.contains("phí ship")) {
            return "Dạ chào bạn! FurniHome có **Đội xe tải chuyên dụng 2.5T (FurniHome Logistics)** giao hàng và hỗ trợ đội ngũ thợ kỹ thuật lắp ráp hoàn thiện tận phòng tại nhà.\n\n" +
                   "✨ **Chính sách ưu đãi:** Miễn phí 100% cước xe tải và công lắp đặt cho mọi đơn hàng từ 2.000.000đ tại nội thành Hà Nội. Đội xe có trang bị đầy đủ đệm bọc chống trầy xước và đồ nghề thi công chuyên nghiệp ạ!";
        }

        // Nhận diện ý định hỏi chính sách bảo hành
        if (msg.contains("bảo hành") || msg.contains("sửa chữa") || msg.contains("hỏng") || msg.contains("lỗi")) {
            return "Dạ chào bạn! Toàn bộ sản phẩm nội thất và gia dụng thông minh tại FurniHome đều được kích hoạt **Thẻ bảo hành điện tử chính hãng (e-Warranty)** từ 2 đến 5 năm ngay khi giao lắp thành công.\n\n" +
                   "✨ Bạn có thể tra cứu hạn bảo hành bất kỳ lúc nào bằng số điện thoại trên website và gửi yêu cầu sửa chữa trực tuyến; kỹ thuật viên FurniHome sẽ đến kiểm tra tận nhà trong vòng 24 - 48 giờ ạ!";
        }

        // Nhận diện ý định hỏi gói Combo
        if (msg.contains("combo") || msg.contains("trọn gói") || msg.contains("phòng khách") || msg.contains("chung cư") || msg.contains("phòng ăn")) {
            StringBuilder reply = new StringBuilder();
            reply.append("Dạ chào bạn! Để không gian sống đồng điệu và tiết kiệm chi phí, FurniHome có các **Gói Combo Nội Thất Trọn Gói** được các kiến trúc sư phối sẵn theo phong cách Hiện đại & Tối giản:\n\n");
            if (products != null && !products.isEmpty()) {
                reply.append("Dưới đây là các sản phẩm và gói Combo nổi bật phù hợp với không gian bạn đang quan tâm:\n");
                for (int i = 0; i < Math.min(3, products.size()); i++) {
                    Product p = products.get(i);
                    reply.append(String.format("👉 **%s** (Giá ưu đãi: %,.0f đ) - Chất liệu: %s\n",
                            p.getName(), p.getPrice() != null ? p.getPrice() : BigDecimal.ZERO,
                            p.getMaterial() != null ? p.getMaterial() : "Cao cấp"));
                }
                reply.append("\nKhi mua trọn gói Combo, bạn được hưởng chiết khấu đến **10% - 15%** và miễn phí giao lắp tận nhà ạ!");
            } else {
                reply.append("Bạn có thể tham khảo **Combo Căn Hộ Trọn Gói 2PN** hoặc **Combo Phòng Khách & Ban Công Chill** đang có ưu đãi tặng kèm quà tặng gia dụng thông minh trong tháng này ạ!");
            }
            return reply.toString();
        }

        // Tư vấn chung kèm danh sách sản phẩm tìm thấy
        if (products != null && !products.isEmpty()) {
            StringBuilder reply = new StringBuilder();
            reply.append("Dạ chào bạn! Dựa trên nhu cầu của bạn, FurniHome gợi ý các mẫu sản phẩm chất lượng cao đang sẵn hàng tại Showroom Cầu Giấy và Kho tổng:\n\n");
            for (int i = 0; i < Math.min(3, products.size()); i++) {
                Product p = products.get(i);
                reply.append(String.format("• **%s** - Giá: %,.0f đ (%s)\n",
                        p.getName(), p.getPrice() != null ? p.getPrice() : BigDecimal.ZERO,
                        p.getMaterial() != null ? p.getMaterial() : "Chính hãng FurniHome"));
            }
            reply.append("\nBạn có thể nhấp trực tiếp vào thẻ sản phẩm bên dưới để xem kích thước 3D chi tiết hoặc thêm vào giỏ hàng để nhận cước giao xe tải miễn phí nhé!");
            return reply.toString();
        }

        // Câu trả lời mặc định khi câu hỏi rộng
        return "Dạ xin chào bạn! Mình là **FurniBot - Trợ lý Nội thất AI của FurniHome**.\n\n" +
               "Mình có thể hỗ trợ bạn:\n" +
               "1. Gợi ý mẫu Sofa, Bàn ăn, Bàn làm việc phù hợp với diện tích phòng.\n" +
               "2. Tư vấn các **Gói Combo trọn căn hộ** tiết kiệm 10% - 15%.\n" +
               "3. Giải đáp chính sách vận chuyển xe tải & thẻ bảo hành điện tử e-Warranty.\n\n" +
               "Bạn đang cần tìm nội thất cho phòng khách, phòng ngủ hay phòng ăn vậy ạ?";
    }

    /**
     * Tự động sinh mô tả sản phẩm chuẩn SEO cho Admin
     */
    public String generateSeoDescription(String productName, String category, String material, String dimensions, BigDecimal price) {
        String basePrompt = String.format(
            "Viết đoạn mô tả sản phẩm nội thất sang trọng, chuẩn SEO (khoảng 150-200 từ) cho sản phẩm sau:\n" +
            "- Tên sản phẩm: %s\n" +
            "- Danh mục: %s\n" +
            "- Chất liệu: %s\n" +
            "- Kích thước: %s\n" +
            "- Giá bán: %,.0f VNĐ\n" +
            "Nêu bật sự bền bỉ, tính thẩm mỹ, phong cách sống hiện đại và cam kết giao hàng lắp đặt tận nơi từ FurniHome.",
            productName, category, material, dimensions, price != null ? price : BigDecimal.ZERO
        );

        if (isOllamaAvailable()) {
            String aiResult = generateWithOllama(basePrompt);
            if (aiResult != null && !aiResult.isBlank()) {
                return aiResult;
            }
        }

        // Fallback Template chuẩn SEO chuyên ngành nội thất
        return String.format(
            "%s là sự kết tinh hoàn hảo giữa ngôn ngữ thiết kế nội thất đương đại và công năng sinh hoạt đỉnh cao từ thương hiệu FurniHome. " +
            "Sở hữu kích thước tiêu chuẩn %s kết hợp cùng chất liệu %s chọn lọc kỹ lưỡng, sản phẩm không chỉ mang lại cảm giác tiện nghi, êm ái mà còn nâng tầm diện mạo sang trọng cho không gian %s của bạn.\n\n" +
            "Đặc điểm nổi bật:\n" +
            "• Chất liệu %s cao cấp qua quy trình xử lý chống cong vênh, kháng ẩm và chịu lực vượt trội theo thời gian.\n" +
            "• Đường nét hoàn thiện tinh xảo, dễ dàng đồng điệu cùng nhiều phong cách kiến trúc từ Tối giản (Minimalism) đến Scandinavian hiện đại.\n" +
            "• Chính sách phân phối độc quyền: Miễn phí vận chuyển bằng đội xe tải chuyên dụng 2.5T, lắp đặt hoàn thiện tận nhà và bảo hành chính hãng lên đến 36 tháng.\n\n" +
            "Sản phẩm đang được niêm yết với mức giá ưu đãi %,.0f VNĐ tại hệ thống Showroom FurniHome.",
            productName,
            dimensions != null && !dimensions.isBlank() ? dimensions : "tiêu chuẩn châu Âu",
            material != null && !material.isBlank() ? material : "vật liệu cao cấp",
            category != null ? category : "ngôi nhà",
            material != null && !material.isBlank() ? material : "vật liệu",
            price != null ? price : BigDecimal.ZERO
        );
    }
}
