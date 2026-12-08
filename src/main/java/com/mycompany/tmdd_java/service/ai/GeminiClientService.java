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
import java.util.*;

/**
 * Service tích hợp Google Gemini API với cơ chế tự động nhận diện Model (Auto-detect Model):
 * 1. Tự động truy vấn danh sách model khả dụng theo API Key
 * 2. Tự động ưu tiên chọn model tối ưu nhất (Gemini 2.0 Flash -> 1.5 Flash -> 1.5 Pro)
 * 3. Sinh câu trả lời tư vấn nội thất & sinh mô tả SEO
 */
@Service
public class GeminiClientService {

    @Value("${furnihome.ai.gemini.api-key:}")
    private String apiKey;

    private String detectedModel = "gemini-1.5-flash";
    private boolean modelDetected = false;

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public GeminiClientService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    public synchronized String getApiKey() {
        if (apiKey != null && !apiKey.isBlank()) {
            return apiKey.trim();
        }
        String envKey = System.getenv("GEMINI_API_KEY");
        if (envKey != null && !envKey.isBlank()) {
            return envKey.trim();
        }
        return "";
    }

    public synchronized void setApiKey(String key) {
        this.apiKey = key != null ? key.trim() : "";
        this.modelDetected = false;
        if (!this.apiKey.isBlank()) {
            autoDetectModel();
        }
    }

    public boolean isGeminiAvailable() {
        String key = getApiKey();
        return key != null && !key.isBlank() && key.length() > 20;
    }

    public String getDetectedModel() {
        return detectedModel;
    }

