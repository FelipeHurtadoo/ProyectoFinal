package co.edu.uniquindio.uniEventos.utils;

import java.io.*;

public class ArchivoUtils {

    public static void serializarObjeto(String ruta, Object objeto) throws IOException {
        try (ObjectOutputStream os = new ObjectOutputStream(new FileOutputStream(ruta))) {
            os.writeObject(objeto);
        } catch (IOException e) {
            System.err.println("Error al serializar el objeto: " + e.getMessage());
            throw e;
        }
    }

    public static Object deserializarObjeto(String ruta) throws IOException, ClassNotFoundException {
        try (ObjectInputStream is = new ObjectInputStream(new FileInputStream(ruta))) {
            return is.readObject();
        } catch (EOFException e) {
            System.err.println("El archivo está vacío o se llegó al final prematuramente: " + e.getMessage());
            return null;
        } catch (IOException e) {
            System.err.println("Error de E/S al deserializar el objeto: " + e.getMessage());
            throw e;
        } catch (ClassNotFoundException e) {
            System.err.println("Clase no encontrada durante la deserialización: " + e.getMessage());
            throw e;
        }
    }
}
