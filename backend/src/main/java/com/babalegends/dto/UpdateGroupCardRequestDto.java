package com.babalegends.dto;

import com.babalegends.entity.enums.VoteCategory;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

@Schema(description = "Dados para edição da carta de um membro no grupo pelo administrador (fornecer 'overall' OU mapa de 'attributes', nunca ambos)")
public record UpdateGroupCardRequestDto(
        @Schema(description = "Novo overall desejado de 0 a 100 (redistribui os seis atributos preservando o formato da carta)", example = "75", minimum = "0", maximum = "100")
        @Min(value = 0, message = "Value must be between 0 and 100")
        @Max(value = 100, message = "Value must be between 0 and 100")
        Integer overall,

        @Schema(description = "Atributos individuais a atualizar (PACE, SHOOTING, PASSING, DRIBBLING, DEFENDING, PHYSICALITY), de 0 a 100 cada",
                example = "{\"PACE\": 80, \"SHOOTING\": 75}")
        Map<VoteCategory, @NotNull(message = "Attribute value is required.")
        @Min(value = 0, message = "Value must be between 0 and 100")
        @Max(value = 100, message = "Value must be between 0 and 100") Integer> attributes
) {

    @JsonIgnore
    @AssertTrue(message = "Provide either 'overall' or 'attributes', never both")
    public boolean isExactlyOneMode() {
        boolean hasOverall = overall != null;
        boolean hasAttributes = attributes != null && !attributes.isEmpty();
        return hasOverall ^ hasAttributes;
    }
}
