package com.veterinaria.controller;

import com.veterinaria.domain.Cita;
import com.veterinaria.service.CitaService;
import com.veterinaria.service.MascotaService;
import com.veterinaria.service.UsuarioService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class IndexController {

    private final UsuarioService usuarioService;
    private final MascotaService mascotaService;
    private final CitaService citaService;

    public IndexController(UsuarioService usuarioService,
            MascotaService mascotaService,
            CitaService citaService) {

        this.usuarioService = usuarioService;
        this.mascotaService = mascotaService;
        this.citaService = citaService;
    }

    @GetMapping("/")
    public String inicio(
            @RequestParam(defaultValue = "inicio") String panel,
            Authentication authentication,
            Model model) {

        boolean esAdmin = authentication != null
                && authentication.getAuthorities().stream()
                        .anyMatch(a -> "ROLE_ADMIN"
                        .equals(a.getAuthority()));

        model.addAttribute("esAdmin", esAdmin);

        boolean esVeterinario = authentication != null
                && authentication.getAuthorities().stream()
                        .anyMatch(a -> "ROLE_VETERINARIO"
                        .equals(a.getAuthority()));

        boolean esCliente = authentication != null
                && authentication.getAuthorities().stream()
                        .anyMatch(a -> "ROLE_CLIENTE"
                        .equals(a.getAuthority()));

        if (esVeterinario) {

            return "redirect:/veterinario/portal";
        }

        if (esCliente) {

            return "redirect:/cliente/portal";
        }

        if (esAdmin) {

            var usuarios = usuarioService.getUsuarios();
            var mascotas = mascotaService.listarMascotas();

            LocalDate hoy = LocalDate.now();

            List<Cita> citasHoy = citaService.getCitas().stream()
                    .filter(c -> hoy.equals(c.getFecha()))
                    .filter(c -> !"CANCELADA"
                    .equalsIgnoreCase(c.getEstado()))
                    .toList();

            model.addAttribute("totalUsuarios", usuarios.size());
            model.addAttribute("totalMascotas", mascotas.size());
            model.addAttribute("totalCitasHoy", citasHoy.size());
            model.addAttribute("citasHoy", citasHoy);
            model.addAttribute("fechaActual", hoy);

            return "admin/panel";
        }

        model.addAttribute("panel", panel);

        return "index";
    }
}
