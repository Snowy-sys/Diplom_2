package steps.ordercreation;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static org.hamcrest.Matchers.equalTo;

public class MessageSteps {

    @Step("Проверка сообщения об отсутствии ингредиента в запросе")
    public void checkMessageIngredientIsEmpty(Response response) {
        response.then().assertThat().body("message", equalTo("Ingredient ids must be provided"));
    }
}
