package br.com.wferreiracosta.louis.services.impl;

import br.com.wferreiracosta.louis.exceptions.ObjectNotFoundException;
import br.com.wferreiracosta.louis.exceptions.BusinessValidationException;
import br.com.wferreiracosta.louis.validation.PasswordLengthValidator;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import br.com.wferreiracosta.louis.exceptions.FieldMessage;
import br.com.wferreiracosta.louis.exceptions.UserUniquenessValidationException;
import br.com.wferreiracosta.louis.models.entities.UserEntity;
import br.com.wferreiracosta.louis.models.entities.WalletEntity;
import br.com.wferreiracosta.louis.models.enums.UserType;
import br.com.wferreiracosta.louis.models.parameters.UserParameter;
import br.com.wferreiracosta.louis.repositories.UserRepository;
import br.com.wferreiracosta.louis.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;

import static java.lang.String.format;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserEntity save(final UserParameter parameter, final UserType type) {
        if (parameter.password() == null || parameter.password().isBlank()) {
            throw new BusinessValidationException("password", "Filling in your password is mandatory");
        }
        if (!PasswordLengthValidator.withinLimit(parameter.password())) {
            throw new BusinessValidationException("password", PasswordLengthValidator.MESSAGE);
        }
        final var errors = new ArrayList<FieldMessage>();
        if (repository.findByDocument(parameter.document()).isPresent()) {
            errors.add(duplicate("document"));
        }
        if (repository.findByEmail(parameter.email()).isPresent()) {
            errors.add(duplicate("email"));
        }
        if (!errors.isEmpty()) {
            throw new UserUniquenessValidationException(errors);
        }

        final var wallet = WalletEntity.builder()
                .amount(new BigDecimal("0"))
                .createdDate(LocalDateTime.now())
                .updateDate(LocalDateTime.now())
                .build();

        final var user = UserEntity.builder()
                .name(parameter.name()).surname(parameter.surname())
                .document(parameter.document()).email(parameter.email())
                .password(passwordEncoder.encode(parameter.password()))
                .passwordEncoding("BCRYPT").build();
        user.setWallet(wallet);
        wallet.setUser(user);

        user.setType(type);
        try {
            // IDENTITY executes the insert here, even when another request won the race.
            return repository.save(user);
        } catch (DataIntegrityViolationException ex) {
            if (ex.getCause() instanceof ConstraintViolationException violation
                    && "23505".equals(violation.getSQLState())) {
                String constraint = violation.getConstraintName();
                if ("users_email_key".equals(constraint) || "users_document_key".equals(constraint)) {
                    String field = "users_email_key".equals(constraint) ? "email" : "document";
                    throw new UserUniquenessValidationException(java.util.List.of(duplicate(field)));
                }
            }
            throw ex;
        }
    }

    private static FieldMessage duplicate(String field) {
        return new FieldMessage(field, "There is already a user registered with this " + field);
    }

    @Override
    public Page<UserEntity> findAllPageableByType(
            final Integer page,
            final Integer linesPerPage,
            final String orderBy,
            final String direction,
            final UserType type
    ) {
        final var pageRequest = PageRequest.of(page, linesPerPage, Sort.Direction.valueOf(direction), orderBy);
        return repository.findByType(type, pageRequest);
    }

    @Override
    public Page<UserEntity> findOwnPage(Long id, Integer page, Integer linesPerPage,
                                        String orderBy, String direction, UserType type) {
        var request = PageRequest.of(page, linesPerPage, Sort.Direction.valueOf(direction), orderBy);
        return repository.findByIdAndType(id, type, request);
    }

    public UserEntity findByTypeAndId(final Long id, final UserType userType) {
        return repository.findByIdAndType(id, userType).orElseThrow(
                () -> new ObjectNotFoundException(format("No user found with the Id: %s", id))
        );
    }

    @Override
    public UserEntity findById(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new ObjectNotFoundException(format("No user found with the Id: %s", id))
        );
    }

}
