package com.veterinaria.repository;

import com.veterinaria.domain.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    List<Usuario> findByRol(String rol);

    Optional<Usuario> findByIdUsuarioAndRol(Long idUsuario, String rol);

    Optional<Usuario> findByCorreo(String correo);
}