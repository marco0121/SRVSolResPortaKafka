package com.baz.captacion.jobs.commons.utilidades;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;

import org.junit.jupiter.api.Test;

class UtilidadesCommonsTest {

	@Test
	void testUtilidadesCommons() {
		UtilidadesCommons utilidadesCommonsEsperado = new UtilidadesCommons();
		UtilidadesCommons utilidadesCommonsActual = new UtilidadesCommons();
		
		assertNotEquals(utilidadesCommonsEsperado, utilidadesCommonsActual);
	}
	
	@Test
	void testGetMessageExceptionV1() {
		String msgEsperado = "La excepcion es null";
		String msgActual = UtilidadesCommons.getMessageException(null);
		assertEquals(msgEsperado, msgActual);
	}
	
	@Test
	void testGetMessageExceptionV2() {
		Exception ex = new Exception("Mensaje");
		String msgActual = UtilidadesCommons.getMessageException(ex);
		assertEquals(ex.toString(), msgActual);
	}
	
	@Test
	void testObtenerUserDir() {
		String userDir = "/home/rcbatch";
		String directorioEsperado = "/home/rcbatch/SRVreportedashsolicporta".replace("/", File.separator).trim();
		String directorioActual = UtilidadesCommons.obtenerUserDir(userDir);
		
		assertEquals(directorioEsperado, directorioActual);
	}

}
