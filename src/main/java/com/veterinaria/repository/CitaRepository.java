package com.veterinaria.repository;

import com.veterinaria.domain.Cita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {

    public List<Cita> findAllByOrderByFechaAscHoraAsc();

    public List<Cita> findByVeterinario_IdUsuarioOrderByFechaAscHoraAsc(
            Long idVeterinario);

    public List<Cita> findByEstadoOrderByFechaAscHoraAsc(
            String estado);

    public boolean existsByVeterinario_IdUsuarioAndFechaAndHoraAndEstado(
            Long idUsuario, LocalDate fecha,
            LocalTime hora, String estado);

    public boolean existsByMascota_IdMascotaAndFechaAndHoraAndEstado(
            Long idMascota, LocalDate fecha,
            LocalTime hora, String estado);

    public List<Cita> findByMascota_IdClienteOrderByFechaAscHoraAsc(
            Long idCliente);

    public Optional<Cita> findByIdCitaAndMascota_IdCliente(
            Long idCita, Long idCliente);
}
