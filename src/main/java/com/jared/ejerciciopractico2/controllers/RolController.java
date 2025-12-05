package com.jared.ejerciciopractico2.controllers;

import com.jared.ejerciciopractico2.domain.Rol;
import com.jared.ejerciciopractico2.service.RolService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/roles")
public class RolController {
    private final RolService rolService;

    public RolController(RolService rolService) {
        this.rolService = rolService;
    }

    @GetMapping
    public String listarRoles(Model model) {
        List<Rol> roles = rolService.mostrarRoles();
        model.addAttribute("roles", roles);
        return "roles/listado";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("rol", new Rol());
        return "roles/modifica";
    }

    @PostMapping
    public String guardarRol(@ModelAttribute Rol rol) {
        rolService.registrarRol(rol);
        return "redirect:/roles";
    }

    @GetMapping("/{id}/editar")
    public String mostrarFormularioEditar(@PathVariable Integer id, Model model) {
        try {
            Rol rol = rolService.getRolPorId(id);
            model.addAttribute("rol", rol);
            return "roles/modifica";
        } catch (IllegalArgumentException ex) {
            return "redirect:/roles";
        }
    }

    @PostMapping("/{id}")
    public String actualizarRol(@PathVariable Integer id, @ModelAttribute Rol datos) {
        rolService.actualizarRol(id, datos);
        return "redirect:/roles";
    }

    @PostMapping("/eliminar")
    public String eliminarRol(@RequestParam Integer id) {
        try {
            rolService.eliminarRol(id);
        } catch (RuntimeException ex) {
        }
        return "redirect:/roles";
    }

}
