package com.navigationasistance.mapper;

import com.navigationasistance.modelo.EntrenamientoEvento;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class EntrenamientoEventoRowMapper implements RowMapper<EntrenamientoEvento> {
    @Override
    public EntrenamientoEvento mapRow(ResultSet rs, int rowNum) throws SQLException {
        EntrenamientoEvento ev = new EntrenamientoEvento();

        ev.setTs(rs.getObject("ts", LocalDateTime.class));
        ev.setTipo(rs.getString("tipo"));
        ev.setDetalle(rs.getString("detalle"));

        return ev;
    }
}
