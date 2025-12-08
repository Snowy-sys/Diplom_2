package pojomodels.dto;

import io.qameta.allure.internal.shadowed.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class IngredientListResponseDto {
    private boolean success;
    private List<IngredientDto> data;

}
