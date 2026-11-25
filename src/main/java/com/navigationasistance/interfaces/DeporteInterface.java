package com.navigationasistance.interfaces;

import com.navigationasistance.modelo.DeporteActividadTipo;
import com.navigationasistance.modelo.DeporteEstadistica;
import com.navigationasistance.modelo.DeportePerfil;

import java.time.LocalDate;
import java.util.List;

public interface DeporteInterface {
    List<DeporteActividadTipo> listarActividadTipo();
    DeporteActividadTipo obtenerActividadTipo(Integer id);
    DeportePerfil obtenerPerfil(String usuarioId);
    int guardarPerfil(DeportePerfil p);
    List<DeporteEstadistica> estadisticas(String usuarioId, LocalDate desde, LocalDate hasta);
}
