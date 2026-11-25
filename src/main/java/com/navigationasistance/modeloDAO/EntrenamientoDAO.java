package com.navigationasistance.modeloDAO;

import com.navigationasistance.interfaces.EntrenamientoInterface;
import com.navigationasistance.mapper.EntrenamientoAguaRowMapper;
import com.navigationasistance.mapper.EntrenamientoEventoRowMapper;
import com.navigationasistance.mapper.EntrenamientoMuestraRowMapper;
import com.navigationasistance.mapper.EntrenamientoPuntoRowMapper;
import com.navigationasistance.mapper.EntrenamientoRowMapper;
import com.navigationasistance.mapper.EntrenamientoTierraRowMapper;
import com.navigationasistance.mapper.EntrenamientoVueltaRowMapper;
import com.navigationasistance.modelo.Entrenamiento;
import com.navigationasistance.modelo.EntrenamientoAgua;
import com.navigationasistance.modelo.EntrenamientoEvento;
import com.navigationasistance.modelo.EntrenamientoMuestra;
import com.navigationasistance.modelo.EntrenamientoPunto;
import com.navigationasistance.modelo.EntrenamientoTierra;
import com.navigationasistance.modelo.EntrenamientoVuelta;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// Escribe SOLO en el esquema "deporte".
// De "public" solo LEE nadadorhistoricorutas (listarPuntos).
@Repository
public class EntrenamientoDAO implements EntrenamientoInterface {

    @Autowired
    JdbcTemplate template;

    private static final String SELECT_ENTRENAMIENTO =
            "SELECT e.*, a.codigo AS actividad_codigo, a.nombre AS actividad_nombre, a.medio AS actividad_medio " +
            "FROM deporte.entrenamiento e " +
            "JOIN deporte.actividad_tipo a ON a.id = e.actividad_tipo_id ";

    @Override
    public int guardar(Entrenamiento e, String medio) {
        String sql = "INSERT INTO deporte.entrenamiento " +
                "(recorrido_id, usuario_id, actividad_tipo_id, estado, inicio, fin, " +
                "duracion_total_s, duracion_activa_s, distancia_m, velocidad_promedio_mps, velocidad_max_mps, " +
                "calorias_kcal, fc_promedio_bpm, fc_min_bpm, fc_max_bpm, " +
                "zona1_s, zona2_s, zona3_s, zona4_s, zona5_s, " +
                "esfuerzo_percibido, notas, dispositivo, app_version) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (recorrido_id) DO UPDATE SET " +
                "usuario_id = EXCLUDED.usuario_id, " +
                "actividad_tipo_id = EXCLUDED.actividad_tipo_id, " +
                "estado = EXCLUDED.estado, " +
                "inicio = EXCLUDED.inicio, " +
                "fin = EXCLUDED.fin, " +
                "duracion_total_s = EXCLUDED.duracion_total_s, " +
                "duracion_activa_s = EXCLUDED.duracion_activa_s, " +
                "distancia_m = EXCLUDED.distancia_m, " +
                "velocidad_promedio_mps = EXCLUDED.velocidad_promedio_mps, " +
                "velocidad_max_mps = EXCLUDED.velocidad_max_mps, " +
                "calorias_kcal = EXCLUDED.calorias_kcal, " +
                "fc_promedio_bpm = EXCLUDED.fc_promedio_bpm, " +
                "fc_min_bpm = EXCLUDED.fc_min_bpm, " +
                "fc_max_bpm = EXCLUDED.fc_max_bpm, " +
                "zona1_s = EXCLUDED.zona1_s, " +
                "zona2_s = EXCLUDED.zona2_s, " +
                "zona3_s = EXCLUDED.zona3_s, " +
                "zona4_s = EXCLUDED.zona4_s, " +
                "zona5_s = EXCLUDED.zona5_s, " +
                "esfuerzo_percibido = EXCLUDED.esfuerzo_percibido, " +
                "notas = EXCLUDED.notas, " +
                "dispositivo = EXCLUDED.dispositivo, " +
                "app_version = EXCLUDED.app_version, " +
                "actualizado = (now() AT TIME ZONE 'America/Montevideo')";

        int rows = template.update(sql,
                e.getRecorridoId(),
                e.getUsuarioId(),
                e.getActividadTipoId(),
                e.getEstado(),
                e.getInicio(),
                e.getFin(),
                e.getDuracionTotalS(),
                e.getDuracionActivaS(),
                e.getDistanciaM(),
                e.getVelocidadPromedioMps(),
                e.getVelocidadMaxMps(),
                e.getCaloriasKcal(),
                e.getFcPromedioBpm(),
                e.getFcMinBpm(),
                e.getFcMaxBpm(),
                e.getZona1S(),
                e.getZona2S(),
                e.getZona3S(),
                e.getZona4S(),
                e.getZona5S(),
                e.getEsfuerzoPercibido(),
                e.getNotas(),
                e.getDispositivo(),
                e.getAppVersion());

        // Detalle segun el medio. Si el entrenamiento cambio de medio, se borra el detalle del otro
        // medio (solo en el esquema deporte). Si no viene detalle, el existente no se toca.
        if ("AGUA".equals(medio)) {
            template.update("DELETE FROM deporte.entrenamiento_tierra WHERE recorrido_id = ?", e.getRecorridoId());
            if (e.getAgua() != null) {
                guardarAgua(e.getRecorridoId(), e.getAgua());
            }
        } else if ("TIERRA".equals(medio)) {
            template.update("DELETE FROM deporte.entrenamiento_agua WHERE recorrido_id = ?", e.getRecorridoId());
            if (e.getTierra() != null) {
                guardarTierra(e.getRecorridoId(), e.getTierra());
            }
        }

        return rows;
    }

