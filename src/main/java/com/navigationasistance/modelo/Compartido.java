package com.navigationasistance.modelo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.UUID;

// Link público de solo lectura (tabla deporte.compartido, ver docs/bd/02_deporte_compartido.sql).
// Se usa para crear y para listar los links de un entrenamiento (portal, con sesión).
// La vista pública (GET /deporte/compartido/{token}) NO devuelve este objeto.
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Compartido {

	private String token;
	private String tipo;
	private UUID recorridoA;
	private UUID recorridoB;
	private String usuarioId;
	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	private LocalDateTime creado;
	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	private LocalDateTime vence;
	private Boolean anulado;

	public String getToken() { return token; }
	public void setToken(String token) { this.token = token; }

	public String getTipo() { return tipo; }
	public void setTipo(String tipo) { this.tipo = tipo; }

	public UUID getRecorridoA() { return recorridoA; }
	public void setRecorridoA(UUID recorridoA) { this.recorridoA = recorridoA; }

	public UUID getRecorridoB() { return recorridoB; }
	public void setRecorridoB(UUID recorridoB) { this.recorridoB = recorridoB; }

	public String getUsuarioId() { return usuarioId; }
	public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }

	public LocalDateTime getCreado() { return creado; }
	public void setCreado(LocalDateTime creado) { this.creado = creado; }

	public LocalDateTime getVence() { return vence; }
	public void setVence(LocalDateTime vence) { this.vence = vence; }

	public Boolean getAnulado() { return anulado; }
	public void setAnulado(Boolean anulado) { this.anulado = anulado; }
}
