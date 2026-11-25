package com.mycompany.tmdd_java.controller.advice;

import com.mycompany.tmdd_java.entity.Category;
import com.mycompany.tmdd_java.entity.SiteSetting;
import com.mycompany.tmdd_java.service.CategoryService;
import com.mycompany.tmdd_java.service.SiteSettingService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@ControllerAdvice
public class GlobalSiteSettingAdvice {

    private final SiteSettingService siteSettingService;
    private final CategoryService categoryService;

    public GlobalSiteSettingAdvice(SiteSettingService siteSettingService, CategoryService categoryService) {
        this.siteSettingService = siteSettingService;
        this.categoryService = categoryService;
    }

    @ModelAttribute("siteSetting")
    public SiteSetting getGlobalSiteSetting() {
        return siteSettingService.getSiteSetting();
    }

    @ModelAttribute("categories")
    public List<Category> getGlobalCategories() {
        return categoryService.findAll();
    }
}
