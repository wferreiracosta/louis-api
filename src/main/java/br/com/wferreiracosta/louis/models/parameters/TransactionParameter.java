package br.com.wferreiracosta.louis.models.parameters;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransactionParameter(

        @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal amount,
        @NotNull @Positive Long payer,
        @NotNull @Positive Long payee

) {
}
