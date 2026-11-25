package com.mycompany.tmdd_java.service.ai;

import com.mycompany.tmdd_java.entity.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Lớp điều phối kiến trúc Hybrid AI (Kết hợp Hướng 1 & Hướng 2):
 * Tầng 1: Thuật toán ML Java (Cosine Similarity + Apriori) lọc đúng số liệu từ MySQL
 * Tầng 2: Local SLM (Ollama) / Chuyên gia NLP diễn đạt câu trả lời tiếng Việt tự nhiên
 */
@Service
public class HybridAiService {

    @Autowired
    private RecommendationService recommendationService;

    @Autowired
    private OllamaClientService ollamaClientService;

    public static class ChatRequest {
        private String message;
        private Long currentProductId;

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public Long getCurrentProductId() { return currentProductId; }
        public void setCurrentProductId(Long currentProductId) { this.currentProductId = currentProductId; }
    }

    public static class ProductCardDto {
        private Long id;
        private String name;
        private String sku;
        private BigDecimal price;
        private String formattedPrice;
        private String imageUrl;
        private String material;
        private String categoryName;

        public ProductCardDto() {}

        public ProductCardDto(Product p) {
            this.id = p.getId();
            this.name = p.getName();
            this.sku = p.getSku();
            this.price = p.getPrice();
            DecimalFormat df = new DecimalFormat("#,###");
            this.formattedPrice = p.getPrice() != null ? df.format(p.getPrice()) + "đ" : "0đ";
            this.imageUrl = p.getImageUrl() != null && !p.getImageUrl().isBlank() ? p.getImageUrl() : "/images/products/furni-sofa-001.png";
            this.material = p.getMaterial();
            this.categoryName = p.getCategory() != null ? p.getCategory().getName() : "";
        }

        public Long getId() { return id; }
        public String getName() { return name; }
        public String getSku() { return sku; }
        public BigDecimal getPrice() { return price; }
        public String getFormattedPrice() { return formattedPrice; }
        public String getImageUrl() { return imageUrl; }
        public String getMaterial() { return material; }
        public String getCategoryName() { return categoryName; }
    }

    public static class ChatResponse {
        private String reply;
        private List<ProductCardDto> products;
        private String aiEngine;

        public ChatResponse(String reply, List<ProductCardDto> products, String aiEngine) {
            this.reply = reply;
            this.products = products;
            this.aiEngine = aiEngine;
        }

        public String getReply() { return reply; }
        public List<ProductCardDto> getProducts() { return products; }
        public String getAiEngine() { return aiEngine; }
    }

    /**
     * Xử lý luồng Chat thông minh kết hợp Hướng 1 & 2
     */
    public ChatResponse processChat(ChatRequest request) {
        String userMsg = request.getMessage() != null ? request.getMessage().trim() : "";
        Long productId = request.getCurrentProductId();

        List<Product> relevantProducts = new ArrayList<>();

        // 1. Phân tích ngữ cảnh & tìm kiếm sản phẩm phù hợp qua thuật toán Java (Hướng 1)
        if (productId != null && productId > 0) {
            // Nếu khách đang xem 1 sản phẩm cụ thể -> lấy sản phẩm đồng điệu (Cosine) hoặc mua kèm (Apriori)
            if (userMsg.toLowerCase().contains("kèm") || userMsg.toLowerCase().contains("combo") || userMsg.toLowerCase().contains("cùng")) {
                relevantProducts = recommendationService.getFrequentlyBoughtTogether(productId, 3);
            } else {
                relevantProducts = recommendationService.getSimilarProducts(productId, 3);
            }
        } else {
            // Trích xuất ngân sách nếu người dùng có nhập số tiền (VD: "dưới 20 triệu", "tầm 15tr", "30 triệu")
            Double budget = extractBudgetFromMessage(userMsg);
            relevantProducts = recommendationService.searchSmartRecommendations(userMsg, budget, 3);
        }

        // 2. Chuyển ngữ cảnh sản phẩm cho Bộ máy ngôn ngữ xử lý (Hướng 2 - Ollama hoặc NLP)
        String replyText = ollamaClientService.generateAdvisorResponse(userMsg, relevantProducts);
        String engineName = ollamaClientService.isOllamaAvailable() ? "Ollama Local SLM (Qwen2.5)" : "FurniHome Hybrid AI Engine";

        List<ProductCardDto> dtoList = relevantProducts.stream()
                .map(ProductCardDto::new)
                .collect(Collectors.toList());

        return new ChatResponse(replyText, dtoList, engineName);
    }

    /**
     * Trợ giúp trích xuất ngân sách từ câu hỏi tự nhiên của khách
     */
    private Double extractBudgetFromMessage(String msg) {
        String lower = msg.toLowerCase();
        try {
            // Regex tìm các dạng: 20 triệu, 15 tr, 30tr, 25.000.000
            Pattern pTriet = Pattern.compile("(\\d+([.,]\\d+)?)\\s*(triệu|trieu|tr)");
            Matcher m = pTriet.matcher(lower);
            if (m.find()) {
                double val = Double.parseDouble(m.group(1).replace(",", "."));
                return val * 1_000_000.0;
            }

            Pattern pVnd = Pattern.compile("(\\d{1,3}([.,]\\d{3})+)\\s*(đ|vnd|dong)?");
            Matcher mVnd = pVnd.matcher(lower);
            if (mVnd.find()) {
                String raw = mVnd.group(1).replaceAll("[.,]", "");
                return Double.parseDouble(raw);
            }
        } catch (Exception ignored) {}
        return null;
    }
}
