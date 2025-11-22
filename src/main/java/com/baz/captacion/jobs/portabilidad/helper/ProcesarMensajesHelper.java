package com.baz.captacion.jobs.portabilidad.helper;

import java.time.LocalDate;
import java.util.regex.Pattern;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;

import com.baz.adn.configuracion.Propiedades;
import com.baz.captacion.jobs.portabilidad.utils.Constantes;

public final class ProcesarMensajesHelper {

	private static final Pattern DIGIT_PATTERN = Pattern.compile(Constantes.COINCIDIR_DIGITO);

	/**
	 * 
	 * Descripcion del metodo: Constructor vacio para instanciar la clase
	 * 
	 */
	private ProcesarMensajesHelper() {
		super();
	}

	/**
	 * 
	 * Descripcion del metodo: Crea un Map con los datos de conexion del properties
	 * 
	 * @author 10050796
	 * 
	 * @param seccionDefinicionObjeto : String
	 * @param descripcionObjetoBd : String
	 * @param descripcionTablaBd : String
	 * @param claveSp : String
	 * @param seccionCredencialesBD : String
	 * 
	 * @return Map<String, String>
	 * 
	 */
	public static Map<String, String> obtenerPropiedadesBd(String seccionDefinicionObjetos, String descripcionObjetoBd,
			String descripcionTablaBd, String claveSp, String seccionCredencialesBD) {
		Map<String, String> mapPropiedades = new HashMap<>(); 
		Propiedades propiedades = new Propiedades(); 
		// Cadena de conexion
		String cadenaConexionOracle = String 
				.valueOf(propiedades.obtenValorParametro(seccionCredencialesBD, Constantes.CONEXIONBD));
		// Usuario de BD
		String usrBd = String
				.valueOf(propiedades.obtenValorParametro(seccionCredencialesBD, Constantes.USUARIOBD));
		// Contrasenia de BD
		String contraBd = String
				.valueOf(propiedades.obtenValorParametro(seccionCredencialesBD, Constantes.CONTRASENIABD));
		// Obtener el nombre del tipo objeto en el properties
		String objectTypeName = String
				.valueOf(propiedades.obtenValorParametro(seccionDefinicionObjetos, descripcionObjetoBd));
		// Obtener el nombre de la tabla anidada en el properties
		String nestedTableTypeName = String
				.valueOf(propiedades.obtenValorParametro(seccionDefinicionObjetos, descripcionTablaBd));
		// Obtener la definicion del SP en el properties
		String cadenaDefinicionSp = String
				.valueOf(propiedades.obtenValorParametro(Constantes.PROPERTIES_SECCION_BASE_DATOS, claveSp));
		// Parametros encontrados en el properties
		mapPropiedades.put(Constantes.CONEXIONBD, cadenaConexionOracle.trim());
		mapPropiedades.put(Constantes.USUARIOBD, usrBd.trim());
		mapPropiedades.put(Constantes.CONTRASENIABD, contraBd.trim());
		mapPropiedades.put(Constantes.DESCRIPCION_OBJETO, objectTypeName.trim());
		mapPropiedades.put(Constantes.DESCRIPCION_TABLA, nestedTableTypeName.trim());
		mapPropiedades.put(Constantes.DEFINICION_SP, cadenaDefinicionSp.trim());
		mapPropiedades.put(Constantes.DEFINICION_SP2, cadenaDefinicionSp.trim());

		return mapPropiedades;
	}

