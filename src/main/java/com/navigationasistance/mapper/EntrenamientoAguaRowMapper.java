package com.navigationasistance.mapper;

import com.navigationasistance.modelo.EntrenamientoAgua;
import org.springframework.jdbc.core.RowMapper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EntrenamientoAguaRowMapper implements RowMapper<EntrenamientoAgua> {
    @Override
    public EntrenamientoAgua mapRow(ResultSet rs, int rowNum) throws SQLException {
        EntrenamientoAgua a = new EntrenamientoAgua();

        a.setBrazadasTotal(rs.getObject("brazadas_total", Integer.class));
        a.setBrazadasMinPromedio(aDouble(rs.getBigDecimal("brazadas_min_promedio")));
        a.setBrazadasMinMax(aDouble(rs.getBigDecimal("brazadas_min_max")));
        a.setRitmo100mPromedioS(aDouble(rs.getBigDecimal("ritmo_100m_promedio_s")));
        a.setRitmo100mMejorS(aDouble(rs.getBigDecimal("ritmo_100m_mejor_s")));
        a.setTemperaturaAguaC(aDouble(rs.getBigDecimal("temperatura_agua_c")));
        a.setNeoprene(rs.getObject("neoprene", Boolean.class));
        a.setEstadoMar(rs.getString("estado_mar"));
        a.setVientoKmh(aDouble(rs.getBigDecimal("viento_kmh")));
        a.setVientoDireccion(rs.getString("viento_direccion"));
        a.setCorriente(rs.getString("corriente"));

        return a;
    }

    private static Double aDouble(BigDecimal valor) {
        return valor != null ? valor.doubleValue() : null;
    }
}
