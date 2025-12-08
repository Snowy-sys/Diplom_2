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
import steps.ordercreation.OrderCreationMainSteps;
import steps.orderuser.OrderUserMainSteps;
import steps.orderuser.MessageSteps;

public class OrderUserTest extends RestBaseClass {

    private GeneralSteps generalSteps;
    private ResponseSteps responseSteps;
    private StatusCodeSteps statusCodeSteps;
    private OrderUserMainSteps orderUserMainSteps;
    private MessageSteps messageSteps;
    private OrderCreationMainSteps postMainStepsOrderCreation;

    private OrderCreationMainSteps userCreationMainStepsOrderCreation;

    @BeforeEach
    @DisplayName("Инициализация конструкторов с шагами тестов")
    public void initStepsConstructors(){
        generalSteps = new GeneralSteps();
        responseSteps = new ResponseSteps();
        statusCodeSteps = new StatusCodeSteps();
        orderUserMainSteps = new OrderUserMainSteps();
        messageSteps = new MessageSteps();

        userCreationMainStepsOrderCreation = new OrderCreationMainSteps();
        postMainStepsOrderCreation = new OrderCreationMainSteps();
    }

    @AfterEach
    @DisplayName("Удаление нового пользователя после создания")
    public void deleteNewUser() {
        userCreationMainStepsOrderCreation.deleteUserIfExists();
    }

    @Test
    @DisplayName("Попытка получения заказа конкретного пользователя БЕЗ авторизации")
    public void checkGetOrderCurrentUserWithoutAuthorised() {

        Response response =
                orderUserMainSteps.sendGetRequestCurrentUserWithoutAuthorised();

        statusCodeSteps.checkCodeStatusUnauthorized401(response);
        responseSteps.checkUnsuccessfulResponse(response);
        messageSteps.checkMessageWithUnauthorised(response);

        generalSteps.printResponseBodyToConsole(response);
    }

    @ParameterizedTest
    @MethodSource("creationOrderCredentialsProvider")
    @DisplayName("Попытка получения заказа конкретного пользователя C авторизацией")
    public void checkGetOrderCurrentUserWithAuthorised(int i1) {

        userCreationMainStepsOrderCreation.sendPostRequestUserCreation(TEST_EMAIL,TEST_PASSWORD,TEST_NAME);
        postMainStepsOrderCreation.setAccessToken(userCreationMainStepsOrderCreation.getAccessToken());
        orderUserMainSteps.setAccessToken(userCreationMainStepsOrderCreation.getAccessToken());

        postMainStepsOrderCreation.sendGetRequestListIngredient();
        String id1 = postMainStepsOrderCreation.getIngredientIdByIndex(i1);

        Response responseOrderCreation =
                postMainStepsOrderCreation.sendPostRequestOrderCreationWithAuthorised(new String[]{id1});

        Response response =
                orderUserMainSteps.sendGetRequestCurrentUserWithAuthorised();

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
