/**
 * 
 */
package com.baz.adn.configuracion;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * @author mlara
 *
 */
class ConfiguracionesTest {

	@Test
	void testConfiguraciones() {
		String properties = Configuraciones.PROPERTIES_ADMIN;
		assertEquals(Configuraciones.PROPERTIES_ADMIN, properties);
	}

}
