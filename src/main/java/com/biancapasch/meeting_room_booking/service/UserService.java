package com.biancapasch.meeting_room_booking.service;

import com.biancapasch.meeting_room_booking.domain.UserEntity;
import com.biancapasch.meeting_room_booking.dto.CreateUserRequestDTO;
import com.biancapasch.meeting_room_booking.dto.UserResponseDTO;
import com.biancapasch.meeting_room_booking.exception.UserNotFoundException;
import com.biancapasch.meeting_room_booking.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponseDTO createUser(CreateUserRequestDTO createUserRequest) {
        UserEntity userEntity = toEntity(createUserRequest);
        UserEntity saved = userRepository.save(userEntity);

        return toResponse(saved);
    }

    public UserEntity findById(final Long id) {
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("Usuário com id  " + id + " não encontrado"));
    }

    public List<UserResponseDTO> getUsersList() {
        return userRepository.findAll().stream()
                .map(u -> new UserResponseDTO(u.getId(), u.getName(), u.getEmail()))
                .toList();
    }

    private UserEntity toEntity(CreateUserRequestDTO createUserRequest) {
        UserEntity userEntity = new UserEntity();
        userEntity.setName(createUserRequest.name());
        userEntity.setEmail(createUserRequest.email());

        return userEntity;
    }

    private UserResponseDTO toResponse(UserEntity userEntity) {
        return new UserResponseDTO(userEntity.getId(), userEntity.getName(), userEntity.getEmail());
    }
}
