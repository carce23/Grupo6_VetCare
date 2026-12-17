package com.veterinaria.controller;

import com.veterinaria.domain.HistorialMedico;
import com.veterinaria.domain.Mascota;
import com.veterinaria.repository.UsuarioRepository;
import com.veterinaria.service.CitaService;
import com.veterinaria.service.HistorialMedicoService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/veterinario")
public class VeterinarioController {

    private final UsuarioRepository usuarioRepository;
    private final CitaService citaService;
    private final HistorialMedicoService historialService;

    public VeterinarioController(UsuarioRepository usuarioRepository,
            CitaService citaService, HistorialMedicoService historialService) {
        this.usuarioRepository = usuarioRepository;
        this.citaService = citaService;
        this.historialService = historialService;
    }

    @GetMapping("/portal")
    public String portal(Authentication authentication, Model model,
            @RequestParam(name = "vista", defaultValue = "citas") String vista) {
        var veterinario = usuarioRepository.findByCorreo(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el veterinario."));
        Long idVet = veterinario.getIdUsuario();
        var citas = citaService.getCitasPorVeterinario(idVet);
        var historiales = historialService.getHistorialesPorVeterinario(idVet);
        var citasParaHistorial = citas.stream()
                .filter(c -> "PENDIENTE".equals(c.getEstado()))
                .filter(c -> !java.time.LocalDateTime.of(c.getFecha(), c.getHora())
                        .isAfter(java.time.LocalDateTime.now()))
                .toList();

        Map<Long, Mascota> mascotasMap = new LinkedHashMap<>();
        citas.forEach(c -> mascotasMap.put(c.getMascota().getIdMascota(), c.getMascota()));
        historiales.forEach(h -> {
            if (h.getMascota() != null) mascotasMap.put(h.getMascota().getIdMascota(), h.getMascota());
        });
        List<Mascota> mascotas = List.copyOf(mascotasMap.values());

        LocalDate hoy = LocalDate.now();
        long citasHoy = citas.stream().filter(c -> hoy.equals(c.getFecha())).count();
        long pendientes = citas.stream().filter(c -> "PENDIENTE".equals(c.getEstado())).count();
        long atendidas = citas.stream().filter(c -> "ATENDIDA".equals(c.getEstado())).count();

        model.addAttribute("veterinario", veterinario);
        model.addAttribute("citas", citas);
        model.addAttribute("citasParaHistorial", citasParaHistorial);
        model.addAttribute("mascotas", mascotas);
        model.addAttribute("historiales", historiales);
        model.addAttribute("citasHoy", citasHoy);
        model.addAttribute("pendientes", pendientes);
        model.addAttribute("atendidas", atendidas);
        model.addAttribute("totalMascotas", mascotas.size());
        model.addAttribute("totalHistoriales", historiales.size());
        model.addAttribute("hoy", hoy);
        model.addAttribute("vista", vista);
        model.addAttribute("historialMedico", new HistorialMedico());
        return "veterinario/portal";
    }


    @PostMapping("/historial/guardar")
    public String guardarHistorial(@Valid HistorialMedico historial,
            BindingResult bindingResult,
            @RequestParam(name = "idMascota", required = false) Long idMascota,
            @RequestParam(name = "idCita", required = false) Long idCita,
            Authentication authentication, RedirectAttributes redirect) {
        String destino = idCita != null
                ? "redirect:/veterinario/portal?vista=citas"
                : "redirect:/veterinario/portal?vista=historiales";
        if (bindingResult.hasErrors()) {
            redirect.addFlashAttribute("errorPortal", "Revisa el diagnóstico y el tratamiento; son obligatorios y tienen un máximo de 255 caracteres.");
            return destino;
        }
        try {
            var veterinario = usuarioRepository.findByCorreo(authentication.getName())
                    .orElseThrow(() -> new IllegalArgumentException("No se encontró el veterinario."));
            Long idVet = veterinario.getIdUsuario();
            var mascotasAsignadas = citaService.getCitasPorVeterinario(idVet).stream()
                    .map(c -> c.getMascota().getIdMascota())
                    .collect(java.util.stream.Collectors.toSet());
            historialService.getHistorialesPorVeterinario(idVet).stream()
                    .filter(h -> h.getMascota() != null)
                    .map(h -> h.getMascota().getIdMascota())
                    .forEach(mascotasAsignadas::add);
            if (idMascota == null || !mascotasAsignadas.contains(idMascota)) {
                throw new IllegalArgumentException("La mascota no está asignada a tu agenda clínica.");
            }
            historialService.save(historial, idMascota, idVet, idCita);
            redirect.addFlashAttribute("exitoPortal", "Historial médico guardado correctamente.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("errorPortal", "No fue posible guardar el historial. Verifica la mascota y la cita seleccionadas.");
        }
        return destino;
    }
}
