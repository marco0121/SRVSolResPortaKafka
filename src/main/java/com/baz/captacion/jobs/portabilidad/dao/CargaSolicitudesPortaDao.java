package com.baz.captacion.jobs.portabilidad.dao;

import java.sql.Array;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.baz.adn.configuracion.Propiedades;
import com.baz.captacion.jobs.commons.model.Response;
import com.baz.captacion.jobs.commons.utilidades.UtilidadesCommons;
import com.baz.captacion.jobs.portabilidad.utils.Constantes;
import com.baz.captacion.jobs.portabilidad.utils.EntResponseBD;
import com.baz.captacion.jobs.portabilidad.utils.UtilidadesBD;

public final class CargaSolicitudesPortaDao {

	private static final Logger LOGGER = Logger.getLogger(CargaSolicitudesPortaDao.class.getName());
	private static final String CO = "PA_CODIGOOPERACION";
	private static final String MENSAJE = "PA_MENSAJE";

	/**
	 * 
	 * Descripcion del metodo: Constructor vacio para instanciar la clase
	 * 
	 */
	private CargaSolicitudesPortaDao() {
		super();
	}

	/**
	 * 
	 * Descripcion del metodo: Inserta un array de SQL.
	 * 
	 * @author 10050796
	 * 
	 * @param sqlArray : Array
	 * @param conexionBd : Connection
	 * @param cadenaDefinicionSp : String
	 * 
	 * @return EntResponseBD : reportepotabilidad.utils.EntResponseBD
	 * 
	 */
	public static EntResponseBD insertarArraySql(Array sqlArray, Connection conexionBd, 
			String cadenaDefinicionSp, String nombreArchivo) {
		EntResponseBD response = new EntResponseBD();
		CallableStatement cs = null;
		try {
			// Preparar la llamada del SP
			cs = conexionBd.prepareCall(cadenaDefinicionSp);
			cs.setObject("PA_SOLIPORTA", sqlArray, Types.ARRAY);
			cs.registerOutParameter(CO, Types.INTEGER);
			cs.registerOutParameter(MENSAJE, Types.VARCHAR);
			cs.registerOutParameter("PA_REG_INSERTADOS", Types.INTEGER);
			cs.registerOutParameter("PA_REG_FALLIDOS", Types.INTEGER);
			cs.execute();
			// Llenar objeto response con las variables OUT que devuelve el SP
			response = new EntResponseBD(
					nombreArchivo, 
					cs.getInt(CO), 
					cs.getString(MENSAJE),
					cs.getInt("PA_REG_INSERTADOS"), 
					cs.getInt("PA_REG_FALLIDOS"));
		} 
		catch (SQLException e) {
			String mensaje = "Ocurrió un problema al ejecutar el CallableStatement del SP: " + e.getMessage();
			UtilidadesCommons.escribirMensajeEnLog(mensaje);
			response = new EntResponseBD(nombreArchivo, Constantes.CERO, 
					"Ocurrió un problema al ejecutar el CallableStatement del SP: " + e.getMessage(), 0, 0);
			LOGGER.log(Level.WARNING, "Ocurrió un problema al ejecutar el CallableStatement del SP: {0}", e.getMessage());
		} 
		finally {
			UtilidadesBD.cerrarCallableStatement(cs, null);
		}
		return response;
	}

