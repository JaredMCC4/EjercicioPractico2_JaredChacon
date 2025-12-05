package com.jared.ejerciciopractico2.repository;

import com.jared.ejerciciopractico2.domain.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Integer> {

    public Optional<Rol> findByNombre(String nombre);
    public boolean existsByNombre(String nombre);

}
