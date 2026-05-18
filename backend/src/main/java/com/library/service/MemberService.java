package com.library.service;

import com.library.dto.member.MemberRequest;
import com.library.dto.member.MemberResponse;
import com.library.entity.Member;
import com.library.entity.MemberStatus;
import com.library.exception.BusinessException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    @Transactional
    public MemberResponse create(MemberRequest request) {
        if (memberRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("A member with this email already exists.");
        }

        Member member = Member.builder()
            .name(request.getName())
            .email(request.getEmail())
            .status(request.getStatus() != null ? request.getStatus() : MemberStatus.ACTIVE)
            .build();

        return toResponse(memberRepository.save(member));
    }

    @Transactional
    public MemberResponse update(Long id, MemberRequest request) {
        Member member = getMember(id);
        if (memberRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new BusinessException("A member with this email already exists.");
        }

        member.setName(request.getName());
        member.setEmail(request.getEmail());
        member.setStatus(request.getStatus() != null ? request.getStatus() : member.getStatus());

        return toResponse(memberRepository.save(member));
    }

    @Transactional
    public MemberResponse deactivate(Long id) {
        Member member = getMember(id);
        member.setStatus(MemberStatus.INACTIVE);
        return toResponse(memberRepository.save(member));
    }

    @Transactional(readOnly = true)
    public MemberResponse getById(Long id) {
        return toResponse(getMember(id));
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> list() {
        return memberRepository.findAllByOrderByCreatedAtDesc().stream()
            .map(this::toResponse)
            .toList();
    }

    public Member getMember(Long id) {
        return memberRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Member not found."));
    }

    private MemberResponse toResponse(Member member) {
        return MemberResponse.builder()
            .id(member.getId())
            .name(member.getName())
            .email(member.getEmail())
            .status(member.getStatus())
            .createdAt(member.getCreatedAt())
            .build();
    }
}
