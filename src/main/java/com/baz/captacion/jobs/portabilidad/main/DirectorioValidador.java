package com.baz.captacion.jobs.portabilidad.main;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import com.baz.adn.configuracion.Propiedades;
import com.baz.captacion.jobs.commons.utilidades.ConstantesCommons;
import com.baz.captacion.jobs.commons.utilidades.UtilidadesCommons;
import com.baz.captacion.jobs.portabilidad.utils.Constantes;
import com.baz.captacion.jobs.portabilidad.utils.UtilidadesBD;
import com.baz.captacion.jobs.portabilidad.service.KafkaConsumerService;

public class DirectorioValidador {

	public static void main(String[] args ) {

		long tiempoInicio = System.currentTimeMillis();

		// Logs cambio de directorio para acceder a properties y resources
		String userDirActual = System.getProperty("user.dir"); 
		String mensaje = "***** Directorio del usuario actual: " + userDirActual + " *****";   
		// Validar ruta actual en que se esta ejecutando el jar
		userDirActual = UtilidadesCommons.obtenerUserDir(userDirActual);
		// Setear en jboss.server.base.dir el directorio base de ejecucion
		System.setProperty(ConstantesCommons.DIR_CONFIG_BASE, userDirActual);
		// Verificacion de directorio cambiado
		UtilidadesCommons.escribirMensajeEnLog(mensaje);
		mensaje = "***** Directorio modificado a: " + userDirActual + " *****" ;  
		UtilidadesCommons.escribirMensajeEnLog(mensaje);

		// Inicia proceso
		mensaje = "***** INICIANDO PROCESO  DE VALIDACION *****";  
		UtilidadesCommons.escribirMensajeEnLog(mensaje); 
		
		UtilidadesCommons.escribirMensajeEnLog("PRUEBA DE CONEXION A BD PARA TABLA DE PORTABILIDAD");
		verificaConexionBD(Constantes.CONEXIONBD, Constantes.USUARIOBD, Constantes.CONTRASENIABD);

		UtilidadesCommons.escribirMensajeEnLog("PRUEBA DE CONEXION A BD PARA TABLA DE PARAMETROS");
		verificaConexionBD(Constantes.CONEXIONBD_PARAMETROS, 
				Constantes.USUARIOBD_PARAMETROS, Constantes.CONTRASENIABD_PARAMETROS);

		UtilidadesCommons.escribirMensajeEnLog("PRUEBA DE CONEXION A TOPICOS");
		KafkaConsumerService.listarTopicosYConsumir("BAZ.CBS.CAPTACION.PF.OPFIN.PORTASOLICITUD");
		KafkaConsumerService.listarTopicosYConsumir("BAZ.CBS.CAPTACION.PF.OPFIN.PORTARECEPCION");

		mensaje = "***** Fin del proceso *****";	
		UtilidadesCommons.escribirMensajeEnLog(mensaje);

		long tiempoFin = System.currentTimeMillis();
		long tiempoEjecucionMillis = tiempoFin - tiempoInicio;
		double tiempoEjecucionSegundos = tiempoEjecucionMillis / Constantes.MIL;
		UtilidadesCommons.escribirMensajeEnLog("Tiempo de ejecución: " + tiempoEjecucionSegundos + " segundos");
	}
	
	private static void verificaConexionBD(String conexion, String usuario, String contrasenia) {

		// Crear una instancia de Propiedades
		Propiedades properties = new Propiedades();
		Connection conexionBD = null;
		String cadenaConexionBD = null;
		String usuarioBD = null;
		String contraseniaBD = null;

		try {
			cadenaConexionBD = properties.obtenValorParametro(
					Constantes.PROPERTIES_SECCION_BASE_DATOS, 
					conexion);
			usuarioBD = properties.obtenValorParametro(
					Constantes.PROPERTIES_SECCION_BASE_DATOS, 
					usuario);
			contraseniaBD = properties.obtenValorParametro(
					Constantes.PROPERTIES_SECCION_BASE_DATOS, 
					contrasenia);
		} 
		catch (IllegalArgumentException e) {
			String mensajeError = "Ocurrió un problema al obtener propiedades de conexion: " + e.getMessage();
			UtilidadesCommons.escribirMensajeEnLog(mensajeError);
		}
		try {
			conexionBD = DriverManager.getConnection(cadenaConexionBD, usuarioBD, contraseniaBD);
			if(!conexionBD.isClosed()) {
				UtilidadesCommons.escribirMensajeEnLog("Conexion establecida con exito");
			} 
			else {
				UtilidadesCommons.escribirMensajeEnLog("No se pudo establecer la conexión: " + conexionBD.toString());
			}
		} 
		catch (SQLException e) {
			UtilidadesCommons.escribirMensajeEnLog("Error al intentar conectar: " + e.getMessage());
		} 
		finally {
			if (conexionBD != null) {
				UtilidadesBD.cerrarConexionBd(conexionBD, null);
			}
		}
	}

}
