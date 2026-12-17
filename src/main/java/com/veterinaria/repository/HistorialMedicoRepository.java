package com.veterinaria.repository;

import com.veterinaria.domain.HistorialMedico;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HistorialMedicoRepository
        extends JpaRepository<HistorialMedico, Long> {

    public List<HistorialMedico> findAllByOrderByFechaDesc();

    public List<HistorialMedico>
            findByVeterinario_IdUsuarioOrderByFechaDesc(
                    Long idVeterinario);

    public List<HistorialMedico>
            findByMascota_IdMascotaOrderByFechaDesc(Long idMascota);

    public List<HistorialMedico>
            findByMascota_IdClienteOrderByFechaDesc(Long idCliente);

    public List<HistorialMedico>
            findByMascota_IdClienteAndMascota_IdMascotaOrderByFechaDesc(
                    Long idCliente, Long idMascota);
}
