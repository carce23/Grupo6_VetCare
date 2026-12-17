package com.veterinaria.service;

import com.veterinaria.domain.Cita;
import com.veterinaria.domain.HistorialMedico;
import com.veterinaria.domain.Mascota;
import com.veterinaria.domain.Usuario;
import com.veterinaria.repository.CitaRepository;
import com.veterinaria.repository.HistorialMedicoRepository;
import com.veterinaria.repository.MascotaRepository;
import com.veterinaria.repository.UsuarioRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HistorialMedicoService {

    private final HistorialMedicoRepository historialMedicoRepository;
    private final MascotaRepository mascotaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CitaRepository citaRepository;

    public HistorialMedicoService(
            HistorialMedicoRepository historialMedicoRepository,
            MascotaRepository mascotaRepository,
            UsuarioRepository usuarioRepository,
            CitaRepository citaRepository) {

        this.historialMedicoRepository = historialMedicoRepository;
        this.mascotaRepository = mascotaRepository;
        this.usuarioRepository = usuarioRepository;
        this.citaRepository = citaRepository;
    }

    @Transactional(readOnly = true)
    public List<HistorialMedico> getHistoriales() {

        return historialMedicoRepository
                .findAllByOrderByFechaDesc();
    }

    @Transactional(readOnly = true)
    public List<HistorialMedico> getHistorialesPorVeterinario(
            Long idVeterinario) {

        return historialMedicoRepository
                .findByVeterinario_IdUsuarioOrderByFechaDesc(
                        idVeterinario);
    }

    @Transactional(readOnly = true)
    public Optional<HistorialMedico> getHistorial(
            Long idHistorial) {

        return historialMedicoRepository.findById(idHistorial);
    }

    @Transactional(readOnly = true)
    public List<HistorialMedico> getHistorialesPorMascota(
            Long idMascota) {

        return historialMedicoRepository
                .findByMascota_IdMascotaOrderByFechaDesc(
                        idMascota);
    }

    @Transactional(readOnly = true)
    public List<HistorialMedico> getHistorialesPorCliente(
            Long idCliente) {

        return historialMedicoRepository
                .findByMascota_IdClienteOrderByFechaDesc(
                        idCliente);
    }

    @Transactional(readOnly = true)
    public List<HistorialMedico> getHistorialesPorMascotaCliente(
            Long idCliente, Long idMascota) {

        return historialMedicoRepository
                .findByMascota_IdClienteAndMascota_IdMascotaOrderByFechaDesc(
                        idCliente, idMascota);
    }

    @Transactional
    public void save(HistorialMedico historialMedico,
            Long idMascota, Long idVeterinario, Long idCita) {

        Cita cita = null;

        if (historialMedico.getDiagnostico() == null
                || historialMedico.getDiagnostico().isBlank()
                || historialMedico.getDiagnostico().length() > 255
                || historialMedico.getTratamiento() == null
                || historialMedico.getTratamiento().isBlank()
                || historialMedico.getTratamiento().length() > 255
                || (historialMedico.getObservaciones() != null
                && historialMedico.getObservaciones().length() > 255)) {

            throw new IllegalArgumentException(
                    "historial.errorDatos");
        }

        if (idCita != null) {

            cita = citaRepository.findById(idCita)
                    .orElseThrow(() -> new IllegalArgumentException(
                    "historial.errorCita"));

            if (!"PENDIENTE".equals(cita.getEstado())) {

                throw new IllegalStateException(
                        "historial.errorEstado");
            }

            LocalDateTime fechaHora = LocalDateTime.of(
                    cita.getFecha(), cita.getHora());

            if (fechaHora.isAfter(LocalDateTime.now())) {

                throw new IllegalArgumentException(
                        "historial.errorFecha");
            }

            if ((idMascota != null
                    && !idMascota.equals(
                            cita.getMascota().getIdMascota()))
                    || (idVeterinario != null
                    && !idVeterinario.equals(
                            cita.getVeterinario().getIdUsuario()))) {

                throw new IllegalArgumentException(
                        "historial.errorRelacion");
            }

            idMascota = cita.getMascota().getIdMascota();
            idVeterinario = cita.getVeterinario().getIdUsuario();
        }

        if (idMascota == null) {

            throw new IllegalArgumentException(
                    "historial.errorMascota");
        }

        if (idVeterinario == null) {

            throw new IllegalArgumentException(
                    "historial.errorVeterinario");
        }

        Mascota mascota = mascotaRepository.findById(idMascota)
                .orElseThrow(() -> new IllegalArgumentException(
                "historial.errorMascota"));

        Usuario veterinario = usuarioRepository
                .findById(idVeterinario)
                .orElseThrow(() -> new IllegalArgumentException(
                "historial.errorVeterinario"));

        if (!"VETERINARIO".equals(veterinario.getRol())
                || !veterinario.isEstado()) {

            throw new IllegalArgumentException(
                    "historial.errorVeterinario");
        }

        HistorialMedico nuevoHistorial = new HistorialMedico();

        nuevoHistorial.setFecha(LocalDate.now());
        nuevoHistorial.setMascota(mascota);
        nuevoHistorial.setVeterinario(veterinario);

        nuevoHistorial.setDiagnostico(
                historialMedico.getDiagnostico().trim());

        nuevoHistorial.setTratamiento(
                historialMedico.getTratamiento().trim());

        nuevoHistorial.setObservaciones(
                historialMedico.getObservaciones());

        historialMedicoRepository.saveAndFlush(nuevoHistorial);

        if (cita != null) {

            cita.setEstado("ATENDIDA");

            citaRepository.saveAndFlush(cita);
        }
    }
}
