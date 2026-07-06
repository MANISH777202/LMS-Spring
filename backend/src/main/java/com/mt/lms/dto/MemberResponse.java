package com.mt.lms.dto;

import com.mt.lms.entity.MemberStatus;

public record MemberResponse(
        Integer memberId,
        String name,
        String email,
        String phone,
        String address,
        MemberStatus status
) {
}
