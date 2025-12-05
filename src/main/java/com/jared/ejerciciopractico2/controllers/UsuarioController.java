package com.jared.ejerciciopractico2.controllers;

import com.jared.ejerciciopractico2.domain.Rol;
import com.jared.ejerciciopractico2.domain.Usuario;
import com.jared.ejerciciopractico2.service.RolService;
import com.jared.ejerciciopractico2.service.UsuarioService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final RolService rolService;

    public UsuarioController(UsuarioService usuarioService, RolService rolService) {
        this.usuarioService = usuarioService;
        this.rolService = rolService;
    }

    @GetMapping
    public String mostrar(Model model) {
        model.addAttribute("usuarios", usuarioService.mostrarUsuarios());
        return "usuarios/listado";
    }

    @GetMapping("/nuevo")
    public String mostrarFormulario(Model model) {
        Usuario usuario = new Usuario();
        usuario.setRol(new Rol());
        model.addAttribute("usuario", usuario);
        model.addAttribute("roles", rolService.mostrarRoles());
        return "usuarios/modifica";
    }

    @GetMapping("/consultas")
    public String consultas(
            @RequestParam(required = false) Integer rolId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) String termino,
            Model model
    ) {
        List<Usuario> usuariosPorRol = Collections.emptyList();
        List<Usuario> usuariosPorFecha = Collections.emptyList();
        List<Usuario> usuariosPorTermino = Collections.emptyList();

        if (rolId != null) {
            try {
                usuariosPorRol = usuarioService.buscarPorRol(rolId);
            } catch (IllegalArgumentException ex) {
                usuariosPorRol = Collections.emptyList();
            }
        }

        if (desde != null || hasta != null) {
            usuariosPorFecha = usuarioService.buscarPorRangoFechas(desde, hasta);
        }

        if (termino != null && !termino.isBlank()) {
            usuariosPorTermino = usuarioService.buscarPorTermino(termino.trim());
        }

        model.addAttribute("roles", rolService.mostrarRoles());
        model.addAttribute("usuariosPorRol", usuariosPorRol);
        model.addAttribute("usuariosPorFecha", usuariosPorFecha);
        model.addAttribute("usuariosPorTermino", usuariosPorTermino);

        model.addAttribute("filtroRolId", rolId);
        model.addAttribute("filtroDesde", desde);
        model.addAttribute("filtroHasta", hasta);
        model.addAttribute("filtroTermino", termino);

        return "usuarios/consultas";
    }

    @PostMapping
    public String guardarUsuario(@ModelAttribute Usuario usuario) {
        usuarioService.registrarUsuario(usuario);
        return "redirect:/usuarios";
    }

    @GetMapping("/{id}")
    public String verDetalle(@PathVariable Integer id, Model model) {
        try {
            Usuario usuario = usuarioService.getUsuarioPorId(id);
            model.addAttribute("usuario", usuario);
            return "usuarios/detalle";
        } catch (IllegalArgumentException ex) {
            return "redirect:/usuarios";
        }
    }

    @GetMapping("/{id}/editar")
    public String editarFormulario(@PathVariable Integer id, Model model) {
        try {
            Usuario usuario = usuarioService.getUsuarioPorId(id);
            model.addAttribute("usuario", usuario);
            model.addAttribute("roles", rolService.mostrarRoles());
            return "usuarios/modifica";
        } catch (IllegalArgumentException ex) {
            return "redirect:/usuarios";
        }
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Integer id, @ModelAttribute Usuario datos) {
        usuarioService.editarUsuario(id, datos);
        return "redirect:/usuarios";
    }

    @PostMapping("/eliminar")
    public String eliminarUsuario(@RequestParam Integer id) {
        try {
            usuarioService.eliminarUsuario(id);
        } catch (RuntimeException ex) {
        }
        return "redirect:/usuarios";
    }
}
