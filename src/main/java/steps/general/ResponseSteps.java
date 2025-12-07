package steps.general;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static org.hamcrest.Matchers.equalTo;

public class ResponseSteps {

    @Step("Проверка положительного ответа success:true")
    public void checkSuccessfulResponse(Response response) {
        response.then().assertThat().body("success", equalTo(true));
    }

    @Step("Проверка негативного ответа success:false")
    public void checkUnsuccessfulResponse(Response response) {
        response.then().assertThat().body("success", equalTo(false));
    }

}
