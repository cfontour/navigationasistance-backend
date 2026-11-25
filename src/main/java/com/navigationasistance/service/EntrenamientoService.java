package com.navigationasistance.service;

import com.navigationasistance.interfaces.EntrenamientoInterface;
import com.navigationasistance.modelo.Entrenamiento;
import com.navigationasistance.modelo.EntrenamientoEvento;
import com.navigationasistance.modelo.EntrenamientoMuestra;
import com.navigationasistance.modelo.EntrenamientoPunto;
import com.navigationasistance.modelo.EntrenamientoVuelta;
import com.navigationasistance.modeloDAO.EntrenamientoDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class EntrenamientoService implements EntrenamientoInterface {

    @Autowired
    EntrenamientoDAO dao;

    // Resumen + detalle (agua/tierra) en una sola transaccion
    @Override
    @Transactional
    public int guardar(Entrenamiento e, String medio) {
        return dao.guardar(e, medio);
    }

    @Override
    public boolean existe(UUID recorridoId) {
        return dao.existe(recorridoId);
    }

    @Override
    public Entrenamiento obtener(UUID recorridoId) {
        return dao.obtener(recorridoId);
    }

    @Override
    public List<Entrenamiento> listar(String usuarioId, LocalDate desde, LocalDate hasta, Integer actividadTipoId) {
        return dao.listar(usuarioId, desde, hasta, actividadTipoId);
    }

    @Override
    @Transactional
    public int eliminar(UUID recorridoId) {
        return dao.eliminar(recorridoId);
    }

    @Override
    @Transactional
    public int guardarMuestras(UUID recorridoId, List<EntrenamientoMuestra> muestras) {
        return dao.guardarMuestras(recorridoId, muestras);
    }

    @Override
    @Transactional
    public int guardarVueltas(UUID recorridoId, List<EntrenamientoVuelta> vueltas) {
        return dao.guardarVueltas(recorridoId, vueltas);
    }

    @Override
    @Transactional
    public int guardarEventos(UUID recorridoId, List<EntrenamientoEvento> eventos) {
        return dao.guardarEventos(recorridoId, eventos);
    }

    @Override
    public List<EntrenamientoMuestra> listarMuestras(UUID recorridoId) {
        return dao.listarMuestras(recorridoId);
    }

    @Override
    public List<EntrenamientoVuelta> listarVueltas(UUID recorridoId) {
        return dao.listarVueltas(recorridoId);
    }

    @Override
    public List<EntrenamientoEvento> listarEventos(UUID recorridoId) {
        return dao.listarEventos(recorridoId);
    }

    @Override
    public List<EntrenamientoPunto> listarPuntos(UUID recorridoId) {
        return dao.listarPuntos(recorridoId);
    }
}
