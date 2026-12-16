package org.emmek.IEG.payloads;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * PUN generale del mese, €/kWh per fascia.
 */
public record PunDTO(
        @NotNull(message = "mese obbligatorio") @Min(value = 1, message = "mese da 1 a 12")
        @Max(value = 12, message = "mese da 1 a 12") Integer mese,
        @NotNull(message = "anno obbligatorio") @Min(value = 2000, message = "anno non valido") Integer anno,
        @NotNull(message = "F1 obbligatorio") @Positive(message = "F1 deve essere positivo") Double f1,
        @NotNull(message = "F2 obbligatorio") @Positive(message = "F2 deve essere positivo") Double f2,
        @NotNull(message = "F3 obbligatorio") @Positive(message = "F3 deve essere positivo") Double f3
) {
}
