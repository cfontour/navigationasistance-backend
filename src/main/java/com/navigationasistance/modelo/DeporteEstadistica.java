package com.navigationasistance.modelo;

// POJO simple (sin anotaciones JPA): totales por actividad (solo entrenamientos FINALIZADO).
public class DeporteEstadistica {

	private Integer actividadTipoId;
	private String actividadCodigo;
	private String actividadNombre;
	private String actividadMedio;
	private Long cantidad;
	private Double distanciaTotalM;
	private Long duracionActivaTotalS;
	private Long caloriasTotalKcal;
	// Promedio de fc_promedio_bpm (valor medido por el reloj) ponderado por duracion_activa_s
	private Double fcPromedioPonderadaBpm;

	public DeporteEstadistica() {
		// Constructor por defecto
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

	public Long getCantidad() {
		return cantidad;
	}

	public void setCantidad(Long cantidad) {
		this.cantidad = cantidad;
	}

	public Double getDistanciaTotalM() {
		return distanciaTotalM;
	}

	public void setDistanciaTotalM(Double distanciaTotalM) {
		this.distanciaTotalM = distanciaTotalM;
	}

	public Long getDuracionActivaTotalS() {
		return duracionActivaTotalS;
	}

	public void setDuracionActivaTotalS(Long duracionActivaTotalS) {
		this.duracionActivaTotalS = duracionActivaTotalS;
	}

	public Long getCaloriasTotalKcal() {
		return caloriasTotalKcal;
	}

	public void setCaloriasTotalKcal(Long caloriasTotalKcal) {
		this.caloriasTotalKcal = caloriasTotalKcal;
	}

	public Double getFcPromedioPonderadaBpm() {
		return fcPromedioPonderadaBpm;
	}

	public void setFcPromedioPonderadaBpm(Double fcPromedioPonderadaBpm) {
		this.fcPromedioPonderadaBpm = fcPromedioPonderadaBpm;
	}
}
