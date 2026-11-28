package com.eligetunumero.web.common.services;

import com.eligetunumero.web.common.exception.exceptions.EmptyFile;
import com.eligetunumero.web.common.exception.exceptions.FileTooLarge;
import com.eligetunumero.web.common.exception.exceptions.UnsupportedFileFormat;
import com.eligetunumero.web.raffle.domain.port.AlmacenamientoR2;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
@RequiredArgsConstructor
public class SubirImagenUseCase {

    private static final long TAMANO_MAXIMO_BYTES = 8L * 1024 * 1024;
    private final AlmacenamientoR2 almacenamientoR2;
    private static final java.util.Set<String> IMAGENES = java.util.Set.of("image/jpeg", "image/png", "image/webp");

    public String subirImagen (MultipartFile file) { return subir(file, false); }
    public String subirComprobante (MultipartFile file) { return subir(file, true); }


    private String subir (MultipartFile file, boolean permitePdf) {

        if (file == null || file.isEmpty()) {
            throw new EmptyFile();
        }

        if (file.getSize() > TAMANO_MAXIMO_BYTES) {
            throw new FileTooLarge(TAMANO_MAXIMO_BYTES);
        }

        String tipo = file.getContentType() == null ? null : file.getContentType()
                .toLowerCase().split(";")[0].trim();

        boolean esImagen = tipo != null && IMAGENES.contains(tipo);
        boolean esPdf = permitePdf && "application/pdf".equals(tipo);

        if (!esImagen && !esPdf) { throw new UnsupportedFileFormat(tipo); }
        if (!contenidoCoincide(file, tipo)) { throw new UnsupportedFileFormat(tipo); }

        return almacenamientoR2.guardar(file);
    }

    private static boolean contenidoCoincide(MultipartFile file, String tipo) {
        try (var in = file.getInputStream()) {
            byte[] h = in.readNBytes(12);
            if (h.length < 12) return false;
            return switch (tipo) {
                case "image/jpeg" -> (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF;
                case "image/png" -> (h[0] & 0xFF) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G';
                case "image/webp" -> h[0] == 'R' && h[1] == 'I' && h[2] == 'F' && h[3] == 'F'
                        && h[8] == 'W' && h[9] == 'E' && h[10] == 'B' && h[11] == 'P';
                case "application/pdf" -> h[0] == '%' && h[1] == 'P' && h[2] == 'D' && h[3] == 'F';
                default -> false;
            };
        } catch (java.io.IOException e) {
            return false;
        }
    }

}
