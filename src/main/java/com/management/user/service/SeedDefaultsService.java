package com.management.user.service;

import com.management.user.model.*;
import com.management.user.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
@Service
@RequiredArgsConstructor
@Slf4j
public class SeedDefaultsService {

    private final EntityJarRepository jarRepo;
    private final EntityCategoryRepository catRepo;
    private final JarTemplateRepository jarTemplateRepo;
    private final CategoryTemplateRepository catTemplateRepo;


    @Transactional
    public Map<String, Object> seedForUser(UUID userId, String locale, Integer version) {
        locale = (locale == null || locale.isBlank()) ? "vi-VN" : locale;

        // 1) Lấy version mới nhất nếu null
        if (version == null) {
            String finalLocale = locale;
            var head = jarTemplateRepo
                    .findTopByLocaleAndIsActiveTrueOrderByVersionDesc(locale)
                    .orElseThrow(() -> new IllegalStateException("No active jar_template for "  + " / " + finalLocale));
            version = head.getVersion();
        }

        // 2) Clone Jars
        var jarTemplates = jarTemplateRepo.findByLocaleAndIsActiveTrueAndVersion( locale, version);
        if (jarTemplates.isEmpty()) {
            log.warn("[seed-defaults] No jar_template rows for templateCode={}, locale={}, version={}",  locale, version);
        }
        Map<String, EntityJar> jarByCode = new HashMap<>();
        int insertedJars = 0;
        for (JarTemplate jt : jarTemplates) {
            var existed = jarRepo.findByOwnerUserIdAndCode(userId, jt.getJarCode());
            EntityJar ej = existed.orElseGet(() -> {
                EntityJar n = EntityJar.builder()
                        .ownerUserId(userId)
                        .code(jt.getJarCode())
                        .name(jt.getDisplayName())
                        .description(jt.getDescription())
                        .icon(jt.getIcon())
                        .color(jt.getColor())
                        .sortOrder(jt.getSortOrder())
                        .pctBp(jt.getPctBp())
                        .isActive(true)
                        .build();
                jarRepo.save(n);
                return n;
            });
            if (existed.isEmpty()) insertedJars++;
            jarByCode.put(jt.getJarCode(), ej);
        }

        // 3) Clone Categories
        var catTemplates = catTemplateRepo.findByLocaleAndIsActiveTrueAndVersion( locale, version);
        if (catTemplates.isEmpty()) {
            log.warn("[seed-defaults] No category_templates rows for templateCode={}, locale={}, version={}",  locale, version);
        }
        Map<String, EntityCategory> catByCode = new HashMap<>();
        int insertedCats = 0;

        for (CategoryTemplate ct : catTemplates) {
            CategoryKind kind = CategoryKind.valueOf(String.valueOf(ct.getKind())); // ct.getKind() = "expense|income|transfer"
            var existed = catRepo.findByOwnerUserIdAndNameAndKind(userId, ct.getName(), kind);

            EntityCategory ec = existed.orElseGet(() -> {
                UUID jarId = null;
                if (ct.getJarCode() != null && jarByCode.containsKey(ct.getJarCode())) {
                    jarId = jarByCode.get(ct.getJarCode()).getId();
                }
                EntityCategory n = EntityCategory.builder()
                        .ownerUserId(userId)
                        .code(ct.getCode())
                        .name(ct.getName())
                        .kind(ct.getKind())                // enum CategoryKind, map đúng 'expense'/'income'/'transfer'
                        .icon(ct.getIcon())
                        .color(ct.getColor())
                        .description(ct.getDescription())
                        .active(true)
                        .jarId(jarId)
                        .jarCode(ct.getJarCode())
                        .parentCode(ct.getParentCode())
                        .build();
                catRepo.save(n);
                return n;
            });
            if (existed.isEmpty()) insertedCats++;
            catByCode.put(ct.getCode(), ec);
        }

        // 4) Update parentId sau khi đã có đủ category
        int updatedParents = 0;
        for (EntityCategory ec : catByCode.values()) {
            String pcode = ec.getParentCode();
            if (pcode != null && catByCode.containsKey(pcode)) {
                UUID pid = catByCode.get(pcode).getCategoryId();
                if (!Objects.equals(ec.getParentId(), pid)) {
                    ec.setParentId(pid);
                    catRepo.save(ec);
                    updatedParents++;
                }
            }
        }

        log.info("[seed-defaults] userId={} jars+cats inserted: {}/{}; parents updated: {}",
                userId, insertedJars, insertedCats, updatedParents);

        return Map.of(
                "userId", userId.toString() ,
                "locale", locale,
                "version", version,
                "insertedJars", insertedJars,
                "insertedCategories", insertedCats,
                "updatedParents", updatedParents
        );
    }

