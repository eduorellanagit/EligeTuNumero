package com.eligetunumero.web.raffle.application.query.getByOwnerSlugAndSlug;

import com.eligetunumero.web.common.mediator.Request;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetByOwnerSlugEtcRequest implements Request<GetByOwnerSlugEtcResponse> {

    private String ownerSlug;
    private Long rifaId;

}
