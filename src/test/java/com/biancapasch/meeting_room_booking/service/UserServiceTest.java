package com.biancapasch.meeting_room_booking.service;

import com.biancapasch.meeting_room_booking.domain.UserEntity;
import com.biancapasch.meeting_room_booking.dto.CreateUserRequestDTO;
import com.biancapasch.meeting_room_booking.dto.UserResponseDTO;
import com.biancapasch.meeting_room_booking.exception.UserNotFoundException;
import com.biancapasch.meeting_room_booking.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    private UserRepository userRepository;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = Mockito.mock(UserRepository.class);

        userService = new UserService(userRepository);
    }

    @Test
    void shouldCreateUserSuccessfully() {
        CreateUserRequestDTO dto = new CreateUserRequestDTO("bianca", "bianca@me.com");

        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);

        UserEntity saved = new UserEntity();
        saved.setId(1L);
        saved.setCreatedAt(OffsetDateTime.now());
        saved.setEmail("bianca@me.com");
        saved.setName("bianca");

        when(userRepository.save(any(UserEntity.class))).thenReturn(saved);

        UserResponseDTO response = userService.createUser(dto);

        verify(userRepository, times(1)).save(captor.capture());
        UserEntity toSave = captor.getValue();

        assertThat(toSave.getName()).isEqualTo(dto.name());
        assertThat(toSave.getEmail()).isEqualTo(dto.email());

        assertThat(response.id()).isEqualTo(saved.getId());
        assertThat(response.name()).isEqualTo(saved.getName());
        assertThat(response.email()).isEqualTo(saved.getEmail());
    }

    @Test
    void shouldFindUserByIdSuccessfully() {
        Long id = 1L;

        UserEntity userEntity = new UserEntity(1L, "Bianca", "bianca@email.com", OffsetDateTime.now(), null);

        when(userRepository.findById(1L)).thenReturn(Optional.of(userEntity));

        UserEntity result = userService.findById(id);

        assertThat(result).isNotNull();
        assertThat(result).isSameAs(userEntity);

        verify(userRepository, times(1)).findById(id);
    }

    @Test
    void findByIdShouldThrowUserNotFoundWhenIdDoesNotExist() {
        Long id = 2L;

        when(userRepository.findById(id)).thenReturn(Optional.empty());

        UserNotFoundException ex = assertThrows(UserNotFoundException.class, () -> userService.findById(id));

        assertThat(ex.getMessage()).contains("Usuário com id  " + id + " não encontrado");

        verify(userRepository, times(1)).findById(id);
    }

    @Test
    void shouldReturnUsersList() {

        UserEntity user1 = new UserEntity();
        user1.setId(1L);
        user1.setCreatedAt(OffsetDateTime.now());
        user1.setEmail("jose@me.com");
        user1.setName("jose");

        UserEntity user2 = new UserEntity();
        user2.setId(2L);
        user2.setCreatedAt(OffsetDateTime.now());
        user2.setEmail("lucas@me.com");
        user2.setName("lucas");

        UserEntity user3 = new UserEntity();
        user3.setId(3L);
        user3.setCreatedAt(OffsetDateTime.now());
        user3.setEmail("olivo@me.com");
        user3.setName("olivo");

        when(userRepository.findAll()).thenReturn(List.of(user1, user2, user3));

        List<UserResponseDTO> result = userService.getUsersList();

        assertThat(result).hasSize(3);
        assertThat(result)
                .extracting(UserResponseDTO::id, UserResponseDTO::name, UserResponseDTO::email)
                .containsExactlyInAnyOrder(
                        tuple(1L, "jose",  "jose@me.com"),
                        tuple(2L, "lucas", "lucas@me.com"),
                        tuple(3L, "olivo", "olivo@me.com")
                );

        verify(userRepository, times(1)).findAll();
    }



}
