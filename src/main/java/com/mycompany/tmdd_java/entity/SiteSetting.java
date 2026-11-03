package com.mycompany.tmdd_java.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "site_settings")
public class SiteSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String siteName = "FurniHome - Nội Thất & Gia Dụng Chuỗi Showroom";

    @Column(length = 500)
    private String logoUrl = "https://images.unsplash.com/photo-1618221195710-dd6b41faaea6?w=200";

    @Column(length = 100)
    private String contactEmail = "hotro@furnihome.vn";

    @Column(length = 20)
    private String contactPhone = "1800 6868";

    @Column(length = 255)
    private String address = "Hệ thống Showroom FurniHome toàn quốc: Hà Nội - Đà Nẵng - TP. Hồ Chí Minh";

    @Column(length = 500)
    private String heroBannerText = "Hệ thống Chuỗi Showroom Nội Thất Cao Cấp & Thiết Bị Gia Dụng Thông Minh";

    @Column(length = 255)
    private String footerText = "© 2026 FurniHome. Hệ thống Chuỗi Showroom Nội Thất & Thiết Bị Gia Dụng Toàn Quốc.";

    private boolean maintenanceMode = false;

    public SiteSetting() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSiteName() {
        return siteName;
    }

    public void setSiteName(String siteName) {
        this.siteName = siteName;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getHeroBannerText() {
        return heroBannerText;
    }

    public void setHeroBannerText(String heroBannerText) {
        this.heroBannerText = heroBannerText;
    }

    public String getFooterText() {
        return footerText;
    }

    public void setFooterText(String footerText) {
        this.footerText = footerText;
    }

    public boolean isMaintenanceMode() {
        return maintenanceMode;
    }

    public void setMaintenanceMode(boolean maintenanceMode) {
        this.maintenanceMode = maintenanceMode;
    }
}
