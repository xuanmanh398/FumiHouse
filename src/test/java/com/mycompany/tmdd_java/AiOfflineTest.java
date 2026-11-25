package com.mycompany.tmdd_java;

import com.mycompany.tmdd_java.entity.Product;
import com.mycompany.tmdd_java.service.ai.OllamaClientService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class AiOfflineTest {

    @Test
    public void testOfflineNlpFallbackEngine() {
        OllamaClientService clientService = new OllamaClientService();

        // 1. Test question about warranty
        String promptWarranty = "Chính sách bảo hành điện tử của FurniHome như thế nào?";
        String replyWarranty = clientService.generateAdvisorResponse(promptWarranty, new ArrayList<>());
        Assertions.assertNotNull(replyWarranty);
        Assertions.assertFalse(replyWarranty.isBlank());
        System.out.println("=== AI Warranty Reply ===\n" + replyWarranty);

        // 2. Test question about sofa with sample product list
        List<Product> products = new ArrayList<>();
        Product p = new Product();
        p.setId(1L);
        p.setName("Sofa Góc Chữ L Da Bò Ý Carina");
        p.setPrice(BigDecimal.valueOf(18500000));
        p.setMaterial("Da bò thật, khung gỗ dầu");
        p.setDimensions("2800 x 1700 x 850 mm");
        products.add(p);

        String promptSofa = "Tư vấn sofa phòng khách chung cư dưới 20 triệu";
        String replySofa = clientService.generateAdvisorResponse(promptSofa, products);
        Assertions.assertNotNull(replySofa);
        Assertions.assertTrue(replySofa.contains("FurniHome") || replySofa.contains("Sofa") || replySofa.contains("sofa"));
        System.out.println("\n=== AI Sofa Reply ===\n" + replySofa);

        // 3. Test SEO Description Generator
        String seoDesc = clientService.generateSeoDescription(
                "Bàn Trà Mặt Đá Ceramic Cao Cấp",
                "Bàn Trà",
                "Mặt đá phiến ceramic chống trầy, chân thép carbon sơn tĩnh điện",
                "1200 x 600 x 420 mm",
                BigDecimal.valueOf(4200000)
        );
        Assertions.assertNotNull(seoDesc);
        Assertions.assertTrue(seoDesc.contains("Bàn Trà Mặt Đá Ceramic Cao Cấp"));
        System.out.println("\n=== AI Generated SEO Description ===\n" + seoDesc);
    }
}
