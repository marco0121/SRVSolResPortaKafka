package com.baz.captacion.jobs.commons.helper;

import java.io.InputStream;
import java.util.Map;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.bancoazteca.captacion.log.cntrl.LogueoConsola;
import com.bancoazteca.captacion.log.cntrl.LogueoDetalle;
import com.baz.adn.configuracion.Propiedades;
import com.baz.captacion.jobs.commons.utilidades.ConstantesCommons;
import com.baz.captacion.jobs.commons.utilidades.UtilidadesCommons;

import jakarta.activation.DataHandler;
import jakarta.activation.DataSource;
import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.internet.MimeUtility;
import jakarta.mail.util.ByteArrayDataSource;

/**
 * Clase MailHelper
 * 
 * Clase que permite realizar el envio de correos con o sin archivo adjunto
 * 
 * @author Marco Antonio Lara de la Cruz
 * @version 0.0.1
 *
 */
public class MailHelper {

	private static final Logger LOGGER = Logger.getLogger(MailHelper.class.getName());
	/**
	 * Constructor por defecto sin parametros
	 */
	MailHelper() {
		// Constructor por defecto sin parametros
	}

	/**
	 * Metodo que realiza el envio de correos con o sin archivo adjuntos
	 * 
	 * @param asunto Asunto del correo
	 * @param remitente Correo del remitente
	 * @param destinatarios Correos de los destinatarios
	 * @param body Cuerpo del mensaje
	 * @param archivoAdjunto Archivo adjunto
	 * @param nombreArchivoProperties Nombre del archivo de properties
	 * en sonde se buscaran ciertas propiedades de la configuracion del servidor
	 * @param metadatosArchivoAdjunto Mapa con los metadatos del archivo adjunto
	 */
	public static void sendMail(
			String asunto, String remitente, String[] destinatarios, String body, 
			InputStream archivoAdjunto, Map<String, String> metadatosArchivoAdjunto) {

		/* Escribir en el log el mensaje de inicio de 
		 * envio de correo
		 */
		String mensaje = "***** Enviando Correo *****";
		UtilidadesCommons.escribirMensajeEnLog(mensaje);

		// Carga de archivo properties
		Propiedades properties = new Propiedades();

		try {
			// IP del servidor de correo
			String host = properties.obtenValorParametro(
					ConstantesCommons.PROPERTIES_SECCION_SERVIDOR_CORREO, "host");
			// Puerto del servidor de correo
			String port = properties.obtenValorParametro(
					ConstantesCommons.PROPERTIES_SECCION_SERVIDOR_CORREO, "port");
			// Connection timeout
			String connectionTimeout = properties.obtenValorParametro(
					ConstantesCommons.PROPERTIES_SECCION_SERVIDOR_CORREO, 
					"connectiontimeout");
			// timeout
			String timeout = properties.obtenValorParametro(
					ConstantesCommons.PROPERTIES_SECCION_SERVIDOR_CORREO, 
					"timeout");

			mensaje = "Servidor de correo: " + host + ":" + port;
			UtilidadesCommons.escribirMensajeEnLog(mensaje);

			// Propiedades que guardan la config del servidor de correo
			Properties propsMail = new Properties();
			// Setear el host del servidor de correo
			propsMail.setProperty(ConstantesCommons.MAILHOST, host);
			// Setear el puerto del servidor de correo
			propsMail.setProperty(ConstantesCommons.MAILPORT, port);
			// Setear el Connection timeout
			propsMail.setProperty(ConstantesCommons.MAILCONTIMEOUT, 
					connectionTimeout);
			// Setear el timeout
			propsMail.setProperty(ConstantesCommons.MAILTIMETOUT, timeout);

			/* Crear una instancia de Session en donde almacenar la
			 * configuración del servidor de correo
			 */
			Session session = Session.getInstance(propsMail);
			MimeMessage message = new MimeMessage(session);

			message.setSubject(asunto, "UTF-8");
			message.setFrom(new InternetAddress(remitente));
			for (String correo : destinatarios) {
				message.addRecipient(Message.RecipientType.TO, 
						new InternetAddress(correo));
			}

			Multipart multipart = new MimeMultipart();
			// Agregando contenido de texto
			MimeBodyPart messageBody = new MimeBodyPart();
			messageBody.setContent("<!DOCTYPE html>"
					+ "<html lang=\"es\">"
					+ "<head>"
					+ "    <meta charset=\"UTF-8\">"
					+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">"
					+ "    <title>Layout Email</title>"
					+ "    <style> .containertwo {  border: solid black 2px; width: auto; height: auto; "
					+ "position: relative; background-color: #ffffff;  } </style>"
					+ "</head>"
					+ "<body>" + body + "</body></html>", "text/html; charset=UTF-8");
			multipart.addBodyPart(messageBody);
			// Se valida si el archivo adjunto es null
			if (archivoAdjunto != null) {
				// Agregando archivo adjunto
				MimeBodyPart attachBody = new MimeBodyPart();
				// Tipo MIME del archivo adjunto
				DataSource source = new ByteArrayDataSource(
						archivoAdjunto, 
						metadatosArchivoAdjunto.get("tipoDeMime"));
				attachBody.setDataHandler(new DataHandler(source));
				// Nombre del archivo adjunto
				attachBody.setFileName(MimeUtility.encodeText(
						metadatosArchivoAdjunto.get("nombreArchivoAdjunto")));
				multipart.addBodyPart(attachBody);
			}

			message.setContent(multipart);

			message.saveChanges();
			Transport transport = session.getTransport("smtp");
			transport.connect(host, Integer.valueOf(port), 
					ConstantesCommons.CARACTERES.VACIO, ConstantesCommons.CARACTERES.VACIO);
			transport.sendMessage(message, message.getAllRecipients());
			transport.close();

			mensaje = "**** Correo enviado con exito ******";
			UtilidadesCommons.escribirMensajeEnLog(mensaje);
		} 
		catch (Exception e) {
			// Se obtiene el toString de la excepcion generada
			String msgExcepcion = UtilidadesCommons.getMessageException(e);
			mensaje = 
					"Ocurrio un error al enviar el correo electronico: " 
							+ msgExcepcion;
			// Se escribe el error en el log
			LogueoConsola.logInfo(mensaje);
			LogueoDetalle.logExcepcion("Ocurrio un error al enviar el correo electronico", "SendMail",
					MailHelper.class, e);
			LOGGER.log(Level.SEVERE,"Error al tratar de enviar el email: {0}", e.toString());
		}
	}

}
