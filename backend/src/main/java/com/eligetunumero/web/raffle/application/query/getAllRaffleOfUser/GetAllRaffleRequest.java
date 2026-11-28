package com.eligetunumero.web.raffle.application.query.getAllRaffleOfUser;

import com.eligetunumero.web.common.mediator.Request;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetAllRaffleRequest implements Request<GetAllRaffleResponse> {
    private String token;
}
