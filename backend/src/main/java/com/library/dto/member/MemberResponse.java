package com.library.dto.member;

import com.library.entity.MemberStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class MemberResponse {

    private Long id;
    private String name;
    private String email;
    private MemberStatus status;
    private LocalDateTime createdAt;
}
