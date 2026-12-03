package com.navigationasistance.modelo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.UUID;

// POJO simple (sin anotaciones JPA): tabla deporte.entrenamiento, acceso solo con JdbcTemplate.
// Horas: LocalDateTime = hora local de Montevideo, sin zona (igual que nadadorhistoricorutas.nadadorhora).
public class Entrenamiento {

	private UUID recorridoId;
	private String usuarioId;
	private Integer actividadTipoId;

	// Solo lectura (join con deporte.actividad_tipo)
	private String actividadCodigo;
	private String actividadNombre;
	private String actividadMedio;

	private String estado;

	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	private LocalDateTime inicio;

	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	private LocalDateTime fin;

	private Integer duracionTotalS;
	private Integer duracionActivaS;
	private Double distanciaM;
	private Double velocidadPromedioMps;
	private Double velocidadMaxMps;
	private Integer caloriasKcal;
	private Integer fcPromedioBpm;
	private Integer fcMinBpm;
	private Integer fcMaxBpm;
	private Integer zona1S;
	private Integer zona2S;
	private Integer zona3S;
	private Integer zona4S;
	private Integer zona5S;
	private Integer esfuerzoPercibido;
	private String notas;
	private String dispositivo;
	private String appVersion;

	// Solo lectura: los pone la base (hora local de Montevideo)
	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	private LocalDateTime creado;

	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	private LocalDateTime actualizado;

	// Detalle opcional segun el medio de la actividad
	private EntrenamientoAgua agua;
	private EntrenamientoTierra tierra;

	public Entrenamiento() {
		// Constructor por defecto
	}

	public UUID getRecorridoId() {
		return recorridoId;
	}

	public void setRecorridoId(UUID recorridoId) {
		this.recorridoId = recorridoId;
	}

	public String getUsuarioId() {
		return usuarioId;
	}

	public void setUsuarioId(String usuarioId) {
		this.usuarioId = usuarioId;
	}

	public Integer getActividadTipoId() {
		return actividadTipoId;
	}

	public void setActividadTipoId(Integer actividadTipoId) {
		this.actividadTipoId = actividadTipoId;
	}

	public String getActividadCodigo() {
		return actividadCodigo;
	}

	public void setActividadCodigo(String actividadCodigo) {
		this.actividadCodigo = actividadCodigo;
	}

	public String getActividadNombre() {
		return actividadNombre;
	}

	public void setActividadNombre(String actividadNombre) {
		this.actividadNombre = actividadNombre;
	}

	public String getActividadMedio() {
		return actividadMedio;
	}

	public void setActividadMedio(String actividadMedio) {
		this.actividadMedio = actividadMedio;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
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

	public Integer getDuracionTotalS() {
		return duracionTotalS;
	}

	public void setDuracionTotalS(Integer duracionTotalS) {
		this.duracionTotalS = duracionTotalS;
	}

	public Integer getDuracionActivaS() {
		return duracionActivaS;
	}

	public void setDuracionActivaS(Integer duracionActivaS) {
		this.duracionActivaS = duracionActivaS;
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

	public Double getVelocidadMaxMps() {
		return velocidadMaxMps;
	}

	public void setVelocidadMaxMps(Double velocidadMaxMps) {
		this.velocidadMaxMps = velocidadMaxMps;
	}

	public Integer getCaloriasKcal() {
		return caloriasKcal;
	}

	public void setCaloriasKcal(Integer caloriasKcal) {
		this.caloriasKcal = caloriasKcal;
	}

	public Integer getFcPromedioBpm() {
		return fcPromedioBpm;
	}

	public void setFcPromedioBpm(Integer fcPromedioBpm) {
		this.fcPromedioBpm = fcPromedioBpm;
	}

	public Integer getFcMinBpm() {
		return fcMinBpm;
	}

	public void setFcMinBpm(Integer fcMinBpm) {
		this.fcMinBpm = fcMinBpm;
	}

	public Integer getFcMaxBpm() {
		return fcMaxBpm;
	}

	public void setFcMaxBpm(Integer fcMaxBpm) {
		this.fcMaxBpm = fcMaxBpm;
	}

	public Integer getZona1S() {
		return zona1S;
	}

	public void setZona1S(Integer zona1S) {
		this.zona1S = zona1S;
	}

	public Integer getZona2S() {
		return zona2S;
	}

	public void setZona2S(Integer zona2S) {
		this.zona2S = zona2S;
	}

	public Integer getZona3S() {
		return zona3S;
	}

	public void setZona3S(Integer zona3S) {
		this.zona3S = zona3S;
	}

	public Integer getZona4S() {
		return zona4S;
	}

	public void setZona4S(Integer zona4S) {
		this.zona4S = zona4S;
	}

	public Integer getZona5S() {
		return zona5S;
	}

	public void setZona5S(Integer zona5S) {
		this.zona5S = zona5S;
	}

	public Integer getEsfuerzoPercibido() {
		return esfuerzoPercibido;
	}

	public void setEsfuerzoPercibido(Integer esfuerzoPercibido) {
		this.esfuerzoPercibido = esfuerzoPercibido;
	}

	public String getNotas() {
		return notas;
	}

	public void setNotas(String notas) {
		this.notas = notas;
	}

	public String getDispositivo() {
		return dispositivo;
	}

	public void setDispositivo(String dispositivo) {
		this.dispositivo = dispositivo;
	}

	public String getAppVersion() {
		return appVersion;
	}

	public void setAppVersion(String appVersion) {
		this.appVersion = appVersion;
	}

	public LocalDateTime getCreado() {
		return creado;
	}

	public void setCreado(LocalDateTime creado) {
		this.creado = creado;
	}

	public LocalDateTime getActualizado() {
		return actualizado;
	}

	public void setActualizado(LocalDateTime actualizado) {
		this.actualizado = actualizado;
	}

	public EntrenamientoAgua getAgua() {
		return agua;
	}

	public void setAgua(EntrenamientoAgua agua) {
		this.agua = agua;
	}

	public EntrenamientoTierra getTierra() {
		return tierra;
	}

	public void setTierra(EntrenamientoTierra tierra) {
		this.tierra = tierra;
	}
}
