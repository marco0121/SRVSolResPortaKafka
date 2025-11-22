package com.baz.captacion.jobs.commons.excepciones;

public class PropiedadesExcepcion extends Exception {

	private static final long serialVersionUID = 1L;

	/**
	 * Metodo que genera la excepcion PropiedadesExcepcion 
	 * con el mensaje que es pasado como parametro
	 * @param mensaje Mensaje para generar la excepcion
	 */
	public PropiedadesExcepcion(String mensaje) {
		super(mensaje);
	}

	/**
	 * Metodo que genera la excepcion en base al mensaje y el objeto
	 * Throwable que son pasados como parametros
	 * @param mensaje Mensaje para generar la excepcion
	 * @param e Parametro de tipo Throwable
	 */
	public PropiedadesExcepcion(String mensaje, Throwable e) {
		super(mensaje, e);
	}
}
