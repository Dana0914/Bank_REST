package com.example.bankcards.controller;


import com.example.bankcards.dto.UserResponse;
import com.example.bankcards.service.UserService;
import com.example.bankcards.util.PageableUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteUser() {
        userService.deleteUserById();
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping
    public ResponseEntity<Page<UserResponse>> getUsers(
            @RequestParam int page,
            @RequestParam int size,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        Page<UserResponse> allUsers = userService.getAllUsers(PageRequest.of(page, size,
                Sort.by(PageableUtils.parseSort(sort))));
        return new ResponseEntity<>(allUsers, HttpStatus.OK);

    }

}

