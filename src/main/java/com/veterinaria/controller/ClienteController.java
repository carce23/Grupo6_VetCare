package com.veterinaria.controller;

import com.veterinaria.domain.Cita;
import com.veterinaria.domain.Usuario;
import com.veterinaria.service.CitaService;
import com.veterinaria.service.HistorialMedicoService;
import com.veterinaria.service.MascotaService;
import com.veterinaria.service.UsuarioService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/cliente")
public class ClienteController {

    private final UsuarioService usuarioService;
    private final MascotaService mascotaService;
    private final CitaService citaService;
    private final HistorialMedicoService historialMedicoService;
    private final MessageSource messageSource;

    private Usuario getCliente(Authentication authentication) {

        if (authentication == null) {

            throw new AccessDeniedException(
                    "Debe iniciar sesión.");
        }

        return usuarioService
                .getUsuarioPorCorreo(authentication.getName())
                .filter(u -> "CLIENTE".equals(u.getRol())
                        && u.isEstado())
                .orElseThrow(() -> new AccessDeniedException(
                        "No se encontró un cliente activo."));
    }

    @InitBinder("cita")
    public void configurarCita(WebDataBinder binder) {

        binder.setAllowedFields("fecha", "hora", "motivo");
    }

    @GetMapping("/portal")
    public String portal(
            @RequestParam(name = "vista",
                    defaultValue = "mascotas") String vista,
            @RequestParam(name = "idMascota",
                    required = false) Long idMascota,
            Authentication authentication,
            Model model) {

        Usuario cliente = getCliente(authentication);

        Long idCliente = cliente.getIdUsuario();

        if (!"mascotas".equals(vista)
                && !"citas".equals(vista)
                && !"historiales".equals(vista)) {

            vista = "mascotas";
        }

        var mascotas = mascotaService
                .listarMascotasPorCliente(idCliente);

        if (idMascota != null) {

            mascotaService.buscarMascotaCliente(
                    idMascota, idCliente);
        }

        model.addAttribute("cliente", cliente);
        model.addAttribute("mascotas", mascotas);
        model.addAttribute("totalMascotas", mascotas.size());
        model.addAttribute("idMascota", idMascota);
        model.addAttribute("hoy", LocalDate.now());
        model.addAttribute("vista", vista);

        if ("citas".equals(vista)) {

            var citas = citaService
                    .getCitasPorCliente(idCliente);

            var veterinarios = citaService.getVeterinarios();

            model.addAttribute("citas", citas);
            model.addAttribute("veterinarios", veterinarios);
            model.addAttribute("totalCitas", citas.size());
        }

        if ("historiales".equals(vista)) {

            var historiales = idMascota == null
                    ? historialMedicoService
                            .getHistorialesPorCliente(idCliente)
                    : historialMedicoService
                            .getHistorialesPorMascotaCliente(
                                    idCliente, idMascota);

            model.addAttribute("historiales", historiales);

            model.addAttribute("totalHistoriales",
                    historiales.size());
        }

        return "cliente/portal";
    }

    @GetMapping("/mascotas")
    public String misMascotas() {

        return "redirect:/cliente/portal?vista=mascotas";
    }

    @PostMapping("/cita/guardar")
    public String guardarCita(
            @Valid @ModelAttribute("cita") Cita cita,
            BindingResult bindingResult,
            @RequestParam(name = "idMascota",
                    required = false) Long idMascota,
            @RequestParam(name = "idVeterinario",
                    required = false) Long idVeterinario,
            Authentication authentication,
            RedirectAttributes redirect,
            Locale locale) {

        Usuario cliente = getCliente(authentication);

        String titulo = "exitoPortal";
        String detalle = "cita.registrada";

        if (bindingResult.hasErrors()) {

            titulo = "errorPortal";
            detalle = "cita.errorDatos";

        } else {

            try {

                citaService.guardarCitaCliente(
                        cita,
                        idMascota,
                        idVeterinario,
                        cliente.getIdUsuario());

            } catch (IllegalArgumentException ex) {

                titulo = "errorPortal";
                detalle = ex.getMessage();

            } catch (DataIntegrityViolationException ex) {

                titulo = "errorPortal";
                detalle = "cita.error03";
            }
        }

        redirect.addFlashAttribute(
                titulo,
                messageSource.getMessage(
                        detalle, null,
                        "No fue posible procesar la cita.",
                        locale));

        return "redirect:/cliente/portal?vista=citas";
    }

    @PostMapping("/cita/cancelar")
    public String cancelarCita(
            @RequestParam("idCita") Long idCita,
            Authentication authentication,
            RedirectAttributes redirect,
            Locale locale) {

        Usuario cliente = getCliente(authentication);

        String titulo = "exitoPortal";
        String detalle = "cita.cancelada";

        try {

            citaService.cancelarCitaCliente(
                    idCita, cliente.getIdUsuario());

        } catch (IllegalArgumentException ex) {

            titulo = "errorPortal";
            detalle = "cita.error01";

        } catch (IllegalStateException ex) {

            titulo = "errorPortal";
            detalle = "cita.errorCancelar";

        } catch (DataIntegrityViolationException ex) {

            titulo = "errorPortal";
            detalle = "cita.error03";
        }

        redirect.addFlashAttribute(
                titulo,
                messageSource.getMessage(
                        detalle, null,
                        "No fue posible cancelar la cita.",
                        locale));

        return "redirect:/cliente/portal?vista=citas";
    }
}