	/**
	 * 
	 * Descripcion del metodo: Trunca tabla temporal.
	 * 
	 * @author 10050796
	 * 
	 * @param claveSp : String
	 * 
	 * @return Response : commons.model.Response
	 * 
	 */
	public static Response truncarTabla(String claveSp) {
		Response response = new Response();
		Propiedades properties = new Propiedades();
		CallableStatement cs = null;
		Connection conexion = null;
		String cadenaConexionBD = null;
		String usuarioBD = null;
		String contraseniaBD = null;
		String sp = null;
		try {
			cadenaConexionBD = properties.obtenValorParametro(
					Constantes.PROPERTIES_SECCION_BASE_DATOS, 
					Constantes.CONEXIONBD);
			usuarioBD = properties.obtenValorParametro(
					Constantes.PROPERTIES_SECCION_BASE_DATOS, 
					Constantes.USUARIOBD);
			contraseniaBD = properties.obtenValorParametro(
					Constantes.PROPERTIES_SECCION_BASE_DATOS, 
					Constantes.CONTRASENIABD);
			sp = properties.obtenValorParametro(
					Constantes.PROPERTIES_SECCION_BASE_DATOS, claveSp);
		} 
		catch (IllegalArgumentException e) {
			String mensajeError = "Ocurrió un problema al obtener propiedades de conexion a base de datos: " + e.getMessage();
			UtilidadesCommons.escribirMensajeEnLog(mensajeError);
		}
		try {
			conexion = DriverManager.getConnection(cadenaConexionBD, usuarioBD, contraseniaBD);
			cs = conexion.prepareCall(sp);
			cs.registerOutParameter(CO, Types.INTEGER);
			cs.registerOutParameter(MENSAJE, Types.VARCHAR);
			cs.execute();
			int codigoOperacion = cs.getInt(CO);
			String mensaje = cs.getString(MENSAJE);
			response = new Response(codigoOperacion, mensaje);
		} 
		catch (SQLException e) {
			String mensajeError = "Ocurrió un problema al ejecutar truncar tabla: " + e.getMessage();
			UtilidadesCommons.escribirMensajeEnLog(mensajeError);
			LOGGER.log(Level.WARNING, mensajeError, e);
			response = new Response(Constantes.CERO, mensajeError);
		} 
		finally {
			UtilidadesBD.cerrarCallableStatement(cs, null);
			UtilidadesBD.cerrarConexionBd(conexion, "");
		}
		return response;
	}

	/**
	 * 
	 * Descripcion del metodo: Trunca tabla temporal.
	 * 
	 * @author 10050796
	 * 
	 * @param claveSp : String
	 * 
	 * @return Response : commons.model.Response
	 * 
	 */
	public static EntResponseBD realizarMerge(String claveSp) {
		EntResponseBD response = new EntResponseBD();
		Propiedades properties = new Propiedades();
		CallableStatement cs = null;
		Connection conexion = null;
		String cadenaConexionBD = null;
		String usuarioBD = null;
		String contraseniaBD = null;
		String sp = null;
		try {
			cadenaConexionBD = properties.obtenValorParametro(
					Constantes.PROPERTIES_SECCION_BASE_DATOS, 
					Constantes.CONEXIONBD);
			usuarioBD = properties.obtenValorParametro(
					Constantes.PROPERTIES_SECCION_BASE_DATOS, 
					Constantes.USUARIOBD);
			contraseniaBD = properties.obtenValorParametro(
					Constantes.PROPERTIES_SECCION_BASE_DATOS, 
					Constantes.CONTRASENIABD);
			sp = properties.obtenValorParametro(
					Constantes.PROPERTIES_SECCION_BASE_DATOS, claveSp);
		} 
		catch (IllegalArgumentException e) {
			String mensajeError = "Ocurrió un problema al obtener propiedades de conexion: " + e.getMessage();
			UtilidadesCommons.escribirMensajeEnLog(mensajeError);
		}
		try {
			conexion = DriverManager.getConnection(cadenaConexionBD, usuarioBD, contraseniaBD);
			cs = conexion.prepareCall(sp);
			cs.registerOutParameter(Constantes.UNO, Types.INTEGER);
			cs.registerOutParameter(Constantes.DOS, Types.VARCHAR);
			cs.registerOutParameter(Constantes.TRES, Types.INTEGER);
			cs.registerOutParameter(Constantes.CUATRO, Types.INTEGER);
			cs.execute();
			int codigoOperacion = cs.getInt(Constantes.UNO);
			String mensaje = cs.getString(Constantes.DOS);
			int registrosInsertados = cs.getInt(Constantes.TRES);
			int registrosNoInsertados = cs.getInt(Constantes.CUATRO);
			response = new EntResponseBD(null, codigoOperacion, mensaje, registrosInsertados, registrosNoInsertados);

		} 
		catch (SQLException e) {
			String mensajeError = "Ocurrió un problema al ejecutar merge de tabla: " + e.getMessage();
			UtilidadesCommons.escribirMensajeEnLog(mensajeError);
			LOGGER.log(Level.WARNING, mensajeError, e);
			response = new EntResponseBD(null, Constantes.CERO, mensajeError, 0, 0);
		} 
		finally {
			UtilidadesBD.cerrarCallableStatement(cs, null);
			UtilidadesBD.cerrarConexionBd(conexion, null);
		}
		return response;
	}

