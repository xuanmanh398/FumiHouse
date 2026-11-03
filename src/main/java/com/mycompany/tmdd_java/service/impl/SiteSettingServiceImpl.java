package com.mycompany.tmdd_java.service.impl;

import com.mycompany.tmdd_java.entity.SiteSetting;
import com.mycompany.tmdd_java.repository.SiteSettingRepository;
import com.mycompany.tmdd_java.service.SiteSettingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SiteSettingServiceImpl implements SiteSettingService {

    private final SiteSettingRepository siteSettingRepository;

    public SiteSettingServiceImpl(SiteSettingRepository siteSettingRepository) {
        this.siteSettingRepository = siteSettingRepository;
    }

    @Override
    public SiteSetting getSiteSetting() {
        SiteSetting setting = siteSettingRepository.findAll().stream().findFirst().orElseGet(() -> {
            SiteSetting defaultSetting = new SiteSetting();
            return siteSettingRepository.save(defaultSetting);
        });
        if (setting.getSiteName() == null || setting.getSiteName().contains("JVTech") || setting.getSiteName().equals("Sàn Thương Mại Điện Tử") || setting.getSiteName().equals("Sàn TMĐT")) {
            setting.setSiteName("FurniHome - Nội Thất & Gia Dụng Chuỗi Showroom");
            setting.setContactEmail("hotro@furnihome.vn");
            setting.setContactPhone("1800 6868");
            setting.setAddress("Hệ thống Showroom FurniHome toàn quốc: Hà Nội - Đà Nẵng - TP. Hồ Chí Minh");
            setting.setHeroBannerText("Hệ thống Chuỗi Showroom Nội Thất Cao Cấp & Thiết Bị Gia Dụng Thông Minh");
            setting.setFooterText("© 2026 FurniHome. Hệ thống Chuỗi Showroom Nội Thất & Thiết Bị Gia Dụng Toàn Quốc.");
            setting.setLogoUrl("https://images.unsplash.com/photo-1618221195710-dd6b41faaea6?w=200");
            return siteSettingRepository.save(setting);
        }
        return setting;
    }

    @Override
    @Transactional
    public SiteSetting saveSiteSetting(SiteSetting setting) {
        SiteSetting current = getSiteSetting();
        current.setSiteName(setting.getSiteName());
        current.setLogoUrl(setting.getLogoUrl());
        current.setContactEmail(setting.getContactEmail());
        current.setContactPhone(setting.getContactPhone());
        current.setAddress(setting.getAddress());
        current.setHeroBannerText(setting.getHeroBannerText());
        current.setFooterText(setting.getFooterText());
        current.setMaintenanceMode(setting.isMaintenanceMode());
        return siteSettingRepository.save(current);
    }
}
