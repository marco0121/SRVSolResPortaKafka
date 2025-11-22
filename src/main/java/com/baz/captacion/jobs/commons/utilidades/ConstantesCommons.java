package com.baz.captacion.jobs.commons.utilidades;

/**
 * Clase que almacena las constantes que son comunes
 * en cada proyecto.
 * 
 * @author Marco Antonio Lara de la Cruz
 * @version 0.0.1
 *
 */
public final class ConstantesCommons {

	public static final String PROPERTIES_SECCION_BASE_DATOS = "basedatos";

	// Constantes para conectar nuevo jdbc bd
	public static final String DIR_CONFIG_BASE = "jboss.server.base.dir";
	public static final String RUTA_CONFIG = "config";

	public static final String TIPO_MENSAJE_ERROR = "ERROR";

	public static final String PROPERTIES_SECCION_SERVIDOR_CORREO = "servidor.correo";

	/* Clase que almacena los caracteres mas comunes
	 * que se ocupan en cada uno de los proyectos
	 */
	public static final class CARACTERES {
		public static final String VACIO = "";
		public static final String PUNTO = ".";

		private CARACTERES() {
			// code
		}

	}

	/* Nombres de las propiedades que almacenan la configuracion 
	 * del servidor de correo
	 */
	public static final String MAILHOST = "mail.smtp.host";
	public static final String MAILPORT = "mail.smtp.port";
	public static final String MAILCONTIMEOUT = "mail.smtp.connectiontimeout";
	public static final String MAILTIMETOUT = "mail.smtp.timeout";

	/**
	 * Constructor por defecto sin parametros
	 */
	private ConstantesCommons() {
		// Constructor por defecto sin parametros
	}

}
