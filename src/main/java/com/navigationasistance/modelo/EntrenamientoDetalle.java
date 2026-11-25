package com.navigationasistance.modelo;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

// POJO simple (sin anotaciones JPA): respuesta de GET /deporte/entrenamiento/{id} y /{id}/completo.
// muestras y puntos solo se incluyen en /completo (si son null no se serializan).
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EntrenamientoDetalle {

	private Entrenamiento entrenamiento;
	private List<EntrenamientoVuelta> vueltas;
	private List<EntrenamientoEvento> eventos;
	private List<EntrenamientoMuestra> muestras;
	private List<EntrenamientoPunto> puntos;

	public EntrenamientoDetalle() {
		// Constructor por defecto
	}

	public Entrenamiento getEntrenamiento() {
		return entrenamiento;
	}

	public void setEntrenamiento(Entrenamiento entrenamiento) {
		this.entrenamiento = entrenamiento;
	}

	public List<EntrenamientoVuelta> getVueltas() {
		return vueltas;
	}

	public void setVueltas(List<EntrenamientoVuelta> vueltas) {
		this.vueltas = vueltas;
	}

	public List<EntrenamientoEvento> getEventos() {
		return eventos;
	}

	public void setEventos(List<EntrenamientoEvento> eventos) {
		this.eventos = eventos;
	}

	public List<EntrenamientoMuestra> getMuestras() {
		return muestras;
	}

	public void setMuestras(List<EntrenamientoMuestra> muestras) {
		this.muestras = muestras;
	}

	public List<EntrenamientoPunto> getPuntos() {
		return puntos;
	}

	public void setPuntos(List<EntrenamientoPunto> puntos) {
		this.puntos = puntos;
	}
}
