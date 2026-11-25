package com.navigationasistance.mapper;

import com.navigationasistance.modelo.Entrenamiento;
import org.springframework.jdbc.core.RowMapper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.UUID;

// Espera el SELECT de deporte.entrenamiento con join a deporte.actividad_tipo
// (alias actividad_codigo, actividad_nombre, actividad_medio).
public class EntrenamientoRowMapper implements RowMapper<Entrenamiento> {
    @Override
    public Entrenamiento mapRow(ResultSet rs, int rowNum) throws SQLException {
        Entrenamiento e = new Entrenamiento();

        e.setRecorridoId(UUID.fromString(rs.getString("recorrido_id")));
        e.setUsuarioId(rs.getString("usuario_id"));
        e.setActividadTipoId(rs.getObject("actividad_tipo_id", Integer.class));
        e.setActividadCodigo(rs.getString("actividad_codigo"));
        e.setActividadNombre(rs.getString("actividad_nombre"));
        e.setActividadMedio(rs.getString("actividad_medio"));
        e.setEstado(rs.getString("estado"));
        e.setInicio(rs.getObject("inicio", LocalDateTime.class));
        e.setFin(rs.getObject("fin", LocalDateTime.class));
        e.setDuracionTotalS(rs.getObject("duracion_total_s", Integer.class));
        e.setDuracionActivaS(rs.getObject("duracion_activa_s", Integer.class));
        e.setDistanciaM(aDouble(rs.getBigDecimal("distancia_m")));
        e.setVelocidadPromedioMps(aDouble(rs.getBigDecimal("velocidad_promedio_mps")));
        e.setVelocidadMaxMps(aDouble(rs.getBigDecimal("velocidad_max_mps")));
        e.setCaloriasKcal(rs.getObject("calorias_kcal", Integer.class));
        e.setFcPromedioBpm(rs.getObject("fc_promedio_bpm", Integer.class));
        e.setFcMinBpm(rs.getObject("fc_min_bpm", Integer.class));
        e.setFcMaxBpm(rs.getObject("fc_max_bpm", Integer.class));
        e.setZona1S(rs.getObject("zona1_s", Integer.class));
        e.setZona2S(rs.getObject("zona2_s", Integer.class));
        e.setZona3S(rs.getObject("zona3_s", Integer.class));
        e.setZona4S(rs.getObject("zona4_s", Integer.class));
        e.setZona5S(rs.getObject("zona5_s", Integer.class));
        e.setEsfuerzoPercibido(rs.getObject("esfuerzo_percibido", Integer.class));
        e.setNotas(rs.getString("notas"));
        e.setDispositivo(rs.getString("dispositivo"));
        e.setAppVersion(rs.getString("app_version"));
        e.setCreado(rs.getObject("creado", LocalDateTime.class));
        e.setActualizado(rs.getObject("actualizado", LocalDateTime.class));

        return e;
    }

    private static Double aDouble(BigDecimal valor) {
        return valor != null ? valor.doubleValue() : null;
    }
}
