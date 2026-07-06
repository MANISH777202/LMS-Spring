package com.mt.lms.service;

import com.mt.lms.dto.MemberRequest;
import com.mt.lms.dto.MemberResponse;
import com.mt.lms.entity.Member;
import com.mt.lms.entity.MemberStatus;
import com.mt.lms.exception.ResourceNotFoundException;
import com.mt.lms.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberResponse register(MemberRequest request) {
        Member member = Member.builder()
                .name(request.name())
                .email(request.email())
                .phone(request.phone())
                .address(request.address())
                .status(MemberStatus.ACTIVE)
                .build();
        return toResponse(memberRepository.save(member));
    }

    public MemberResponse update(Integer memberId, MemberRequest request) {
        Member member = getEntity(memberId);
        member.setName(request.name());
        member.setEmail(request.email());
        member.setPhone(request.phone());
        member.setAddress(request.address());
        return toResponse(memberRepository.save(member));
    }

    public MemberResponse deactivate(Integer memberId) {
        Member member = getEntity(memberId);
        member.setStatus(MemberStatus.INACTIVE);
        return toResponse(memberRepository.save(member));
    }

    @Transactional(readOnly = true)
    public MemberResponse findById(Integer memberId) {
        return toResponse(getEntity(memberId));
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> findAll() {
        return memberRepository.findAll().stream().map(this::toResponse).toList();
    }

    Member getEntity(Integer memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + memberId));
    }

    private MemberResponse toResponse(Member member) {
        return new MemberResponse(
                member.getMemberId(),
                member.getName(),
                member.getEmail(),
                member.getPhone(),
                member.getAddress(),
                member.getStatus()
        );
    }
}
