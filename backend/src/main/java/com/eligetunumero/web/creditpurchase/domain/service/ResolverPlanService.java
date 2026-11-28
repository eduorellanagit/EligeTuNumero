package com.eligetunumero.web.creditpurchase.domain.service;

import com.eligetunumero.web.common.enums.CreditPlan;
import com.eligetunumero.web.creditpurchase.domain.exception.InvalidCreditPlan;
import org.springframework.stereotype.Component;

@Component
public class ResolverPlanService {

    public CreditPlan resolverPlan(String planId) {

        try {
            return CreditPlan.valueOf(planId.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidCreditPlan(planId);
        }

    }

}
