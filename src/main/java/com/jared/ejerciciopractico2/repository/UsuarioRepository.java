package com.jared.ejerciciopractico2.repository;

import com.jared.ejerciciopractico2.domain.Rol;
import com.jared.ejerciciopractico2.domain.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);

    List<Usuario> findByRol(Rol rol);

    List<Usuario> findByFechaCreacionBetween(LocalDateTime inicio, LocalDateTime fin);

    @Query("SELECT u FROM Usuario u WHERE LOWER(u.email) LIKE LOWER(CONCAT('%', :term, '%')) " +
           "OR LOWER(u.nombre) LIKE LOWER(CONCAT('%', :term, '%')) " +
           "OR LOWER(u.apellido) LIKE LOWER(CONCAT('%', :term, '%'))")
    List<Usuario> buscarPorTermino(@Param("term") String term);

}