    /**
     * Tự động quét và nhận diện model Google Gemini khả dụng cho API Key
     * Gọi GET https://generativelanguage.googleapis.com/v1beta/models?key={apiKey}
     */
    public synchronized String autoDetectModel() {
        String key = getApiKey();
        if (key.isBlank()) {
            return detectedModel;
        }

        try {
            String url = "https://generativelanguage.googleapis.com/v1beta/models?key=" + key;
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(8))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                JsonNode root = objectMapper.readTree(response.body());
                if (root.has("models") && root.get("models").isArray()) {
                    List<String> candidateModels = new ArrayList<>();
                    for (JsonNode m : root.get("models")) {
                        String name = m.has("name") ? m.get("name").asText() : "";
                        // Format: models/gemini-1.5-flash
                        String simpleName = name.startsWith("models/") ? name.substring(7) : name;

                        boolean supportsGenerate = false;
                        if (m.has("supportedGenerationMethods")) {
                            for (JsonNode method : m.get("supportedGenerationMethods")) {
                                if ("generateContent".equalsIgnoreCase(method.asText())) {
                                    supportsGenerate = true;
                                    break;
                                }
                            }
                        }

                        if (supportsGenerate && simpleName.toLowerCase().contains("gemini")) {
                            candidateModels.add(simpleName);
                        }
                    }

                    // Ưu tiên chọn model tối ưu nhất theo thứ tự
                    String[] priorities = {
                        "gemini-2.0-flash",
                        "gemini-2.0-flash-exp",
                        "gemini-1.5-flash",
                        "gemini-1.5-flash-latest",
                        "gemini-1.5-flash-8b",
                        "gemini-1.5-pro",
                        "gemini-1.5-pro-latest",
                        "gemini-pro"
                    };

                    for (String prio : priorities) {
                        for (String cand : candidateModels) {
                            if (cand.equalsIgnoreCase(prio)) {
                                this.detectedModel = cand;
                                this.modelDetected = true;
                                System.out.println("[FurniHome AI] Auto-detected best Gemini Model: " + this.detectedModel);
                                return this.detectedModel;
                            }
                        }
                    }

                    // Nếu không có trong danh sách ưu tiên nhưng có model gemini bất kỳ
                    if (!candidateModels.isEmpty()) {
                        this.detectedModel = candidateModels.get(0);
                        this.modelDetected = true;
                        return this.detectedModel;
                    }
                }
            } else {
                System.out.println("[FurniHome AI] Gemini Model detection returned status: " + response.statusCode());
            }
        } catch (Exception e) {
            System.out.println("[FurniHome AI] Could not auto-detect Gemini models: " + e.getMessage() + " (falling back to " + detectedModel + ")");
        }

        this.modelDetected = true;
        return detectedModel;
    }

    /**
     * Gửi yêu cầu sinh văn bản qua Google Gemini API
     */
    public String generateWithGemini(String prompt) {
        String key = getApiKey();
        if (key.isBlank()) {
            return null;
        }

        if (!modelDetected) {
            autoDetectModel();
        }

        try {
            String model = this.detectedModel != null ? this.detectedModel : "gemini-1.5-flash";
            String url = "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent?key=" + key;

            // Xây dựng payload theo chuẩn Gemini API v1beta
            Map<String, Object> part = new HashMap<>();
            part.put("text", prompt);

            Map<String, Object> content = new HashMap<>();
            content.put("parts", Collections.singletonList(part));

            Map<String, Object> genConfig = new HashMap<>();
            genConfig.put("temperature", 0.7);
            genConfig.put("maxOutputTokens", 800);

            Map<String, Object> payload = new HashMap<>();
            payload.put("contents", Collections.singletonList(content));
            payload.put("generationConfig", genConfig);

            String requestJson = objectMapper.writeValueAsString(payload);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(12))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestJson))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                JsonNode root = objectMapper.readTree(response.body());
                if (root.has("candidates") && root.get("candidates").isArray() && root.get("candidates").size() > 0) {
                    JsonNode candidate = root.get("candidates").get(0);
                    if (candidate.has("content") && candidate.get("content").has("parts")) {
                        JsonNode parts = candidate.get("content").get("parts");
                        if (parts.isArray() && parts.size() > 0 && parts.get(0).has("text")) {
                            return parts.get(0).get("text").asText().trim();
                        }
                    }
                }
            } else {
                System.out.println("[FurniHome AI] Gemini API error status " + response.statusCode() + ": " + response.body());
            }
        } catch (Exception e) {
            System.out.println("[FurniHome AI] Gemini API call exception: " + e.getMessage());
        }
        return null;
    }

    /**
     * Tạo lời tư vấn khách hàng qua Google Gemini
     */
    public String generateAdvisorResponse(String userMessage, List<Product> products) {
        StringBuilder productContext = new StringBuilder();
        if (products != null && !products.isEmpty()) {
            productContext.append("CÁC SẢN PHẨM PHÙ HỢP CÓ SẴN TRONG KHO FURNIHOME:\n");
            for (Product p : products) {
                productContext.append(String.format("- %s | Giá: %,.0f VNĐ | Chất liệu: %s | Kích thước: %s\n",
                        p.getName(), p.getPrice() != null ? p.getPrice() : BigDecimal.ZERO,
                        p.getMaterial() != null ? p.getMaterial() : "Tiêu chuẩn cao cấp",
                        p.getDimensions() != null ? p.getDimensions() : "Tiêu chuẩn"));
            }
        }

        String prompt = String.format(
            "Bạn là trợ lý ảo FurniBot - Chuyên gia tư vấn Nội thất & Gia dụng cao cấp của thương hiệu FurniHome.\n" +
            "%s\n" +
            "Khách hàng hỏi: \"%s\"\n" +
            "Yêu cầu:\n" +
            "1. Trả lời thân thiện, nhiệt tình bằng tiếng Việt tự nhiên.\n" +
            "2. Giới thiệu ưu điểm của các sản phẩm có sẵn ở trên (màu sắc, chất liệu, tính thẩm mỹ, phù hợp không gian).\n" +
            "3. Nêu rõ chính sách: Miễn phí vận chuyển lắp đặt bằng xe tải chuyên dụng 2.5T nội thành, kích hoạt bảo hành điện tử chính hãng 2-5 năm.\n" +
            "4. Định dạng chữ in đậm các từ khóa nổi bật và gạch đầu dòng rõ ràng, độ dài khoảng 3-5 câu súc tích.",
            productContext.toString(), userMessage
        );

        return generateWithGemini(prompt);
    }

    /**
     * Tự động sinh mô tả sản phẩm chuẩn SEO qua Gemini
     */
    public String generateSeoDescription(String productName, String category, String material, String dimensions, BigDecimal price) {
        String prompt = String.format(
            "Viết đoạn mô tả sản phẩm nội thất sang trọng, chuẩn SEO thương mại điện tử (khoảng 150-200 từ) cho sản phẩm sau:\n" +
            "- Tên sản phẩm: %s\n" +
            "- Danh mục: %s\n" +
            "- Chất liệu: %s\n" +
            "- Kích thước: %s\n" +
            "- Giá bán: %,.0f VNĐ\n" +
            "Yêu cầu:\n" +
            "1. Nêu bật sự bền bỉ, tính thẩm mỹ, phong cách sống hiện đại và cam kết giao hàng lắp đặt tận nơi từ FurniHome.\n" +
            "2. Có phần đặc điểm nổi bật dạng gạch đầu dòng rõ ràng.\n" +
            "3. Cam kết giao hàng xe tải 2.5T và bảo hành chính hãng.",
            productName, category, material, dimensions, price != null ? price : BigDecimal.ZERO
        );

        return generateWithGemini(prompt);
    }
}
