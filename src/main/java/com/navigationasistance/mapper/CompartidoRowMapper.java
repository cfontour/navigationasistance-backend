package com.navigationasistance.mapper;

import com.navigationasistance.modelo.Compartido;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.UUID;

public class CompartidoRowMapper implements RowMapper<Compartido> {
    @Override
    public Compartido mapRow(ResultSet rs, int rowNum) throws SQLException {
        Compartido c = new Compartido();

        c.setToken(rs.getString("token"));
        c.setTipo(rs.getString("tipo"));
        c.setRecorridoA(rs.getObject("recorrido_a", UUID.class));
        c.setRecorridoB(rs.getObject("recorrido_b", UUID.class));
        c.setUsuarioId(rs.getString("usuario_id"));
        c.setCreado(rs.getObject("creado", LocalDateTime.class));
        c.setVence(rs.getObject("vence", LocalDateTime.class));
        c.setAnulado(rs.getBoolean("anulado"));

        return c;
    }
}
