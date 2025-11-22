package com.baz.captacion.jobs.commons.utilidades;

import java.io.File;

import com.bancoazteca.captacion.log.cntrl.LogueoConsola;
import com.bancoazteca.captacion.log.cntrl.LogueoDetalle;

/**
 * @author Marco Antonio Lara de la Cruz
 * @version 0.0.1
 *
 */
public class UtilidadesCommons {

	/**
	 * Constructor por defecto sin parametros
	 */
	UtilidadesCommons() {
		// Constructor por defecto sin parametros
	}

	/**
	 * Convierte el objeto a una cadena
	 * 
	 * @param e Excepcion generada
	 * @return Devuelve la cadena del objeto
	 */
	public static String getMessageException(Exception e) {

		// Se valida si la excepcion es null
		if (e != null) {
			return e.toString();
		} 
		else {
			// Si la excepcion es null regresa un mensaje por defecto
			return "La excepcion es null";
		}
	}

	/**
	 * 
	 * @param userDir
	 * @return
	 */
	public static String obtenerUserDir(String userDir) {
		// Validar ruta en que se está ejecutando el jar
		if ("/home/rcbatch".equals(userDir)) {
			return (userDir + File.separator + "SRVreportedashsolicporta").replace("/", File.separator).trim();
		} 
		else {
			//return "/home/rcbatch/SRVreportedashsolicporta".replace("/", File.separator).trim();
			return userDir;
		}
	}

	/**
	 * Metodo que escribe en el log el mensaje
	 * que se pasa como parametro
	 * 
	 * @param mensaje Mensaje a escribir
	 */
	public static void escribirMensajeEnLog(String mensaje) {
		LogueoDetalle.logInfo(mensaje);
		LogueoConsola.logInfo(mensaje);
	}

}
