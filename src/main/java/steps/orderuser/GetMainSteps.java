package steps.orderuser;

import baseclass.RestBaseClass;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import steps.ordercreation.PostMainSteps;

import static io.restassured.RestAssured.given;

public class GetMainSteps extends PostMainSteps {

    @Step("Получить заказы конкретного пользователя БЕЗ авторизации по эндпоинту /api/orders")
    public Response sendGetRequestCurrentUserWithoutAuthorised() {

        Response response =
                given()
                      .header("Content-type", "application/json")
                      .when()
                      .get(apiOrderCreate);
        return response;

    }

    @Step("Получить заказы конкретного пользователя С авторизации по эндпоинту /api/orders")
    public Response sendGetRequestCurrentUserWithAuthorised() {

        if (accessToken == null || accessToken.isBlank()) {
            throw new IllegalStateException("accessToken пустой. Сначала зарегистрируйтесь или авторизуйтесь!");
        }

        String token = accessToken.startsWith("Bearer ")
                ? accessToken.substring("Bearer ".length()).trim()
                : accessToken.trim();

        return given()
                .header("Content-type", "application/json")
                .auth().oauth2(token)
                .when()
                .get(apiOrderCreate);

    }
}
