package com.navigationasistance.controler;

import com.navigationasistance.modelo.DeporteActividadTipo;
import com.navigationasistance.modelo.Entrenamiento;
import com.navigationasistance.modelo.EntrenamientoDetalle;
import com.navigationasistance.modelo.EntrenamientoEvento;
import com.navigationasistance.modelo.EntrenamientoMuestra;
import com.navigationasistance.modelo.EntrenamientoVuelta;
import com.navigationasistance.service.DeporteService;
import com.navigationasistance.service.EntrenamientoService;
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
import java.util.UUID;

@RestController
@RequestMapping(path = "/deporte/entrenamiento", produces = MediaType.APPLICATION_JSON_VALUE)
public class EntrenamientoControler {

    private static final int MAX_POR_LOTE = 1000;

    // Valores de los CHECK del script deporte (01_deporte_estructura.sql)
    private static final Set<String> ESTADOS = Set.of("EN_CURSO", "FINALIZADO", "DESCARTADO");
    private static final Set<String> TIPOS_VUELTA = Set.of("MANUAL", "AUTO");
    private static final Set<String> TIPOS_EVENTO = Set.of(
            "PAUSA", "REANUDACION", "AUTOPAUSA",
            "SOS_ACTIVADO", "SOS_CANCELADO",
            "GPS_PERDIDO", "GPS_RECUPERADO",
            "BATERIA_BAJA");

    @Autowired
    EntrenamientoService service;

    @Autowired
    DeporteService deporteService;

    // ---------------------------------------------------------------- Escritura (reloj)

    @PostMapping("/guardar")
    public ResponseEntity<?> guardar(@RequestBody Entrenamiento e) {
        try {
            if (e == null || e.getRecorridoId() == null || e.getUsuarioId() == null
                    || e.getActividadTipoId() == null || e.getInicio() == null) {
                return error(HttpStatus.BAD_REQUEST, "Campos obligatorios: recorridoId, usuarioId, actividadTipoId, inicio");
            }
            if (e.getEstado() == null) {
                e.setEstado("FINALIZADO");
            } else if (!ESTADOS.contains(e.getEstado())) {
                return error(HttpStatus.BAD_REQUEST, "estado invalido: " + e.getEstado() + ". Valores: " + ESTADOS);
            }

            DeporteActividadTipo tipo = deporteService.obtenerActividadTipo(e.getActividadTipoId());
            if (tipo == null) {
                return error(HttpStatus.BAD_REQUEST, "actividadTipoId no existe: " + e.getActividadTipoId());
            }
            if (e.getAgua() != null && e.getTierra() != null) {
                return error(HttpStatus.BAD_REQUEST, "No se puede enviar agua y tierra a la vez");
            }
            if (e.getAgua() != null && !"AGUA".equals(tipo.getMedio())) {
                return error(HttpStatus.BAD_REQUEST, "agua solo se admite para actividades con medio AGUA (la actividad " + tipo.getCodigo() + " es " + tipo.getMedio() + ")");
            }
            if (e.getTierra() != null && !"TIERRA".equals(tipo.getMedio())) {
                return error(HttpStatus.BAD_REQUEST, "tierra solo se admite para actividades con medio TIERRA (la actividad " + tipo.getCodigo() + " es " + tipo.getMedio() + ")");
            }

            service.guardar(e, tipo.getMedio());
            return ResponseEntity.ok(service.obtener(e.getRecorridoId()));

        } catch (DataIntegrityViolationException ex) {
            return error(HttpStatus.BAD_REQUEST, "Datos invalidos: " + ex.getMostSpecificCause().getMessage());
        } catch (Exception ex) {
            ex.printStackTrace();
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error en el servidor: " + ex.getMessage());
        }
    }

