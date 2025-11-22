package com.baz.captacion.jobs.portabilidad.service;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.KafkaException;
import org.apache.kafka.common.PartitionInfo;
import org.apache.kafka.common.serialization.StringDeserializer;

import com.baz.adn.configuracion.Propiedades;
import com.baz.captacion.jobs.commons.utilidades.UtilidadesCommons;
import com.baz.captacion.jobs.portabilidad.dao.CargaSolicitudesPortaDao;
import com.baz.captacion.jobs.portabilidad.utils.Constantes;

import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public final class KafkaConsumerService {

	private static Consumer<String, String> consumer;
	private static Map<String, String> exceptionsKafka = inicializaExceptions();

	private KafkaConsumerService() {
		super();
	}

	public static boolean consumer(String autoCommit, String brokers, String clientId, String groupId, 
			String nombreTopico, String listarTopicos) {
		Properties props = new Properties();
		Propiedades properties = new Propiedades();

		String brokersConsulta;
		String clientIdConsulta;
		String groupIdConsulta;
		// Obtener la carpeta superior del directorio base
		String basePath = System.getProperty(Constantes.DIR_CONFIG_BASE);
		File baseDir = new File(basePath);
		String parentPath = baseDir.getParent() + "/resources/";
		parentPath = parentPath.replace("/", File.separator);
		UtilidadesCommons.escribirMensajeEnLog("Ruta de certificados: " + parentPath);

		// Consultar parámetros desde base de datos
		brokersConsulta = CargaSolicitudesPortaDao.realizarConsultaParametros("FQDN_BROKERS_KAFKA_PORTABILIDAD").get(0);
		clientIdConsulta = CargaSolicitudesPortaDao.realizarConsultaParametros("CLIENT_ID_PORTABILIDAD").get(0);
		groupIdConsulta = CargaSolicitudesPortaDao.realizarConsultaParametros("GROUP_ID_PORTABILIDAD").get(0);

		// Fallback a archivo de propiedades si es necesario
		if ("FQDN_BROKERS_KAFKA_PORTABILIDAD".equals(brokers)) {
			brokersConsulta = properties.obtenValorParametro(
					Constantes.SECCION_KAFKA, 
					Constantes.BROKERS);
		}
		if ("CLIENT_ID_PORTABILIDAD".equals(clientId)) {
			clientIdConsulta = properties.obtenValorParametro(
					Constantes.SECCION_KAFKA, 
					Constantes.CLIENTID);
		}
		if ("GROUP_ID_PORTABILIDAD".equals(groupId)) {
			groupIdConsulta = properties.obtenValorParametro(
					Constantes.SECCION_KAFKA, 
					Constantes.GROUPID);
		}

		// Configuración del consumidor
		props.put("bootstrap.servers", brokersConsulta);
		props.put("key.deserializer", StringDeserializer.class.getName());
		props.put("value.deserializer", StringDeserializer.class.getName());
		props.put("group.id", groupIdConsulta);
		props.put("auto.offset.reset", "earliest");
		props.put("enable.auto.commit", autoCommit);
		props.put("security.protocol", "SSL");
		props.put("sasl.mechanism", "SASL_SSL");
		props.put("ssl.truststore.location", parentPath + "SISTEMASCENTRALES.truststore.jks");
		props.put("ssl.truststore.password", "SISTEMASCENTRALES");
		props.put("ssl.keystore.location", parentPath + "SISTEMASCENTRALES.keystore.jks");
		props.put("ssl.keystore.password", "SISTEMASCENTRALESkey");
		props.put("ssl.key.password", "SISTEMASCENTRALESkey");
		props.put("ssl.endpoint.identification.algorithm", "");
		props.put("client.id", clientIdConsulta);

		try {
			consumer = new KafkaConsumer<>(props);
			UtilidadesCommons.escribirMensajeEnLog("CONFIGURACIÓN DEL CONSUMIDOR DE KAFKA COMPLETADA CON ÉXITO");

			if("SI".equals(listarTopicos)) {
				// Listar tópicos disponibles
				Map<String, List<PartitionInfo>> topics = consumer.listTopics();
				UtilidadesCommons.escribirMensajeEnLog("Tópicos disponibles en el clúster:");
				for (String topic : topics.keySet()) {
					UtilidadesCommons.escribirMensajeEnLog("- " + topic);
				}
			}

			// Suscribirse al tópico especificado
			consumer.subscribe(Collections.singletonList(nombreTopico));
			UtilidadesCommons.escribirMensajeEnLog("Suscripción al tópico '" + nombreTopico + "' completada.");
			return true;
		} 
		catch (KafkaException e) {
			String error = manejarError(e);
			UtilidadesCommons.escribirMensajeEnLog("Error al crear el consumidor: " + error);
			return false;
		}
	}

	public static List<ConsumerRecord<String, String>> consumirMensajes() {
		ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(Constantes.DIEZ));
		List<ConsumerRecord<String, String>> mensajes = new ArrayList<>();
		for (ConsumerRecord<String, String> msn : records) {
			mensajes.add(msn);
			UtilidadesCommons.escribirMensajeEnLog("MENSAJE CONSUMIDO DE PARTICION " 
					+ msn.partition() + " CON OFFSET " + msn.offset());
			UtilidadesCommons.escribirMensajeEnLog("MENSAJE: " + msn.value());
		}
		return mensajes;
	}

	public static void confirmarLectura() {
		consumer.commitSync();
		UtilidadesCommons.escribirMensajeEnLog("Offsets confirmados exitosamente.");
	}

	public static void cerrarConsumidor() {
		try {
			if (consumer != null) {
				consumer.close();
				UtilidadesCommons.escribirMensajeEnLog("Consumer cerrado exitosamente.");
			}
		} 
		catch (KafkaException e) {
			String error = manejarError(e);
			UtilidadesCommons.escribirMensajeEnLog("Error al cerrar el consumidor: " + error);
		}
	}

	/**
	 * Maneja los errores del consumidor Kafka
	 * @param e Excepción
	 * @return Descripción del error
	 */
	public static String manejarError(KafkaException e) {
		StringWriter sw = new StringWriter();
		PrintWriter pw = new PrintWriter(sw);
		e.printStackTrace(pw);
		String stackTraceAsString = sw.toString();

		// Se obtiene el posible error basado en las excepciones registradas
		return obtenerException(stackTraceAsString);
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
	 * Inicializa un Map con las posibles excepciones de un consumidor Kafka
	 * @return Map
	 */
	private static Map<String, String> inicializaExceptions() {
		Map<String, String> mapException = new HashMap<>();

		// Excepciones relacionadas con seguridad y autenticación
		mapException.put("SSLHandshakeException", 
				"Error en certificados, verifica el truststore y keystore.");
		mapException.put("SSLException", 
				"Error en SSL, verifica que las contraseñas sean correctas.");
		mapException.put("AuthenticationException", 
				"Error de autenticación, verifica usuario y contraseña en SASL.");
		mapException.put("CertificateExpiredException", 
				"Certificado expirado, actualiza los certificados SSL/TLS.");
		mapException.put("NoSuchAlgorithmException", 
				"Error en el algoritmo de cifrado, puede haber un problema con la configuración de seguridad.");

		// Errores de permisos y autorización
		mapException.put("TopicAuthorizationException", 
				"Error de permisos, no tienes acceso al tópico.");
		mapException.put("GroupAuthorizationException", 
				"Error de permisos, no tienes acceso al grupo de consumidores.");
		mapException.put("ClusterAuthorizationException", 
				"Error de permisos, no tienes acceso al clúster.");

		// Errores relacionados con consumo de mensajes
		mapException.put("WakeupException", 
				"El consumidor fue despertado prematuramente.");
		mapException.put("CommitFailedException", 
				"Error al confirmar el desplazamiento, verifica la configuración.");
		mapException.put("NoOffsetForPartitionException", 
				"No hay desplazamiento registrado para la partición.");
		mapException.put("InvalidOffsetException", 
				"El desplazamiento es inválido o inconsistente.");

		// Errores relacionados con tópicos y particiones
		mapException.put("UnknownTopicOrPartitionException", 
				"Error de tópico inexistente o problema con las particiones.");
		mapException.put("NotLeaderForPartitionException", 
				"Error, no hay líder disponible para la partición.");

		// Errores de conexión y disponibilidad
		mapException.put("TimeoutException", 
				"Error de conexión, Kafka no responde.");
		mapException.put("NetworkException", 
				"Error de red, el broker está sobrecargado o hay problemas de conectividad.");
		mapException.put("DisconnectedException", 
				"El consumidor perdió conexión con el broker.");
		mapException.put("TransportException", 
				"Error de transporte al comunicar con el broker.");

		// Errores de procesamiento de mensajes
		mapException.put("RecordDeserializationException", 
				"Error al deserializar el mensaje, revisa el formato.");
		mapException.put("CorruptRecordException", 
				"El mensaje está corrupto y no puede ser procesado.");
		mapException.put("OffsetOutOfRangeException", 
				"El desplazamiento solicitado está fuera de rango.");
		mapException.put("UnsupportedForMessageFormatException", 
				"El formato del mensaje no es compatible con la versión del broker.");

		// Errores de recursos y almacenamiento
		mapException.put("QuotaViolationException", 
				"El consumidor ha excedido su cuota asignada.");
		mapException.put("UnknownServerException", 
				"Error desconocido en el servidor.");
		mapException.put("OperationNotAttemptedException", 
				"La operación no fue intentada debido a condiciones previas.");

		//Error al configurar el consumero o producer
		mapException.put("ConfigException", 
				"Error al configurar, no hay acceso a los brokers de KAFKA");

		return mapException;
	}

	/**
	 * Lista los tópicos disponibles en el clúster Kafka y consume 
	 * mensajes del tópico especificado sin confirmar su lectura.
	 * @param nombreTopico Nombre del tópico del cual se desea consumir mensajes.
	 */
	public static void listarTopicosYConsumir(String nombreTopico) {
		try {
			consumer("false", 
					"FQDN_BROKERS_KAFKA_CLIENTES_REFERENCIADOS", 
					"CLIENT_ID_KAFKA_CLIENTES_REFERENCIADOS", 
					"GROUP_ID_CLIENTES_REFERENCIADOS", 
					nombreTopico, "SI");

			List<ConsumerRecord<String, String>> mensajes = consumirMensajes();
			if (mensajes.isEmpty()) {
				UtilidadesCommons.escribirMensajeEnLog("No hay mensajes en el tópico o no se tiene acceso como consumidor.");
			} 
			else {
				UtilidadesCommons.escribirMensajeEnLog("Número de mensajes recibidos: " + mensajes.size());
			}
			cerrarConsumidor();
		} 
		catch (KafkaException e) {
			String error = manejarError(e);
			UtilidadesCommons.escribirMensajeEnLog("Error al listar tópicos o consumir mensajes: " + error);
		}
	}

}
