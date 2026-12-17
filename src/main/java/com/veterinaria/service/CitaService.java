package com.veterinaria.service;

import com.veterinaria.domain.Cita;
import com.veterinaria.domain.Mascota;
import com.veterinaria.domain.Usuario;
import com.veterinaria.repository.CitaRepository;
import com.veterinaria.repository.MascotaRepository;
import com.veterinaria.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CitaService {

    private final CitaRepository citaRepository;
    private final MascotaRepository mascotaRepository;
    private final UsuarioRepository usuarioRepository;

    public CitaService(CitaRepository citaRepository,
            MascotaRepository mascotaRepository,
            UsuarioRepository usuarioRepository) {

        this.citaRepository = citaRepository;
        this.mascotaRepository = mascotaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<Cita> getCitas() {

        return citaRepository.findAllByOrderByFechaAscHoraAsc();
    }

    @Transactional(readOnly = true)
    public List<Cita> getCitasPorVeterinario(Long idVeterinario) {

        return citaRepository
                .findByVeterinario_IdUsuarioOrderByFechaAscHoraAsc(
                        idVeterinario);
    }

    @Transactional(readOnly = true)
    public List<Cita> getCitasPorCliente(Long idCliente) {

        return citaRepository
                .findByMascota_IdClienteOrderByFechaAscHoraAsc(
                        idCliente);
    }

    @Transactional(readOnly = true)
    public Optional<Cita> getCita(Long idCita) {

        return citaRepository.findById(idCita);
    }

    @Transactional(readOnly = true)
    public List<Cita> getCitasPendientes() {

        LocalDateTime ahora = LocalDateTime.now();

        return citaRepository
                .findByEstadoOrderByFechaAscHoraAsc("PENDIENTE")
                .stream()
                .filter(c -> !LocalDateTime.of(
                c.getFecha(), c.getHora()).isAfter(ahora))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Mascota> getMascotas() {

        return mascotaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Usuario> getVeterinarios() {

        return usuarioRepository.findAll().stream()
                .filter(u -> "VETERINARIO".equals(u.getRol())
                && u.isEstado())
                .toList();
    }

    @Transactional
    public void save(Cita cita, Long idMascota,
            Long idVeterinario) {

        if (cita.getFecha() == null || cita.getHora() == null) {

            throw new IllegalArgumentException("cita.errorFecha");
        }

        LocalTime hora = cita.getHora()
                .withSecond(0).withNano(0);

        LocalDateTime fechaHora = LocalDateTime.of(
                cita.getFecha(), hora);

        if (!fechaHora.isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException("cita.errorFecha");
        }

        if (idMascota == null) {

            throw new IllegalArgumentException("cita.errorMascota");
        }

        if (idVeterinario == null) {

            throw new IllegalArgumentException(
                    "cita.errorVeterinario");
        }

        if (cita.getMotivo() == null
                || cita.getMotivo().isBlank()
                || cita.getMotivo().length() > 255) {

            throw new IllegalArgumentException("cita.errorDatos");
        }

        Mascota mascota = mascotaRepository.findById(idMascota)
                .orElseThrow(() -> new IllegalArgumentException(
                "cita.errorMascota"));

        Usuario veterinario = usuarioRepository
                .findById(idVeterinario)
                .orElseThrow(() -> new IllegalArgumentException(
                "cita.errorVeterinario"));

        if (!"VETERINARIO".equals(veterinario.getRol())
                || !veterinario.isEstado()) {

            throw new IllegalArgumentException(
                    "cita.errorVeterinario");
        }

        if (citaRepository
                .existsByVeterinario_IdUsuarioAndFechaAndHoraAndEstado(
                        idVeterinario, cita.getFecha(),
                        hora, "PENDIENTE")) {

            throw new IllegalArgumentException("cita.errorHorario");
        }

        if (citaRepository
                .existsByMascota_IdMascotaAndFechaAndHoraAndEstado(
                        idMascota, cita.getFecha(),
                        hora, "PENDIENTE")) {

            throw new IllegalArgumentException(
                    "cita.errorHorarioMascota");
        }

        Cita nuevaCita = new Cita();

        nuevaCita.setFecha(cita.getFecha());
        nuevaCita.setHora(hora);
        nuevaCita.setMotivo(cita.getMotivo().trim());
        nuevaCita.setMascota(mascota);
        nuevaCita.setVeterinario(veterinario);
        nuevaCita.setEstado("PENDIENTE");

        citaRepository.saveAndFlush(nuevaCita);
    }

    @Transactional
    public void cancelar(Long idCita) {

        Cita cita = citaRepository.findById(idCita)
                .orElseThrow(() -> new IllegalArgumentException(
                "cita.error01"));

        if (!"PENDIENTE".equals(cita.getEstado())) {

            throw new IllegalStateException(
                    "cita.errorCancelar");
        }

        cita.setEstado("CANCELADA");

        citaRepository.saveAndFlush(cita);
    }

    @Transactional
    public void guardarCitaCliente(Cita cita,
            Long idMascota, Long idVeterinario,
            Long idCliente) {

        if (idMascota == null) {

            throw new IllegalArgumentException("cita.errorMascota");
        }

        mascotaRepository
                .findByIdMascotaAndIdCliente(idMascota, idCliente)
                .orElseThrow(() -> new AccessDeniedException(
                "No tiene acceso a esta mascota."));

        save(cita, idMascota, idVeterinario);
    }

    @Transactional
    public void cancelarCitaCliente(Long idCita, Long idCliente) {

        citaRepository
                .findByIdCitaAndMascota_IdCliente(idCita, idCliente)
                .orElseThrow(() -> new AccessDeniedException(
                "No tiene acceso a esta cita."));

        cancelar(idCita);
    }
}
