/**
 * 
 */
package com.baz.captacion.jobs.commons.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * @author Marco Antonio Lara de la Cruz
 *
 */
class ResponseTest {
	
	@Test
	void testResponse() {
		Response response = new Response(1, "EXITO");
		int codigoEsperado = 1;
		int codigoActual = response.getCodigoOperacion();
		assertAll( 
			"Verificaciones múltiples", 
			() -> assertEquals(codigoEsperado, codigoActual, "Los códigos no coinciden") 
		);
	}
	
	@Test
	void testGetAndSetMensaje() {
		Response response = new Response();
		response.setMensaje("EXITO");
		String msgEsperado = "EXITO";
		String msgActual = response.getMensaje();
		assertEquals(msgEsperado, msgActual);
	}
	
	@Test
	void testGetAndSetCodigoOperacion() {
		Response response = new Response();
		response.setCodigoOperacion(1);
		int msgEsperado = 1;
		int msgActual = response.getCodigoOperacion();
		assertEquals(msgEsperado, msgActual);
	}
	
	@Test
	void testToString() {
		Response response = new Response(1, "EXITO");
		String msgTipoMsgActual = response.toString();
		assertEquals("Response [Codigo de operacion = " + 1 + ", Mensaje = " + "EXITO" + "]", msgTipoMsgActual);
	}
	
}
