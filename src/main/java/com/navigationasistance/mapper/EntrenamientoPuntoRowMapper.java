package com.navigationasistance.mapper;

import com.navigationasistance.modelo.EntrenamientoPunto;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

// Lectura de public.nadadorhistoricorutas. Coordenadas como String, igual que NadadorhistoricoRutasRowMapper.
public class EntrenamientoPuntoRowMapper implements RowMapper<EntrenamientoPunto> {
    @Override
    public EntrenamientoPunto mapRow(ResultSet rs, int rowNum) throws SQLException {
        EntrenamientoPunto p = new EntrenamientoPunto();

        p.setSecuencia(rs.getObject("secuencia", Integer.class));
        p.setNadadorhora(rs.getObject("nadadorhora", LocalDateTime.class));
        p.setNadadorlat(rs.getString("nadadorlat"));
        p.setNadadorlng(rs.getString("nadadorlng"));
        p.setBateria(rs.getObject("bateria", Integer.class));
        p.setRssi(rs.getObject("rssi", Integer.class));

        return p;
    }
}