    private int guardarAgua(UUID recorridoId, EntrenamientoAgua a) {
        String sql = "INSERT INTO deporte.entrenamiento_agua " +
                "(recorrido_id, brazadas_total, brazadas_min_promedio, brazadas_min_max, " +
                "ritmo_100m_promedio_s, ritmo_100m_mejor_s, temperatura_agua_c, neoprene, " +
                "estado_mar, viento_kmh, viento_direccion, corriente) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (recorrido_id) DO UPDATE SET " +
                "brazadas_total = EXCLUDED.brazadas_total, " +
                "brazadas_min_promedio = EXCLUDED.brazadas_min_promedio, " +
                "brazadas_min_max = EXCLUDED.brazadas_min_max, " +
                "ritmo_100m_promedio_s = EXCLUDED.ritmo_100m_promedio_s, " +
                "ritmo_100m_mejor_s = EXCLUDED.ritmo_100m_mejor_s, " +
                "temperatura_agua_c = EXCLUDED.temperatura_agua_c, " +
                "neoprene = EXCLUDED.neoprene, " +
                "estado_mar = EXCLUDED.estado_mar, " +
                "viento_kmh = EXCLUDED.viento_kmh, " +
                "viento_direccion = EXCLUDED.viento_direccion, " +
                "corriente = EXCLUDED.corriente";

        return template.update(sql,
                recorridoId,
                a.getBrazadasTotal(),
                a.getBrazadasMinPromedio(),
                a.getBrazadasMinMax(),
                a.getRitmo100mPromedioS(),
                a.getRitmo100mMejorS(),
                a.getTemperaturaAguaC(),
                a.getNeoprene(),
                a.getEstadoMar(),
                a.getVientoKmh(),
                a.getVientoDireccion(),
                a.getCorriente());
    }

