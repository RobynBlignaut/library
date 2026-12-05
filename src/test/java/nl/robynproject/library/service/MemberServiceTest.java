package nl.robynproject.library.service;

import nl.robynproject.library.dto.MemberRequest;
import nl.robynproject.library.dto.MemberResponse;
import nl.robynproject.library.entity.Member;
import nl.robynproject.library.exception.BusinessException;
import nl.robynproject.library.exception.ResourceNotFoundException;
import nl.robynproject.library.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MemberServiceTest {

    private MemberRepository memberRepository;
    private MemberService memberService;

    @BeforeEach
    void setUp() {
        memberRepository = mock(MemberRepository.class);
        memberService = new MemberService(memberRepository);
    }

    @Test
    void getAllMembers_shouldReturnAllMembers() {
        // Arrange
        Member member = new Member(
                "John", "Doe", "john@example.com");

        when(memberRepository.findAll())
                .thenReturn(List.of(member));

        // Act
        List<MemberResponse> result = memberService.getAllMembers();

        // Assert
        assertEquals(1, result.size());
        assertEquals("John", result.get(0).firstName());
        assertEquals("john@example.com", result.get(0).email());

        verify(memberRepository).findAll();
    }

    @Test
    void getMemberById_shouldReturnMember() {
        // Arrange
        Member member = new Member(
                "John", "Doe", "john@example.com");

        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        // Act
        MemberResponse result = memberService.getMemberById(1L);

        // Assert
        assertEquals("John", result.firstName());
        assertEquals("Doe", result.lastName());
        assertEquals("john@example.com", result.email());

        verify(memberRepository).findById(1L);
    }

    @Test
    void createMember_shouldSaveAndReturnMember() {
        // Arrange
        MemberRequest request = new MemberRequest(
                "Jane", "Smith", "jane@example.com");

        when(memberRepository.findByEmail("jane@example.com"))
                .thenReturn(Optional.empty());

        when(memberRepository.save(any(Member.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        MemberResponse result = memberService.createMember(request);

        // Assert
        assertEquals("Jane", result.firstName());
        assertEquals("Smith", result.lastName());
        assertEquals("jane@example.com", result.email());

        verify(memberRepository).save(any(Member.class));
    }

    @Test
    void createMember_shouldThrowExceptionWhenEmailAlreadyExists() {
        // Arrange
        Member existingMember = new Member(
                "John", "Doe", "john@example.com");

        MemberRequest request = new MemberRequest(
                "Another", "Person", "john@example.com");

        when(memberRepository.findByEmail("john@example.com"))
                .thenReturn(Optional.of(existingMember));

        // Act & Assert
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> memberService.createMember(request)
        );

        assertEquals(
                "A member with this email already exists",
                exception.getMessage()
        );

        verify(memberRepository, never()).save(any(Member.class));
    }

    @Test
    void updateMember_shouldUpdateExistingMember() {
        // Arrange
        Member member = new Member(
                "John", "Doe", "john@example.com");

        assignId(member, 1L);

        MemberRequest request = new MemberRequest(
                "John", "Smith", "john@example.com");

        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        when(memberRepository.findByEmail("john@example.com"))
                .thenReturn(Optional.of(member));

        when(memberRepository.save(any(Member.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        MemberResponse result = memberService.updateMember(1L, request);

        // Assert
        assertEquals("John", result.firstName());
        assertEquals("Smith", result.lastName());
        assertEquals("john@example.com", result.email());

        verify(memberRepository).save(member);
    }

    @Test
    void updateMember_shouldThrowExceptionWhenEmailBelongsToAnotherMember() {
        // Arrange
        Member member = new Member(
                "John", "Doe", "john@example.com");

        Member anotherMember = new Member(
                "Jane", "Smith", "jane@example.com");

        assignId(member, 1L);
        assignId(anotherMember, 2L);

        MemberRequest request = new MemberRequest(
                "John", "Doe", "jane@example.com");

        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        when(memberRepository.findByEmail("jane@example.com"))
                .thenReturn(Optional.of(anotherMember));

        // Act & Assert
        assertThrows(
                BusinessException.class,
                () -> memberService.updateMember(1L, request)
        );

        verify(memberRepository, never()).save(any(Member.class));
    }

    @Test
    void deleteMember_shouldDeleteExistingMember() {
        // Arrange
        Member member = new Member(
                "John", "Doe", "john@example.com");

        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        // Act
        memberService.deleteMember(1L);

        // Assert
        verify(memberRepository).delete(member);
    }

    @Test
    void getMemberById_shouldThrowExceptionWhenMemberDoesNotExist() {
        // Arrange
        when(memberRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> memberService.getMemberById(999L)
        );

        assertEquals(
                "Member not found with id: 999",
                exception.getMessage()
        );

        verify(memberRepository).findById(999L);
    }

    private void assignId(Member member, Long id) {
        try {
            Field field = Member.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(member, id);
        } catch (ReflectiveOperationException exception) {
            throw new RuntimeException("Could not assign member ID", exception);
        }
    }
}
