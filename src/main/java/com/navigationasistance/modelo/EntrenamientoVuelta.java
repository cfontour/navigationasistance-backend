package com.navigationasistance.modelo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

// POJO simple (sin anotaciones JPA): tabla deporte.entrenamiento_vuelta, acceso solo con JdbcTemplate.
public class EntrenamientoVuelta {

	private Integer numero;
	private String tipo;

	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	private LocalDateTime inicio;

	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	private LocalDateTime fin;

	private Integer duracionS;
	private Double distanciaM;
	private Double velocidadPromedioMps;
	private Integer fcPromedioBpm;
	private Integer fcMaxBpm;
	private Integer brazadas;
	private Integer pasos;

	public EntrenamientoVuelta() {
		// Constructor por defecto
	}

	public Integer getNumero() {
		return numero;
	}

	public void setNumero(Integer numero) {
		this.numero = numero;
	}

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	public LocalDateTime getInicio() {
		return inicio;
	}

	public void setInicio(LocalDateTime inicio) {
		this.inicio = inicio;
	}

	public LocalDateTime getFin() {
		return fin;
	}

	public void setFin(LocalDateTime fin) {
		this.fin = fin;
	}

	public Integer getDuracionS() {
		return duracionS;
	}

	public void setDuracionS(Integer duracionS) {
		this.duracionS = duracionS;
	}

	public Double getDistanciaM() {
		return distanciaM;
	}

	public void setDistanciaM(Double distanciaM) {
		this.distanciaM = distanciaM;
	}

	public Double getVelocidadPromedioMps() {
		return velocidadPromedioMps;
	}

	public void setVelocidadPromedioMps(Double velocidadPromedioMps) {
		this.velocidadPromedioMps = velocidadPromedioMps;
	}

	public Integer getFcPromedioBpm() {
		return fcPromedioBpm;
	}

	public void setFcPromedioBpm(Integer fcPromedioBpm) {
		this.fcPromedioBpm = fcPromedioBpm;
	}

	public Integer getFcMaxBpm() {
		return fcMaxBpm;
	}

	public void setFcMaxBpm(Integer fcMaxBpm) {
		this.fcMaxBpm = fcMaxBpm;
	}

	public Integer getBrazadas() {
		return brazadas;
	}

	public void setBrazadas(Integer brazadas) {
		this.brazadas = brazadas;
	}

	public Integer getPasos() {
		return pasos;
	}

	public void setPasos(Integer pasos) {
		this.pasos = pasos;
	}
}