	public static Object[] crearArregloDeObjetosConsumerNormativo(Map<Integer, String> linea, int longitud) {

		// Arreglo de objetos
		Object[] arregloDeObjetos = new Object[longitud];

		// En posicion 0 se encuentra FC_NUMERO_CUENTA
		String datoUno = linea.get(Constantes.CERO).trim();
		arregloDeObjetos[Constantes.CERO] = esNulo(datoUno);

		// En posicion 1 se encuentra FC_FECHA_APERTURA  
		String datoDos = linea.get(Constantes.UNO).trim();
		arregloDeObjetos[Constantes.UNO] = formatearfechaConsumer(datoDos);

		// En posicion 2 se encuentra FC_COD_PRODUCTO 
		String datoTres = linea.get(Constantes.DOS).trim();
		arregloDeObjetos[Constantes.DOS] = esNulo(datoTres);

		// En posicion 3 se encuentra FC_ID_ALNOVA 
		String datoCuatro = linea.get(Constantes.TRES).trim();
		arregloDeObjetos[Constantes.TRES] = esNulo(datoCuatro);

		// En posicion 4 se encuentra FC_CLIENTE_UNICO 
		String datoCinco = linea.get(Constantes.CUATRO).trim();
		arregloDeObjetos[Constantes.CUATRO] = esNulo(datoCinco);

		// En posicion 5 se encuentra FC_NOMBRE 
		String datoSeis = linea.get(Constantes.CINCO).trim();
		arregloDeObjetos[Constantes.CINCO] = esNulo(datoSeis);

		// En posicion 6 se encuentra FC_APELLIDO_PATERNO 
		String datoSiete = linea.get(Constantes.SEIS).trim();
		arregloDeObjetos[Constantes.SEIS] = datoSiete;

		// En posicion 7 se encuentra FC_APELLIDO_MATERNO 
		String datoOcho = linea.get(Constantes.SIETE).trim();
		arregloDeObjetos[Constantes.SIETE] = esNulo(datoOcho);

		// En posicion 8 se encuentra FC_NAC_CLIENTE 
		String datoNueve = linea.get(Constantes.OCHO).trim();
		arregloDeObjetos[Constantes.OCHO] =formatearfechaConsumer(datoNueve);

		// En posicion 9 se encuentra FC_SOL_RECEPCION 
		String datoDiez = linea.get(Constantes.NUEVE).trim();
		arregloDeObjetos[Constantes.NUEVE] = formatearfechaConsumer(datoDiez);

		// En posicion 10 se encuentra FC_TIPO_PORTABILIDAD  
		String datoOnce = linea.get(Constantes.DIEZ).trim();
		arregloDeObjetos[Constantes.DIEZ] = esNulo(datoOnce);

		// En posicion 11 se encuentra FC_ESTATUS_PORTABILIDAD  
		String datoDoce = linea.get(Constantes.ONCE).trim();
		arregloDeObjetos[Constantes.ONCE] = esNulo(datoDoce);

		// En posicion 12 se encuentra FC_FECHA_CANCELACION  
		String datoTrece = linea.get(Constantes.DOCE).trim();
		arregloDeObjetos[Constantes.DOCE] = formatearfechaConsumer(datoTrece);

		// En posicion 13 se encuentra FC_FECHA_ACEPTACION  
		String datoCatorce = linea.get(Constantes.TRECE).trim();
		arregloDeObjetos[Constantes.TRECE] = formatearfechaConsumer(datoCatorce);

		// En posicion 14 se encuentra FC_FECHA_RECHAZO  
		String datoQuince = linea.get(Constantes.CATORCE).trim();
		arregloDeObjetos[Constantes.CATORCE] = formatearfechaConsumer(datoQuince);

		// En posicion 15 se encuentra FC_MOTIVO_RECHAZO  
		String datoDieciseis = linea.get(Constantes.QUINCE).trim();
		arregloDeObjetos[Constantes.QUINCE] = esNulo(datoDieciseis);

		// En posicion 16 se encuentra FC_CLAVE_BANCO_SALIDA  
		String datoDiecisiete = linea.get(Constantes.DIECISEIS).trim();
		arregloDeObjetos[Constantes.DIECISEIS] = esNulo(datoDiecisiete);

		// En posicion 17 se encuentra FC_CLAVE_BANCO_ENTRADA  
		String datoDieciocho = linea.get(Constantes.DIECISIETE).trim();
		arregloDeObjetos[Constantes.DIECISIETE] = esNulo(datoDieciocho);

		// En posicion 18 se encuentra FC_CANAL_OPERACION  
		String datoDiecinueve = linea.get(Constantes.DIECIOCHO).trim();
		arregloDeObjetos[Constantes.DIECIOCHO] = esNulo(datoDiecinueve);

		// En posicion 19 se encuentra FC_NUMERO_EMPLEADO  
		String datoVeinte = linea.get(Constantes.DIECINUEVE).trim();
		arregloDeObjetos[Constantes.DIECINUEVE] = esNulo(datoVeinte);

		// En posicion 20 se encuentra FC_RFC  
		String datoVeintiuno = linea.get(Constantes.VEINTE).trim();
		arregloDeObjetos[Constantes.VEINTE] = esNulo(datoVeintiuno);

		// En posicion 21 se encuentra FC_CURP  
		String datoVeintidos = linea.get(Constantes.VEINTIUNO).trim();
		arregloDeObjetos[Constantes.VEINTIUNO] = esNulo(datoVeintidos);

		// En posicion 22 se encuentra FC_TELEFONO_CELULAR  
		String datoVeintitres = linea.get(Constantes.VEINTIDOS).trim();
		arregloDeObjetos[Constantes.VEINTIDOS] = esNulo(datoVeintitres);

		// En posicion 23 se encuentra FC_EMAIL  
		String datoVenticuatro = linea.get(Constantes.VEINTITRES).trim();
		arregloDeObjetos[Constantes.VEINTITRES] = esNulo(datoVenticuatro);

		// En posicion 24 se encuentra FC_CUENTA_BAN_ORDENANTE  
		String datoVenticinco = linea.get(Constantes.VEINTICUATRO).trim();
		arregloDeObjetos[Constantes.VEINTICUATRO] = esNulo(datoVenticinco);

		// En posicion 25 se encuentra FC_NUMERO_SUCURSAL  
		String datoVentiseis = linea.get(Constantes.VEINTICINCO).trim();
		arregloDeObjetos[Constantes.VEINTICINCO] = esNulo(datoVentiseis);

		// En posicion 26 se encuentra FC_FOLIO  
		String datoVeintisiete = linea.get(Constantes.VEINTISEIS).trim();
		arregloDeObjetos[Constantes.VEINTISEIS] = esNulo(datoVeintisiete);

		// En posicion 27 se encuentra FI_STATUS  
		String datoVeintiocho = linea.get(Constantes.VEINTISIETE).trim();
		arregloDeObjetos[Constantes.VEINTISIETE] = parseInt(datoVeintiocho);

		// En posicion 28 se encuentra FI_ID_DISPOSITIVO  
		String datoVeintinueve = linea.get(Constantes.VEINTIOCHO).trim();
		arregloDeObjetos[Constantes.VEINTIOCHO] = parseInt(datoVeintinueve);

		return arregloDeObjetos;
	}

