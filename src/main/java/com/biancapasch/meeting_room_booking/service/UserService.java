package com.biancapasch.meeting_room_booking.service;

import com.biancapasch.meeting_room_booking.domain.UserEntity;
import com.biancapasch.meeting_room_booking.dto.CreateUserRequestDTO;
import com.biancapasch.meeting_room_booking.dto.UserResponseDTO;
import com.biancapasch.meeting_room_booking.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponseDTO createUser(CreateUserRequestDTO createUserRequest) {
        UserEntity userEntity = new UserEntity(
                null, createUserRequest.name(), createUserRequest.email(), LocalDateTime.now()
        );
        UserEntity saved = userRepository.save(userEntity);
        return new UserResponseDTO(saved.getId(), saved.getName(), saved.getEmail());
    }

    public List<UserResponseDTO> getUsersList() {
        return userRepository.findAll().stream()
                .map(u -> new UserResponseDTO(u.getId(), u.getName(), u.getEmail()))
                .toList();
    }
}
