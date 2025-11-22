package com.baz.captacion.jobs.portabilidad.ctrl;

import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.Array;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Struct;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.KafkaException;
import org.apache.kafka.common.serialization.StringDeserializer;

import com.baz.adn.configuracion.Propiedades;
import com.baz.captacion.jobs.commons.helper.MailHelper;
import com.baz.captacion.jobs.commons.model.Response;
import com.baz.captacion.jobs.commons.utilidades.UtilidadesCommons;
import com.baz.captacion.jobs.portabilidad.dao.CargaSolicitudesPortaDao;
import com.baz.captacion.jobs.portabilidad.entity.PortabilidadDos;
import com.baz.captacion.jobs.portabilidad.entity.PortabilidadTres;
import com.baz.captacion.jobs.portabilidad.entity.PortabilidadUno;
import com.baz.captacion.jobs.portabilidad.helper.ProcesarMensajesHelper;
import com.baz.captacion.jobs.portabilidad.utils.Constantes;
import com.baz.captacion.jobs.portabilidad.utils.EntResponse;
import com.baz.captacion.jobs.portabilidad.utils.EntResponseBD;
import com.baz.captacion.jobs.portabilidad.utils.ResponseKafka;
import com.baz.captacion.jobs.portabilidad.utils.UtilidadesBD;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class CargaSolicitudesPortaCtrl {

	private static final Logger LOGGER = LoggerFactory.getLogger(CargaSolicitudesPortaCtrl.class);
	private static Map<String, String> exceptionsKafka = inicializaExceptions();
	private static String mensajeError;
	private static final String MSG_ERR_USUARIO = "Ocurrió un problema al cargar el archivo.";

	private CargaSolicitudesPortaCtrl() {
		super();
	}

	/**
	 * 
	 * Descripcion del metodo: Ejecuta y muestra logs para truncar tabla temporal.
	 * 
	 * @author 10050796
	 * 
	 * @param claveSp : String
	 * 
	 * @return void
	 * 
	 */
	public static Response truncarTabla(String claveSp) {
		String mensaje = "";
		// Truncar la tabla temporal
		Response responseTruncarTabla = CargaSolicitudesPortaDao.truncarTabla(claveSp);
		// Agregar mensaje a log en consola con el codigo del SP de truncar tabla temporal
		mensaje = "Codigo de operacion: " + responseTruncarTabla.getCodigoOperacion();
		UtilidadesCommons.escribirMensajeEnLog(mensaje); 
		mensaje = "Mensaje de truncado: " + responseTruncarTabla.getMensaje();
		UtilidadesCommons.escribirMensajeEnLog(mensaje);
		// Verificar que responda el sp con exito
		if (responseTruncarTabla.getCodigoOperacion() == Constantes.UNO) {
			mensaje = "Tabla truncada exitosamente.";
			UtilidadesCommons.escribirMensajeEnLog(mensaje);
		} 
		else {
			mensaje = "Error al truncar la tabla. ";
			UtilidadesCommons.escribirMensajeEnLog(mensaje);
		}
		return responseTruncarTabla;
	}

	/**
	 * 
	 * Descripcion del metodo: Metodo que ejecuta SP PROCEDURE SP_REPORTE_PORTA 
	 * 
	 * @author 10050796
	 * 
	 * @param claveSp : String
	 * 
	 * @return Response : commons.model.Response
	 * 
	 */
	public static EntResponseBD realizarMergeTabla(String claveSp) {
		String mensaje = "";
		EntResponseBD responseEnviarTablaTemporal = CargaSolicitudesPortaDao.realizarMerge(claveSp);
		// Agregar mensaje a log en consola con el codigo del SP 
		mensaje = "Regresando de ejecutar SP con codigo de operacion: " + responseEnviarTablaTemporal.getCodigoOperacion();
		UtilidadesCommons.escribirMensajeEnLog(mensaje);  
		mensaje = "Mensaje de merge: " + responseEnviarTablaTemporal.getMensaje();
		UtilidadesCommons.escribirMensajeEnLog(mensaje);
		mensaje = "Registros insertados: " + responseEnviarTablaTemporal.getConteoUno();
		UtilidadesCommons.escribirMensajeEnLog(mensaje);
		mensaje = "Registros no insertados: " + responseEnviarTablaTemporal.getConteoDos();
		UtilidadesCommons.escribirMensajeEnLog(mensaje);
		// Verificar que responda el sp con exito
		if (responseEnviarTablaTemporal.getCodigoOperacion() == Constantes.UNO) {
			mensaje = "SP ejecutado con exito.";
			UtilidadesCommons.escribirMensajeEnLog(mensaje);
		} 
		else {
			mensaje = "Error al ejecutar SP: " + claveSp;
			UtilidadesCommons.escribirMensajeEnLog(mensaje);
		}
		return responseEnviarTablaTemporal;
	}

	private static List<Map<Integer, String>> crearListaRegistros(List<String> mensajesConsumer, String cadena) {
		List<Map<Integer, String>> listaRegistrosDos = new ArrayList<>();
		List<PortabilidadUno> datos = new ArrayList<>();
		ObjectMapper mapper = new ObjectMapper();

		for (String msn : mensajesConsumer) {
			try {
				PortabilidadUno normativo = new PortabilidadUno();
				normativo.setPortabilidadDos(new PortabilidadDos());
				normativo.setPortabilidadTres(new PortabilidadTres());
				JsonNode root = mapper.readTree(msn);
				JsonNode encabezado = root.path("encabezado");
				JsonNode detalle = root.path("detalle");
				JsonNode porta = detalle.path("portabilidad");

				if (root.has("encabezado") && detalle.has("cabecero") && detalle.has("portabilidad") && detalle.has("resumen")) {
					String nombreCompleto = asignarCampo(porta, "nombreNominado");

					if (nombreCompleto != null && !nombreCompleto.isEmpty()) {
						String[] partes = nombreCompleto.trim().split("\\s+");

						String apellidoMaterno = "";
						String apellidoPaterno = "";

						if (partes.length > 1) {
							apellidoMaterno = partes[partes.length - 1];
						}
						if (partes.length > Constantes.DOS) {
							apellidoPaterno = partes[partes.length - Constantes.DOS];
						}


						StringBuilder nombres = new StringBuilder();
						for (int i = 0; i < partes.length - Constantes.DOS; i++) {
							nombres.append(partes[i]).append(" ");
						}

						normativo.setFcnombre(nombres.toString().trim());
						normativo.setFcapellidopaterno(apellidoPaterno);
						normativo.setFcapellidomaterno(apellidoMaterno);
					}

					normativo.setFechaapertura("");
					normativo.setFccodproducto("");
					normativo.setFcidalnova("");
					normativo.setFcclienteunico("");
					normativo.setNaccliente("");
					normativo.setSolrecepcion(asignarCampo(porta, "fechaRegistro"));
					normativo.setFctipoportabilidad("");
					normativo.setFcestatusportabilidad("");
					normativo.setFechacancelacion("");
					normativo.getPortabilidadTres().setFechaaceptacion("");
					normativo.setFecharechazo("");
					normativo.getPortabilidadDos().setFcmotivorechazo("");
					normativo.setFcclavebancosalida("");
					normativo.getPortabilidadDos().setFcclavebancoentrada(asignarCampo(porta, "bancoOrdenante"));
					normativo.getPortabilidadTres().setRfc(asignarCampo(porta, "rfc"));
					normativo.getPortabilidadTres().setCurp(asignarCampo(porta, "curp"));
					normativo.getPortabilidadDos().setFctelefonocelular("");
					normativo.getPortabilidadDos().setFcemail("");
					normativo.getPortabilidadDos().setFccuentabanordenante(asignarCampo(porta, "cuentaOrdenante"));
					normativo.getPortabilidadDos().setFcfolio(asignarCampo(porta, "folioSolicitud"));
					normativo.getPortabilidadTres().setEstatus("");
					normativo.getPortabilidadTres().setIddispositivo("");

					if(cadena.contains("PORTASOLICITUD")) {
						normativo.setFcnumerocuenta( "");
						normativo.getPortabilidadDos().setFccanaloperacion("");
						normativo.getPortabilidadDos().setFcnumeroempleado( "");
						normativo.getPortabilidadDos().setFcnumerosucursal("");
					}
					if(cadena.contains("PORTARECEPCION")) {
						normativo.setFcnumerocuenta(asignarCampo(porta, "cuentaOrdenante"));
						normativo.getPortabilidadDos().setFccanaloperacion(asignarCampo(encabezado, "canalOrigen"));
						normativo.getPortabilidadDos().setFcnumeroempleado(asignarCampo(encabezado, "usuario"));
						normativo.getPortabilidadDos().setFcnumerosucursal(asignarCampo(porta, "idSucursal"));
					}

					datos.add(normativo);
				} 
				else {
					UtilidadesCommons.escribirMensajeEnLog("Estructura JSON inválida: faltan nodos requeridos.");
				}
			} 
			catch (Exception e) {
				UtilidadesCommons.escribirMensajeEnLog("Error procesando mensaje: " + e.getMessage());
			}
		}

		for (PortabilidadUno norma : datos) {
			Map<Integer, String> listaDos = new HashMap<>();
			listaDos.put(Constantes.CERO, safeValue(norma.getPortabilidadDos().getFccuentabanordenante()));
			listaDos.put(Constantes.UNO, safeValue(norma.getFechaapertura()));
			listaDos.put(Constantes.DOS, safeValue(norma.getFccodproducto()));
			listaDos.put(Constantes.TRES, safeValue(norma.getFcidalnova()));
			listaDos.put(Constantes.CUATRO, safeValue(norma.getFcclienteunico()));
			listaDos.put(Constantes.CINCO, safeValue(norma.getFcnombre()));
			listaDos.put(Constantes.SEIS, safeValue(norma.getFcapellidopaterno()));
			listaDos.put(Constantes.SIETE, safeValue(norma.getFcapellidomaterno()));
			listaDos.put(Constantes.OCHO, safeValue(norma.getNaccliente()));
			listaDos.put(Constantes.NUEVE, safeValue(norma.getSolrecepcion()));
			listaDos.put(Constantes.DIEZ, safeValue(norma.getFctipoportabilidad()));
			listaDos.put(Constantes.ONCE, safeValue(norma.getFcestatusportabilidad()));
			listaDos.put(Constantes.DOCE, safeValue(norma.getFechacancelacion()));
			listaDos.put(Constantes.TRECE, safeValue(norma.getFecharechazo()));
			listaDos.put(Constantes.CATORCE, safeValue(norma.getFcclavebancosalida()));
			listaDos.put(Constantes.QUINCE, safeValue(norma.getPortabilidadDos().getFcclavebancoentrada()));
			listaDos.put(Constantes.DIECISEIS, safeValue(norma.getPortabilidadDos().getFccanaloperacion()));
			listaDos.put(Constantes.DIECISIETE, safeValue(norma.getPortabilidadDos().getFcnumeroempleado()));
			listaDos.put(Constantes.DIECIOCHO, safeValue(norma.getPortabilidadTres().getRfc()));
			listaDos.put(Constantes.DIECINUEVE, safeValue(norma.getPortabilidadTres().getCurp()));
			listaDos.put(Constantes.VEINTE, safeValue(norma.getPortabilidadDos().getFctelefonocelular()));
			listaDos.put(Constantes.VEINTIUNO, safeValue(norma.getPortabilidadDos().getFcemail()));
			listaDos.put(Constantes.VEINTIDOS, safeValue(norma.getPortabilidadDos().getFccuentabanordenante()));
			listaDos.put(Constantes.VEINTITRES, safeValue(norma.getPortabilidadDos().getFcnumerosucursal()));
			listaDos.put(Constantes.VEINTICUATRO, safeValue(norma.getPortabilidadDos().getFcmotivorechazo()));
			listaDos.put(Constantes.VEINTICINCO, safeValue(norma.getPortabilidadDos().getFcfolio()));
			listaDos.put(Constantes.VEINTISEIS, safeValue(norma.getPortabilidadTres().getFechaaceptacion()));
			listaDos.put(Constantes.VEINTISIETE, safeValue(norma.getPortabilidadTres().getEstatus()));
			listaDos.put(Constantes.VEINTIOCHO, safeValue(norma.getPortabilidadTres().getIddispositivo()));

			listaRegistrosDos.add(listaDos);
			UtilidadesCommons.escribirMensajeEnLog(listaDos.toString());
		}

		return listaRegistrosDos;
	}


	private static String safeValue(String value) {
		if (value != null) {
			return value.trim();
		}
		return "";
	}


	/**
	 * Consume mensajes de un topico en especifico.
	 * 
	 * nombreTopico: nombre del topico del cual se consumen los mensajes.
	 * 
	 * @param nombreTopico 
	 * 
	 * @return EntResponse()
	 */
	public static EntResponse consumer(String nombreTopico) {

		Consumer<String, String> consumer = null;
		int numMensajesRecibidos = 0;
		List<String> mensajesRecibidos = new ArrayList<>();
		EntResponseBD responseEnviarTablaTemporal = new EntResponseBD();
		String mensaje = null;
		List<Map<Integer ,String>> camposTabla = new ArrayList<>();
		ResponseKafka responseKafka = null;
		mensajeError = "";
		try { 
			// Configurar consumidor de Kafka
			consumer = configurarConsumidor();
			mensaje = "INICIANDO CONSUMO DE MENSAJES DEL TOPICO: " + nombreTopico;
			UtilidadesCommons.escribirMensajeEnLog(mensaje);

			// Consumir mensajes
			mensajesRecibidos = consumirMensaje(consumer, nombreTopico);
			numMensajesRecibidos = mensajesRecibidos.size();

			if (numMensajesRecibidos > 0) {
				mensaje = "INFORMACIÓN RECIBIDA EXITOSAMENTE DESDE EL TOPICO DE KAFKA";
				responseKafka = new ResponseKafka(mensaje, true, nombreTopico, numMensajesRecibidos, 0);
				mostrarResponseKafka(responseKafka);
				camposTabla = crearListaRegistros(mensajesRecibidos, nombreTopico);

				responseEnviarTablaTemporal = enviarRegistrosTabla(camposTabla, responseEnviarTablaTemporal);

				if(responseEnviarTablaTemporal.getCodigoOperacion() == Constantes.UNO) {
					// Realizar commit manual de offsets solo en prod
					// consumer.commitSync();
					UtilidadesCommons.escribirMensajeEnLog("Offsets confirmados exitosamente.");
				}
			} 
			else {
				mensaje = "NO SE RECIBIERON MENSAJES DESDE EL TOPICO DE KAFKA";
				responseEnviarTablaTemporal.setCodigoOperacion(Constantes.UNO);
				if(!"".equals(mensajeError)) {
					mensaje = mensaje + " | " + mensajeError;
				}
				responseKafka = new ResponseKafka(mensaje, false, nombreTopico, numMensajesRecibidos, 0);
				mostrarResponseKafka(responseKafka);
			}
			UtilidadesCommons.escribirMensajeEnLog(responseKafka.toString());
		} 
		catch (KafkaException e) {
			mensaje = "ERROR DE KAFKA: Problemas al consumir mensajes del tópico. Detalles: " 
					+ e.getMessage() + " | " + mensajeError;
			e.printStackTrace();
			LOGGER.error(mensaje, e);
			responseKafka = new ResponseKafka(mensaje, false, nombreTopico, numMensajesRecibidos, 0);
			mostrarResponseKafka(responseKafka);
		}
		finally {
			cerrarConsumidor(consumer);
		}

		// Retornar respuesta
		EntResponse response;
		if(Boolean.TRUE.equals(responseKafka.getEstatus()) && responseEnviarTablaTemporal.getCodigoOperacion() == 1) {
			response = new EntResponse(
					1, 
					"Exito", 
					"Proceso ejecutado con exito", 
					"Mensajes recibidos de kafka: " + camposTabla.size() 
					+ " | " + "Mensajes enviados a TT: " + responseEnviarTablaTemporal.getConteoUno(),
					null);
		} 
		else {
			response = new EntResponse(
					0, 
					"Error", 
					"Ocurrio un error inesperado: " + responseKafka.getMensaje() + " | " + responseEnviarTablaTemporal.getMensaje(), 
					"Mensajes recibidos de kafka: " + camposTabla.size() 
					+ " | " + "Mensajes enviados a TT: " + responseEnviarTablaTemporal.getConteoUno(),
					null);
		}
		return response;
	}

	private static EntResponseBD enviarRegistrosTabla(List<Map<Integer ,String>> registrosConsumer, 
			EntResponseBD responseInsertarArray) {
		int tamArregloObject = Constantes.VEINTINUEVE;
		Connection conexionBd = null;
		Struct[] arregloStructObject = new Struct[registrosConsumer.size()];
		int contadorStruct = 0;
		Array sqlArray = null;

		try {
			Map<String, String> mapaPropiedadesBd = ProcesarMensajesHelper.obtenerPropiedadesBd(
					Constantes.SECCION_PROYECTO_REPORTE,
					Constantes.DESCRIPCION_OBJETO_DOS, 
					Constantes.DESCRIPCION_TABLA_DOS, 
					Constantes.SP_00007,
					Constantes.PROPERTIES_SECCION_BASE_DATOS);

			conexionBd = UtilidadesBD.obtenerConexionBd(
					mapaPropiedadesBd.get(Constantes.CONEXIONBD),
					mapaPropiedadesBd.get(Constantes.USUARIOBD),
					mapaPropiedadesBd.get(Constantes.CONTRASENIABD));

			for (Map<Integer, String> linea : registrosConsumer) {
				Object[] arregloDeObjectos = ProcesarMensajesHelper.crearArregloDeObjetosConsumerNormativo(linea, tamArregloObject);
				try {
					Struct structObject = conexionBd.createStruct(
							mapaPropiedadesBd.get(Constantes.DESCRIPCION_OBJETO),
							arregloDeObjectos);
					arregloStructObject[contadorStruct] = structObject;
					contadorStruct++;
				} 
				catch (SQLException e) {
					UtilidadesBD.cerrarConexionBd(conexionBd, MSG_ERR_USUARIO);
					UtilidadesCommons.escribirMensajeEnLog("Error al crear Struct: " + getMessageException(e));
					LOGGER.info(Constantes.TIPO_ESTATUS_ERROR);
					return responseInsertarArray;
				}
			}

			UtilidadesCommons.escribirMensajeEnLog("Creando SQL Array con " + contadorStruct + " Objetos");
			sqlArray = UtilidadesBD.crearSqlArray(conexionBd, arregloStructObject,
					mapaPropiedadesBd.get(Constantes.DESCRIPCION_TABLA));

			UtilidadesCommons.escribirMensajeEnLog("SQL Array creado correctamente.");
			UtilidadesCommons.escribirMensajeEnLog("Iniciando inserción de SQL Array en el SP");

			responseInsertarArray = CargaSolicitudesPortaDao.insertarArraySql(
					sqlArray,
					conexionBd,
					mapaPropiedadesBd.get(Constantes.DEFINICION_SP),
					"Registros de consumidor");

			UtilidadesCommons.escribirMensajeEnLog("Finalizando inserción de SQL Array en el SP");
			logdetalleResponse(responseInsertarArray);

		} 
		catch (SQLException e) {
			UtilidadesBD.cerrarConexionBd(conexionBd, MSG_ERR_USUARIO);
			UtilidadesCommons.escribirMensajeEnLog("Error general SQL: " + getMessageException(e));
			LOGGER.info(Constantes.TIPO_ESTATUS_ERROR);
		}
		return responseInsertarArray;
	}

	private static String asignarCampo(JsonNode nodo, String campo) {
		if (nodo.has(campo)) {
			return nodo.path(campo).asText();
		} 
		else {
			UtilidadesCommons.escribirMensajeEnLog("Campo '" + campo + "' no encontrado en el mensaje");
			return null;
		}
	}

	/**
	 * Obtiene la configuración del consumidor
	 * 
	 * @return Consumer<String, String>
	 */
	private static Consumer<String, String> configurarConsumidor() throws KafkaException {

		Properties props = new Properties();
		Propiedades properties = new Propiedades();
		// Obtener la carpeta superior del directorio base
		String basePath = System.getProperty(Constantes.DIR_CONFIG_BASE);
		File baseDir = new File(basePath);
		String parentPath = baseDir.getParent() + "/resources/";
		parentPath = parentPath.replace("/", File.separator);
		UtilidadesCommons.escribirMensajeEnLog("Ruta de certificados: " + parentPath);

		String brokers = null;
		String clientId = null;
		String groupId = null;
		boolean banderaProperties = false;

		try {
			brokers = CargaSolicitudesPortaDao.realizarConsultaParametros("FQDN_BROKERS_KAFKA_PORTABILIDAD").get(0);
			clientId = CargaSolicitudesPortaDao.realizarConsultaParametros("CLIENT_ID_PORTABILIDAD").get(0);
			groupId = CargaSolicitudesPortaDao.realizarConsultaParametros("GROUP_ID_PORTABILIDAD").get(0);
		}
		catch(IndexOutOfBoundsException e) {
			String mensaje = "No se encontro informacion en la tabla de parametros";
			LOGGER.error(mensaje, e);
			UtilidadesCommons.escribirMensajeEnLog(mensaje);
			banderaProperties = true;
		}

		if(brokers == null) {
			brokers = properties.obtenValorParametro(
					Constantes.SECCION_KAFKA, 
					Constantes.BROKERS);
		}
		if(clientId == null) {
			clientId = properties.obtenValorParametro(
					Constantes.SECCION_KAFKA, 
					Constantes.CLIENTID);
		}
		if(groupId == null) {
			groupId = properties.obtenValorParametro(
					Constantes.SECCION_KAFKA, 
					Constantes.GROUPID);
		}

		if(banderaProperties) {
			UtilidadesCommons.escribirMensajeEnLog("Datos de configuracion kafka properties: ");
			UtilidadesCommons.escribirMensajeEnLog(brokers);
			UtilidadesCommons.escribirMensajeEnLog(clientId);
			UtilidadesCommons.escribirMensajeEnLog(groupId);
		}

		props.put("bootstrap.servers", brokers);
		props.put("key.deserializer", StringDeserializer.class.getName());
		props.put("value.deserializer", StringDeserializer.class.getName());
		props.put("group.id", groupId);
		props.put("auto.offset.reset", "earliest");
		props.put("enable.auto.commit", "false");
		props.put("security.protocol", "SSL");
		props.put("sasl.mechanism", "SASL_SSL");
		props.put("ssl.truststore.location", parentPath + "SISTEMASCENTRALES.truststore.jks");
		props.put("ssl.truststore.password", "SISTEMASCENTRALES");
		props.put("ssl.keystore.location", parentPath + "SISTEMASCENTRALES.keystore.jks");
		props.put("ssl.keystore.password", "SISTEMASCENTRALESkey");
		props.put("ssl.key.password", "SISTEMASCENTRALESkey");
		props.put("ssl.endpoint.identification.algorithm", "");
		props.put("client.id", clientId);

		UtilidadesCommons.escribirMensajeEnLog("CONFIGURACIÓN DEL CONSUMIDOR DE KAFKA COMPLETADA CON ÉXITO");
		return new KafkaConsumer<>(props);
	}

	/**
	 * Consume mensajes como consumidor de Kafka
	 * 
	 * Configuracion del consumidor
	 * Nombre del topico
	 * 
	 * @param consumer
	 * @param nombreTopico
	 * 
	 * @return Lista de mensajes en formato JSON
	 */
	public static List<String> consumirMensaje(Consumer<String, String> consumer, String nombreTopico) {
		List<String> mensajesJson = new ArrayList<>();
		consumer.subscribe(Collections.singletonList(nombreTopico));
		try {
			ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(Constantes.CINCOMIL));
			for (ConsumerRecord<String, String> mensajeKafka : records) {
				mensajesJson.add(mensajeKafka.value());
				UtilidadesCommons.escribirMensajeEnLog("MENSAJE CONSUMIDO DE PARTICIÓN " 
						+ mensajeKafka.partition() + " CON OFFSET " + mensajeKafka.offset());
				UtilidadesCommons.escribirMensajeEnLog("MENSAJE: " + mensajeKafka.value());
			}
		} 
		catch (Exception exception) {
			mensajeError = manejarError(exception);
			UtilidadesCommons.escribirMensajeEnLog(mensajeError);
		}
		return mensajesJson;
	}

	/**
	 * Maneja los errores del consumidor Kafka
	 * @param e Excepción
	 * @return Descripción del error
	 */
	private static String manejarError(Exception e) {
		StringWriter sw = new StringWriter();
		PrintWriter pw = new PrintWriter(sw);
		e.printStackTrace(pw);
		String stackTraceAsString = sw.toString();

		// Se obtiene el posible error basado en las excepciones registradas
		String mensaje = obtenerException(stackTraceAsString);
		UtilidadesCommons.escribirMensajeEnLog(mensajeError);
		return mensaje;
	}

	/**
	 * Obtiene la descripción del error basado en el stack trace
	 * @param stackTrace Stack trace de la excepción
	 * @return Descripción del error
	 */
	private static String obtenerException(String stackTrace) {
		String error = "Error desconocido... ";
		for (Map.Entry<String, String> entry : exceptionsKafka.entrySet()) {
			if (stackTrace.contains(entry.getKey())) {
				error = entry.getValue();
				break;
			}
		}
		return error;
	}

	/**
	 * Cierra consumidor de Kafka
	 */
	private static void cerrarConsumidor(Consumer<String, String> consumer) {
		if (consumer != null) {
			consumer.close();
		}
	}

	/**
	 * Inicializa un Map con las posibles excepciones de un consumidor Kafka
	 * @return Map
	 */
	private static Map<String, String> inicializaExceptions() {
		Map<String, String> mapException = new HashMap<>();

		// Excepciones relacionadas con seguridad y autenticación
		mapException.put("SSLHandshakeException", "Error en certificados, verifica el truststore y keystore.");
		mapException.put("SSLException", "Error en SSL, verifica que las contraseñas sean correctas.");
		mapException.put("AuthenticationException", "Error de autenticación, verifica usuario y contraseña en SASL.");
		mapException.put("CertificateExpiredException", "Certificado expirado, actualiza los certificados SSL/TLS.");
		mapException.put("NoSuchAlgorithmException", 
				"Error en el algoritmo de cifrado, puede haber un problema con la configuración de seguridad.");

		// Errores de permisos y autorización
		mapException.put("TopicAuthorizationException", "Error de permisos, no tienes acceso al tópico.");
		mapException.put("GroupAuthorizationException", "Error de permisos, no tienes acceso al grupo de consumidores.");
		mapException.put("ClusterAuthorizationException", "Error de permisos, no tienes acceso al clúster.");

		// Errores relacionados con consumo de mensajes
		mapException.put("WakeupException", "El consumidor fue despertado prematuramente.");
		mapException.put("CommitFailedException", "Error al confirmar el desplazamiento, verifica la configuración.");
		mapException.put("NoOffsetForPartitionException", "No hay desplazamiento registrado para la partición.");
		mapException.put("InvalidOffsetException", "El desplazamiento es inválido o inconsistente.");

		// Errores relacionados con tópicos y particiones
		mapException.put("UnknownTopicOrPartitionException", "Error de tópico inexistente o problema con las particiones.");
		mapException.put("NotLeaderForPartitionException", "Error, no hay líder disponible para la partición.");

		// Errores de conexión y disponibilidad
		mapException.put("TimeoutException", "Error de conexión, Kafka no responde.");
		mapException.put("NetworkException", "Error de red, el broker está sobrecargado o hay problemas de conectividad.");
		mapException.put("DisconnectedException", "El consumidor perdió conexión con el broker.");
		mapException.put("TransportException", "Error de transporte al comunicar con el broker.");

		// Errores de procesamiento de mensajes
		mapException.put("RecordDeserializationException", "Error al deserializar el mensaje, revisa el formato.");
		mapException.put("CorruptRecordException", "El mensaje está corrupto y no puede ser procesado.");
		mapException.put("OffsetOutOfRangeException", "El desplazamiento solicitado está fuera de rango.");
		mapException.put("UnsupportedForMessageFormatException", 
				"El formato del mensaje no es compatible con la versión del broker.");

		// Errores de recursos y almacenamiento
		mapException.put("QuotaViolationException", "El consumidor ha excedido su cuota asignada.");
		mapException.put("UnknownServerException", "Error desconocido en el servidor.");
		mapException.put("OperationNotAttemptedException", "La operación no fue intentada debido a condiciones previas.");

		return mapException;
	}

	private static void mostrarResponseKafka(ResponseKafka responseKafka) {
		UtilidadesCommons.escribirMensajeEnLog("Mensaje: " + responseKafka.getMensaje());
		UtilidadesCommons.escribirMensajeEnLog("Estatus: " + responseKafka.getEstatus());
		UtilidadesCommons.escribirMensajeEnLog("Topico: " + responseKafka.getTopico());
		UtilidadesCommons.escribirMensajeEnLog("Registros consumidos: " + responseKafka.getNumRegistros());
		UtilidadesCommons.escribirMensajeEnLog("Mensaje error: " + mensajeError);
	}

	/**
	 * 
	 * Descripcion del metodo: Muestra los detalles del response creado al insertar datos sql
	 * 
	 * @author 10050796
	 * 
	 * @param response : EntResponseBD
	 * @param mensajeSp : StringBuilder
	 * @param detalleMensajeSp : StringBuilder
	 * 
	 * @return tipo de metodo : void (sin retorno)
	 * @throws SQLException, SQLException
	 * 
	 */
	private static void logdetalleResponse(EntResponseBD response) {

		String mensaje = "Mensaje: " + response.getMensaje();
		UtilidadesCommons.escribirMensajeEnLog(mensaje);

		mensaje = "Total de inserciones: " + response.getConteoUno();
		UtilidadesCommons.escribirMensajeEnLog(mensaje);

		mensaje = "Registros fallidos: " + response.getConteoDos();
		UtilidadesCommons.escribirMensajeEnLog(mensaje);

	}

	/**
	 * 
	 * Descripcion del metodo: Recibe una exception y regresa el toString() de la exception.
	 * 
	 * @author 10050796
	 * 
	 * @param e : Exception
	 * 
	 * @return e.toString, null : String
	 * 
	 */
	private static String getMessageException(Exception e) {
		if(e != null) {
			return e.toString();
		}
		else {
			return "LA EXCEPCION ES NULL";
		}
	}

	public static void enviarEmail(String mensaje, Response responseTruncar, 
			EntResponse responseCargaTT, EntResponseBD responseMerge) {

		Propiedades propiedades = new Propiedades();
		String seccion = "notificaciones.sistemas.centrales.portabilidad";
		String tripeSaltoLinea = "<br><br><br>";
		String bodyInformativo = "Este es un mensaje informativo, favor de no responderlo.";
		String body = "<b>Estimados usuarios, se comparte el resultado de carga dashboard solicitudes de portabilidad:</b>";
		String dobleSaltoLinea = "<br><br>";

		String bodyTruncarTabla = "Resultado de truncar tabla temporal: <br>" + 
				"<br> Código de operación: " + responseTruncar.getCodigoOperacion() + 
				"<br> Mensaje: " + responseTruncar.getMensaje() + "<br>";
		String bodyEnviarTablaTemporal = "<br> Resultado de merge entre tabla temporal (TT) y tabla transaccional (TA): " + 
				"<br> Código de operación: " + responseMerge.getCodigoOperacion() +
				"<br> Mensaje: " + responseMerge.getMensaje() + 
				"<br> Registros insertados: " + responseMerge.getConteoUno() +
				"<br> Registros no insertados: " + responseMerge.getConteoDos();
		if(mensaje == null) {
			String bodyProcesarArchivo = "<br> Resultado de la carga de mensajes de solicitudes de "
					+ "portabilidad a tabla temporal: <br><br>" + 
					"<div class=\"containertwo\">"
					+ "        <p>"
					+ "            <br><b> &emsp;Nombre del topico: " + "BAZ.CBS.CAPTACION.PF.OPFIN.PORTASOLICITUD" + "</b><br>"
					+ "            <br>&emsp;&emsp;&emsp; Código de operación: " + responseCargaTT.getCodigoOperacion()
					+ "            <br>&emsp;&emsp;&emsp; Mensaje: " + responseCargaTT.getMensaje()
					+ "            <br>&emsp;&emsp;&emsp; Detalle mensaje: " + responseCargaTT.getDetalleMensaje()
					+ "        </p>"
					+ "</div>";
			MailHelper.sendMail(propiedades.obtenValorParametro(seccion + ".solicitudes", "ASUNTO"),
					propiedades.obtenValorParametro(seccion, "REMITENTE"),
					propiedades.obtenValorParametro(seccion, "DESTINATARIO").split(","), 
					body + dobleSaltoLinea + bodyTruncarTabla + bodyProcesarArchivo + 
					bodyEnviarTablaTemporal + tripeSaltoLinea + bodyInformativo,
					null,
					null);
		}
		else {
			String mensajeBody = "<br> Resultado de la carga de mensajes de kafka de solicitudes de "
					+ "portabilidad a tabla temporal: <br>" + 
					"<div class=\"containertwo\">"
					+ "        <p>"
					+ "            <br><b> &emsp;Nombre del topico: " + "BAZ.CBS.CAPTACION.PF.OPFIN.PORTASOLICITUD" + "</b><br>"
					+ "            <b>&emsp;&emsp;" +  mensaje
					+ "        </p>"
					+ "</div>";
			MailHelper.sendMail(propiedades.obtenValorParametro(seccion + ".solicitudes", "ASUNTO"),
					propiedades.obtenValorParametro(seccion, "REMITENTE"),
					propiedades.obtenValorParametro(seccion, "DESTINATARIO").split(","), 
					body + dobleSaltoLinea + bodyTruncarTabla + mensajeBody + 
					bodyEnviarTablaTemporal + tripeSaltoLinea + bodyInformativo,
					null,
					null);
		}
	}

}
