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
import steps.userchangedata.MessageSteps;
import steps.userchangedata.PatchMainSteps;
import steps.usercreation.PostMainSteps;

public class UserChangeDataTest extends RestBaseClass {

    private GeneralSteps generalSteps;
    private ResponseSteps responseSteps;
    private StatusCodeSteps statusCodeSteps;
    private MessageSteps messageSteps;
    private PatchMainSteps patchMainSteps;
    private PostMainSteps postMainSteps;

    @BeforeEach
    @DisplayName("Инициализация конструкторов с шагами тестов и создание нового пользователя")
    public void initStepsConstructors(){
        generalSteps = new GeneralSteps();
        responseSteps = new ResponseSteps();
        statusCodeSteps = new StatusCodeSteps();
        messageSteps = new MessageSteps();
        patchMainSteps = new PatchMainSteps();
        postMainSteps = new PostMainSteps();

        postMainSteps.sendPostRequestUserCreation(TEST_EMAIL,TEST_PASSWORD,TEST_NAME);

        patchMainSteps.setAccessToken(postMainSteps.getAccessToken());
    }

    @AfterEach
    @DisplayName("Удаление нового пользователя после создания")
    public void deleteNewUser() {
        postMainSteps.deleteUserIfExists();
    }

    @ParameterizedTest
    @MethodSource("changeUserDataCredentialsProvider")
    @DisplayName("Попытка изменения почты, имени или пароля с авторизацией")
    public void checkChangeDataEmailPassNameWithAuthorised(String email, String password, String name) {
        Response response =
                patchMainSteps.sendPatchRequestChangeData(email,
                        password, name);

        statusCodeSteps.checkSuccessfulCodeStatus200(response);
        responseSteps.checkSuccessfulResponse(response);

        responseSteps.checkEmailNewUser(response);
        responseSteps.checkNameNewUser(response);

        generalSteps.printResponseBodyToConsole(response);
    }

    @ParameterizedTest
    @MethodSource("changeUserDataCredentialsProviderWithoutEmail")
    @DisplayName("Попытка изменения имени или пароля с авторизацией")
    public void checkChangeDataPassNameWithAuthorised(String password, String name) {
        Response response =
                patchMainSteps.sendPatchRequestChangeDataWithoutEmail(password, name);

        statusCodeSteps.checkSuccessfulCodeStatus200(response);
        responseSteps.checkSuccessfulResponse(response);

        responseSteps.checkEmailNewUser(response);
        responseSteps.checkNameNewUser(response);

        generalSteps.printResponseBodyToConsole(response);
    }

    @Test
    @DisplayName("Попытка изменения имени или пароля БЕЗ авторизации")
    public void checkChangeDataEmailPassNameWithoutAuthorised() {
        Response response =
                patchMainSteps.sendPatchRequestChangeDataWithoutAuthorised(
                        RestBaseClass.TEST_EMAIL,
                        RestBaseClass.TEST_PASSWORD,
                        RestBaseClass.TEST_NAME);

        statusCodeSteps.checkCodeStatusUnauthorized401(response);
        responseSteps.checkUnsuccessfulResponse(response);
        messageSteps.checkMessageWithUnauthorised(response);

        generalSteps.printResponseBodyToConsole(response);
    }

    @Test
    @DisplayName("Попытка изменить почту, которая уже используется")
    public void checkChangeDataEmailIsExists() {
        Response response =
                patchMainSteps.sendPatchRequestChangeData(
                        "",
                        RestBaseClass.TEST_PASSWORD,
                        RestBaseClass.TEST_NAME);

        statusCodeSteps.checkCodeStatusWithErrorInFieldsOrWithoutFields403(response);
        responseSteps.checkUnsuccessfulResponse(response);
        messageSteps.checkMessageMailExists(response);

        generalSteps.printResponseBodyToConsole(response);
    }
}


