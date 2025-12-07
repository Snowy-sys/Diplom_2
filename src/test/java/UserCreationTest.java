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
import steps.usercreation.PostMainSteps;

public class UserCreationTest extends RestBaseClass {

    private GeneralSteps generalSteps;
    private ResponseSteps responseSteps;
    private StatusCodeSteps statusCodeSteps;
    private MessageSteps messageSteps;
    private PostMainSteps postMainSteps;
    private steps.usercreation.ResponseSteps responseStepsUserCreation;

    @BeforeEach
    @DisplayName("Инициализация конструкторов с шагами тестов")
    public void initStepsConstructors(){
        generalSteps = new GeneralSteps();
        responseSteps = new ResponseSteps();
        statusCodeSteps = new StatusCodeSteps();
        messageSteps = new MessageSteps();
        postMainSteps = new PostMainSteps();
        responseStepsUserCreation = new steps.usercreation.ResponseSteps();
    }

    @AfterEach
    @DisplayName("Удаление нового пользователя после создания")
    public void deleteNewUser() {
        postMainSteps.deleteUserIfExists();
    }

    @Test
    @DisplayName("Создание нового пользователя")
    public void newUserCreation() {
        Response response =
                postMainSteps.sendPostRequestUserCreation(
                        RestBaseClass.TEST_EMAIL,
                        RestBaseClass.TEST_PASSWORD,
                        RestBaseClass.TEST_NAME);

        statusCodeSteps.checkSuccessfulCodeStatus200(response);
        responseSteps.checkSuccessfulResponse(response);

        responseStepsUserCreation.checkAccessTokenNewUser(response);
        responseStepsUserCreation.checkRefreshTokenNewUser(response);
        responseStepsUserCreation.checkEmailNewUser(response);
        responseStepsUserCreation.checkNameNewUser(response);

        generalSteps.printResponseBodyToConsole(response);

    }

    @Test
    @DisplayName("Попытка создать нового пользователя повторно с аналогичными данными")
    public void newUserCreationRepeat() {
        Response firstResponse =
                postMainSteps.sendPostRequestUserCreation(
                        RestBaseClass.TEST_EMAIL,
                        RestBaseClass.TEST_PASSWORD,
                        RestBaseClass.TEST_NAME);

        statusCodeSteps.checkSuccessfulCodeStatus200(firstResponse);
        responseSteps.checkSuccessfulResponse(firstResponse);

        responseStepsUserCreation.checkAccessTokenNewUser(firstResponse);
        responseStepsUserCreation.checkRefreshTokenNewUser(firstResponse);
        responseStepsUserCreation.checkEmailNewUser(firstResponse);
        responseStepsUserCreation.checkNameNewUser(firstResponse);

        generalSteps.printResponseBodyToConsole(firstResponse);

        Response secondResponse =
                postMainSteps.sendPostRequestUserCreation(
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
                postMainSteps.sendPostRequestUserCreation(email, password, name);

        statusCodeSteps.checkCodeStatusWithErrorInFieldsOrWithoutFields403(response);
        responseSteps.checkUnsuccessfulResponse(response);

        messageSteps.checkMessageWithoutRequiredFields(response);
        generalSteps.printResponseBodyToConsole(response);
    }

}
