package com.veterinaria.repository;

import com.veterinaria.domain.Mascota;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MascotaRepository extends JpaRepository<Mascota, Long> {

    List<Mascota> findByIdClienteOrderByNombreAsc(Long idCliente);
}
