package com.diegoall.franchises.api.auth;

import com.diegoall.franchises.api.dto.TokenRequest;
import com.diegoall.franchises.api.dto.TokenResponse;
import com.diegoall.franchises.api.security.TokenService;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/v1/auth", produces = MediaType.APPLICATION_JSON_VALUE)
public class AuthController {

    private final TokenService tokenService;

    public AuthController(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    /** Ruta pública (la única junto al health check). El token no debe quedar en ninguna caché. */
    @PostMapping(path = "/token", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TokenResponse> token(@Valid @RequestBody TokenRequest request) {
        TokenResponse token = tokenService.issue(request.clientId(), request.clientSecret());
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(token);
    }
}
