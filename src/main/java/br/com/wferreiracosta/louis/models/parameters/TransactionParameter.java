package br.com.wferreiracosta.louis.models.parameters;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransactionParameter(

        @NotNull @Positive BigDecimal amount,
        Long payer,
        Long payee

) {
}
