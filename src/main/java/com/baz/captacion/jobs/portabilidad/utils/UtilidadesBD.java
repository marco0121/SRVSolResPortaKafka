package com.baz.captacion.jobs.portabilidad.utils;

import java.sql.Array;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Struct;
import java.util.logging.Level;
import java.util.logging.Logger;
import oracle.jdbc.OracleConnection;

import com.baz.captacion.jobs.commons.utilidades.UtilidadesCommons;

/**
 * 
 * Descripcion de la clase: Contiene metodos para la conexion de la DB.
 * 
 * @author 10050796
 * 
 * Fecha: 25/09/2024
 * 
 * @version 0.0.1
 * 
 */
public final class UtilidadesBD {

	private static final Logger LOGGER = Logger.getLogger(UtilidadesBD.class.getName());

	/**
	 * 
	 * Descripcion del metodo: Constructor vacio para instanciar la clase
	 * 
	 */
	private UtilidadesBD() {
		super();
	}

	/**
	 * Metodo que obtiene una conexion a la base de datos
	 * 
	 * @param cadenaConexionOracle Cadena de conexion
	 * @param usr                  Usuario de la BD
	 * @param contra               Password de la BD
	 * @return
	 * @throws SQLException
	 */
	public static Connection obtenerConexionBd(String cadenaConexionOracle, String usr, String contra)
			throws SQLException {

		return DriverManager.getConnection(cadenaConexionOracle.trim(), usr.trim(), contra.trim());

	}

	/**
	 * 
	 * Descripcion del metodo: Metodo que cierra la conexion a la base de datos.
	 * 
	 * @author 10050796
	 * 
	 * @param conexionBd : Connection
	 * @param mensajeErrUsuario : String
	 * 
	 * @return void
	 * 
	 */
	public static void cerrarConexionBd(Connection conexionBd,	String mensajeErrUsuario) {

		try {

			// Validar que la instancia de Connection no sea null
			if (conexionBd != null) {

				conexionBd.close();

			}

		} 
		catch (SQLException e) {

			// Mensaje para identificar el error
			String detalleMensaje = "No fue posible cerrar la conexión a la base de datos: ";
			UtilidadesCommons.escribirMensajeEnLog(detalleMensaje + mensajeErrUsuario + e); 
			LOGGER.log(Level.SEVERE,Constantes.TIPO_ESTATUS_ERROR,e);

		}

	}

	/**
	 * 
	 * Descripcion del metodo: Metodo que crea el SQL Array en base al nombre de la tabla anidada que se
	 * encuentra definida en BD y la conexion viva de la BD.
	 * 
	 * @author 10050796
	 * 
	 * @param conexionBd : Connection
	 * @param arregloObjetosStruct : Struct[]
	 * @param nombreTipoTablaAnidada : String
	 * 
	 * @return Array
	 * @throws SQLException
	 * 
	 */
	public static Array crearSqlArray(Connection conexionBd, Struct[] arregloObjetosStruct,
			String nombreTipoTablaAnidada) throws SQLException {

		return ((OracleConnection) conexionBd).createOracleArray(nombreTipoTablaAnidada, arregloObjetosStruct);

	}

	/**
	 * 
	 * Descripcion del metodo: Metodo que se encarga de cerrar la instancia de CallableStatement.
	 * 
	 * @author 10050796
	 * 
	 * @param cs : CallableStatement
	 * @param mensajeErrUsuario : String
	 * 
	 * @return void
	 * 
	 */
	public static void cerrarCallableStatement(CallableStatement cs, String mensajeErrUsuario) {

		try {

			if (cs != null) {

				cs.close();

			}

		} 
		catch (SQLException e) {

			String detalleMensaje = "No fue posible cerrar la instancia CallableStatement.";
			UtilidadesCommons.escribirMensajeEnLog(detalleMensaje + mensajeErrUsuario + e); 
			LOGGER.log(Level.SEVERE,Constantes.TIPO_ESTATUS_ERROR,e);

		}

	}

}
