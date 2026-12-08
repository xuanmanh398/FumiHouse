package com.mycompany.tmdd_java.controller;

import com.mycompany.tmdd_java.entity.Product;
import com.mycompany.tmdd_java.service.ai.GeminiClientService;
import com.mycompany.tmdd_java.service.ai.HybridAiService;
import com.mycompany.tmdd_java.service.ai.OllamaClientService;
import com.mycompany.tmdd_java.service.ai.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller cung cấp REST API cho hệ thống AI Hybrid (Hướng 1 & 2):
 * - Chatbot tư vấn khách hàng (FurniBot)
 * - Gợi ý sản phẩm tương đồng (Cosine Similarity)
 * - Gợi ý sản phẩm mua kèm (Apriori)
 * - Tự động phát hiện Combo thông minh cho Admin
 * - Tự động viết mô tả sản phẩm chuẩn SEO
 */
@RestController
@RequestMapping("/api/ai")
public class AiApiController {

    @Autowired
    private HybridAiService hybridAiService;

    @Autowired
    private RecommendationService recommendationService;

    @Autowired
    private OllamaClientService ollamaClientService;

    @Autowired
    private GeminiClientService geminiClientService;

    /**
     * Endpoint Chat thông minh cho khách hàng (Khung chat FurniBot góc phải màn hình)
     */
    @PostMapping("/chat")
    public ResponseEntity<HybridAiService.ChatResponse> chat(@RequestBody HybridAiService.ChatRequest request) {
        HybridAiService.ChatResponse response = hybridAiService.processChat(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint lấy danh sách sản phẩm có phong cách tương đồng (Cosine Similarity)
     */
    @GetMapping("/similar/{productId}")
    public ResponseEntity<List<HybridAiService.ProductCardDto>> getSimilarProducts(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "4") int limit) {
        List<Product> products = recommendationService.getSimilarProducts(productId, limit);
        List<HybridAiService.ProductCardDto> dtos = products.stream()
                .map(HybridAiService.ProductCardDto::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * Endpoint lấy sản phẩm thường được mua kèm theo (Apriori)
     */
    @GetMapping("/frequently-bought/{productId}")
    public ResponseEntity<List<HybridAiService.ProductCardDto>> getFrequentlyBought(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "3") int limit) {
        List<Product> products = recommendationService.getFrequentlyBoughtTogether(productId, limit);
        List<HybridAiService.ProductCardDto> dtos = products.stream()
                .map(HybridAiService.ProductCardDto::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * Endpoint dành cho Admin: Tự động sinh bài viết mô tả sản phẩm chuẩn SEO
     */
    @PostMapping("/admin/generate-seo")
    public ResponseEntity<Map<String, String>> generateSeoDescription(@RequestBody Map<String, Object> req) {
        String name = req.get("name") != null ? req.get("name").toString() : (req.get("productName") != null ? req.get("productName").toString() : "");
        String cat = req.get("category") != null ? req.get("category").toString() : (req.get("categoryName") != null ? req.get("categoryName").toString() : "");
        String mat = req.get("material") != null ? req.get("material").toString() : "";
        String dim = req.get("dimensions") != null ? req.get("dimensions").toString() : "";
        BigDecimal price = BigDecimal.ZERO;
        if (req.get("price") != null) {
            try {
                price = new BigDecimal(req.get("price").toString());
            } catch (Exception ignored) {}
        }

        String seoDesc = hybridAiService.generateSeoDescription(name, cat, mat, dim, price);
        Map<String, String> res = new HashMap<>();
        res.put("description", seoDesc);
        res.put("seoDescription", seoDesc);
        String engine = "FurniHome SEO Generator";
        if (geminiClientService.isGeminiAvailable()) {
            engine = "Google Gemini (" + geminiClientService.getDetectedModel() + ")";
        } else if (ollamaClientService.isOllamaAvailable()) {
            engine = "Ollama Local SLM (Qwen2.5)";
        }
        res.put("engine", engine);
        return ResponseEntity.ok(res);
    }

    /**
     * Endpoint cấu hình Google Gemini API Key và kích hoạt Auto-detect Model
     */
    @PostMapping("/admin/gemini/config")
    public ResponseEntity<Map<String, Object>> configureGemini(@RequestBody Map<String, String> payload) {
        Map<String, Object> response = new HashMap<>();
        String key = payload.get("apiKey");
        if (key == null || key.trim().isBlank()) {
            geminiClientService.setApiKey("");
            response.put("success", false);
            response.put("message", "API Key đã bị xóa hoặc để trống.");
            response.put("detectedModel", "");
            response.put("configured", false);
            return ResponseEntity.ok(response);
        }

        geminiClientService.setApiKey(key.trim());
        String detected = geminiClientService.autoDetectModel();
        boolean available = geminiClientService.isGeminiAvailable();

        response.put("success", available);
        response.put("configured", available);
        response.put("detectedModel", detected);
        response.put("message", available 
                ? "Kết nối Google Gemini thành công! Đã tự động nhận diện Model: " + detected 
                : "Không thể kết nối hoặc xác thực với Gemini API.");
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint kiểm tra trạng thái cấu hình Gemini API
     */
    @GetMapping("/admin/gemini/status")
    public ResponseEntity<Map<String, Object>> getGeminiStatus() {
        Map<String, Object> response = new HashMap<>();
        boolean available = geminiClientService.isGeminiAvailable();
        response.put("configured", available);
        response.put("detectedModel", geminiClientService.getDetectedModel());
        String key = geminiClientService.getApiKey();
        String maskedKey = (key != null && key.length() > 8) 
                ? key.substring(0, 4) + "..." + key.substring(key.length() - 4) 
                : "";
        response.put("maskedApiKey", maskedKey);
        return ResponseEntity.ok(response);
    }
}
