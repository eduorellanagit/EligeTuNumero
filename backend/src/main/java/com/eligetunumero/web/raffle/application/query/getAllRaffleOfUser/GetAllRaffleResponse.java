package com.eligetunumero.web.raffle.application.query.getAllRaffleOfUser;

import com.eligetunumero.web.raffle.domain.entity.Raffle;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@AllArgsConstructor
@Data
public class GetAllRaffleResponse {
    private List<Raffle> raffles;
}
