package steps.userchangedata;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static org.hamcrest.Matchers.equalTo;

public class MessageSteps {

    @Step("Проверка сообщения о запросе авторизации")
    public void checkMessageWithUnauthorised(Response response) {
        response.then().assertThat().body("message", equalTo("You should be authorised"));
    }

    @Step("Проверка сообщения об уже используемой почте")
    public void checkMessageMailExists(Response response) {
        response.then().assertThat().body("message", equalTo("User with such email already exists"));
    }
}