	public static int parseInt(String cadena) {
		// Valor por defecto es 0
		int valorEntero = 0;
		// Obtener solo dígitos numéricos
		cadena = obtenerCaracteresNumericos(cadena);
		// Validar si la cadena no es vacía.
		if (!cadena.isEmpty()) {
			// Parsear cadena numerica a int
			valorEntero = Integer.parseInt(cadena);
		}
		// Devolver el valor int de la cadena
		return valorEntero;
	}

	public static String obtenerCaracteresNumericos(String cadena) {

		if (cadena != null) {
			// Realizar el replace siempre y cuando la cadena no sea null
			cadena = DIGIT_PATTERN.matcher(cadena).replaceAll("");
		} 
		else {
			// Si la cadena es null, lo convertirmos a cadena vacia
			cadena = "";
		}
		// Devolver cadena numerica o cadena vacia
		return cadena;
	}


	private static String esNulo(String cadena) {
		if (cadena == null) {
			return "";
		}
		else {
			return cadena;
		}

	}

	private static String formatearfechaConsumer(String cadena) {
		if (cadena == null || cadena.isEmpty()) {
			// Retorna una cadena vacía si la cadena de entrada está vacía o es nula
			return ""; 
		}
		DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
		DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		try {
			LocalDate fecha = LocalDate.parse(cadena, inputFormatter);
			return fecha.format(outputFormatter);
		} 
		catch (DateTimeParseException e) {
			return "";
		}
	}

}
