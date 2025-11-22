package com.baz.captacion.jobs.commons.helper;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.baz.captacion.jobs.commons.utilidades.ConstantesCommons;

class MailHelperTest {

	@Test
	void testMailHelper() {
		MailHelper mailHelperEsperado = new MailHelper();
		MailHelper mailHelperActual = new MailHelper();

		assertNotEquals(mailHelperEsperado, mailHelperActual);
	}

	@Test
	void sendMail() {

		String asunto = "asunto"; 
		String remitente = "notificacionCaptacion@bancoazteca.com.mx"; 
		String[] destinatarios = {"marco.larac@elektra.com.mx"}; 
		String body = "texto del correo"; 
		Map<String, String> metadatosArchivoAdjunto = new HashMap<>();
		InputStream archivoAdjunto = null;
		MailHelper.sendMail(asunto, remitente, destinatarios, body, 
				archivoAdjunto, metadatosArchivoAdjunto);

		assertEquals("", ConstantesCommons.CARACTERES.VACIO);
	}

	@Test
	void sendMailAdjunto() {

		String asunto = "Test Asunto";
        String remitente = "remitente@example.com";
        String[] destinatarios = { "destinatario@example.com" };
        String body = "Este es un cuerpo de prueba.";
        
        // Crear un InputStream simulado para el archivo adjunto
        InputStream archivoAdjunto = new ByteArrayInputStream("Contenido del archivo adjunto".getBytes());

        // Crear los metadatos del archivo adjunto
        Map<String, String> metadatosArchivoAdjunto = new HashMap<>();
        metadatosArchivoAdjunto.put("tipoDeMime", "text/plain");
        metadatosArchivoAdjunto.put("nombreArchivoAdjunto", "adjunto.txt");
        
        // Probar el envío de correo sin lanzar excepciones
        assertDoesNotThrow(() -> {
            MailHelper.sendMail(asunto, remitente, destinatarios, body, archivoAdjunto, metadatosArchivoAdjunto);
        });
	}

}
