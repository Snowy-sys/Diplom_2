package steps.ordercreation;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import pojomodels.dto.IngredientDto;
import pojomodels.dto.IngredientListResponseDto;
import pojomodels.OrderCreationPojo;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static io.restassured.RestAssured.given;

public class OrderCreationMainSteps extends steps.usercreation.UserCreationMainSteps {

    private List<IngredientDto> cachedIngredients = Collections.emptyList();
    private List<String> cachedIngredientIds = Collections.emptyList();

    public List<IngredientDto> getCachedIngredients() {
        return cachedIngredients;
    }

    public List<String> getCachedIngredientIds() {
        return cachedIngredientIds;
    }

    public String getIngredientIdByIndex(int index) {
        return cachedIngredientIds.get(index);
    }

    @Step("Получить список ингредиентов по эндпоинту /api/ingredients и сохранить data и _id")
    public Response sendGetRequestListIngredient() {

        Response response = given()
                .header("Content-type", "application/json")
                .when()
                .get(apiIngredientList);

        // парсим и сохраняем
        IngredientListResponseDto dto = response.as(IngredientListResponseDto.class);

        if (dto != null && dto.getData() != null) {
            cachedIngredients = dto.getData();
            cachedIngredientIds = dto.getData().stream()
                    .map(IngredientDto::get_id)
                    .collect(Collectors.toList());
        } else {
            cachedIngredients = Collections.emptyList();
            cachedIngredientIds = Collections.emptyList();
        }

        return response;
    }

    @Step("Создание заказа в системе БЕЗ авторизации по эндпоиту /api/orders")
    public Response sendPostRequestOrderCreationWithoutAuthorised(String[] ingredient){

        OrderCreationPojo orderCreationPojo =
                new OrderCreationPojo(ingredient);

        return given()
                .header("Content-type", "application/json")
                .and()
                .body(orderCreationPojo)
                .when()
                .post(apiOrderCreate);
    }

    @Step("Создание заказа в системе C авторизацией по эндпоиту /api/orders")
    public Response sendPostRequestOrderCreationWithAuthorised(String[] ingredient){

        OrderCreationPojo orderCreationPojo =
                new OrderCreationPojo(ingredient);

        if (accessToken == null || accessToken.isBlank()) {
            throw new IllegalStateException("accessToken пустой. Сначала зарегистрируйтесь или авторизуйтесь!");
        }

        String token = accessToken.startsWith("Bearer ")
                ? accessToken.substring("Bearer ".length()).trim()
                : accessToken.trim();

        return given()
                .header("Content-type", "application/json")
                .auth().oauth2(token)
                .and()
                .body(orderCreationPojo)
                .when()
                .post(apiOrderCreate);
    }
}
