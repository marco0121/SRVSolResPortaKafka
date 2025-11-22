package com.baz.captacion.jobs.commons.excepciones;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PropiedadesExcepcionTest {

	@Test
	void testPropiedadesExcepcionC1() {
		String mensajeEsperado = "Mensaje para prueba de PropiedadesExcepcion";
		PropiedadesExcepcion propiedadesExcepcion = 
				new PropiedadesExcepcion(mensajeEsperado);
		String mensajeActual = propiedadesExcepcion.getMessage();
		
		assertEquals(mensajeEsperado, mensajeActual);
	}
	
	@Test
	void testPropiedadesExcepcionC2() {
		String mensajeEsperado = "Mensaje para prueba de PropiedadesExcepcion";
		Exception e = null;
		PropiedadesExcepcion propiedadesExcepcion = 
				new PropiedadesExcepcion(mensajeEsperado, e);
		String mensajeActual = propiedadesExcepcion.getMessage();
		
		assertEquals(mensajeEsperado, mensajeActual);
	}

}
