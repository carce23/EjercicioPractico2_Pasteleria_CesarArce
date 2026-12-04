package com.dulceantojo.pasteleria.config;

import com.dulceantojo.pasteleria.service.RutaService;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class ConfiguracionSeguridad {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain cadenaSeguridad(HttpSecurity http, RutaService rutaService)
            throws Exception {

        var rutas = rutaService.consultarRutas();

        http.authorizeHttpRequests(permisos -> {

            permisos.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll();

            permisos.requestMatchers("/img/**", "/css/**",
                    "/js/**", "/webjars/**", "/acceso_denegado").permitAll();

            for (var regla : rutas) {
                if (!regla.isRequiereRol()) {
                    permisos.requestMatchers(regla.getRuta()).permitAll();
                } else if (regla.getRol() != null) {
                    permisos.requestMatchers(regla.getRuta())
                            .hasRole(regla.getRol().getNombre());
                } else {
                    permisos.requestMatchers(regla.getRuta()).denyAll();
                }
            }

            permisos.anyRequest().denyAll();

        }).formLogin(login -> login
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
        ).logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
        ).exceptionHandling(errores -> errores
                .accessDeniedPage("/acceso_denegado"))
                .headers(cabeceras -> cabeceras
                .frameOptions(opciones -> opciones.sameOrigin()));

        return http.build();
    }
}
