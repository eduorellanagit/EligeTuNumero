package com.eligetunumero.web.raffle.application.command.subirImagenPremio;

import com.eligetunumero.web.common.mediator.Request;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
@AllArgsConstructor
public class SubirImagenPremioRequest implements Request<SubirImagenPremioResponse> {

    private String token;
    private MultipartFile archivo;

}
