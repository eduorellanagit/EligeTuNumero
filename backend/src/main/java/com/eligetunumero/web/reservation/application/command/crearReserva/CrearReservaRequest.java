package com.eligetunumero.web.reservation.application.command.crearReserva;

import com.eligetunumero.web.common.mediator.Request;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
@AllArgsConstructor
public class CrearReservaRequest implements Request<Void> {

    private Long idRifa;

    private List<Integer> numeros;
    private String nombre;
    private String apellido;
    private String dni;
    private String whatsapp;
    private String direccion;

    private MultipartFile comprobante;

}