	public static List<String> realizarConsultaParametros(String parametro) {
		List<String> resultadoConsulta = new ArrayList<>();
		Propiedades properties = new Propiedades();
		Connection conexionBd = null;
		CallableStatement cs = null;
		String cadenaConexionBD = null;
		String usuarioBD = null;
		String contraseniaBD = null;
		String sp = null;

		try {
			cadenaConexionBD = properties.obtenValorParametro(
					Constantes.PROPERTIES_SECCION_BASE_DATOS, 
					Constantes.CONEXIONBD_PARAMETROS);
			usuarioBD = properties.obtenValorParametro(
					Constantes.PROPERTIES_SECCION_BASE_DATOS, 
					Constantes.USUARIOBD_PARAMETROS);
			contraseniaBD = properties.obtenValorParametro(
					Constantes.PROPERTIES_SECCION_BASE_DATOS, 
					Constantes.CONTRASENIABD_PARAMETROS);
			sp = properties.obtenValorParametro(
					Constantes.PROPERTIES_SECCION_BASE_DATOS, Constantes.SP_00004);
		} 
		catch (IllegalArgumentException e) {
			String mensajeError = "Ocurrió un problema al obtener propiedades de conexion: " + e.getMessage();
			UtilidadesCommons.escribirMensajeEnLog(mensajeError);
		}
		try {
			conexionBd = DriverManager.getConnection(cadenaConexionBD, usuarioBD, contraseniaBD);
			cs = conexionBd.prepareCall(sp);
			cs.setNString(Constantes.UNO, parametro);
			cs.registerOutParameter(Constantes.DOS, Types.INTEGER);
			cs.registerOutParameter(Constantes.TRES, Types.VARCHAR);
			cs.registerOutParameter(Constantes.CUATRO, Types.VARCHAR);
			cs.registerOutParameter(Constantes.CINCO, Types.REF_CURSOR);
			cs.execute();

			UtilidadesCommons.escribirMensajeEnLog("Codigo Operacion: " + cs.getInt(Constantes.DOS));
			UtilidadesCommons.escribirMensajeEnLog("Mensaje: " + cs.getNString(Constantes.TRES));
			UtilidadesCommons.escribirMensajeEnLog("Detalle mensaje: " + cs.getNString(Constantes.CUATRO));

			try (ResultSet rs = (ResultSet) cs.getObject(Constantes.CINCO)) {
				while (rs != null && rs.next()) {
					resultadoConsulta.add(rs.getString(Constantes.TRES));
				}
			}
			if(cs.getInt(Constantes.DOS) == Constantes.UNO) {
				UtilidadesCommons.escribirMensajeEnLog("Consulta de parametro " + parametro 
						+ " con resultado: " + resultadoConsulta.get(0));
			}
		} 
		catch (SQLException e) {
			String mensajeError = "Ocurrió un problema al ejecutar la consulta de la tabla de parametros: " + e.getMessage();
			UtilidadesCommons.escribirMensajeEnLog(mensajeError);
			LOGGER.log(Level.WARNING, mensajeError, e);
			e.printStackTrace();
		} 
		finally {
			UtilidadesBD.cerrarCallableStatement(cs, null);
			UtilidadesBD.cerrarConexionBd(conexionBd, null);
		}
		return resultadoConsulta;
	}

}
