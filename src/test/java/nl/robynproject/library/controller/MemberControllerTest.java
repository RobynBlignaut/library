package nl.robynproject.library.controller;

import nl.robynproject.library.dto.MemberResponse;
import nl.robynproject.library.exception.BusinessException;
import nl.robynproject.library.exception.GlobalExceptionHandler;
import nl.robynproject.library.exception.ResourceNotFoundException;
import nl.robynproject.library.service.MemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MemberController.class)
@Import(GlobalExceptionHandler.class)
class MemberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MemberService memberService;

    @Test
    void getAllMembers_shouldReturnMembers() throws Exception {
        MemberResponse member = new MemberResponse(
                1L,
                "John",
                "Doe",
                "john@example.com"
        );

        when(memberService.getAllMembers())
                .thenReturn(List.of(member));

        mockMvc.perform(get("/api/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("John"))
                .andExpect(jsonPath("$[0].email")
                        .value("john@example.com"));

        verify(memberService).getAllMembers();
    }

    @Test
    void getMemberById_shouldReturnMember() throws Exception {
        MemberResponse member = new MemberResponse(
                1L,
                "John",
                "Doe",
                "john@example.com"
        );

        when(memberService.getMemberById(1L))
                .thenReturn(member);

        mockMvc.perform(get("/api/members/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    void getMemberById_shouldReturnNotFoundWhenMemberDoesNotExist()
            throws Exception {

        when(memberService.getMemberById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Member not found with id: 999"));

        mockMvc.perform(get("/api/members/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Member not found with id: 999"));
    }

    @Test
    void createMember_shouldReturnCreatedMember() throws Exception {
        MemberResponse response = new MemberResponse(
                1L,
                "Jane",
                "Smith",
                "jane@example.com"
        );

        when(memberService.createMember(any()))
                .thenReturn(response);

        String request = """
                {
                    "firstName": "Jane",
                    "lastName": "Smith",
                    "email": "jane@example.com"
                }
                """;

        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email")
                        .value("jane@example.com"));
    }

    @Test
    void createMember_shouldReturnBadRequestWhenEmailIsInvalid()
            throws Exception {

        String request = """
                {
                    "firstName": "Jane",
                    "lastName": "Smith",
                    "email": "not-an-email"
                }
                """;

        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(memberService, never()).createMember(any());
    }

    @Test
    void createMember_shouldReturnConflictWhenEmailAlreadyExists()
            throws Exception {

        when(memberService.createMember(any()))
                .thenThrow(new BusinessException(
                        "A member with this email already exists"));

        String request = """
                {
                    "firstName": "Jane",
                    "lastName": "Smith",
                    "email": "john@example.com"
                }
                """;

        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("A member with this email already exists"));
    }

    @Test
    void updateMember_shouldReturnUpdatedMember() throws Exception {
        MemberResponse response = new MemberResponse(
                1L,
                "John",
                "Smith",
                "john@example.com"
        );

        when(memberService.updateMember(eq(1L), any()))
                .thenReturn(response);

        String request = """
                {
                    "firstName": "John",
                    "lastName": "Smith",
                    "email": "john@example.com"
                }
                """;

        mockMvc.perform(put("/api/members/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Smith"));
    }

    @Test
    void updateMember_shouldReturnConflictWhenEmailBelongsToAnotherMember()
            throws Exception {

        when(memberService.updateMember(eq(1L), any()))
                .thenThrow(new BusinessException(
                        "A member with this email already exists"));

        String request = """
                {
                    "firstName": "John",
                    "lastName": "Doe",
                    "email": "jane@example.com"
                }
                """;

        mockMvc.perform(put("/api/members/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void deleteMember_shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/members/1"))
                .andExpect(status().isNoContent());

        verify(memberService).deleteMember(1L);
    }
}
