package com.biancapasch.meeting_room_booking.controller;

import com.biancapasch.meeting_room_booking.dto.CreateUserRequestDTO;
import com.biancapasch.meeting_room_booking.dto.UserResponseDTO;
import com.biancapasch.meeting_room_booking.exception.ApiExceptionHandler;
import com.biancapasch.meeting_room_booking.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

    private MockMvc mockMvc;
    private UserService userService;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        userService = Mockito.mock(UserService.class);
        objectMapper = new ObjectMapper();

        UserController controller = new UserController(userService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new ApiExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void shouldCreateUserSuccessfully() throws Exception{
        CreateUserRequestDTO req = new CreateUserRequestDTO("Bianca", "biancapasch@email.com");

        UserResponseDTO response = new UserResponseDTO(1L,
                "Bianca",
                "biancapasch@email.com"
                );

        Mockito.when(userService.createUser(any(CreateUserRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/users")
                        .contextPath("/api/v1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Bianca"))
                .andExpect(jsonPath("$.email").value("biancapasch@email.com"));
    }

    @Test
    void shouldListUsersSuccessfully() throws Exception {

        List<UserResponseDTO> resp = List.of(
                new UserResponseDTO(1L, "bianca", "bianca@email.com"),
                new UserResponseDTO(2L, "pedro", "pedro@email.com"),
                new UserResponseDTO(3L, "romeo", "romeo@email.com")
        );

        Mockito.when(userService.getUsersList()).thenReturn(resp);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/users").contextPath("/api/v1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("bianca"))
                .andExpect(jsonPath("$[0].email").value("bianca@email.com"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("pedro"))
                .andExpect(jsonPath("$[2].id").value(3))
                .andExpect(jsonPath("$[2].name").value("romeo"));
    }

    @Test
    void shouldReturn400WhenBodyIsInvalid() throws Exception {

        CreateUserRequestDTO invalid = new CreateUserRequestDTO(null, "   ");

        mockMvc.perform(post("/api/v1/users")
                        .contextPath("/api/v1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }
}
