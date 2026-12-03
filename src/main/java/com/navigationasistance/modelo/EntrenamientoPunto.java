package com.navigationasistance.modelo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

// POJO simple (sin anotaciones JPA). Solo lectura de public.nadadorhistoricorutas.
// Las coordenadas se manejan como String, igual que en NadadorHistoricoRutas / NadadorPosicion.
public class EntrenamientoPunto {

	private Integer secuencia;

	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	private LocalDateTime nadadorhora;

	private String nadadorlat;
	private String nadadorlng;
	private Integer bateria;
	private Integer rssi;

	public EntrenamientoPunto() {
		// Constructor por defecto
	}

	public Integer getSecuencia() {
		return secuencia;
	}

	public void setSecuencia(Integer secuencia) {
		this.secuencia = secuencia;
	}

	public LocalDateTime getNadadorhora() {
		return nadadorhora;
	}

	public void setNadadorhora(LocalDateTime nadadorhora) {
		this.nadadorhora = nadadorhora;
	}

	public String getNadadorlat() {
		return nadadorlat;
	}

	public void setNadadorlat(String nadadorlat) {
		this.nadadorlat = nadadorlat;
	}

	public String getNadadorlng() {
		return nadadorlng;
	}

	public void setNadadorlng(String nadadorlng) {
		this.nadadorlng = nadadorlng;
	}

	public Integer getBateria() {
		return bateria;
	}

	public void setBateria(Integer bateria) {
		this.bateria = bateria;
	}

	public Integer getRssi() {
		return rssi;
	}

	public void setRssi(Integer rssi) {
		this.rssi = rssi;
	}
}
