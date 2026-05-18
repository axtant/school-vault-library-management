package com.library.dto.member;

import com.library.entity.MemberStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemberRequest {

    @NotBlank
    private String name;

    @Email
    @NotBlank
    private String email;

    private MemberStatus status;
}
