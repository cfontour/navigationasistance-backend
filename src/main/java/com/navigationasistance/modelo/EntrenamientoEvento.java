package com.navigationasistance.modelo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

// POJO simple (sin anotaciones JPA): tabla deporte.entrenamiento_evento, acceso solo con JdbcTemplate.
public class EntrenamientoEvento {

	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	private LocalDateTime ts;

	private String tipo;
	private String detalle;

	public EntrenamientoEvento() {
		// Constructor por defecto
	}

	public LocalDateTime getTs() {
		return ts;
	}

	public void setTs(LocalDateTime ts) {
		this.ts = ts;
	}

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	public String getDetalle() {
		return detalle;
	}

	public void setDetalle(String detalle) {
		this.detalle = detalle;
	}
}
