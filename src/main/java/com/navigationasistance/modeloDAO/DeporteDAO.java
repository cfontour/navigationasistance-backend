package com.navigationasistance.modeloDAO;

import com.navigationasistance.interfaces.DeporteInterface;
import com.navigationasistance.mapper.DeporteActividadTipoRowMapper;
import com.navigationasistance.mapper.DeporteEstadisticaRowMapper;
import com.navigationasistance.mapper.DeportePerfilRowMapper;
import com.navigationasistance.modelo.DeporteActividadTipo;
import com.navigationasistance.modelo.DeporteEstadistica;
import com.navigationasistance.modelo.DeportePerfil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Acceso solo al esquema "deporte" (catalogo, perfil y estadisticas).
@Repository
public class DeporteDAO implements DeporteInterface {

    @Autowired
    JdbcTemplate template;

    @Override
    public List<DeporteActividadTipo> listarActividadTipo() {
        String sql = "SELECT id, codigo, nombre, medio, activo FROM deporte.actividad_tipo " +
                "WHERE activo = true ORDER BY id";
        return template.query(sql, new DeporteActividadTipoRowMapper());
    }

    @Override
    public DeporteActividadTipo obtenerActividadTipo(Integer id) {
        String sql = "SELECT id, codigo, nombre, medio, activo FROM deporte.actividad_tipo WHERE id = ?";
        try {
            return template.queryForObject(sql, new Object[]{id}, new DeporteActividadTipoRowMapper());
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public DeportePerfil obtenerPerfil(String usuarioId) {
        String sql = "SELECT * FROM deporte.perfil_deportivo WHERE usuario_id = ?";
        try {
            return template.queryForObject(sql, new Object[]{usuarioId}, new DeportePerfilRowMapper());
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public int guardarPerfil(DeportePerfil p) {
        String sql = "INSERT INTO deporte.perfil_deportivo " +
                "(usuario_id, fecha_nacimiento, sexo, peso_kg, altura_cm, fc_max_bpm, fc_reposo_bpm) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (usuario_id) DO UPDATE SET " +
                "fecha_nacimiento = EXCLUDED.fecha_nacimiento, " +
                "sexo = EXCLUDED.sexo, " +
                "peso_kg = EXCLUDED.peso_kg, " +
                "altura_cm = EXCLUDED.altura_cm, " +
                "fc_max_bpm = EXCLUDED.fc_max_bpm, " +
                "fc_reposo_bpm = EXCLUDED.fc_reposo_bpm, " +
                "actualizado = (now() AT TIME ZONE 'America/Montevideo')";

        return template.update(sql,
                p.getUsuarioId(),
                p.getFechaNacimiento(),
                p.getSexo(),
                p.getPesoKg(),
                p.getAlturaCm(),
                p.getFcMaxBpm(),
                p.getFcReposoBpm());
    }

    @Override
    public List<DeporteEstadistica> estadisticas(String usuarioId, LocalDate desde, LocalDate hasta) {
        // fc_promedio_ponderada_bpm: se agregan los fc_promedio_bpm que guardo el reloj,
        // ponderados por duracion_activa_s (solo filas que tienen ambos valores).
        StringBuilder sql = new StringBuilder(
                "SELECT a.id AS actividad_tipo_id, a.codigo AS actividad_codigo, " +
                "a.nombre AS actividad_nombre, a.medio AS actividad_medio, " +
                "COUNT(*) AS cantidad, " +
                "COALESCE(SUM(e.distancia_m), 0) AS distancia_total_m, " +
                "COALESCE(SUM(e.duracion_activa_s), 0) AS duracion_activa_total_s, " +
                "COALESCE(SUM(e.calorias_kcal), 0) AS calorias_total_kcal, " +
                "ROUND(SUM(e.fc_promedio_bpm::numeric * e.duracion_activa_s) " +
                "      FILTER (WHERE e.fc_promedio_bpm IS NOT NULL AND e.duracion_activa_s IS NOT NULL) " +
                "    / NULLIF(SUM(e.duracion_activa_s) " +
                "      FILTER (WHERE e.fc_promedio_bpm IS NOT NULL AND e.duracion_activa_s IS NOT NULL), 0), 1) " +
                "  AS fc_promedio_ponderada_bpm " +
                "FROM deporte.entrenamiento e " +
                "JOIN deporte.actividad_tipo a ON a.id = e.actividad_tipo_id " +
                "WHERE e.usuario_id = ? AND e.estado = 'FINALIZADO' ");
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
        sql.append("GROUP BY a.id, a.codigo, a.nombre, a.medio ORDER BY a.id");

        return template.query(sql.toString(), params.toArray(), new DeporteEstadisticaRowMapper());
    }
}
