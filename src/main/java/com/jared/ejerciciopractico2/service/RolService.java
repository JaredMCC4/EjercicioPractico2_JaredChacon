package com.jared.ejerciciopractico2.service;

import com.jared.ejerciciopractico2.domain.Rol;
import com.jared.ejerciciopractico2.repository.RolRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Transactional
@Service
public class RolService {

    private final RolRepository rolRepository;

    public RolService(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    @Transactional(readOnly = true)
    public List<Rol> mostrarRoles() {
        return rolRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Rol getRolPorId(Integer id) {
        return rolRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Rol no encontrado"));
    }

    public Rol registrarRol(Rol rol) {
        if (rolRepository.existsByNombre(rol.getNombre())) {
            throw new IllegalArgumentException("El rol ya existe");
        }
        return rolRepository.save(rol);
    }

    public Rol actualizarRol(Integer id, Rol data) {
        Rol rol = getRolPorId(id);

        if (!rol.getNombre().equals(data.getNombre()) && rolRepository.existsByNombre(data.getNombre())) {
            throw new IllegalArgumentException("El rol ya existe");
        }

        rol.setNombre(data.getNombre());
        rol.setDescripcion(data.getDescripcion());
        return rolRepository.save(rol);
    }

    public void eliminarRol(Integer id) {
        rolRepository.deleteById(id);
    }


}
