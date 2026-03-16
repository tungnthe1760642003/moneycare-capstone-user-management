package com.management.user.service;

import com.management.user.dto.MemberDto;
import com.management.user.dto.MemberRequest;

import java.util.List;
import java.util.UUID;

public interface MemberService {

    List<MemberDto> getMembersForOwner(UUID userId, UUID guestId, boolean activeOnly);

    MemberDto createMemberForOwner(UUID userId, UUID guestId, MemberRequest request);

    MemberDto updateMember(UUID memberId, UUID userId, UUID guestId, MemberRequest request);

    void softDeleteMember(UUID memberId, UUID userId, UUID guestId);
}
