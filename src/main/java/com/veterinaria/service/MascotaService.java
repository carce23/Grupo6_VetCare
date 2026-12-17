package com.veterinaria.service;

import com.veterinaria.domain.Mascota;
import com.veterinaria.domain.Usuario;
import com.veterinaria.repository.MascotaRepository;
import com.veterinaria.repository.UsuarioRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MascotaService {

    @Autowired
    private MascotaRepository mascotaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public List<Mascota> listarMascotas() {
        return mascotaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Mascota> listarMascotasPorCliente(Long idCliente) {

        return mascotaRepository
                .findByIdClienteOrderByNombreAsc(idCliente);
    }

    @Transactional(readOnly = true)
    public Mascota buscarMascotaCliente(
            Long idMascota, Long idCliente) {

        return mascotaRepository
                .findByIdMascotaAndIdCliente(idMascota, idCliente)
                .orElseThrow(() -> new AccessDeniedException(
                "No tiene acceso a esta mascota."));
    }

    public Map<Long, String> obtenerNombresClientes() {
        Map<Long, String> nombresClientes = new HashMap<>();

        List<Usuario> clientes
                = usuarioRepository.findByRol("CLIENTE");

        for (Usuario cliente : clientes) {
            nombresClientes.put(
                    cliente.getIdUsuario(),
                    cliente.getNombre());
        }

        return nombresClientes;
    }

    public Mascota buscarMascota(Long id) {
       return mascotaRepository.findById(id).orElse(null);
    }

    public void guardarMascota(Mascota mascota) {
        mascotaRepository.save(mascota);
    }

    public void eliminarMascota(Long id) {
        mascotaRepository.deleteById(id);
    }
}
