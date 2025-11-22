package com.baz.adn.configuracion;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.commons.lang3.StringUtils;

import com.bancoazteca.captacion.log.cntrl.LogueoDetalle;
import com.baz.captacion.jobs.commons.excepciones.PropiedadesExcepcion;
import com.baz.captacion.jobs.commons.utilidades.ConstantesCommons;
import com.baz.captacion.jobs.portabilidad.utils.Constantes;

/**
 * Clase que contiene los metodos necesarios para lectura
 * del archivo de properties y para la obtencion de las 
 * propiedades en base a su clave.
 * @author Marco Antonio Lara de la Cruz
 * @version 0.0.1
 *
 */
public class Propiedades {

  // Variable en donde cargaremos el Properties
  private static final Properties props = new Properties();
  private static final Logger LOGGER = Logger.getLogger(Propiedades.class.getName());

  /**
   * Constructor sin parametros que carga el properties 
   * definido en la clase de Configuraciones
   */
  public Propiedades() {
    this(Configuraciones.PROPERTIES_ADMIN);
  }

  /**
   * Constructor que inicializa la carga de un archivo de properties
   * @param nombreArchivo Nombre del archivo de properties
   */
  public Propiedades(String nombreArchivo) {
    cargaArchivoProperties(nombreArchivo);
  }

  /**
   * Metodo que realiza la carga del properties en la variable 
   * estatica props
   * @param archivo Nombre del archivo de properties
   */
  private void cargaArchivoProperties(String archivo) {
    try (FileInputStream file = new FileInputStream(Propiedades.obtenRutaProperties() + archivo);
        InputStreamReader inputStreamReader = new InputStreamReader(file, StandardCharsets.UTF_8)) {
      props.load(inputStreamReader);
    }
    catch (Exception ex) {
      LogueoDetalle.logExcepcion("Ocurrio un error al cargar las propiedades de configuración",
          "cargaArchivoProperties", Propiedades.class, ex);
      LOGGER.log(Level.SEVERE,Constantes.TIPO_ESTATUS_ERROR,ex);
    }
  }
  
  /**
   * Metodo especifico que se ocupa para obtener la definicion de un SP en 
   * base a su clave.
   * @param identificador Clave de operacion del SP
   * @return Devuelve la cadena con la definicion del SP
   * @throws PropiedadesExcepcion
   */
  public String obtenBaseDatos(String identificador) {
    String parametro = obtenValorParametro(ConstantesCommons.PROPERTIES_SECCION_BASE_DATOS, identificador);
    if (StringUtils.isBlank(parametro)) {
      throw new IllegalArgumentException("Ocurrió un error al obtener la propiedad.");
    }
    return parametro;
  }

  /**
   * Metodo que obtiene el valor de una propiedad en base a su 
   * seccion.identificador
   * @param seccion Seccion en el properties
   * @param identificador Identificador de la propiedad
   * @return Devuelve el valor de la propiedad
   * @throws PropiedadesExcepcion
   */
  public String obtenValorParametro(String seccion, String identificador) {
    String property = props.getProperty(seccion + ConstantesCommons.CARACTERES.PUNTO + identificador);
    if (property == null) {
      throw new IllegalArgumentException("Ocurrió un error al obtener la propiedad.");
    }
    return property.trim();
  }

  /**
   * Metodo que obtiene la ruta absoluta en donde se encuentra el archivo
   * de properties.
   * @return Devulve la cadena con la ruta absoluta en donde se encuentra el archivo
   */
  private static String obtenRutaProperties() {
    return System.getProperty(ConstantesCommons.DIR_CONFIG_BASE) 
    		+ File.separator + ConstantesCommons.RUTA_CONFIG + File.separator;
  }

}