    @PostMapping("/{recorridoId}/muestras")
    public ResponseEntity<?> guardarMuestras(@PathVariable UUID recorridoId,
                                             @RequestBody List<EntrenamientoMuestra> muestras) {
        try {
            if (muestras == null) {
                return error(HttpStatus.BAD_REQUEST, "Se espera un array de muestras");
            }
            if (muestras.size() > MAX_POR_LOTE) {
                return error(HttpStatus.BAD_REQUEST, "Maximo " + MAX_POR_LOTE + " muestras por lote (llegaron " + muestras.size() + ")");
            }
            for (int i = 0; i < muestras.size(); i++) {
                if (muestras.get(i) == null || muestras.get(i).getTs() == null) {
                    return error(HttpStatus.BAD_REQUEST, "Muestra " + i + ": ts es obligatorio");
                }
            }
            if (!service.existe(recorridoId)) {
                return error(HttpStatus.NOT_FOUND, "No existe el entrenamiento " + recorridoId);
            }

            int insertadas = muestras.isEmpty() ? 0 : service.guardarMuestras(recorridoId, muestras);
            return ResponseEntity.ok(Map.of("recibidas", muestras.size(), "insertadas", insertadas));

        } catch (DataIntegrityViolationException ex) {
            return error(HttpStatus.BAD_REQUEST, "Datos invalidos: " + ex.getMostSpecificCause().getMessage());
        } catch (Exception ex) {
            ex.printStackTrace();
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error en el servidor: " + ex.getMessage());
        }
    }

    @PostMapping("/{recorridoId}/vueltas")
    public ResponseEntity<?> guardarVueltas(@PathVariable UUID recorridoId,
                                            @RequestBody List<EntrenamientoVuelta> vueltas) {
        try {
            if (vueltas == null) {
                return error(HttpStatus.BAD_REQUEST, "Se espera un array de vueltas");
            }
            if (vueltas.size() > MAX_POR_LOTE) {
                return error(HttpStatus.BAD_REQUEST, "Maximo " + MAX_POR_LOTE + " vueltas por lote (llegaron " + vueltas.size() + ")");
            }
            for (int i = 0; i < vueltas.size(); i++) {
                EntrenamientoVuelta v = vueltas.get(i);
                if (v == null || v.getNumero() == null || v.getInicio() == null || v.getFin() == null) {
                    return error(HttpStatus.BAD_REQUEST, "Vuelta " + i + ": numero, inicio y fin son obligatorios");
                }
                if (v.getTipo() == null) {
                    v.setTipo("AUTO");
                } else if (!TIPOS_VUELTA.contains(v.getTipo())) {
                    return error(HttpStatus.BAD_REQUEST, "Vuelta " + i + ": tipo invalido: " + v.getTipo() + ". Valores: " + TIPOS_VUELTA);
                }
            }
            if (!service.existe(recorridoId)) {
                return error(HttpStatus.NOT_FOUND, "No existe el entrenamiento " + recorridoId);
            }

            int guardadas = vueltas.isEmpty() ? 0 : service.guardarVueltas(recorridoId, vueltas);
            return ResponseEntity.ok(Map.of("recibidas", vueltas.size(), "guardadas", guardadas));

        } catch (DataIntegrityViolationException ex) {
            return error(HttpStatus.BAD_REQUEST, "Datos invalidos: " + ex.getMostSpecificCause().getMessage());
        } catch (Exception ex) {
            ex.printStackTrace();
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error en el servidor: " + ex.getMessage());
        }
    }

    @PostMapping("/{recorridoId}/eventos")
    public ResponseEntity<?> guardarEventos(@PathVariable UUID recorridoId,
                                            @RequestBody List<EntrenamientoEvento> eventos) {
        try {
            if (eventos == null) {
                return error(HttpStatus.BAD_REQUEST, "Se espera un array de eventos");
            }
            if (eventos.size() > MAX_POR_LOTE) {
                return error(HttpStatus.BAD_REQUEST, "Maximo " + MAX_POR_LOTE + " eventos por lote (llegaron " + eventos.size() + ")");
            }
            for (int i = 0; i < eventos.size(); i++) {
                EntrenamientoEvento ev = eventos.get(i);
                if (ev == null || ev.getTs() == null || ev.getTipo() == null) {
                    return error(HttpStatus.BAD_REQUEST, "Evento " + i + ": ts y tipo son obligatorios");
                }
                if (!TIPOS_EVENTO.contains(ev.getTipo())) {
                    return error(HttpStatus.BAD_REQUEST, "Evento " + i + ": tipo invalido: " + ev.getTipo() + ". Valores: " + TIPOS_EVENTO);
                }
            }
            if (!service.existe(recorridoId)) {
                return error(HttpStatus.NOT_FOUND, "No existe el entrenamiento " + recorridoId);
            }

            int insertados = eventos.isEmpty() ? 0 : service.guardarEventos(recorridoId, eventos);
            return ResponseEntity.ok(Map.of("recibidos", eventos.size(), "insertados", insertados));

        } catch (DataIntegrityViolationException ex) {
            return error(HttpStatus.BAD_REQUEST, "Datos invalidos: " + ex.getMostSpecificCause().getMessage());
        } catch (Exception ex) {
            ex.printStackTrace();
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error en el servidor: " + ex.getMessage());
        }
    }

