
package com.example.MOVI.Repository;

import com.example.MOVI.Entity.DesafioOAuth;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DesafioOAuthRepository
        extends JpaRepository<DesafioOAuth, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT d
        FROM DesafioOAuth d
        JOIN FETCH d.usuario
        WHERE d.tokenHash = :hash
    """)
    Optional<DesafioOAuth> buscarParaVerificar(
            @Param("hash") String hash
    );
}

