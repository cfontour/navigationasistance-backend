package com.navigationasistance.mapper;

import com.navigationasistance.modelo.DeportePerfil;
import org.springframework.jdbc.core.RowMapper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class DeportePerfilRowMapper implements RowMapper<DeportePerfil> {
    @Override
    public DeportePerfil mapRow(ResultSet rs, int rowNum) throws SQLException {
        DeportePerfil p = new DeportePerfil();

        p.setUsuarioId(rs.getString("usuario_id"));
        p.setFechaNacimiento(rs.getObject("fecha_nacimiento", LocalDate.class));
        p.setSexo(rs.getString("sexo"));
        BigDecimal peso = rs.getBigDecimal("peso_kg");
        p.setPesoKg(peso != null ? peso.doubleValue() : null);
        p.setAlturaCm(rs.getObject("altura_cm", Integer.class));
        p.setFcMaxBpm(rs.getObject("fc_max_bpm", Integer.class));
        p.setFcReposoBpm(rs.getObject("fc_reposo_bpm", Integer.class));
        p.setActualizado(rs.getObject("actualizado", LocalDateTime.class));

        return p;
    }
}
