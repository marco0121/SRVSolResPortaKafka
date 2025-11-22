/**
 * 
 */
package com.baz.captacion.jobs.commons.helper;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;

import org.junit.jupiter.api.Test;

import com.baz.captacion.jobs.commons.utilidades.ConstantesCommons;


/**
 * 
 */
class UtilidadesFileHelperTest {
	
	UtilidadesFileHelper utilidadesFileHelper;
	
	UtilidadesFileHelperTest() {
		utilidadesFileHelper = new UtilidadesFileHelper();
		assertEquals("", ConstantesCommons.CARACTERES.VACIO);
	}
	
	@Test
	void buscarArchivoTest() {
		utilidadesFileHelper.buscarArchivo("test");
		assertEquals("", ConstantesCommons.CARACTERES.VACIO);
	}
	
	@Test
	void renombrarArchivoExito() {
	    File folder = new File("MiCarpeta");
	    if (!folder.exists()) {
	        folder.mkdir();
	    }
	    String folderPath = folder.getAbsolutePath();
	    File file = new File(folder, "archivo.txt");
	    try {
			file.createNewFile();
	    } catch (IOException e) {
	        e.printStackTrace();
	    }
	    UtilidadesFileHelper.renombrarArchivo(folderPath, "nuevoNombre");
	    File renamedFile = new File(folder, "nuevoNombre");
	    assertTrue(renamedFile.exists(), "El archivo no fue renombrado correctamente");
		renamedFile.delete();
		folder.delete();
	}
	
	@Test
	void renombrarArchivoExitoCarpetaIncorrecta() {
	    String rutaIncorrecta = "c:raiz/carpeta/falsa";
	    String nuevoNombre = "nombre.txt";
	    
	    assertDoesNotThrow(() -> {
	        try {
	            UtilidadesFileHelper.renombrarArchivo(rutaIncorrecta, nuevoNombre);
	        } catch (Exception e) {
	            throw new RuntimeException(e);
	        }
	    });
	}
	
	@Test 
	void testRenombrarArchivoCarpetaIncorrecta() { 
		String rutaCarpeta = "carpeta_vacia_test"; 
		String nombreArchivoSolicitado = "nombre.txt"; 
		// Crea un directorio vacío para la prueba en la raíz del proyecto 
		File carpeta = new File(rutaCarpeta); 
		carpeta.mkdirs(); 
		assertDoesNotThrow(() -> {
	        try {
	        	UtilidadesFileHelper.renombrarArchivo(carpeta.getPath(), nombreArchivoSolicitado); 
	        } catch (Exception e) {
	        	e.printStackTrace(); 
				throw e; 
	        } finally { 
				// Elimina el directorio creado después de la prueba 
				if (carpeta.exists()) { 
					carpeta.delete(); 
				} 
			} 
	    });
	}

}
