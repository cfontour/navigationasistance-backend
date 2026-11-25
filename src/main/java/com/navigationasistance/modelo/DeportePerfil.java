package com.navigationasistance.modelo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

// POJO simple (sin anotaciones JPA): tabla deporte.perfil_deportivo, acceso solo con JdbcTemplate.
public class DeportePerfil {

	private String usuarioId;

	@JsonFormat(pattern = "yyyy-MM-dd")
	private LocalDate fechaNacimiento;

	private String sexo;
	private Double pesoKg;
	private Integer alturaCm;
	private Integer fcMaxBpm;
	private Integer fcReposoBpm;

	// Solo lectura: lo pone la base (hora local de Montevideo)
	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	private LocalDateTime actualizado;

	public DeportePerfil() {
		// Constructor por defecto
	}

	public String getUsuarioId() {
		return usuarioId;
	}

	public void setUsuarioId(String usuarioId) {
		this.usuarioId = usuarioId;
	}

	public LocalDate getFechaNacimiento() {
		return fechaNacimiento;
	}

	public void setFechaNacimiento(LocalDate fechaNacimiento) {
		this.fechaNacimiento = fechaNacimiento;
	}

	public String getSexo() {
		return sexo;
	}

	public void setSexo(String sexo) {
		this.sexo = sexo;
	}

	public Double getPesoKg() {
		return pesoKg;
	}

	public void setPesoKg(Double pesoKg) {
		this.pesoKg = pesoKg;
	}

	public Integer getAlturaCm() {
		return alturaCm;
	}

	public void setAlturaCm(Integer alturaCm) {
		this.alturaCm = alturaCm;
	}

	public Integer getFcMaxBpm() {
		return fcMaxBpm;
	}

	public void setFcMaxBpm(Integer fcMaxBpm) {
		this.fcMaxBpm = fcMaxBpm;
	}

	public Integer getFcReposoBpm() {
		return fcReposoBpm;
	}

	public void setFcReposoBpm(Integer fcReposoBpm) {
		this.fcReposoBpm = fcReposoBpm;
	}

	public LocalDateTime getActualizado() {
		return actualizado;
	}

	public void setActualizado(LocalDateTime actualizado) {
		this.actualizado = actualizado;
	}
}
