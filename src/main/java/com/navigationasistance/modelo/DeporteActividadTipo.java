package com.navigationasistance.modelo;

// POJO simple (sin anotaciones JPA): tabla deporte.actividad_tipo, acceso solo con JdbcTemplate.
public class DeporteActividadTipo {

	private Integer id;
	private String codigo;
	private String nombre;
	private String medio;
	private Boolean activo;

	public DeporteActividadTipo() {
		// Constructor por defecto
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getMedio() {
		return medio;
	}

	public void setMedio(String medio) {
		this.medio = medio;
	}

	public Boolean getActivo() {
		return activo;
	}

	public void setActivo(Boolean activo) {
		this.activo = activo;
	}
}
