package com.navigationasistance.mapper;

import com.navigationasistance.modelo.EntrenamientoVuelta;
import org.springframework.jdbc.core.RowMapper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class EntrenamientoVueltaRowMapper implements RowMapper<EntrenamientoVuelta> {
    @Override
    public EntrenamientoVuelta mapRow(ResultSet rs, int rowNum) throws SQLException {
        EntrenamientoVuelta v = new EntrenamientoVuelta();

        v.setNumero(rs.getObject("numero", Integer.class));
        v.setTipo(rs.getString("tipo"));
        v.setInicio(rs.getObject("inicio", LocalDateTime.class));
        v.setFin(rs.getObject("fin", LocalDateTime.class));
        v.setDuracionS(rs.getObject("duracion_s", Integer.class));
        v.setDistanciaM(aDouble(rs.getBigDecimal("distancia_m")));
        v.setVelocidadPromedioMps(aDouble(rs.getBigDecimal("velocidad_promedio_mps")));
        v.setFcPromedioBpm(rs.getObject("fc_promedio_bpm", Integer.class));
        v.setFcMaxBpm(rs.getObject("fc_max_bpm", Integer.class));
        v.setBrazadas(rs.getObject("brazadas", Integer.class));
        v.setPasos(rs.getObject("pasos", Integer.class));

        return v;
    }

    private static Double aDouble(BigDecimal valor) {
        return valor != null ? valor.doubleValue() : null;
    }
}
