package com.navigationasistance.service;

import com.navigationasistance.interfaces.DeporteInterface;
import com.navigationasistance.modelo.DeporteActividadTipo;
import com.navigationasistance.modelo.DeporteEstadistica;
import com.navigationasistance.modelo.DeportePerfil;
import com.navigationasistance.modeloDAO.DeporteDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class DeporteService implements DeporteInterface {

    @Autowired
    DeporteDAO dao;

    @Override
    public List<DeporteActividadTipo> listarActividadTipo() {
        return dao.listarActividadTipo();
    }

    @Override
    public DeporteActividadTipo obtenerActividadTipo(Integer id) {
        return dao.obtenerActividadTipo(id);
    }

    @Override
    public DeportePerfil obtenerPerfil(String usuarioId) {
        return dao.obtenerPerfil(usuarioId);
    }

    @Override
    public int guardarPerfil(DeportePerfil p) {
        return dao.guardarPerfil(p);
    }

    @Override
    public List<DeporteEstadistica> estadisticas(String usuarioId, LocalDate desde, LocalDate hasta) {
        return dao.estadisticas(usuarioId, desde, hasta);
    }
}
