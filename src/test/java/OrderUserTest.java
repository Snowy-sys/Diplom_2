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
import steps.ordercreation.PostMainSteps;
import steps.orderuser.GetMainSteps;
import steps.orderuser.MessageSteps;

public class OrderUserTest extends RestBaseClass {

    private GeneralSteps generalSteps;
    private ResponseSteps responseSteps;
    private StatusCodeSteps statusCodeSteps;
    private GetMainSteps getMainSteps;
    private MessageSteps messageSteps;
    private PostMainSteps postMainStepsOrderCreation;

    private steps.usercreation.PostMainSteps postMainStepsUserCreation;

    @BeforeEach
    @DisplayName("Инициализация конструкторов с шагами тестов")
    public void initStepsConstructors(){
        generalSteps = new GeneralSteps();
        responseSteps = new ResponseSteps();
        statusCodeSteps = new StatusCodeSteps();
        getMainSteps = new GetMainSteps();
        messageSteps = new MessageSteps();

        postMainStepsUserCreation = new steps.usercreation.PostMainSteps();
        postMainStepsOrderCreation = new PostMainSteps();
    }

    @AfterEach
    @DisplayName("Удаление нового пользователя после создания")
    public void deleteNewUser() {
        postMainStepsUserCreation.deleteUserIfExists();
    }

    @Test
    @DisplayName("Попытка получения заказа конкретного пользователя БЕЗ авторизации")
    public void checkGetOrderCurrentUserWithoutAuthorised() {
        Response response =
                getMainSteps.sendGetRequestCurrentUserWithoutAuthorised();

        statusCodeSteps.checkCodeStatusUnauthorized401(response);
        responseSteps.checkUnsuccessfulResponse(response);
        messageSteps.checkMessageWithUnauthorised(response);

        generalSteps.printResponseBodyToConsole(response);
    }

    @ParameterizedTest
    @MethodSource("creationOrderCredentialsProvider")
    @DisplayName("Попытка получения заказа конкретного пользователя C авторизацией")
    public void checkGetOrderCurrentUserWithAuthorised(int i1) {

        postMainStepsUserCreation.sendPostRequestUserCreation(TEST_EMAIL,TEST_PASSWORD,TEST_NAME);
        postMainStepsOrderCreation.setAccessToken(postMainStepsUserCreation.getAccessToken());
        getMainSteps.setAccessToken(postMainStepsUserCreation.getAccessToken());

        postMainStepsOrderCreation.sendGetRequestListIngredient();
        String id1 = postMainStepsOrderCreation.getIngredientIdByIndex(i1);

        Response responseOrderCreation =
                postMainStepsOrderCreation.sendPostRequestOrderCreationWithAuthorised(new String[]{id1});

        Response response =
                getMainSteps.sendGetRequestCurrentUserWithAuthorised();

        statusCodeSteps.checkSuccessfulCodeStatus200(response);
        responseSteps.checkSuccessfulResponse(response);

        responseSteps.checkOrderStatus(response);
        responseSteps.checkTotalOrders(response);
        responseSteps.checkTotalTodayOrders(response);
        responseSteps.checkCreatedAtOrders(response);
        responseSteps.checkUpdatedAtOrders(response);

        generalSteps.printResponseBodyToConsole(response);
    }

}
