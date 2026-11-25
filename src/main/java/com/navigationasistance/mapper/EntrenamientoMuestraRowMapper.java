package com.navigationasistance.mapper;

import com.navigationasistance.modelo.EntrenamientoMuestra;
import org.springframework.jdbc.core.RowMapper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class EntrenamientoMuestraRowMapper implements RowMapper<EntrenamientoMuestra> {
    @Override
    public EntrenamientoMuestra mapRow(ResultSet rs, int rowNum) throws SQLException {
        EntrenamientoMuestra m = new EntrenamientoMuestra();

        m.setTs(rs.getObject("ts", LocalDateTime.class));
        m.setFcBpm(rs.getObject("fc_bpm", Integer.class));
        m.setCadencia(rs.getObject("cadencia", Integer.class));
        m.setPasosAcum(rs.getObject("pasos_acum", Integer.class));
        m.setBrazadasAcum(rs.getObject("brazadas_acum", Integer.class));
        BigDecimal altitud = rs.getBigDecimal("altitud_m");
        m.setAltitudM(altitud != null ? altitud.doubleValue() : null);

        return m;
    }
}
