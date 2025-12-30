import baseclass.RestBaseClass;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import steps.general.GeneralSteps;
import steps.general.ResponseSteps;
import steps.general.StatusCodeSteps;
import steps.usercreation.UserCreationMainSteps;
import steps.userlogin.MessageSteps;
import steps.userlogin.UserLoginMainSteps;

public class UserLoginTest extends RestBaseClass {

    private GeneralSteps generalSteps;
    private ResponseSteps responseSteps;
    private StatusCodeSteps statusCodeSteps;
    private UserLoginMainSteps userLoginMainSteps;
    private MessageSteps messageSteps;

    private UserCreationMainSteps userCreationMainStepsUserCreation;

    @BeforeEach
    @DisplayName("Инициализация конструкторов с шагами тестов и создание нового пользователя")
    public void initStepsConstructors(){
        generalSteps = new GeneralSteps();
        responseSteps = new ResponseSteps();
        statusCodeSteps = new StatusCodeSteps();
        userLoginMainSteps = new UserLoginMainSteps();
        messageSteps = new MessageSteps();

        userCreationMainStepsUserCreation = new UserCreationMainSteps();
        userCreationMainStepsUserCreation.sendPostRequestUserCreation(TEST_EMAIL,TEST_PASSWORD,TEST_NAME);
    }

    @AfterEach
    @DisplayName("Удаление нового пользователя после создания")
    public void deleteNewUser() {
        userCreationMainStepsUserCreation.deleteUserIfExists();
    }

    @Test
    @DisplayName("Авторизация пользователя с корректным email и паролем")
    public void userLogIn() {

        Response response =
                userLoginMainSteps.sendPostRequestUserLogin(
                        RestBaseClass.TEST_EMAIL,
                        RestBaseClass.TEST_PASSWORD);

        statusCodeSteps.checkSuccessfulCodeStatus200(response);
        responseSteps.checkSuccessfulResponse(response);

        responseSteps.checkAccessTokenNewUser(response);
        responseSteps.checkRefreshTokenNewUser(response);
        responseSteps.checkEmailNewUser(response);
        responseSteps.checkNameNewUser(response);

        generalSteps.printResponseBodyToConsole(response);
    }

    @ParameterizedTest
    @MethodSource("logInUncorrectCredentialsProvider")
    @DisplayName("Попытка авторизации пользователя с неверным email и паролем")
    public void courierLogInWithUncorrectFields(String email, String password) {

        Response response =
                userLoginMainSteps.sendPostRequestUserLogin(email, password);

        statusCodeSteps.checkCodeStatusUnauthorized401(response);
        messageSteps.checkUncorrectEmailOrPasswordMessage(response);

        generalSteps.printResponseBodyToConsole(response);
    }
}