    /**
     * Reset categories: Update icon/color cho categories hiện có, thêm categories mới từ template.
     * KHÔNG xóa categories đang được dùng trong transactions.
     */
    @Transactional
    public Map<String, Object> resetAndSeedForUser(UUID userId, String locale, Integer version) {
        locale = (locale == null || locale.isBlank()) ? "vi-VN" : locale;

        // 1) Lấy version mới nhất nếu null
        if (version == null) {
            String finalLocale = locale;
            var head = jarTemplateRepo
                    .findTopByLocaleAndIsActiveTrueOrderByVersionDesc(locale)
                    .orElseThrow(() -> new IllegalStateException("No active jar_template for " + finalLocale));
            version = head.getVersion();
        }

        // 2) Clone/Update Jars
        var jarTemplates = jarTemplateRepo.findByLocaleAndIsActiveTrueAndVersion(locale, version);
        Map<String, EntityJar> jarByCode = new HashMap<>();
        int insertedJars = 0, updatedJars = 0;

        for (JarTemplate jt : jarTemplates) {
            var existed = jarRepo.findByOwnerUserIdAndCode(userId, jt.getJarCode());
            if (existed.isPresent()) {
                // Update existing jar với icon/color mới
                EntityJar ej = existed.get();
                ej.setIcon(jt.getIcon());
                ej.setColor(jt.getColor());
                ej.setIsActive(true);
                jarRepo.save(ej);
                jarByCode.put(jt.getJarCode(), ej);
                updatedJars++;
            } else {
                // Create new jar
                EntityJar n = EntityJar.builder()
                        .ownerUserId(userId)
                        .code(jt.getJarCode())
                        .name(jt.getDisplayName())
                        .description(jt.getDescription())
                        .icon(jt.getIcon())
                        .color(jt.getColor())
                        .sortOrder(jt.getSortOrder())
                        .pctBp(jt.getPctBp())
                        .isActive(true)
                        .build();
                jarRepo.save(n);
                jarByCode.put(jt.getJarCode(), n);
                insertedJars++;
            }
        }

        // 3) Clone/Update Categories
        var catTemplates = catTemplateRepo.findByLocaleAndIsActiveTrueAndVersion(locale, version);
        Map<String, EntityCategory> catByCode = new HashMap<>();
        int insertedCats = 0, updatedCats = 0;

        for (CategoryTemplate ct : catTemplates) {
            CategoryKind kind = ct.getKind();
            var existed = catRepo.findByOwnerUserIdAndNameAndKind(userId, ct.getName(), kind);

            if (existed.isPresent()) {
                // Update existing category với icon/color mới
                EntityCategory ec = existed.get();
                ec.setIcon(ct.getIcon());
                ec.setColor(ct.getColor());
                ec.setActive(true); // Re-activate nếu bị soft delete
                if (ct.getDescription() != null) {
                    ec.setDescription(ct.getDescription());
                }
                catRepo.save(ec);
                catByCode.put(ct.getCode(), ec);
                updatedCats++;
            } else {
                // Create new category
                UUID jarId = null;
                if (ct.getJarCode() != null && jarByCode.containsKey(ct.getJarCode())) {
                    jarId = jarByCode.get(ct.getJarCode()).getId();
                }
                EntityCategory n = EntityCategory.builder()
                        .ownerUserId(userId)
                        .code(ct.getCode())
                        .name(ct.getName())
                        .kind(ct.getKind())
                        .icon(ct.getIcon())
                        .color(ct.getColor())
                        .description(ct.getDescription())
                        .active(true)
                        .jarId(jarId)
                        .jarCode(ct.getJarCode())
                        .parentCode(ct.getParentCode())
                        .build();
                catRepo.save(n);
                catByCode.put(ct.getCode(), n);
                insertedCats++;
            }
        }

        // 4) Update parentId
        int updatedParents = 0;
        for (EntityCategory ec : catByCode.values()) {
            String pcode = ec.getParentCode();
            if (pcode != null && catByCode.containsKey(pcode)) {
                UUID pid = catByCode.get(pcode).getCategoryId();
                if (!Objects.equals(ec.getParentId(), pid)) {
                    ec.setParentId(pid);
                    catRepo.save(ec);
                    updatedParents++;
                }
            }
        }

           return Map.of(
                "userId", userId.toString(),
                "locale", locale,
                "version", version,
                "insertedJars", insertedJars,
                "updatedJars", updatedJars,
                "insertedCategories", insertedCats,
                "updatedCategories", updatedCats
        );
    }
}