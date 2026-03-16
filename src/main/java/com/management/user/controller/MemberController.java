package com.management.user.controller;

import com.management.user.Utils.CookieUtil;
import com.management.user.dto.MemberDto;
import com.management.user.dto.MemberRequest;
import com.management.user.service.MemberService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @GetMapping
    public ResponseEntity<List<MemberDto>> getMyMembers(
            @RequestParam(name = "activeOnly", defaultValue = "false") boolean activeOnly,
            HttpServletRequest request
    ) {
        String userIdStr = (String) request.getAttribute("userId");
        UUID userId = userIdStr != null ? UUID.fromString(userIdStr) : null;

        String guestIdCookie = CookieUtil.getCookie("GUEST_ID", request);
        UUID guestId = (guestIdCookie != null && !guestIdCookie.isBlank())
                ? UUID.fromString(guestIdCookie)
                : null;

        List<MemberDto> result = memberService.getMembersForOwner(userId, guestId, activeOnly);
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<MemberDto> createMember(
            @RequestBody MemberRequest body,
            HttpServletRequest request
    ) {
        String userIdStr = (String) request.getAttribute("userId");
        UUID userId = userIdStr != null ? UUID.fromString(userIdStr) : null;

        String guestIdCookie = CookieUtil.getCookie("GUEST_ID", request);
        UUID guestId = (guestIdCookie != null && !guestIdCookie.isBlank())
                ? UUID.fromString(guestIdCookie)
                : null;

        MemberDto dto = memberService.createMemberForOwner(userId, guestId, body);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MemberDto> updateMember(
            @PathVariable("id") UUID id,
            @RequestBody MemberRequest body,
            HttpServletRequest request
    ) {
        String userIdStr = (String) request.getAttribute("userId");
        UUID userId = userIdStr != null ? UUID.fromString(userIdStr) : null;
        System.out.println(userId);
        String guestIdCookie = CookieUtil.getCookie("GUEST_ID", request);
        UUID guestId = (guestIdCookie != null && !guestIdCookie.isBlank())
                ? UUID.fromString(guestIdCookie)
                : null;

        MemberDto dto = memberService.updateMember(id, userId, guestId, body);
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMember(
            @PathVariable("id") UUID id,
            HttpServletRequest request
    ) {
        String userIdStr = (String) request.getAttribute("userId");
        UUID userId = userIdStr != null ? UUID.fromString(userIdStr) : null;

        String guestIdCookie = CookieUtil.getCookie("GUEST_ID", request);
        UUID guestId = (guestIdCookie != null && !guestIdCookie.isBlank())
                ? UUID.fromString(guestIdCookie)
                : null;

        memberService.softDeleteMember(id, userId, guestId);
        return ResponseEntity.noContent().build();
    }
}
