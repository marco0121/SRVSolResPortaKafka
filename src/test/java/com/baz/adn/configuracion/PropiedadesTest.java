package com.baz.adn.configuracion;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PropiedadesTest {
	
	@Test
	void testObtenBaseDatos() {
		Propiedades propiedades = new Propiedades(
				"E:\\Users\\mlara\\Documents\\Sistemas_centrales\\"
				+ "Proyectos_java_sin_versionar\\JobSistemasCentrales\\"
				+ "config\\Job_reversocaja_des.properties");
		
		String identificador = "00099";
		String messageIfAssertFails = "Ocurrió un error al obtener la propiedad. " + identificador;
        assertThrows(IllegalArgumentException.class, () -> {
        	propiedades.obtenBaseDatos(identificador);
        }, messageIfAssertFails);
	    
	}

}