    private int guardarTierra(UUID recorridoId, EntrenamientoTierra t) {
        String sql = "INSERT INTO deporte.entrenamiento_tierra " +
                "(recorrido_id, pasos_total, cadencia_promedio_spm, cadencia_max_spm, " +
                "desnivel_positivo_m, desnivel_negativo_m, altitud_min_m, altitud_max_m, pisos, superficie) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (recorrido_id) DO UPDATE SET " +
                "pasos_total = EXCLUDED.pasos_total, " +
                "cadencia_promedio_spm = EXCLUDED.cadencia_promedio_spm, " +
                "cadencia_max_spm = EXCLUDED.cadencia_max_spm, " +
                "desnivel_positivo_m = EXCLUDED.desnivel_positivo_m, " +
                "desnivel_negativo_m = EXCLUDED.desnivel_negativo_m, " +
                "altitud_min_m = EXCLUDED.altitud_min_m, " +
                "altitud_max_m = EXCLUDED.altitud_max_m, " +
                "pisos = EXCLUDED.pisos, " +
                "superficie = EXCLUDED.superficie";

        return template.update(sql,
                recorridoId,
                t.getPasosTotal(),
                t.getCadenciaPromedioSpm(),
                t.getCadenciaMaxSpm(),
                t.getDesnivelPositivoM(),
                t.getDesnivelNegativoM(),
                t.getAltitudMinM(),
                t.getAltitudMaxM(),
                t.getPisos(),
                t.getSuperficie());
    }

    @Override
    public boolean existe(UUID recorridoId) {
        String sql = "SELECT COUNT(*) FROM deporte.entrenamiento WHERE recorrido_id = ?";
        Integer n = template.queryForObject(sql, Integer.class, recorridoId);
        return n != null && n > 0;
    }

    @Override
    public Entrenamiento obtener(UUID recorridoId) {
        List<Entrenamiento> lista = template.query(SELECT_ENTRENAMIENTO + "WHERE e.recorrido_id = ?",
                new Object[]{recorridoId}, new EntrenamientoRowMapper());
        if (lista.isEmpty()) {
            return null;
        }
        Entrenamiento e = lista.get(0);

        List<EntrenamientoAgua> agua = template.query(
                "SELECT * FROM deporte.entrenamiento_agua WHERE recorrido_id = ?",
                new Object[]{recorridoId}, new EntrenamientoAguaRowMapper());
        e.setAgua(agua.isEmpty() ? null : agua.get(0));

        List<EntrenamientoTierra> tierra = template.query(
                "SELECT * FROM deporte.entrenamiento_tierra WHERE recorrido_id = ?",
                new Object[]{recorridoId}, new EntrenamientoTierraRowMapper());
        e.setTierra(tierra.isEmpty() ? null : tierra.get(0));

        return e;
    }

    @Override
    public List<Entrenamiento> listar(String usuarioId, LocalDate desde, LocalDate hasta, Integer actividadTipoId) {
        StringBuilder sql = new StringBuilder(SELECT_ENTRENAMIENTO + "WHERE e.usuario_id = ? ");
        List<Object> params = new ArrayList<>();
        params.add(usuarioId);
        if (desde != null) {
            sql.append("AND e.inicio >= ? ");
            params.add(desde.atStartOfDay());
        }
        if (hasta != null) {
            sql.append("AND e.inicio < ? ");
            params.add(hasta.plusDays(1).atStartOfDay());
        }
        if (actividadTipoId != null) {
            sql.append("AND e.actividad_tipo_id = ? ");
            params.add(actividadTipoId);
        }
        sql.append("ORDER BY e.inicio DESC");

        return template.query(sql.toString(), params.toArray(), new EntrenamientoRowMapper());
    }

    @Override
    public int eliminar(UUID recorridoId) {
        // ON DELETE CASCADE borra agua, tierra, muestras, vueltas y eventos (todo en "deporte").
        // public.nadadorhistoricorutas NO se toca.
        String sql = "DELETE FROM deporte.entrenamiento WHERE recorrido_id = ?";
        return template.update(sql, recorridoId);
    }

    @Override
    public int guardarMuestras(UUID recorridoId, List<EntrenamientoMuestra> muestras) {
        String sql = "INSERT INTO deporte.entrenamiento_muestra " +
                "(recorrido_id, ts, fc_bpm, cadencia, pasos_acum, brazadas_acum, altitud_m) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (recorrido_id, ts) DO NOTHING";

        List<Object[]> lote = new ArrayList<>();
        for (EntrenamientoMuestra m : muestras) {
            lote.add(new Object[]{recorridoId, m.getTs(), m.getFcBpm(), m.getCadencia(),
                    m.getPasosAcum(), m.getBrazadasAcum(), m.getAltitudM()});
        }
        return contarInsertadas(template.batchUpdate(sql, lote));
    }

