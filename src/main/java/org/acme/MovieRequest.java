package org.acme;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Was ein Besucher beim Anlegen und Ändern schicken darf: keine ID und keine Besucher-Kennung. */
public record MovieRequest(
        @NotBlank @Size(max = 100) String title,
        @NotBlank @Size(max = 40) String category,
        @Min(1) @Max(1000) int duration) {
}
