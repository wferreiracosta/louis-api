package br.com.wferreiracosta.louis.services;

import br.com.wferreiracosta.louis.models.dtos.LoginResponse;
import br.com.wferreiracosta.louis.models.parameters.LoginRequest;
import br.com.wferreiracosta.louis.repositories.UserRepository;
import br.com.wferreiracosta.louis.validation.PasswordLengthValidator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class JwtService {
    private static final long LIFETIME_SECONDS = 3600;
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final JwtEncoder encoder;
    private final String dummyHash;

    public JwtService(UserRepository users, PasswordEncoder passwords, JwtEncoder encoder) {
        this.users = users;
        this.passwords = passwords;
        this.encoder = encoder;
        this.dummyHash = passwords.encode(UUID.randomUUID().toString());
    }

    public Optional<LoginResponse> login(LoginRequest request) {
        if (request.email() == null || request.email().isBlank() || request.password() == null
                || request.password().isBlank() || !PasswordLengthValidator.withinLimit(request.password())) {
            return Optional.empty();
        }
        var user = users.findByEmail(request.email())
                .filter(account -> "BCRYPT".equals(account.getPasswordEncoding()));
        // Run BCrypt even for unknown accounts to reduce timing differences.
        String hash = user.map(account -> account.getPassword()).orElse(dummyHash);
        if (!passwords.matches(request.password(), hash)) {
            return Optional.empty();
        }
        return user.map(account -> issue(account.getId()));
    }

    public LoginResponse issue(Long userId) {
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder().subject(userId.toString())
                .issuedAt(now).expiresAt(now.plusSeconds(LIFETIME_SECONDS)).build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        var token = encoder.encode(JwtEncoderParameters.from(header, claims));
        return new LoginResponse(token.getTokenValue(), LIFETIME_SECONDS);
    }
}
