package co.edu.uniquindio.uniEventos.utils;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.WriterException;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.nio.file.Files;

public class QRUtils {

    public static void generarQR(String texto, String rutaArchivo) throws WriterException, IOException {
        int ancho = 300;
        int alto = 300;
        String formato = "png";

        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");

        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(texto, BarcodeFormat.QR_CODE, ancho, alto, hints);

        Path path = FileSystems.getDefault().getPath(rutaArchivo);

        // Verificar si la carpeta existe, si no, crearla
        if (Files.notExists(path.getParent())) {
            Files.createDirectories(path.getParent());
        }

        MatrixToImageWriter.writeToPath(bitMatrix, formato, path);
    }
}
