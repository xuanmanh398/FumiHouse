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
 * Lớp điều phối kiến trúc Hybrid AI Triple-Engine:
 * Tầng 1: Thuật toán ML Java (Cosine Similarity + Apriori) lọc đúng số liệu từ MySQL
 * Tầng 2: Google Gemini API (khi cấu hình API Key) - Tự động nhận diện Model
 * Tầng 3: Local SLM (Ollama) / Chuyên gia NLP diễn đạt tiếng Việt tự nhiên (100% Offline)
 */
@Service
public class HybridAiService {

    @Autowired
    private RecommendationService recommendationService;

    @Autowired
    private OllamaClientService ollamaClientService;

    @Autowired
    private GeminiClientService geminiClientService;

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

        // 1. Phân tích ngữ cảnh & tìm kiếm sản phẩm phù hợp
        String lowerMsg = userMsg.toLowerCase();
        boolean isPolicyQuestion = lowerMsg.contains("vận chuyển") || lowerMsg.contains("giao hàng")
                || lowerMsg.contains("xe tải") || lowerMsg.contains("lắp đặt") || lowerMsg.contains("phí ship")
                || lowerMsg.contains("bảo hành") || lowerMsg.contains("sửa chữa");

        if (!isPolicyQuestion) {
            if (productId != null && productId > 0) {
                if (lowerMsg.contains("kèm") || lowerMsg.contains("combo") || lowerMsg.contains("cùng")) {
                    relevantProducts = recommendationService.getFrequentlyBoughtTogether(productId, 3);
                } else {
                    relevantProducts = recommendationService.getSimilarProducts(productId, 3);
                }
            } else {
                Double budget = extractBudgetFromMessage(userMsg);
                relevantProducts = recommendationService.searchSmartRecommendations(userMsg, budget, 3);
            }
        }

        // 2. Chuyển ngữ cảnh sản phẩm cho Bộ máy ngôn ngữ xử lý:
        // Cấp 1: Google Gemini API (Nếu có cấu hình API Key)
        // Cấp 2: Ollama Local SLM (Nếu Gemini không cấu hình)
        // Cấp 3: Bộ máy NLP Chuyên gia Nội thất thuần Java
        String replyText = null;
        String engineName = "FurniHome Hybrid AI Engine";

        if (geminiClientService != null && geminiClientService.isGeminiAvailable()) {
            replyText = geminiClientService.generateAdvisorResponse(userMsg, relevantProducts);
            if (replyText != null && !replyText.isBlank()) {
                engineName = "Google Gemini (" + geminiClientService.getDetectedModel() + ")";
            }
        }

        if (replyText == null || replyText.isBlank()) {
            replyText = ollamaClientService.generateAdvisorResponse(userMsg, relevantProducts);
            if (ollamaClientService.isOllamaAvailable()) {
                engineName = "Ollama Local SLM (Qwen2.5)";
            }
        }

        List<ProductCardDto> dtoList = relevantProducts.stream()
                .map(ProductCardDto::new)
                .collect(Collectors.toList());

        return new ChatResponse(replyText, dtoList, engineName);
    }

    /**
     * Tự động sinh mô tả SEO kết hợp Gemini và Fallback
     */
    public String generateSeoDescription(String productName, String category, String material, String dimensions, BigDecimal price) {
        if (geminiClientService != null && geminiClientService.isGeminiAvailable()) {
            String res = geminiClientService.generateSeoDescription(productName, category, material, dimensions, price);
            if (res != null && !res.isBlank()) {
                return res;
            }
        }
        return ollamaClientService.generateSeoDescription(productName, category, material, dimensions, price);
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
