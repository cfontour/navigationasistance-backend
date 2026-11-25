package com.navigationasistance.controler;

import com.navigationasistance.modelo.DeporteActividadTipo;
import com.navigationasistance.modelo.DeporteEstadistica;
import com.navigationasistance.modelo.DeportePerfil;
import com.navigationasistance.service.DeporteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping(path = "/deporte", produces = MediaType.APPLICATION_JSON_VALUE)
public class DeporteControler {

    // Valores del CHECK de perfil_deportivo.sexo
    private static final Set<String> SEXOS = Set.of("M", "F", "X");

    @Autowired
    DeporteService service;

    @GetMapping("/actividadtipo/listar")
    public ResponseEntity<?> listarActividadTipo() {
        try {
            List<DeporteActividadTipo> lista = service.listarActividadTipo();
            return ResponseEntity.ok(lista);
        } catch (Exception ex) {
            ex.printStackTrace();
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error en el servidor: " + ex.getMessage());
        }
    }

    @GetMapping("/perfil/{usuarioId}")
    public ResponseEntity<?> obtenerPerfil(@PathVariable String usuarioId) {
        try {
            DeportePerfil p = service.obtenerPerfil(usuarioId);
            if (p == null) {
                return error(HttpStatus.NOT_FOUND, "El usuario " + usuarioId + " no tiene perfil deportivo");
            }
            return ResponseEntity.ok(p);
        } catch (Exception ex) {
            ex.printStackTrace();
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error en el servidor: " + ex.getMessage());
        }
    }

    @PostMapping("/perfil/guardar")
    public ResponseEntity<?> guardarPerfil(@RequestBody DeportePerfil p) {
        try {
            if (p == null || p.getUsuarioId() == null) {
                return error(HttpStatus.BAD_REQUEST, "Campo obligatorio: usuarioId");
            }
            if (p.getSexo() != null && !SEXOS.contains(p.getSexo())) {
                return error(HttpStatus.BAD_REQUEST, "sexo invalido: " + p.getSexo() + ". Valores: " + SEXOS);
            }

            service.guardarPerfil(p);
            return ResponseEntity.ok(service.obtenerPerfil(p.getUsuarioId()));

        } catch (DataIntegrityViolationException ex) {
            return error(HttpStatus.BAD_REQUEST, "Datos invalidos: " + ex.getMostSpecificCause().getMessage());
        } catch (Exception ex) {
            ex.printStackTrace();
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error en el servidor: " + ex.getMessage());
        }
    }

    @GetMapping("/estadisticas/{usuarioId}")
    public ResponseEntity<?> estadisticas(
            @PathVariable String usuarioId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        try {
            if (desde != null && hasta != null && desde.isAfter(hasta)) {
                return error(HttpStatus.BAD_REQUEST, "desde no puede ser posterior a hasta");
            }
            List<DeporteEstadistica> lista = service.estadisticas(usuarioId, desde, hasta);
            return ResponseEntity.ok(lista);
        } catch (Exception ex) {
            ex.printStackTrace();
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error en el servidor: " + ex.getMessage());
        }
    }

    private ResponseEntity<Map<String, String>> error(HttpStatus status, String mensaje) {
        return ResponseEntity.status(status).body(Map.of("error", mensaje));
    }
}
