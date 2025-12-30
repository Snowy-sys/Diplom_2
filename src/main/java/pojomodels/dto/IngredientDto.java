package pojomodels.dto;

import io.qameta.allure.internal.shadowed.jackson.annotation.JsonIgnoreProperties;
import io.qameta.allure.internal.shadowed.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class IngredientDto {

    @JsonProperty("_id")
    private String _id;

    private String name;
    private String type;
    private Integer price;
}
