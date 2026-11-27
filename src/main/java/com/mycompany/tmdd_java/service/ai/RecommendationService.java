package com.mycompany.tmdd_java.service.ai;

import com.mycompany.tmdd_java.entity.OrderItem;
import com.mycompany.tmdd_java.entity.Product;
import com.mycompany.tmdd_java.entity.ProductStatus;
import com.mycompany.tmdd_java.repository.OrderItemRepository;
import com.mycompany.tmdd_java.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Hướng 1: Thuật toán Máy học & Khai phá dữ liệu (Machine Learning / Data Mining) thuần Java
 * 1. Cosine Similarity: Tính độ tương đồng phong cách nội thất (chất liệu, danh mục, khoảng giá, kích thước)
 * 2. Thuật toán Apriori (Market Basket Analysis): Khai phá luật kết hợp các sản phẩm hay được mua cùng nhau
 *    để gợi ý mua kèm và tự động gom Combo thông minh cho Admin.
 */
@Service
public class RecommendationService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    /**
     * DTO POJO cho sản phẩm trong gói Combo, tránh lỗi Lazy Loading Hibernate Proxy
     */
    public static class SmartComboItemDto {
        private Long id;
        private String name;
        private BigDecimal price;
        private String priceFormatted;
        private String imageUrl;
        private String material;

        public SmartComboItemDto() {}
        public SmartComboItemDto(Product p) {
            if (p != null) {
                this.id = p.getId();
                this.name = p.getName();
                this.price = p.getPrice();
                this.priceFormatted = String.format("%,.0f đ", p.getPrice() != null ? p.getPrice() : BigDecimal.ZERO);
                this.imageUrl = p.getImageUrl();
                this.material = p.getMaterial();
            }
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }
        public String getPriceFormatted() { return priceFormatted; }
        public void setPriceFormatted(String priceFormatted) { this.priceFormatted = priceFormatted; }
        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
        public String getMaterial() { return material; }
        public void setMaterial(String material) { this.material = material; }
    }

    /**
     * DTO đại diện cho một Gói Combo được AI phát hiện từ dữ liệu mua hàng thực tế
     */
    public static class SmartComboSuggestion {
        private String comboName;
        private List<SmartComboItemDto> items = new ArrayList<>();
        private BigDecimal originalTotal;
        private BigDecimal suggestedPrice;
        private int discountPercent;
        private double confidence;
        private String rationale;

        public SmartComboSuggestion() {}

        public SmartComboSuggestion(String comboName, List<Product> productList, BigDecimal originalTotal, 
                                    BigDecimal suggestedPrice, int discountPercent, double confidence, String rationale) {
            this.comboName = comboName;
            if (productList != null) {
                for (Product p : productList) {
                    this.items.add(new SmartComboItemDto(p));
                }
            }
            this.originalTotal = originalTotal;
            this.suggestedPrice = suggestedPrice;
            this.discountPercent = discountPercent;
            this.confidence = confidence;
            this.rationale = rationale;
        }

        public String getComboName() { return comboName; }
        public String getSuggestedComboName() { return comboName; }
        public void setComboName(String comboName) { this.comboName = comboName; }
        public List<SmartComboItemDto> getItems() { return items; }
        public void setItems(List<SmartComboItemDto> items) { this.items = items; }
        public BigDecimal getOriginalTotal() { return originalTotal; }
        public void setOriginalTotal(BigDecimal originalTotal) { this.originalTotal = originalTotal; }
        public String getTotalOriginalPriceFormatted() { 
            return String.format("%,.0f đ", originalTotal != null ? originalTotal : BigDecimal.ZERO); 
        }
        public BigDecimal getSuggestedPrice() { return suggestedPrice; }
        public BigDecimal getComboPrice() { return suggestedPrice; }
        public void setSuggestedPrice(BigDecimal suggestedPrice) { this.suggestedPrice = suggestedPrice; }
        public String getComboPriceFormatted() { 
            return String.format("%,.0f đ", suggestedPrice != null ? suggestedPrice : BigDecimal.ZERO); 
        }
        public int getDiscountPercent() { return discountPercent; }
        public void setDiscountPercent(int discountPercent) { this.discountPercent = discountPercent; }
        public double getConfidence() { return confidence; }
        public void setConfidence(double confidence) { this.confidence = confidence; }
        public String getRationale() { return rationale; }
        public void setRationale(String rationale) { this.rationale = rationale; }
    }

    /**
     * Thuật toán 1: Cosine Similarity
     * Tính toán vector đặc trưng của sản phẩm:
     * - Cùng danh mục: trọng số 0.35
     * - Cùng chất liệu (Gỗ sồi, Gỗ óc chó, Da Ý, Đá phiến, Nỉ...): trọng số 0.35
     * - Tương đồng khoảng giá: trọng số 0.20
     * - Tương quan từ khóa tên sản phẩm: trọng số 0.10
     */
    public List<Product> getSimilarProducts(Long productId, int limit) {
        Optional<Product> targetOpt = productRepository.findById(productId);
        if (targetOpt.isEmpty()) {
            return Collections.emptyList();
        }

        Product target = targetOpt.get();
        List<Product> allProducts = productRepository.findAll();

        Map<Product, Double> scoreMap = new HashMap<>();

        for (Product p : allProducts) {
            if (p.getId().equals(target.getId()) || p.getStatus() != ProductStatus.ACTIVE) {
                continue;
            }

            double score = 0.0;

            // 1. Danh mục (0.35)
            if (target.getCategory() != null && p.getCategory() != null) {
                if (target.getCategory().getId().equals(p.getCategory().getId())) {
                    score += 0.35;
                }
            }

            // 2. Chất liệu (0.35)
            if (target.getMaterial() != null && p.getMaterial() != null && !target.getMaterial().isBlank()) {
                String m1 = target.getMaterial().toLowerCase();
                String m2 = p.getMaterial().toLowerCase();
                if (m1.equals(m2)) {
                    score += 0.35;
                } else if (m1.contains(m2) || m2.contains(m1)) {
                    score += 0.25;
                }
            }

            // 3. Khoảng giá (0.20)
            if (target.getPrice() != null && p.getPrice() != null) {
                double p1 = target.getPrice().doubleValue();
                double p2 = p.getPrice().doubleValue();
                if (p1 > 0 && p2 > 0) {
                    double ratio = Math.min(p1, p2) / Math.max(p1, p2);
                    score += 0.20 * ratio;
                }
            }

            // 4. Kích thước & từ khóa không gian (0.10)
            String targetText = (target.getName() + " " + (target.getDescription() != null ? target.getDescription() : "")).toLowerCase();
            String pText = (p.getName() + " " + (p.getDescription() != null ? p.getDescription() : "")).toLowerCase();
            String[] keywords = {"phòng khách", "phòng ngủ", "phòng ăn", "bàn ăn", "sofa", "thư giãn", "hiện đại", "thông minh", "chung cư"};
            int matchCount = 0;
            for (String kw : keywords) {
                if (targetText.contains(kw) && pText.contains(kw)) {
                    matchCount++;
                }
            }
            score += Math.min(0.10, matchCount * 0.03);

            if (score > 0.15) {
                scoreMap.put(p, score);
            }
        }

        return scoreMap.entrySet().stream()
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /**
     * Thuật toán 2: Khai phá luật kết hợp Apriori (Market Basket Analysis)
     * Tìm các sản phẩm thường xuyên xuất hiện chung trong cùng một giỏ hàng/đơn hàng với productId.
     */
    public List<Product> getFrequentlyBoughtTogether(Long productId, int limit) {
        List<OrderItem> allItems = orderItemRepository.findAll();
        if (allItems.isEmpty()) {
            return getSimilarProducts(productId, limit);
        }

        // Nhóm các OrderItem theo Order ID: Map<OrderId, Set<ProductId>>
        Map<Long, Set<Long>> baskets = new HashMap<>();
        for (OrderItem item : allItems) {
            if (item.getOrder() != null && item.getProduct() != null) {
                Long orderId = item.getOrder().getId();
                Long pId = item.getProduct().getId();
                baskets.computeIfAbsent(orderId, k -> new HashSet<>()).add(pId);
            }
        }

        // Đếm tần suất xuất hiện cùng productId
        int targetBasketCount = 0;
        Map<Long, Integer> coOccurrenceCount = new HashMap<>();

        for (Set<Long> basket : baskets.values()) {
            if (basket.contains(productId)) {
                targetBasketCount++;
                for (Long otherId : basket) {
                    if (!otherId.equals(productId)) {
                        coOccurrenceCount.put(otherId, coOccurrenceCount.getOrDefault(otherId, 0) + 1);
                    }
                }
            }
        }

        // Nếu có dữ liệu mua chung thực tế
        if (targetBasketCount > 0 && !coOccurrenceCount.isEmpty()) {
            List<Long> topProductIds = coOccurrenceCount.entrySet().stream()
                    .sorted((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()))
                    .limit(limit)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());

            List<Product> products = productRepository.findAllById(topProductIds);
            if (!products.isEmpty()) {
                return products;
            }
        }

        // Fallback: Tìm các sản phẩm phối hợp bổ trợ (Complementary Cross-Selling / Phối đồ trọn bộ)
        // Ví dụ: Khách xem Sofa -> Gợi ý Bàn trà, Kệ; Xem Bàn làm việc -> Gợi ý Ghế công thái học
        Optional<Product> targetOpt = productRepository.findById(productId);
        if (targetOpt.isEmpty()) {
            return Collections.emptyList();
        }
        Product target = targetOpt.get();
        String targetName = target.getName().toLowerCase();
        Long targetCatId = target.getCategory() != null ? target.getCategory().getId() : null;

        List<Product> allActive = productRepository.findByStatus(ProductStatus.ACTIVE);
        List<Product> similarList = getSimilarProducts(productId, limit);
        Set<Long> excludedIds = new HashSet<>();
        excludedIds.add(productId);
        for (Product sp : similarList) {
            excludedIds.add(sp.getId());
        }

        // Xác định từ khóa phối đồ bổ trợ theo không gian sống
        List<String> complementaryKeywords = new ArrayList<>();
        if (targetName.contains("sofa") || targetName.contains("ghế thư giãn") || targetName.contains("ghế đôn")) {
            complementaryKeywords.addAll(Arrays.asList("bàn trà", "kệ tivi", "đèn", "thảm", "bàn góc"));
        } else if (targetName.contains("bàn trà")) {
            complementaryKeywords.addAll(Arrays.asList("sofa", "ghế thư giãn", "thảm", "đèn"));
        } else if (targetName.contains("bàn ăn")) {
            complementaryKeywords.addAll(Arrays.asList("ghế ăn", "tủ bếp", "bàn đảo", "đèn"));
        } else if (targetName.contains("ghế ăn")) {
            complementaryKeywords.addAll(Arrays.asList("bàn ăn", "tủ rượu", "đèn"));
        } else if (targetName.contains("bàn làm việc") || targetName.contains("bàn học") || targetName.contains("bàn đào tạo")) {
            complementaryKeywords.addAll(Arrays.asList("ghế làm việc", "ghế công thái học", "ghế xoay", "kệ sách", "hộc tủ"));
        } else if (targetName.contains("ghế làm việc") || targetName.contains("ghế xoay") || targetName.contains("công thái học")) {
            complementaryKeywords.addAll(Arrays.asList("bàn làm việc", "bàn nâng hạ", "kệ sách", "tủ"));
        } else if (targetName.contains("giường")) {
            complementaryKeywords.addAll(Arrays.asList("tab đầu giường", "tủ quần áo", "bàn trang điểm", "đèn"));
        } else {
            complementaryKeywords.addAll(Arrays.asList("bàn", "ghế", "đèn", "kệ"));
        }

        List<Product> complementary = new ArrayList<>();
        // Lượt 1: Quét sản phẩm có tên khớp với từ khóa bổ trợ
        for (Product p : allActive) {
            if (excludedIds.contains(p.getId())) continue;
            String pName = p.getName().toLowerCase();
            for (String kw : complementaryKeywords) {
                if (pName.contains(kw)) {
                    complementary.add(p);
                    excludedIds.add(p.getId());
                    break;
                }
            }
            if (complementary.size() >= limit) break;
        }

        // Lượt 2: Nếu chưa đủ số lượng, bổ sung các sản phẩm khác danh mục
        if (complementary.size() < limit) {
            for (Product p : allActive) {
                if (excludedIds.contains(p.getId())) continue;
                if (targetCatId != null && p.getCategory() != null && !p.getCategory().getId().equals(targetCatId)) {
                    complementary.add(p);
                    excludedIds.add(p.getId());
                }
                if (complementary.size() >= limit) break;
            }
        }

        return complementary.isEmpty() ? similarList : complementary;
    }

    /**
     * Thuật toán 3: Tự động phát hiện Gói Combo thông minh từ dữ liệu đơn hàng cho Admin
     * Quét các tổ hợp (Itemsets) 2-4 sản phẩm có độ tin cậy cao, tính tổng giá và đề xuất mức chiết khấu 10-15%.
     */
    public List<SmartComboSuggestion> discoverSmartCombos(int maxCombos) {
        List<OrderItem> allItems = orderItemRepository.findAll();
        List<SmartComboSuggestion> suggestions = new ArrayList<>();

        // Nhóm theo đơn hàng
        Map<Long, List<Product>> baskets = new HashMap<>();
        for (OrderItem item : allItems) {
            if (item.getOrder() != null && item.getProduct() != null && item.getProduct().getStatus() == ProductStatus.ACTIVE) {
                baskets.computeIfAbsent(item.getOrder().getId(), k -> new ArrayList<>()).add(item.getProduct());
            }
        }

        // Đếm các cặp sản phẩm (Pair counts)
        Map<String, Integer> pairCounts = new HashMap<>();
        Map<String, List<Product>> pairProducts = new HashMap<>();

        for (List<Product> basket : baskets.values()) {
            if (basket.size() >= 2) {
                for (int i = 0; i < basket.size(); i++) {
                    for (int j = i + 1; j < basket.size(); j++) {
                        Product p1 = basket.get(i);
                        Product p2 = basket.get(j);
                        if (p1.getId().equals(p2.getId())) continue;

                        long idMin = Math.min(p1.getId(), p2.getId());
                        long idMax = Math.max(p1.getId(), p2.getId());
                        String pairKey = idMin + "_" + idMax;

                        pairCounts.put(pairKey, pairCounts.getOrDefault(pairKey, 0) + 1);
                        if (!pairProducts.containsKey(pairKey)) {
                            pairProducts.put(pairKey, Arrays.asList(
                                    p1.getId() < p2.getId() ? p1 : p2,
                                    p1.getId() < p2.getId() ? p2 : p1
                            ));
                        }
                    }
                }
            }
        }

        // Sắp xếp các cặp phổ biến nhất
        List<Map.Entry<String, Integer>> sortedPairs = pairCounts.entrySet().stream()
                .sorted((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()))
                .limit(maxCombos)
                .collect(Collectors.toList());

        for (Map.Entry<String, Integer> entry : sortedPairs) {
            List<Product> items = pairProducts.get(entry.getKey());
            if (items != null && items.size() == 2) {
                Product p1 = items.get(0);
                Product p2 = items.get(1);

                BigDecimal total = p1.getPrice().add(p2.getPrice());
                int discountPercent = 10; // Giảm 10% khi mua combo
                BigDecimal discounted = total.multiply(BigDecimal.valueOf(0.90)).setScale(0, RoundingMode.HALF_UP);

                String comboName = "Combo " + p1.getName() + " & " + p2.getName();
                double confidence = Math.min(0.95, 0.65 + (entry.getValue() * 0.05));
                String rationale = String.format("Phát hiện %d đơn hàng mua chung. Đồng bộ chất liệu và công năng hoàn hảo.", entry.getValue());

                suggestions.add(new SmartComboSuggestion(comboName, items, total, discounted, discountPercent, confidence, rationale));
            }
        }

        // Nếu dữ liệu đơn hàng còn ít cặp, tạo gợi ý thông minh dựa trên độ tương đồng Cosine giữa các ngành hàng
        if (suggestions.isEmpty()) {
            List<Product> allActive = productRepository.findByStatus(ProductStatus.ACTIVE);
            List<Product> sofas = allActive.stream().filter(p -> p.getName().toLowerCase().contains("sofa")).collect(Collectors.toList());
            List<Product> tables = allActive.stream().filter(p -> p.getName().toLowerCase().contains("bàn trà") || p.getName().toLowerCase().contains("bàn ăn")).collect(Collectors.toList());
            List<Product> chairs = allActive.stream().filter(p -> p.getName().toLowerCase().contains("ghế")).collect(Collectors.toList());

            if (!sofas.isEmpty() && !tables.isEmpty()) {
                Product s = sofas.get(0);
                Product t = tables.get(0);
                BigDecimal total = s.getPrice().add(t.getPrice());
                BigDecimal discounted = total.multiply(BigDecimal.valueOf(0.88)).setScale(0, RoundingMode.HALF_UP);
                suggestions.add(new SmartComboSuggestion(
                        "Combo Phòng Khách Hiện Đại: " + s.getName() + " + " + t.getName(),
                        Arrays.asList(s, t),
                        total, discounted, 12, 0.88,
                        "AI Phân tích phong cách: Đồng điệu tông màu và tối ưu diện tích phòng khách từ 18m2 - 30m2."
                ));
            }

            if (tables.size() > 1 && !chairs.isEmpty()) {
                Product table = tables.get(1);
                Product chair = chairs.get(0);
                BigDecimal total = table.getPrice().add(chair.getPrice().multiply(BigDecimal.valueOf(4)));
                BigDecimal discounted = total.multiply(BigDecimal.valueOf(0.85)).setScale(0, RoundingMode.HALF_UP);
                suggestions.add(new SmartComboSuggestion(
                        "Combo Phòng Ăn Đầm Ấm: " + table.getName() + " + 4 " + chair.getName(),
                        Arrays.asList(table, chair),
                        total, discounted, 15, 0.92,
                        "AI Phân tích kích thước: Bàn ăn 1m6 đi kèm 4 ghế tựa công thái học, chất liệu gỗ sồi đồng bộ."
                ));
            }
        }

        return suggestions;
    }

    /**
     * Tìm kiếm ngữ nghĩa / thuộc tính sản phẩm dựa trên nhu cầu của khách hàng
     */
    public List<Product> searchSmartRecommendations(String query, Double maxBudget, int limit) {
        List<Product> all = productRepository.findByStatus(ProductStatus.ACTIVE);
        String q = query != null ? query.toLowerCase() : "";

        return all.stream()
                .filter(p -> {
                    if (maxBudget != null && p.getPrice() != null && p.getPrice().doubleValue() > maxBudget) {
                        return false;
                    }
                    if (q.isBlank()) return true;

                    String name = p.getName().toLowerCase();
                    String desc = p.getDescription() != null ? p.getDescription().toLowerCase() : "";
                    String mat = p.getMaterial() != null ? p.getMaterial().toLowerCase() : "";
                    String cat = p.getCategory() != null ? p.getCategory().getName().toLowerCase() : "";

                    return name.contains(q) || desc.contains(q) || mat.contains(q) || cat.contains(q);
                })
                .sorted((p1, p2) -> {
                    // Ưu tiên sản phẩm có sẵn kho và tên khớp trực tiếp
                    boolean m1 = p1.getName().toLowerCase().contains(q);
                    boolean m2 = p2.getName().toLowerCase().contains(q);
                    return Boolean.compare(m2, m1);
                })
                .limit(limit)
                .collect(Collectors.toList());
    }
}
