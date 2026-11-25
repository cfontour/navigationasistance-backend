package com.navigationasistance.mapper;

import com.navigationasistance.modelo.DeporteActividadTipo;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class DeporteActividadTipoRowMapper implements RowMapper<DeporteActividadTipo> {
    @Override
    public DeporteActividadTipo mapRow(ResultSet rs, int rowNum) throws SQLException {
        DeporteActividadTipo t = new DeporteActividadTipo();

        t.setId(rs.getObject("id", Integer.class));
        t.setCodigo(rs.getString("codigo"));
        t.setNombre(rs.getString("nombre"));
        t.setMedio(rs.getString("medio"));
        t.setActivo(rs.getObject("activo", Boolean.class));

        return t;
    }
}
