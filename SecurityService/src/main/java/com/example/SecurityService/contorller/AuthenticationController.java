package com.example.SecurityService.contorller;

import com.example.SecurityService.dto.LoginRequestDto;
import com.example.SecurityService.dto.LoginResponseDto;
import com.example.SecurityService.dto.RegistrationRequestDto;
import com.example.SecurityService.service.AuthenticationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/authentication")
public class AuthenticationController {

    private final AuthenticationService service;

    public AuthenticationController(AuthenticationService service) {
        this.service = service;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegistrationRequestDto requestDto) {
        return new ResponseEntity<>(service.register(requestDto), HttpStatus.OK);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> register(@RequestBody LoginRequestDto requestDto) {
        return new ResponseEntity<>(service.login(requestDto), HttpStatus.OK);
    }

    @GetMapping("/refresh")
    public ResponseEntity<String> refresh(@RequestParam("refreshToken") String refreshToken ) {
        return new ResponseEntity<>(service.refresh(refreshToken), HttpStatus.OK);
    }

}
