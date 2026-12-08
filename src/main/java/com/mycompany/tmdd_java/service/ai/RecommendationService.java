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
     * Tìm kiếm thông minh theo từ khóa sản phẩm/chất liệu/danh mục và ngân sách tối đa
     * Hỗ trợ các câu ngắn gọn như "bàn 5 triệu", "ghế 5 triệu", "sofa dưới 6tr", "combo 20tr"...
     */
    public List<Product> searchSmartRecommendations(String query, Double maxBudget, int limit) {
        List<Product> all = productRepository.findByStatus(ProductStatus.ACTIVE);
        String raw = query != null ? query.toLowerCase().trim() : "";

        // Loại bỏ phần số tiền & từ nối phổ biến để trích xuất từ khóa sản phẩm lõi
        String cleaned = raw
                .replaceAll("(\\d+([.,]\\d+)?)\\s*(triệu|trieu|tr|k|nghìn|nghin|ngàn|ngan|đ|vnd|dong)?", " ")
                .replaceAll("[^\\p{L}\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();

        Set<String> stopWords = new HashSet<>(Arrays.asList(
                "tư", "vấn", "tu", "van", "cho", "mình", "minh", "tôi", "toi", "em", "anh", "chị", "chi",
                "tìm", "tim", "mua", "cần", "can", "muốn", "muon", "gợi", "ý", "goi", "y", "giúp", "giup",
                "có", "co", "không", "khong", "nào", "nao", "mẫu", "mau", "sản", "phẩm", "san", "pham",
                "tầm", "tam", "khoảng", "khoang", "dưới", "duoi", "trên", "tren", "đến", "den", "giá", "gia",
                "rẻ", "re", "đẹp", "dep", "tốt", "tot", "bền", "ben", "và", "va", "hoặc", "hoac", "với", "voi",
                "nhé", "nhe", "nha", "ạ", "a", "ơi", "oi", "về", "ve", "của", "cua", "là", "la", "ở", "o",
                "chính", "sách", "chinh", "sach", "hỏi", "hoi", "xem", "loại", "loai", "cái", "cai", "chiếc", "chiec"
        ));

        // Ưu tiên khớp cụm từ 2 chữ quan trọng trước, sau đó tách từ đơn có nghĩa
        String[] importantPhrases = {
                "bàn trà", "bàn ăn", "bàn làm việc", "bàn học", "ghế sofa", "ghế ăn", "ghế xoay",
                "ghế thư giãn", "ghế văn phòng", "ghế cafe", "phòng khách", "phòng ngủ", "phòng ăn",
                "mặt đá", "gỗ sồi", "gỗ óc chó", "da bò", "bọc da", "bọc vải", "công thái học",
                "robot hút bụi", "bếp từ", "máy rửa bát", "nồi chiên", "máy lọc không khí", "đèn chùm", "đèn cây"
        };

        List<String> matchedPhrases = new ArrayList<>();
        for (String phrase : importantPhrases) {
            if (cleaned.contains(phrase)) {
                matchedPhrases.add(phrase);
            }
        }

        List<String> keywords = Arrays.stream(cleaned.split("\\s+"))
                .filter(w -> w.length() >= 2 && !stopWords.contains(w))
                .distinct()
                .collect(Collectors.toList());

        // Chấm điểm từng sản phẩm phù hợp ngân sách
        Map<Product, Integer> scoreMap = new HashMap<>();
        for (Product p : all) {
            if (maxBudget != null && p.getPrice() != null && p.getPrice().doubleValue() > maxBudget) {
                continue;
            }
            if (keywords.isEmpty() && matchedPhrases.isEmpty()) {
                scoreMap.put(p, 1);
                continue;
            }

            String name = p.getName() != null ? p.getName().toLowerCase() : "";
            String desc = p.getDescription() != null ? p.getDescription().toLowerCase() : "";
            String mat = p.getMaterial() != null ? p.getMaterial().toLowerCase() : "";
            String cat = (p.getCategory() != null && p.getCategory().getName() != null)
                    ? p.getCategory().getName().toLowerCase() : "";

            int score = 0;
            for (String phrase : matchedPhrases) {
                if (name.contains(phrase)) score += 10;
                else if (cat.contains(phrase) || mat.contains(phrase)) score += 6;
                else if (desc.contains(phrase)) score += 3;
            }
            for (String kw : keywords) {
                if (name.contains(kw)) score += 5;
                if (cat.contains(kw)) score += 3;
                if (mat.contains(kw)) score += 3;
                if (desc.contains(kw)) score += 1;
            }

            if (score > 0) {
                scoreMap.put(p, score);
            }
        }

        return scoreMap.entrySet().stream()
                .sorted((e1, e2) -> {
                    int cmp = Integer.compare(e2.getValue(), e1.getValue());
                    if (cmp != 0) return cmp;
                    // Nếu cùng điểm, ưu tiên giá gần ngân sách nhất (hoặc giá tăng dần)
                    BigDecimal p1 = e1.getKey().getPrice() != null ? e1.getKey().getPrice() : BigDecimal.ZERO;
                    BigDecimal p2 = e2.getKey().getPrice() != null ? e2.getKey().getPrice() : BigDecimal.ZERO;
                    return maxBudget != null ? p2.compareTo(p1) : p1.compareTo(p2);
                })
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
}
