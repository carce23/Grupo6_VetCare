package com.veterinaria.controller;

import com.veterinaria.domain.Cita;
import com.veterinaria.service.CitaService;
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
@RequestMapping("/cita")
public class CitaController {

    private final CitaService citaService;
    private final MessageSource messageSource;

    public CitaController(CitaService citaService,
            MessageSource messageSource) {

        this.citaService = citaService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String listado(Model model) {

        var citas = citaService.getCitas();
        var mascotas = citaService.getMascotas();
        var veterinarios = citaService.getVeterinarios();

        model.addAttribute("citas", citas);
        model.addAttribute("mascotas", mascotas);
        model.addAttribute("veterinarios", veterinarios);
        model.addAttribute("totalCitas", citas.size());
        model.addAttribute("cita", new Cita());

        return "cita/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Cita cita,
            BindingResult bindingResult,
            @RequestParam(name = "idMascota", required = false) Long idMascota,
            @RequestParam(name = "idVeterinario", required = false) Long idVeterinario,
            RedirectAttributes redirectAttributes) {

        String titulo = "todoOk";
        String detalle = "cita.registrada";

        if (bindingResult.hasErrors()) {

            titulo = "error";
            detalle = "cita.errorDatos";

        } else {

            try {

                citaService.save(cita, idMascota, idVeterinario);

            } catch (IllegalArgumentException e) {

                titulo = "error";
                detalle = e.getMessage();

            } catch (DataIntegrityViolationException e) {

                titulo = "error";
                detalle = "cita.error03";
            }
        }

        redirectAttributes.addFlashAttribute(
                titulo,
                messageSource.getMessage(
                        detalle, null, Locale.getDefault()));

        return "redirect:/cita/listado";
    }

    @PostMapping("/cancelar")
    public String cancelar(@RequestParam("idCita") Long idCita,
            RedirectAttributes redirectAttributes) {

        String titulo = "todoOk";
        String detalle = "cita.cancelada";

        try {

            citaService.cancelar(idCita);

        } catch (IllegalArgumentException e) {

            titulo = "error";
            detalle = "cita.error01";

        } catch (IllegalStateException e) {

            titulo = "error";
            detalle = "cita.errorCancelar";

        } catch (DataIntegrityViolationException e) {

            titulo = "error";
            detalle = "cita.error03";
        }

        redirectAttributes.addFlashAttribute(
                titulo,
                messageSource.getMessage(
                        detalle, null, Locale.getDefault()));

        return "redirect:/cita/listado";
    }
}