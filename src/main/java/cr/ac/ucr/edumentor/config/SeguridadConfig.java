package cr.ac.ucr.edumentor.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import cr.ac.ucr.edumentor.security.JwtFiltro;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;
import java.net.URI;

@Configuration
public class SeguridadConfig {

    private final JwtFiltro jwtFiltro;
    private final ObjectMapper objectMapper;

    public SeguridadConfig(JwtFiltro jwtFiltro, ObjectMapper objectMapper) {
        this.jwtFiltro = jwtFiltro;
        this.objectMapper = objectMapper;
    }

    @Bean
    public SecurityFilterChain filtroSeguridad(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // La consola de H2 se muestra dentro de un iframe
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**", "/h2-console/**", "/error").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/usuarios/yo", "/api/usuarios/tutores").authenticated()
                        .requestMatchers("/api/usuarios/**").hasRole("COORDINADOR")
                        .requestMatchers(HttpMethod.GET, "/api/sesiones").hasRole("COORDINADOR")
                        .requestMatchers(HttpMethod.GET, "/api/materias/**").authenticated()
                        .requestMatchers("/api/materias/**").hasRole("COORDINADOR")
                        .anyRequest().authenticated())
                // Sin token o con token vencido es 401; 403 queda para cuando el rol no alcanza.
                // Estos errores pasan antes de llegar al controlador, por eso ManejadorErrores no los ve
                // y aquí se escriben con el mismo formato RFC 7807
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((peticion, respuesta, ex) -> escribirProblema(peticion, respuesta,
                                HttpStatus.UNAUTHORIZED, "No autenticado", "Falta el token o no es válido."))
                        .accessDeniedHandler((peticion, respuesta, ex) -> escribirProblema(peticion, respuesta,
                                HttpStatus.FORBIDDEN, "Sin permiso", "Su rol no tiene permiso para esta acción.")))
                .addFilterBefore(jwtFiltro, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private void escribirProblema(HttpServletRequest peticion, HttpServletResponse respuesta,
                                  HttpStatus estado, String titulo, String detalle) throws IOException {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, detalle);
        problema.setTitle(titulo);
        problema.setInstance(URI.create(peticion.getRequestURI()));
        respuesta.setStatus(estado.value());
        respuesta.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        respuesta.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(respuesta.getOutputStream(), problema);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