    @PostMapping("/eliminar/{recorridoId}")
    public ResponseEntity<?> eliminar(@PathVariable UUID recorridoId) {
        try {
            int r = service.eliminar(recorridoId);
            if (r == 0) {
                return error(HttpStatus.NOT_FOUND, "No existe el entrenamiento " + recorridoId);
            }
            return ResponseEntity.ok(Map.of("eliminado", true, "recorridoId", recorridoId.toString()));
        } catch (Exception ex) {
            ex.printStackTrace();
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error en el servidor: " + ex.getMessage());
        }
    }

    // ---------------------------------------------------------------- Lectura (app de visualizacion)

    @GetMapping("/listar/{usuarioId}")
    public ResponseEntity<?> listar(
            @PathVariable String usuarioId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) Integer actividadTipoId) {
        try {
            if (desde != null && hasta != null && desde.isAfter(hasta)) {
                return error(HttpStatus.BAD_REQUEST, "desde no puede ser posterior a hasta");
            }
            List<Entrenamiento> lista = service.listar(usuarioId, desde, hasta, actividadTipoId);
            return ResponseEntity.ok(lista);
        } catch (Exception ex) {
            ex.printStackTrace();
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error en el servidor: " + ex.getMessage());
        }
    }

    @GetMapping("/{recorridoId}")
    public ResponseEntity<?> obtener(@PathVariable UUID recorridoId) {
        try {
            Entrenamiento e = service.obtener(recorridoId);
            if (e == null) {
                return error(HttpStatus.NOT_FOUND, "No existe el entrenamiento " + recorridoId);
            }
            EntrenamientoDetalle d = new EntrenamientoDetalle();
            d.setEntrenamiento(e);
            d.setVueltas(service.listarVueltas(recorridoId));
            d.setEventos(service.listarEventos(recorridoId));
            return ResponseEntity.ok(d);
        } catch (Exception ex) {
            ex.printStackTrace();
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error en el servidor: " + ex.getMessage());
        }
    }

    @GetMapping("/{recorridoId}/muestras")
    public ResponseEntity<?> listarMuestras(@PathVariable UUID recorridoId) {
        try {
            if (!service.existe(recorridoId)) {
                return error(HttpStatus.NOT_FOUND, "No existe el entrenamiento " + recorridoId);
            }
            return ResponseEntity.ok(service.listarMuestras(recorridoId));
        } catch (Exception ex) {
            ex.printStackTrace();
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error en el servidor: " + ex.getMessage());
        }
    }

    @GetMapping("/{recorridoId}/completo")
    public ResponseEntity<?> obtenerCompleto(@PathVariable UUID recorridoId) {
        try {
            Entrenamiento e = service.obtener(recorridoId);
            if (e == null) {
                return error(HttpStatus.NOT_FOUND, "No existe el entrenamiento " + recorridoId);
            }
            EntrenamientoDetalle d = new EntrenamientoDetalle();
            d.setEntrenamiento(e);
            d.setVueltas(service.listarVueltas(recorridoId));
            d.setEventos(service.listarEventos(recorridoId));
            d.setMuestras(service.listarMuestras(recorridoId));
            d.setPuntos(service.listarPuntos(recorridoId));
            return ResponseEntity.ok(d);
        } catch (Exception ex) {
            ex.printStackTrace();
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error en el servidor: " + ex.getMessage());
        }
    }

    private ResponseEntity<Map<String, String>> error(HttpStatus status, String mensaje) {
        return ResponseEntity.status(status).body(Map.of("error", mensaje));
    }
}
