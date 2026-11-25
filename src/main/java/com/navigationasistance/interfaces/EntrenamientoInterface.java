package com.navigationasistance.interfaces;

import com.navigationasistance.modelo.Entrenamiento;
import com.navigationasistance.modelo.EntrenamientoEvento;
import com.navigationasistance.modelo.EntrenamientoMuestra;
import com.navigationasistance.modelo.EntrenamientoPunto;
import com.navigationasistance.modelo.EntrenamientoVuelta;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface EntrenamientoInterface {
    int guardar(Entrenamiento e, String medio);
    boolean existe(UUID recorridoId);
    Entrenamiento obtener(UUID recorridoId);
    List<Entrenamiento> listar(String usuarioId, LocalDate desde, LocalDate hasta, Integer actividadTipoId);
    int eliminar(UUID recorridoId);
    int guardarMuestras(UUID recorridoId, List<EntrenamientoMuestra> muestras);
    int guardarVueltas(UUID recorridoId, List<EntrenamientoVuelta> vueltas);
    int guardarEventos(UUID recorridoId, List<EntrenamientoEvento> eventos);
    List<EntrenamientoMuestra> listarMuestras(UUID recorridoId);
    List<EntrenamientoVuelta> listarVueltas(UUID recorridoId);
    List<EntrenamientoEvento> listarEventos(UUID recorridoId);
    List<EntrenamientoPunto> listarPuntos(UUID recorridoId);
}
