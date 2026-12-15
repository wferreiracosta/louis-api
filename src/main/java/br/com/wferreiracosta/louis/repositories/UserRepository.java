package br.com.wferreiracosta.louis.repositories;

import br.com.wferreiracosta.louis.models.entities.UserEntity;
import br.com.wferreiracosta.louis.models.enums.UserType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByDocument(String document);

    Optional<UserEntity> findByEmail(String email);

    Page<UserEntity> findByIdAndType(Long id, UserType type, Pageable pageable);

    Page<UserEntity> findByType(UserType type, Pageable pageable);

    Optional<UserEntity> findByIdAndType(Long id, UserType type);

}
