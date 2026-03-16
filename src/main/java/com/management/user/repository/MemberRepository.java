package com.management.user.repository;

import com.management.user.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MemberRepository extends JpaRepository<Member, UUID> {

    List<Member> findByUserId(UUID userId);

    List<Member> findByGuestId(UUID guestId);

    List<Member> findByUserIdAndActiveTrue(UUID userId);

    List<Member> findByGuestIdAndActiveTrue(UUID guestId);

    Optional<Member> findByMemberIdAndUserId(UUID memberId, UUID userId);

    Optional<Member> findByMemberIdAndGuestId(UUID memberId, UUID guestId);
}