    @Override
    public int guardarVueltas(UUID recorridoId, List<EntrenamientoVuelta> vueltas) {
        String sql = "INSERT INTO deporte.entrenamiento_vuelta " +
                "(recorrido_id, numero, tipo, inicio, fin, duracion_s, distancia_m, velocidad_promedio_mps, " +
                "fc_promedio_bpm, fc_max_bpm, brazadas, pasos) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (recorrido_id, numero) DO UPDATE SET " +
                "tipo = EXCLUDED.tipo, " +
                "inicio = EXCLUDED.inicio, " +
                "fin = EXCLUDED.fin, " +
                "duracion_s = EXCLUDED.duracion_s, " +
                "distancia_m = EXCLUDED.distancia_m, " +
                "velocidad_promedio_mps = EXCLUDED.velocidad_promedio_mps, " +
                "fc_promedio_bpm = EXCLUDED.fc_promedio_bpm, " +
                "fc_max_bpm = EXCLUDED.fc_max_bpm, " +
                "brazadas = EXCLUDED.brazadas, " +
                "pasos = EXCLUDED.pasos";

        List<Object[]> lote = new ArrayList<>();
        for (EntrenamientoVuelta v : vueltas) {
            lote.add(new Object[]{recorridoId, v.getNumero(), v.getTipo(), v.getInicio(), v.getFin(),
                    v.getDuracionS(), v.getDistanciaM(), v.getVelocidadPromedioMps(),
                    v.getFcPromedioBpm(), v.getFcMaxBpm(), v.getBrazadas(), v.getPasos()});
        }
        return contarInsertadas(template.batchUpdate(sql, lote));
    }

    @Override
    public int guardarEventos(UUID recorridoId, List<EntrenamientoEvento> eventos) {
        String sql = "INSERT INTO deporte.entrenamiento_evento (recorrido_id, ts, tipo, detalle) " +
                "VALUES (?, ?, ?, ?) " +
                "ON CONFLICT (recorrido_id, ts, tipo) DO NOTHING";

        List<Object[]> lote = new ArrayList<>();
        for (EntrenamientoEvento ev : eventos) {
            lote.add(new Object[]{recorridoId, ev.getTs(), ev.getTipo(), ev.getDetalle()});
        }
        return contarInsertadas(template.batchUpdate(sql, lote));
    }

    private int contarInsertadas(int[] resultados) {
        int total = 0;
        for (int r : resultados) {
            if (r > 0) {
                total += r;
            }
        }
        return total;
    }

    @Override
    public List<EntrenamientoMuestra> listarMuestras(UUID recorridoId) {
        String sql = "SELECT * FROM deporte.entrenamiento_muestra WHERE recorrido_id = ? ORDER BY ts";
        return template.query(sql, new Object[]{recorridoId}, new EntrenamientoMuestraRowMapper());
    }

    @Override
    public List<EntrenamientoVuelta> listarVueltas(UUID recorridoId) {
        String sql = "SELECT * FROM deporte.entrenamiento_vuelta WHERE recorrido_id = ? ORDER BY numero";
        return template.query(sql, new Object[]{recorridoId}, new EntrenamientoVueltaRowMapper());
    }

    @Override
    public List<EntrenamientoEvento> listarEventos(UUID recorridoId) {
        String sql = "SELECT * FROM deporte.entrenamiento_evento WHERE recorrido_id = ? ORDER BY ts, tipo";
        return template.query(sql, new Object[]{recorridoId}, new EntrenamientoEventoRowMapper());
    }

    @Override
    public List<EntrenamientoPunto> listarPuntos(UUID recorridoId) {
        // Solo lectura de public.nadadorhistoricorutas (mismo recorrido_id).
        String sql = "SELECT secuencia, nadadorhora, nadadorlat, nadadorlng, bateria, rssi " +
                "FROM public.nadadorhistoricorutas WHERE recorrido_id = ? ORDER BY secuencia";
        return template.query(sql, new Object[]{recorridoId}, new EntrenamientoPuntoRowMapper());
    }
}
