package com.jared.ejerciciopractico2.service;

import com.jared.ejerciciopractico2.domain.Rol;
import com.jared.ejerciciopractico2.domain.Usuario;
import com.jared.ejerciciopractico2.repository.RolRepository;
import com.jared.ejerciciopractico2.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional
public class UsuarioService {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          RolRepository rolRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Usuario> mostrarUsuarios() {
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Usuario getUsuarioPorId(Integer id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
    }

    public Usuario registrarUsuario(Usuario usuario) {
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new IllegalArgumentException("El email ya existe");
        }
        Rol rol = rolRepository.findById(usuario.getRol().getId())
                .orElseThrow(() -> new IllegalArgumentException("Rol no encontrado"));
        usuario.setRol(rol);
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        return usuarioRepository.save(usuario);

    }

    public Usuario editarUsuario(Integer id, Usuario u) {
        Usuario usuario = getUsuarioPorId(id);

        if (!usuario.getEmail().equals(u.getEmail()) && usuarioRepository.existsByEmail(u.getEmail())) {
            throw new IllegalArgumentException("El email ya está registrado");
        }

        Rol rol = rolRepository.findById(u.getRol().getId())
                .orElseThrow(() -> new IllegalArgumentException("Rol no encontrado"));

        usuario.setNombre(u.getNombre());
        usuario.setApellido(u.getApellido());
        usuario.setEmail(u.getEmail());
        usuario.setActivo(u.getActivo());
        usuario.setRol(rol);

        String nuevaPassword = u.getPassword();
        if (nuevaPassword != null && !nuevaPassword.isBlank()) {
            usuario.setPassword(passwordEncoder.encode(nuevaPassword));
        }
        return usuarioRepository.save(usuario);
    }

    public void eliminarUsuario(Integer id) {
        usuarioRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Usuario> buscarPorRol(Integer rolId) {
        Rol rol = rolRepository.findById(rolId)
                .orElseThrow(() -> new IllegalArgumentException("Rol no encontrado"));
        return usuarioRepository.findByRol(rol);
    }

    @Transactional(readOnly = true)
    public List<Usuario> buscarPorRangoFechas(LocalDate inicio, LocalDate fin) {
        LocalDate safeInicio = inicio != null ? inicio : LocalDate.of(1970, 1, 1);
        LocalDate safeFin = fin != null ? fin : LocalDate.now();
        LocalDateTime desde = safeInicio.atStartOfDay();
        LocalDateTime hasta = safeFin.atTime(LocalTime.MAX);
        return usuarioRepository.findByFechaCreacionBetween(desde, hasta);
    }

    @Transactional(readOnly = true)
    public List<Usuario> buscarPorTermino(String termino) {
        return usuarioRepository.buscarPorTermino(termino);
    }
}
