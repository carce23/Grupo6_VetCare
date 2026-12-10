package com.veterinaria.controller;

import com.veterinaria.domain.HistorialMedico;
import com.veterinaria.service.CitaService;
import com.veterinaria.service.HistorialMedicoService;
import jakarta.validation.Valid;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/historial")
public class HistorialMedicoController {

    private final HistorialMedicoService historialMedicoService;
    private final CitaService citaService;
    private final MessageSource messageSource;

    public HistorialMedicoController(
            HistorialMedicoService historialMedicoService,
            CitaService citaService,
            MessageSource messageSource) {

        this.historialMedicoService = historialMedicoService;
        this.citaService = citaService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String listado(
            @RequestParam(name = "idMascota", required = false) Long idMascota, Model model) {

        var historiales = idMascota == null
                ? historialMedicoService.getHistoriales()
                : historialMedicoService.getHistorialesPorMascota(idMascota);

        var mascotas = citaService.getMascotas();
        var veterinarios = citaService.getVeterinarios();
        var citas = citaService.getCitasPendientes();

        model.addAttribute("historiales", historiales);
        model.addAttribute("mascotas", mascotas);
        model.addAttribute("veterinarios", veterinarios);
        model.addAttribute("citas", citas);
        model.addAttribute("idMascota", idMascota);
        model.addAttribute("totalHistoriales", historiales.size());
        model.addAttribute("historialMedico", new HistorialMedico());

        return "historial/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid HistorialMedico historialMedico,
            BindingResult bindingResult,
            @RequestParam(name = "idMascota", required = false) Long idMascota,
            @RequestParam(name = "idVeterinario", required = false) Long idVeterinario,
            @RequestParam(name = "idCita", required = false) Long idCita,
            RedirectAttributes redirectAttributes) {

        String titulo = "todoOk";
        String detalle = "historial.registrado";

        if (bindingResult.hasErrors()) {

            titulo = "error";
            detalle = "historial.errorDatos";

        } else {

            try {

                historialMedicoService.save(
                        historialMedico,
                        idMascota,
                        idVeterinario,
                        idCita);

            } catch (IllegalArgumentException e) {

                titulo = "error";
                detalle = e.getMessage();

            } catch (IllegalStateException e) {

                titulo = "error";
                detalle = e.getMessage();

            } catch (DataIntegrityViolationException e) {

                titulo = "error";
                detalle = "historial.error03";
            }
        }

        redirectAttributes.addFlashAttribute(
                titulo,
                messageSource.getMessage(
                        detalle, null, Locale.getDefault()));

        return "redirect:/historial/listado";
    }
}
