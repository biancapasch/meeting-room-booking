package com.biancapasch.meeting_room_booking.controller;

import com.biancapasch.meeting_room_booking.dto.CreateUserRequestDTO;
import com.biancapasch.meeting_room_booking.dto.UserResponseDTO;
import com.biancapasch.meeting_room_booking.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDTO createUser(@RequestBody @Valid CreateUserRequestDTO createUserRequest) {
        return userService.createUser(createUserRequest);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<UserResponseDTO> getUsersList() {
        return userService.getUsersList();
    }
}
