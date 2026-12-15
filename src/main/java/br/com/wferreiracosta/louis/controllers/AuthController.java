package br.com.wferreiracosta.louis.controllers;

import br.com.wferreiracosta.louis.models.dtos.LoginResponse;
import br.com.wferreiracosta.louis.models.parameters.LoginRequest;
import br.com.wferreiracosta.louis.services.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@RestController
@RequiredArgsConstructor
public class AuthController {
    private final JwtService jwt;

    @PostMapping("/auth/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return jwt.login(request).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(UNAUTHORIZED).build());
    }
}
