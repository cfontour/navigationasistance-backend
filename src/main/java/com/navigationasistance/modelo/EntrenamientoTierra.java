package com.navigationasistance.modelo;

// POJO simple (sin anotaciones JPA): tabla deporte.entrenamiento_tierra, acceso solo con JdbcTemplate.
public class EntrenamientoTierra {

	private Integer pasosTotal;
	private Integer cadenciaPromedioSpm;
	private Integer cadenciaMaxSpm;
	private Double desnivelPositivoM;
	private Double desnivelNegativoM;
	private Double altitudMinM;
	private Double altitudMaxM;
	private Integer pisos;
	private String superficie;

	public EntrenamientoTierra() {
		// Constructor por defecto
	}

	public Integer getPasosTotal() {
		return pasosTotal;
	}

	public void setPasosTotal(Integer pasosTotal) {
		this.pasosTotal = pasosTotal;
	}

	public Integer getCadenciaPromedioSpm() {
		return cadenciaPromedioSpm;
	}

	public void setCadenciaPromedioSpm(Integer cadenciaPromedioSpm) {
		this.cadenciaPromedioSpm = cadenciaPromedioSpm;
	}

	public Integer getCadenciaMaxSpm() {
		return cadenciaMaxSpm;
	}

	public void setCadenciaMaxSpm(Integer cadenciaMaxSpm) {
		this.cadenciaMaxSpm = cadenciaMaxSpm;
	}

	public Double getDesnivelPositivoM() {
		return desnivelPositivoM;
	}

	public void setDesnivelPositivoM(Double desnivelPositivoM) {
		this.desnivelPositivoM = desnivelPositivoM;
	}

	public Double getDesnivelNegativoM() {
		return desnivelNegativoM;
	}

	public void setDesnivelNegativoM(Double desnivelNegativoM) {
		this.desnivelNegativoM = desnivelNegativoM;
	}

	public Double getAltitudMinM() {
		return altitudMinM;
	}

	public void setAltitudMinM(Double altitudMinM) {
		this.altitudMinM = altitudMinM;
	}

	public Double getAltitudMaxM() {
		return altitudMaxM;
	}

	public void setAltitudMaxM(Double altitudMaxM) {
		this.altitudMaxM = altitudMaxM;
	}

	public Integer getPisos() {
		return pisos;
	}

	public void setPisos(Integer pisos) {
		this.pisos = pisos;
	}

	public String getSuperficie() {
		return superficie;
	}

	public void setSuperficie(String superficie) {
		this.superficie = superficie;
	}
}
