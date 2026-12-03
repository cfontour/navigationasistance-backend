package com.navigationasistance.mapper;

import com.navigationasistance.modelo.EntrenamientoTierra;
import org.springframework.jdbc.core.RowMapper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EntrenamientoTierraRowMapper implements RowMapper<EntrenamientoTierra> {
    @Override
    public EntrenamientoTierra mapRow(ResultSet rs, int rowNum) throws SQLException {
        EntrenamientoTierra t = new EntrenamientoTierra();

        t.setPasosTotal(rs.getObject("pasos_total", Integer.class));
        t.setCadenciaPromedioSpm(rs.getObject("cadencia_promedio_spm", Integer.class));
        t.setCadenciaMaxSpm(rs.getObject("cadencia_max_spm", Integer.class));
        t.setDesnivelPositivoM(aDouble(rs.getBigDecimal("desnivel_positivo_m")));
        t.setDesnivelNegativoM(aDouble(rs.getBigDecimal("desnivel_negativo_m")));
        t.setAltitudMinM(aDouble(rs.getBigDecimal("altitud_min_m")));
        t.setAltitudMaxM(aDouble(rs.getBigDecimal("altitud_max_m")));
        t.setPisos(rs.getObject("pisos", Integer.class));
        t.setSuperficie(rs.getString("superficie"));

        return t;
    }

    private static Double aDouble(BigDecimal valor) {
        return valor != null ? valor.doubleValue() : null;
    }
}
