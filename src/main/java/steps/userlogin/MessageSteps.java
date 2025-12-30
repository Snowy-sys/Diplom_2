package steps.userlogin;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static org.hamcrest.Matchers.equalTo;

public class MessageSteps {

    @Step("Проверка сообщения о том, что почта или пароль пользователя неверные")
    public void checkUncorrectEmailOrPasswordMessage(Response response) {
        response.then().assertThat().body("message", equalTo("email or password are incorrect"));
    }
}
