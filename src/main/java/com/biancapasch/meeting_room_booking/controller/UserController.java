package com.biancapasch.meeting_room_booking.controller;

import com.biancapasch.meeting_room_booking.dto.CreateUserRequestDTO;
import com.biancapasch.meeting_room_booking.dto.UserResponseDTO;
import com.biancapasch.meeting_room_booking.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(@RequestBody @Valid CreateUserRequestDTO createUserRequest) {
        UserResponseDTO response = userService.createUser(createUserRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<List<UserResponseDTO>> getUsersList() {
        return ResponseEntity.ok(userService.getUsersList());
    }
}
