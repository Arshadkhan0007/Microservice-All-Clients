package com.example.SecurityService.contorller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @GetMapping("/")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<String> greeting() {
        return new ResponseEntity<>("HELLO USER", HttpStatus.OK);
    }

}
