package com.baz.captacion.jobs.portabilidad.utils;

/**
 * 
 * Descripcion de la clase: Almacena datos del response.
 * 
 * @author 10050796
 * 
 * Fecha: 25/09/2024
 * 
 * @version 0.0.1
 * 
 */
public class EntResponseBD {

	private String nombreArchivo;
	private int codigoOperacion;
	private String mensaje;
	private int conteoUno;
	private int conteoDos;

	/**
	 * 
	 * Descripcion del metodo: Constructor para instanciar la clase
	 * 
	 * @author 10050796
	 * 
	 * @param mensaje : String
	 * @param codigoOperacion : int
	 * @param detalleMensaje : String
	 * @param conteoTotalInserciones : int
	 * @param conteoTotalDuplicados : int
	 * 
	 */
	public EntResponseBD(String nombreArchivo, int codigoOperacion, String mensaje, int conteoUno, int conteoDos) {

		this.nombreArchivo = nombreArchivo;
		this.mensaje = mensaje;
		this.codigoOperacion = codigoOperacion;
		this.conteoUno = conteoUno;
		this.conteoDos = conteoDos;

	}

	public EntResponseBD() {
		super();
	}

	public String getNombreArchivo() {
		return nombreArchivo;
	}

	public void setNombreArchivo(String nombreArchivo) {
		this.nombreArchivo = nombreArchivo;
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

	public int getConteoUno() {
		return conteoUno;
	}

	public void setConteoUno(int conteoUno) {
		this.conteoUno = conteoUno;
	}

	public int getConteoDos() {
		return conteoDos;
	}

	public void setConteoDos(int conteoDos) {
		this.conteoDos = conteoDos;
	}

	@Override
	public String toString() {
		return "Response [Nombre del archivo: " + nombreArchivo + ", Codigo de operacion: " + codigoOperacion + ", Mensaje: "
				+ mensaje + ", Conteo uno: " + conteoUno
				+ ", Conteo dos: " + conteoDos + "]";
	}


}

