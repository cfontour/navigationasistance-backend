package com.navigationasistance.controler;

import com.navigationasistance.modelo.Compartido;
import com.navigationasistance.modelo.Entrenamiento;
import com.navigationasistance.modelo.EntrenamientoDetalle;
import com.navigationasistance.modelo.EntrenamientoEvento;
import com.navigationasistance.modelo.EntrenamientoPunto;
import com.navigationasistance.modeloDAO.CompartidoDAO;
import com.navigationasistance.service.EntrenamientoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Links públicos de solo lectura para compartir un entrenamiento o una comparación
 * (portal: compartido.html?t=token). Tabla deporte.compartido (docs/bd/02_deporte_compartido.sql).
 *
 * La vista pública devuelve solo lo necesario para mostrar: sin recorridoId, usuarioId, notas,
 * dispositivo, batería ni RSSI. Así quien recibe el link no puede usar el resto de la API
 * (que es abierta) para borrar el entrenamiento ni listar otros.
 */
@RestController
@RequestMapping(path = "/deporte/compartido", produces = MediaType.APPLICATION_JSON_VALUE)
public class CompartidoControler {

    private static final int DIAS_VIGENCIA = 30;
    private static final SecureRandom AZAR = new SecureRandom();

    @Autowired
    CompartidoDAO dao;

    @Autowired
    EntrenamientoService entrenamientos;

    /** Pedido de POST /crear. recorridoB solo para una comparación. */
    public static class PedidoCompartir {
        private UUID recorridoA;
        private UUID recorridoB;
        private String usuarioId;

        public UUID getRecorridoA() { return recorridoA; }
        public void setRecorridoA(UUID recorridoA) { this.recorridoA = recorridoA; }
        public UUID getRecorridoB() { return recorridoB; }
        public void setRecorridoB(UUID recorridoB) { this.recorridoB = recorridoB; }
        public String getUsuarioId() { return usuarioId; }
        public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }
    }

    // ---------------------------------------------------------------- Portal (con sesión)

    @PostMapping("/crear")
    public ResponseEntity<?> crear(@RequestBody PedidoCompartir p) {
        try {
            if (p == null || p.getRecorridoA() == null || p.getUsuarioId() == null || p.getUsuarioId().isBlank()) {
                return error(HttpStatus.BAD_REQUEST, "Campos obligatorios: recorridoA, usuarioId");
            }
            if (p.getRecorridoA().equals(p.getRecorridoB())) {
                return error(HttpStatus.BAD_REQUEST, "recorridoA y recorridoB tienen que ser distintos");
            }
            for (UUID id : p.getRecorridoB() == null ? List.of(p.getRecorridoA()) : List.of(p.getRecorridoA(), p.getRecorridoB())) {
                Entrenamiento e = entrenamientos.obtener(id);
                if (e == null) {
                    return error(HttpStatus.NOT_FOUND, "No existe el entrenamiento " + id);
                }
                if (!p.getUsuarioId().equals(e.getUsuarioId())) {
                    return error(HttpStatus.FORBIDDEN, "Solo se pueden compartir entrenamientos propios");
                }
            }
            String tipo = p.getRecorridoB() == null ? "ENTRENAMIENTO" : "COMPARACION";
            Compartido c = dao.crear(nuevoToken(), tipo, p.getRecorridoA(), p.getRecorridoB(), p.getUsuarioId(), DIAS_VIGENCIA);
            return ResponseEntity.ok(c);
        } catch (Exception ex) {
            ex.printStackTrace();
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error en el servidor: " + ex.getMessage());
        }
    }

    /** Links vigentes de un entrenamiento (para verlos y anularlos desde el portal). */
    @GetMapping("/recorrido/{recorridoId}")
    public ResponseEntity<?> listar(@PathVariable UUID recorridoId) {
        try {
            return ResponseEntity.ok(dao.listarVigentes(recorridoId));
        } catch (Exception ex) {
            ex.printStackTrace();
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error en el servidor: " + ex.getMessage());
        }
    }

    @PostMapping("/anular/{token}")
    public ResponseEntity<?> anular(@PathVariable String token) {
        try {
            if (dao.anular(token) == 0) {
                return error(HttpStatus.NOT_FOUND, "No existe el link o ya estaba anulado");
            }
            return ResponseEntity.ok(Map.of("anulado", true));
        } catch (Exception ex) {
            ex.printStackTrace();
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error en el servidor: " + ex.getMessage());
        }
    }

    // ---------------------------------------------------------------- Vista pública (sin sesión)

    @GetMapping("/{token}")
    public ResponseEntity<?> ver(@PathVariable String token) {
        try {
            Compartido c = dao.obtenerVigente(token);
            if (c == null) {
                return error(HttpStatus.NOT_FOUND, "El link no existe, venció o fue anulado");
            }
            List<EntrenamientoDetalle> lista = new ArrayList<>();
            for (UUID id : c.getRecorridoB() == null ? List.of(c.getRecorridoA()) : List.of(c.getRecorridoA(), c.getRecorridoB())) {
                EntrenamientoDetalle d = vistaPublica(id);
                if (d == null) {
                    return error(HttpStatus.NOT_FOUND, "El link no existe, venció o fue anulado");
                }
                lista.add(d);
            }
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("tipo", c.getTipo());
            r.put("vence", c.getVence() != null ? c.getVence().toString() : null);
            r.put("compartidoPor", dao.nombreUsuario(c.getUsuarioId()));
            r.put("entrenamientos", lista);
            return ResponseEntity.ok(r);
        } catch (Exception ex) {
            ex.printStackTrace();
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error en el servidor");
        }
    }

    /** Igual que /deporte/entrenamiento/{id}/completo, sin identificadores ni datos del equipo. */
    private EntrenamientoDetalle vistaPublica(UUID recorridoId) {
        Entrenamiento e = entrenamientos.obtener(recorridoId);
        if (e == null) {
            return null;
        }
        e.setRecorridoId(null);
        e.setUsuarioId(null);
        e.setNotas(null);
        e.setDispositivo(null);
        e.setAppVersion(null);
        e.setCreado(null);
        e.setActualizado(null);

        List<EntrenamientoPunto> puntos = entrenamientos.listarPuntos(recorridoId);
        for (EntrenamientoPunto p : puntos) {
            p.setBateria(null);
            p.setRssi(null);
        }
        List<EntrenamientoEvento> eventos = entrenamientos.listarEventos(recorridoId);
        for (EntrenamientoEvento ev : eventos) {
            ev.setDetalle(null);
        }

        EntrenamientoDetalle d = new EntrenamientoDetalle();
        d.setEntrenamiento(e);
        d.setVueltas(entrenamientos.listarVueltas(recorridoId));
        d.setEventos(eventos);
        d.setMuestras(entrenamientos.listarMuestras(recorridoId));
        d.setPuntos(puntos);
        return d;
    }

    /** 128 bits al azar en base64url (22 caracteres). */
    private static String nuevoToken() {
        byte[] b = new byte[16];
        AZAR.nextBytes(b);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }

    private ResponseEntity<Map<String, String>> error(HttpStatus status, String mensaje) {
        return ResponseEntity.status(status).body(Map.of("error", mensaje));
    }
}
