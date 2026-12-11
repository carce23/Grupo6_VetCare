
package com.veterinaria.config;

import com.veterinaria.service.UsuarioDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final UsuarioDetailsService usuarioDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(usuarioDetailsService);

        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authenticationProvider(authenticationProvider())
            .authorizeHttpRequests(auth -> auth
                    
            //paginas publicas
            .requestMatchers(
                "/login",
                "/registro",
                "/verificar-correo/**",
                "/webjars/**",
                "/css/**",
                "/js/**",
                "/images/**"
            ).permitAll()

            //solo clientes
            .requestMatchers("/mascota/**")
                .hasRole("CLIENTE")                    

            //solo administradores
            .requestMatchers("/usuario/**")
                .hasRole("ADMIN")
            .requestMatchers("/producto/**")
                .hasRole("ADMIN")
                    
                    
            //administradores y veterinarios
            .requestMatchers("/mascota/**")
                .hasAnyRole("ADMIN", "VETERINARIO")

            .requestMatchers("/cita/**")
                .hasAnyRole("ADMIN", "VETERINARIO")

            .requestMatchers("/historial/**")
                .hasAnyRole("ADMIN", "VETERINARIO")


            // Cualquier usuario autenticado
            .anyRequest().authenticated()
        )
        .formLogin(form -> form
            .loginPage("/login")
            .usernameParameter("correo")
            .passwordParameter("contrasena")
            .defaultSuccessUrl("/", true)
            .permitAll()
        )          
        .logout(logout -> logout
            .logoutSuccessUrl("/login?logout")
            .permitAll()
        );

        return http.build();
    }
}
