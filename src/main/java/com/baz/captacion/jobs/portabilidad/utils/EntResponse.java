package com.baz.captacion.jobs.portabilidad.utils;

/**
 * Clase EntResponse
 * 
 * Clase que almacena los datos del response de los servicios
 *
 * @author Marco Antonio Lara de la Cruz
 * @version 1.0
 */
public class EntResponse {
	private String mensaje;
	private Object datosSalida;
	private int codigoOperacion;
	private String tipoMensaje;
	private String detalleMensaje;

	/**
	 * Constructor
	 * 
	 * @param codigoOperacion
	 * @param tipoMensaje
	 * @param mensaje
	 * @param detalleMensaje
	 * @param datosSalida
	 */

	public EntResponse(int codigoOperacion, String tipoMensaje, String mensaje, String detalleMensaje,
			Object datosSalida) {
		if (datosSalida == null) {
			datosSalida = "";
		}
		this.mensaje = mensaje;
		this.datosSalida = datosSalida;
		this.codigoOperacion = codigoOperacion;
		this.tipoMensaje = tipoMensaje;
		this.detalleMensaje = detalleMensaje;

	}

	/**
	 * Constructor
	 */
	public EntResponse() {
		super();
	}

	/**
	 * @return the mensaje
	 */
	public String getMensaje() {
		return mensaje;
	}

	/**
	 * @param mensaje the mensaje to set
	 */
	public void setMensaje(String mensaje) {
		this.mensaje = mensaje;
	}

	/**
	 * @return the datosSalida
	 */
	public Object getDatosSalida() {
		return datosSalida;
	}

	/**
	 * @param datosSalida the datosSalida to set
	 */
	public void setDatosSalida(Object datosSalida) {
		this.datosSalida = datosSalida;
	}

	/**
	 * @return the codigoOperacion
	 */
	public int getCodigoOperacion() {
		return codigoOperacion;
	}

	/**
	 * @param codigoOperacion the codigoOperacion to set
	 */
	public void setCodigoOperacion(int codigoOperacion) {
		this.codigoOperacion = codigoOperacion;
	}

	/**
	 * @return the tipoMensaje
	 */
	public String getTipoMensaje() {
		return tipoMensaje;
	}

	/**
	 * @param tipoMensaje the tipoMensaje to set
	 */
	public void setTipoMensaje(String tipoMensaje) {
		this.tipoMensaje = tipoMensaje;
	}

	/**
	 * @return the detalleMensaje
	 */
	public String getDetalleMensaje() {
		return detalleMensaje;
	}

	/**
	 * @param detalleMensaje the detalleMensaje to set
	 */
	public void setDetalleMensaje(String detalleMensaje) {
		this.detalleMensaje = detalleMensaje;
	}

	@Override
	public String toString() {
		return "EntResponse [mensaje=" + mensaje + ", datosSalida=" + datosSalida + ", codigoOperacion="
				+ codigoOperacion + ", tipoMensaje=" + tipoMensaje + ", detalleMensaje=" + detalleMensaje + "]";
	}

}
