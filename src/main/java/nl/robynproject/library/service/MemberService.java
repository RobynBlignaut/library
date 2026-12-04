package nl.robynproject.library.service;

import nl.robynproject.library.dto.MemberRequest;
import nl.robynproject.library.dto.MemberResponse;
import nl.robynproject.library.entity.Member;
import nl.robynproject.library.exception.BusinessException;
import nl.robynproject.library.exception.ResourceNotFoundException;
import nl.robynproject.library.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public List<MemberResponse> getAllMembers() {
        return memberRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MemberResponse getMemberById(Long id) {
        Member member = findMemberById(id);
        return mapToResponse(member);
    }

    public MemberResponse createMember(MemberRequest request) {

        if (memberRepository.findByEmail(request.email()).isPresent()) {
            throw new BusinessException("A member with this email already exists");
        }

        Member member = new Member(
                request.firstName(),
                request.lastName(),
                request.email()
        );

        Member savedMember = memberRepository.save(member);

        return mapToResponse(savedMember);
    }

    public MemberResponse updateMember(Long id, MemberRequest request) {

        Member member = findMemberById(id);

        memberRepository.findByEmail(request.email())
                .filter(existingMember ->
                        !existingMember.getId().equals(id))
                .ifPresent(existingMember -> {
                    throw new BusinessException("A member with this email already exists");
                });

        member.updateDetails(
                request.firstName(),
                request.lastName(),
                request.email()
        );

        Member updatedMember = memberRepository.save(member);

        return mapToResponse(updatedMember);
    }

    public void deleteMember(Long id) {
        Member member = findMemberById(id);
        memberRepository.delete(member);
    }

    private Member findMemberById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Member not found with id: " + id));
    }

    private MemberResponse mapToResponse(Member member) {
        return new MemberResponse(
                member.getId(),
                member.getFirstName(),
                member.getLastName(),
                member.getEmail()
        );
    }
}
