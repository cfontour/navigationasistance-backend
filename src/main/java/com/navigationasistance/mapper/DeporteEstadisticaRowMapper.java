package com.navigationasistance.mapper;

import com.navigationasistance.modelo.DeporteEstadistica;
import org.springframework.jdbc.core.RowMapper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DeporteEstadisticaRowMapper implements RowMapper<DeporteEstadistica> {
    @Override
    public DeporteEstadistica mapRow(ResultSet rs, int rowNum) throws SQLException {
        DeporteEstadistica s = new DeporteEstadistica();

        s.setActividadTipoId(rs.getObject("actividad_tipo_id", Integer.class));
        s.setActividadCodigo(rs.getString("actividad_codigo"));
        s.setActividadNombre(rs.getString("actividad_nombre"));
        s.setActividadMedio(rs.getString("actividad_medio"));
        s.setCantidad(rs.getObject("cantidad", Long.class));
        s.setDistanciaTotalM(aDouble(rs.getBigDecimal("distancia_total_m")));
        s.setDuracionActivaTotalS(rs.getObject("duracion_activa_total_s", Long.class));
        s.setCaloriasTotalKcal(rs.getObject("calorias_total_kcal", Long.class));
        s.setFcPromedioPonderadaBpm(aDouble(rs.getBigDecimal("fc_promedio_ponderada_bpm")));

        return s;
    }

    private static Double aDouble(BigDecimal valor) {
        return valor != null ? valor.doubleValue() : null;
    }
}
