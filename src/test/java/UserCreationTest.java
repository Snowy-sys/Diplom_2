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
import steps.usercreation.MessageSteps;
import steps.usercreation.UserCreationMainSteps;

public class UserCreationTest extends RestBaseClass {

    private GeneralSteps generalSteps;
    private ResponseSteps responseSteps;
    private StatusCodeSteps statusCodeSteps;
    private MessageSteps messageSteps;
    private UserCreationMainSteps userCreationMainSteps;

    @BeforeEach
    @DisplayName("Инициализация конструкторов с шагами тестов")
    public void initStepsConstructors(){
        generalSteps = new GeneralSteps();
        responseSteps = new ResponseSteps();
        statusCodeSteps = new StatusCodeSteps();
        messageSteps = new MessageSteps();
        userCreationMainSteps = new UserCreationMainSteps();
    }

    @AfterEach
    @DisplayName("Удаление нового пользователя после создания")
    public void deleteNewUser() {
        userCreationMainSteps.deleteUserIfExists();
    }

    @Test
    @DisplayName("Создание нового пользователя")
    public void newUserCreation() {

        Response response =
                userCreationMainSteps.sendPostRequestUserCreation(
                        RestBaseClass.TEST_EMAIL,
                        RestBaseClass.TEST_PASSWORD,
                        RestBaseClass.TEST_NAME);

        statusCodeSteps.checkSuccessfulCodeStatus200(response);
        responseSteps.checkSuccessfulResponse(response);

        responseSteps.checkAccessTokenNewUser(response);
        responseSteps.checkRefreshTokenNewUser(response);
        responseSteps.checkEmailNewUser(response);
        responseSteps.checkNameNewUser(response);

        generalSteps.printResponseBodyToConsole(response);

    }

    @Test
    @DisplayName("Попытка создать нового пользователя повторно с аналогичными данными")
    public void newUserCreationRepeat() {

        Response firstResponse =
                userCreationMainSteps.sendPostRequestUserCreation(
                        RestBaseClass.TEST_EMAIL,
                        RestBaseClass.TEST_PASSWORD,
                        RestBaseClass.TEST_NAME);

        statusCodeSteps.checkSuccessfulCodeStatus200(firstResponse);
        responseSteps.checkSuccessfulResponse(firstResponse);

        responseSteps.checkAccessTokenNewUser(firstResponse);
        responseSteps.checkRefreshTokenNewUser(firstResponse);
        responseSteps.checkEmailNewUser(firstResponse);
        responseSteps.checkNameNewUser(firstResponse);

        generalSteps.printResponseBodyToConsole(firstResponse);

        Response secondResponse =
                userCreationMainSteps.sendPostRequestUserCreation(
                        RestBaseClass.TEST_EMAIL,
                        RestBaseClass.TEST_PASSWORD,
                        RestBaseClass.TEST_NAME);

        statusCodeSteps.checkCodeStatusWithErrorInFieldsOrWithoutFields403(secondResponse);
        responseSteps.checkUnsuccessfulResponse(secondResponse);

        messageSteps.checkUsingRepeatMessage(secondResponse);
        generalSteps.printResponseBodyToConsole(secondResponse);

    }

    @ParameterizedTest
    @MethodSource("creationUserCredentialsProvider")
    @DisplayName("Попытка создать пользователя без заполнения обязательных полей")
    public void userCreationWithoutRequiredFields(String email, String password, String name){

        Response response =
                userCreationMainSteps.sendPostRequestUserCreation(email, password, name);

        statusCodeSteps.checkCodeStatusWithErrorInFieldsOrWithoutFields403(response);
        responseSteps.checkUnsuccessfulResponse(response);

        messageSteps.checkMessageWithoutRequiredFields(response);
        generalSteps.printResponseBodyToConsole(response);
    }
}
