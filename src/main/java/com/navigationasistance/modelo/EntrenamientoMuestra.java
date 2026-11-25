package com.navigationasistance.modelo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

// POJO simple (sin anotaciones JPA): tabla deporte.entrenamiento_muestra, acceso solo con JdbcTemplate.
public class EntrenamientoMuestra {

	// Hora local de Montevideo, sin zona
	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	private LocalDateTime ts;

	private Integer fcBpm;
	private Integer cadencia;
	private Integer pasosAcum;
	private Integer brazadasAcum;
	private Double altitudM;

	public EntrenamientoMuestra() {
		// Constructor por defecto
	}

	public LocalDateTime getTs() {
		return ts;
	}

	public void setTs(LocalDateTime ts) {
		this.ts = ts;
	}

	public Integer getFcBpm() {
		return fcBpm;
	}

	public void setFcBpm(Integer fcBpm) {
		this.fcBpm = fcBpm;
	}

	public Integer getCadencia() {
		return cadencia;
	}

	public void setCadencia(Integer cadencia) {
		this.cadencia = cadencia;
	}

	public Integer getPasosAcum() {
		return pasosAcum;
	}

	public void setPasosAcum(Integer pasosAcum) {
		this.pasosAcum = pasosAcum;
	}

	public Integer getBrazadasAcum() {
		return brazadasAcum;
	}

	public void setBrazadasAcum(Integer brazadasAcum) {
		this.brazadasAcum = brazadasAcum;
	}

	public Double getAltitudM() {
		return altitudM;
	}

	public void setAltitudM(Double altitudM) {
		this.altitudM = altitudM;
	}
}
