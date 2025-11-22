package com.baz.captacion.jobs.commons.model;

/**
 * Clase EntResponse
 * 
 * Almacena datos del response que se regresan en cada uno de lo servicios
 *
 * @author Marco Antonio Lara de la Cruz
 * @version 1.0
 */
public class Response {

	// Propiedades privadas de la clase
	private int codigoOperacion;
	private String mensaje;

	/**
	 * Constructor
	 * 
	 * @param codigoOperacion
	 * @param tipoMensaje
	 * @param mensaje
	 * @param detalleMensaje
	 * @param datosSalida
	 */
	public Response(int codigoOperacion, String mensaje) {

		this.codigoOperacion = codigoOperacion;
		this.mensaje = mensaje;
	}

	public Response() {
		super();
	}

	public int getCodigoOperacion() {
		return codigoOperacion;
	}

	public void setCodigoOperacion(int codigoOperacion) {
		this.codigoOperacion = codigoOperacion;
	}

	public String getMensaje() {
		return mensaje;
	}

	public void setMensaje(String mensaje) {
		this.mensaje = mensaje;
	}

	@Override
	public String toString() {
		return "Response [Codigo de operacion = " + codigoOperacion + ", Mensaje = " + mensaje + "]";
	}
}
