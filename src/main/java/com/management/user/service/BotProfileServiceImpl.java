package com.management.user.service;

import com.management.user.dto.bot.*;
import com.management.user.model.*;
import com.management.user.repository.*;
import com.management.user.repository.view.UserHeaderView;
import com.management.user.exception.UsernameTakenException;

import com.management.user.service.BotProfileService;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class BotProfileServiceImpl implements BotProfileService {

    private final BotProfileRepository botProfileRepo;
    private final BotRoleRepository botRoleRepo;
    private final BotToneRepository botToneRepo;
    private final UserRepository userRepository;

    private static final String DEFAULT_BOT_NAME = "Trợ lý MoneyCare";
    private static final String DEFAULT_ROLE_ID = "assistant";
    private static final String DEFAULT_TONE_CODE = "POLITE";
    private static final String DEFAULT_PRONOUN = "Bạn";
    private static final String DEFAULT_PRONOUN_BOT = "Mình";

    private static final Pattern WORDS = Pattern.compile("\\s+");

    @Override
    @Transactional(readOnly = true)
    public BotProfileSetupDTO getSetupData(UUID userId) {
        var uvOpt = userRepository.findProjectedById(userId);

        String avatar = uvOpt.map(UserHeaderView::getAvatarUrl).orElse(null);
        String username = uvOpt.map(UserHeaderView::getUsername).orElse(null);

        String displayName = uvOpt.map(v -> {
            String fn = v.getFirstName() == null ? "" : v.getFirstName().trim();
            String ln = v.getLastName()  == null ? "" : v.getLastName().trim();
            String full = (fn + " " + ln).trim();
            return full.isEmpty() ? null : full;
        }).orElse(null);
        String defaultGender = uvOpt.map(UserHeaderView::getGender)
                .map(this::normalizeGender) // FEMALE/MALE/OTHER hoặc null
                .orElse(null);

        var roles = botRoleRepo.findAll().stream()
                .map(r -> new BotProfileSetupDTO.RoleOption(r.getRoleId(), r.getRoleName()))
                .toList();

        var tones = botToneRepo.findAllByIsActiveTrueOrderByTonesCodeAsc().stream()
                .map(t -> new BotProfileSetupDTO.ToneOption(t.getTonesCode(), t.getName(), t.getDescription()))
                .toList();
        var profileOpt = botProfileRepo.findByOwnerUserId(userId);
        String pBotName        = trimOrNull(profileOpt.map(BotProfile::getBotName).orElse(null));
        String pRoleId         = trimOrNull(profileOpt.map(BotProfile::getRoleId).orElse(null));
        String pToneCode       = trimOrNull(profileOpt.map(BotProfile::getTonesCode).orElse(null));
        String pPronounBU      = trimOrNull(profileOpt.map(BotProfile::getPronounBotUser).orElse(null));
        String pPronounUB      = trimOrNull(profileOpt.map(BotProfile::getPronounUserBot).orElse(null));


        return BotProfileSetupDTO.builder()
                .avatarUrl(avatar)                 // null nếu DB trống
                .displayName(displayName)          // null nếu DB trống
                .username(username)                // null nếu DB trống
                .defaultGender(defaultGender)
                .defaultBotName(orDefault(pBotName, "Trợ lý MoneyCare"))
                .defaultRoleId(orDefault(pRoleId, "assistant"))
                .defaultToneCode(orDefault(pToneCode, "POLITE"))
                .defaultPronounBotUser(orDefault(pPronounBU, "Bạn"))
                .defaultPronounUserBot(orDefault(pPronounUB, "Mình"))
                .roleOptions(roles)
                .toneOptions(tones)
                .build();
    }


    @Override
    @Transactional
    public BotProfileResponse upsertProfile(UUID userId, BotProfileUpsertRequest req) {
        userRepository.findById(userId).ifPresent(user -> {
            boolean dirty = false;

            // 1) USERNAME (nếu người dùng nhập và khác hiện tại)
            if (req.getUsername() != null && !req.getUsername().isBlank()) {
                String newUsername = req.getUsername().trim();

                // khác hiện tại -> kiểm tra trùng (case-insensitive; citext)
                if (!newUsername.equalsIgnoreCase(user.getUsername())) {
                    boolean taken = userRepository.existsByUsernameIgnoreCaseAndIdNot(newUsername, userId);
                    if (taken) {
                        // Gợi ý username khác để FE hiển thị, user không phải nhập lại form
                        var suggestions = suggestUsernames(newUsername);
                        throw new UsernameTakenException(newUsername, suggestions);
                    }
                    user.setUsername(newUsername);
                    dirty = true;
                }
            }

            // 2) AVATAR
            if (req.getAvatarUrl() != null && !req.getAvatarUrl().isBlank()
                    && !req.getAvatarUrl().equals(user.getAvatarUrl())) {
                user.setAvatarUrl(req.getAvatarUrl().trim());
                dirty = true;
            }

            // 3) DISPLAY NAME -> first_name / last_name
            if (req.getDisplayName() != null && !req.getDisplayName().isBlank()) {
                String[] parts = req.getDisplayName().trim().replaceAll("\\s+", " ").split(" ");
                String firstName = parts.length > 1
                        ? String.join(" ", java.util.Arrays.copyOfRange(parts, 0, parts.length - 1))
                        : parts[0];
                String lastName = parts.length > 1 ? parts[parts.length - 1] : "";

                if (!java.util.Objects.equals(firstName, user.getFirstName())
                        || !java.util.Objects.equals(lastName, user.getLastName())) {
                    user.setFirstName(firstName);
                    user.setLastName(lastName);
                    dirty = true;
                }
            }
            if (req.getGender() != null && !req.getGender().isBlank()) {
                String normalized = normalizeGender(req.getGender()); // FEMALE/MALE/OTHER hoặc null
                if (normalized == null) {
                    throw new jakarta.validation.ValidationException("gender không hợp lệ");
                }
                String dbGender = toDbGender(normalized); // Female/Male/Other
                if (!java.util.Objects.equals(dbGender, user.getGender())) {
                    user.setGender(dbGender);
                    dirty = true;
                }
            }

            if (dirty) {
                userRepository.save(user);
            }
        });

        // --- Validate Bot options như cũ
        botRoleRepo.findById(req.getRoleId())
                .orElseThrow(() -> new ValidationException("roleId không hợp lệ"));
        botToneRepo.findByTonesCodeAndIsActiveTrue(req.getTonesCode())
                .orElseThrow(() -> new ValidationException("tonesCode không hợp lệ"));

        if (countWords(req.getPronounBotUser()) > 5)
            throw new ValidationException("“Bot gọi bạn là” không quá 5 từ");
        if (countWords(req.getPronounUserBot()) > 5)
            throw new ValidationException("“Bot xưng với bạn là” không quá 5 từ");

        // --- Phần còn lại (tạo / cập nhật bot_profiles) giữ nguyên
        var existed = botProfileRepo.findFirstByOwnerUserIdOrderByCreatedAtAsc(userId);
        BotProfile p = existed.orElseGet(BotProfile::new);
        p.setOwnerUserId(userId);
        p.setBotName(Optional.ofNullable(req.getBotName()).filter(s->!s.isBlank()).orElse("Trợ lý MoneyCare"));
        p.setRoleId(req.getRoleId());
        p.setRole(req.getRoleId());
        p.setTonesCode(req.getTonesCode());
        p.setPronounBotUser(Optional.ofNullable(req.getPronounBotUser()).orElse("Bạn"));
        p.setPronounUserBot(Optional.ofNullable(req.getPronounUserBot()).orElse("Bạn"));
        p.setLanguage(Optional.ofNullable(req.getLanguage()).orElse("vi"));
        var saved = botProfileRepo.save(p);

        return BotProfileResponse.builder()
                .id(saved.getId())
                .botName(saved.getBotName())
                .roleId(saved.getRoleId())
                .tonesCode(saved.getTonesCode())
                .pronounBotUser(saved.getPronounBotUser())
                .pronounUserBot(saved.getPronounUserBot())
                .language(saved.getLanguage())
                .isActive(saved.getIsActive())
                .build();
    }


    @Override
    @Transactional
    public BotProfileResponse ensureDefaultProfile(UUID userId) {
        var existed = botProfileRepo.findFirstByOwnerUserIdOrderByCreatedAtAsc(userId);
        if (existed.isPresent()) {
            var p = existed.get();
            return BotProfileResponse.builder()
                    .id(p.getId())
                    .botName(p.getBotName())
                    .roleId(p.getRoleId())
                    .tonesCode(p.getTonesCode())
                    .pronounBotUser(p.getPronounBotUser())
                    .pronounUserBot(p.getPronounUserBot())
                    .language(p.getLanguage())
                    .isActive(p.getIsActive())
                    .build();
        }
        // validate default options tồn tại
        botRoleRepo.findById(DEFAULT_ROLE_ID)
                .orElseThrow(() -> new ValidationException("Thiếu cấu hình bot_roles: assistant"));
        botToneRepo.findByTonesCodeAndIsActiveTrue(DEFAULT_TONE_CODE)
                .orElseThrow(() -> new ValidationException("Thiếu cấu hình bot_tones: POLITE"));

        var p = BotProfile.builder()
                .ownerUserId(userId)
                .botName(DEFAULT_BOT_NAME)
                .roleId(DEFAULT_ROLE_ID)
                .role(DEFAULT_ROLE_ID)
                .tonesCode(DEFAULT_TONE_CODE)
                .pronounBotUser(DEFAULT_PRONOUN)
                .pronounUserBot(DEFAULT_PRONOUN_BOT)
                .language("vi")
                .isActive(true)
                .build();
        var saved = botProfileRepo.save(p);

        return BotProfileResponse.builder()
                .id(saved.getId())
                .botName(saved.getBotName())
                .roleId(saved.getRoleId())
                .tonesCode(saved.getTonesCode())
                .pronounBotUser(saved.getPronounBotUser())
                .pronounUserBot(saved.getPronounUserBot())
                .language(saved.getLanguage())
                .isActive(saved.getIsActive())
                .build();
    }

    private int countWords(String s) {
        if (s == null || s.isBlank()) return 0;
        return WORDS.split(s.trim()).length;
    }
    private java.util.List<String> suggestUsernames(String base) {
        // chuẩn hoá: chỉ chữ/số/._-, lowercase
        String norm = base.trim().toLowerCase()
                .replaceAll("[^a-z0-9._-]", "");
        if (norm.isBlank()) norm = "user";

        java.util.List<String> suggestions = new java.util.ArrayList<>();
        // kèm hậu tố số có ý nghĩa (năm hiện tại, 01..99)
        java.time.Year y = java.time.Year.now();
        String[] candidates = new String[] {
                norm + y.getValue(),
                norm + "_" + (int)(Math.random()*100),
                norm + "01",
                norm + "123",
                norm + "_vn"
        };
        for (String c : candidates) {
            if (!userRepository.existsByUsernameIgnoreCase(c)) {
                suggestions.add(c);
            }
            if (suggestions.size() >= 5) break;
        }
        // nếu vẫn thiếu, tiếp tục từ 2..99
        for (int i = 2; suggestions.size() < 5 && i < 100; i++) {
            String c = norm + i;
            if (!userRepository.existsByUsernameIgnoreCase(c)) {
                suggestions.add(c);
            }
        }
        return suggestions;
    }
    private static String trimOrNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
    private static String orDefault(String s, String def) {
        return (s != null && !s.isBlank()) ? s : def;
    }
    /** map 'Male'/'male'/'M' -> 'MALE'; 'Female'...'F' -> 'FEMALE'; 'Other'...'O' -> 'OTHER' */
    private String normalizeGender(String g) {
        if (g == null) return null;
        String x = g.trim().toUpperCase();
        return switch (x) {
            case "FEMALE", "F" -> "FEMALE";
            case "MALE", "M"   -> "MALE";
            case "OTHER", "O"  -> "OTHER";
            default -> null;
        };
    }
    private String toDbGender(String normalized) {
        return switch (normalized) {
            case "FEMALE" -> "Female";
            case "MALE"   -> "Male";
            case "OTHER"  -> "Other";
            default -> null;
        };
    }
}
