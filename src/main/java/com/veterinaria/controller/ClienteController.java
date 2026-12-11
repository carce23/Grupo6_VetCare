package com.veterinaria.controller;

import com.veterinaria.domain.Usuario;
import com.veterinaria.repository.UsuarioRepository;
import com.veterinaria.service.MascotaService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/cliente")
public class ClienteController {

    private final UsuarioRepository usuarioRepository;
    private final MascotaService mascotaService;

    @GetMapping("/mascotas")
    public String misMascotas(Authentication authentication, Model model) {

        Usuario cliente = usuarioRepository
                .findByCorreo(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el usuario."));

        model.addAttribute("mascotas",
                mascotaService.listarMascotasPorCliente(
                        cliente.getIdUsuario()));

        return "cliente/mascotas";
    }
}
