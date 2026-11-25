package com.navigationasistance.modelo;

// POJO simple (sin anotaciones JPA): tabla deporte.entrenamiento_agua, acceso solo con JdbcTemplate.
public class EntrenamientoAgua {

	private Integer brazadasTotal;
	private Double brazadasMinPromedio;
	private Double brazadasMinMax;
	private Double ritmo100mPromedioS;
	private Double ritmo100mMejorS;
	private Double temperaturaAguaC;
	private Boolean neoprene;
	private String estadoMar;
	private Double vientoKmh;
	private String vientoDireccion;
	private String corriente;

	public EntrenamientoAgua() {
		// Constructor por defecto
	}

	public Integer getBrazadasTotal() {
		return brazadasTotal;
	}

	public void setBrazadasTotal(Integer brazadasTotal) {
		this.brazadasTotal = brazadasTotal;
	}

	public Double getBrazadasMinPromedio() {
		return brazadasMinPromedio;
	}

	public void setBrazadasMinPromedio(Double brazadasMinPromedio) {
		this.brazadasMinPromedio = brazadasMinPromedio;
	}

	public Double getBrazadasMinMax() {
		return brazadasMinMax;
	}

	public void setBrazadasMinMax(Double brazadasMinMax) {
		this.brazadasMinMax = brazadasMinMax;
	}

	public Double getRitmo100mPromedioS() {
		return ritmo100mPromedioS;
	}

	public void setRitmo100mPromedioS(Double ritmo100mPromedioS) {
		this.ritmo100mPromedioS = ritmo100mPromedioS;
	}

	public Double getRitmo100mMejorS() {
		return ritmo100mMejorS;
	}

	public void setRitmo100mMejorS(Double ritmo100mMejorS) {
		this.ritmo100mMejorS = ritmo100mMejorS;
	}

	public Double getTemperaturaAguaC() {
		return temperaturaAguaC;
	}

	public void setTemperaturaAguaC(Double temperaturaAguaC) {
		this.temperaturaAguaC = temperaturaAguaC;
	}

	public Boolean getNeoprene() {
		return neoprene;
	}

	public void setNeoprene(Boolean neoprene) {
		this.neoprene = neoprene;
	}

	public String getEstadoMar() {
		return estadoMar;
	}

	public void setEstadoMar(String estadoMar) {
		this.estadoMar = estadoMar;
	}

	public Double getVientoKmh() {
		return vientoKmh;
	}

	public void setVientoKmh(Double vientoKmh) {
		this.vientoKmh = vientoKmh;
	}

	public String getVientoDireccion() {
		return vientoDireccion;
	}

	public void setVientoDireccion(String vientoDireccion) {
		this.vientoDireccion = vientoDireccion;
	}

	public String getCorriente() {
		return corriente;
	}

	public void setCorriente(String corriente) {
		this.corriente = corriente;
	}
}
