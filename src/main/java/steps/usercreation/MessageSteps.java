package steps.usercreation;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static org.hamcrest.Matchers.equalTo;

public class MessageSteps {

    @Step("Проверка сообщения о том, что пользователь уже существует")
    public void checkUsingRepeatMessage(Response response) {
        response.then().assertThat().body("message", equalTo("User already exists"));
    }

    @Step("Проверка сообщения о недостаточности данных")
    public void checkMessageWithoutRequiredFields(Response response) {
        response.then().assertThat().body("message", equalTo("Email, password and name are required fields"));
    }

}
