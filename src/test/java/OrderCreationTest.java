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
import steps.ordercreation.MessageSteps;
import steps.ordercreation.OrderCreationMainSteps;

public class OrderCreationTest extends RestBaseClass {

    private GeneralSteps generalSteps;
    private ResponseSteps responseSteps;
    private StatusCodeSteps statusCodeSteps;
    private MessageSteps messageSteps;
    private OrderCreationMainSteps postMainSteps;

    private OrderCreationMainSteps userCreationMainStepsOrderCreation;

    @BeforeEach
    @DisplayName("Инициализация конструкторов с шагами тестов")
    public void initStepsConstructors(){
        generalSteps = new GeneralSteps();
        responseSteps = new ResponseSteps();
        statusCodeSteps = new StatusCodeSteps();
        messageSteps = new MessageSteps();
        postMainSteps = new OrderCreationMainSteps();

        userCreationMainStepsOrderCreation = new OrderCreationMainSteps();
        postMainSteps.sendGetRequestListIngredient();
    }

    @AfterEach
    @DisplayName("Удаление нового пользователя после создания")
    public void deleteNewUser() {
        userCreationMainStepsOrderCreation.deleteUserIfExists();
    }

    @ParameterizedTest
    @DisplayName("Создание заказа из одного ингредиента БЕЗ авторизации")
    @MethodSource("creationOrderCredentialsProvider")
    public void createOrderWithIngredientsWithoutAuthorised(int i1){

        String id1 = postMainSteps.getIngredientIdByIndex(i1);

        Response response =
                postMainSteps.sendPostRequestOrderCreationWithoutAuthorised(new String[]{id1});

        statusCodeSteps.checkSuccessfulCodeStatus200(response);
        responseSteps.checkSuccessfulResponse(response);
        responseSteps.checkNameNewOrder(response);
        responseSteps.checkOrderNumberNewOrder(response);

        generalSteps.printResponseBodyToConsole(response);
    }

    @ParameterizedTest
    @MethodSource("creationOrderCredentialsProvider")
    @DisplayName("Создание заказа из одного ингредиента С авторизацией")
    public void createOrderWithIngredientsWithAuthorised(int i1){

        userCreationMainStepsOrderCreation.sendPostRequestUserCreation(TEST_EMAIL,TEST_PASSWORD,TEST_NAME);
        postMainSteps.setAccessToken(userCreationMainStepsOrderCreation.getAccessToken());

        String id1 = postMainSteps.getIngredientIdByIndex(i1);

        Response response =
                postMainSteps.sendPostRequestOrderCreationWithAuthorised(new String[]{id1});

        statusCodeSteps.checkSuccessfulCodeStatus200(response);
        responseSteps.checkSuccessfulResponse(response);
        responseSteps.checkNameNewOrder(response);
        responseSteps.checkOrderNumberNewOrder(response);

        generalSteps.printResponseBodyToConsole(response);

    }

    @ParameterizedTest
    @DisplayName("Создание заказа из двух ингредиентов БЕЗ авторизации")
    @MethodSource("creationOrderIndexesCredentialsProvider")
    public void createOrderWithIngredientsByIndexesWithoutAuthorised(int i1, int i2){

        String id1 = postMainSteps.getIngredientIdByIndex(i1);
        String id2 = postMainSteps.getIngredientIdByIndex(i2);

        Response response =
                postMainSteps.sendPostRequestOrderCreationWithoutAuthorised(new String[]{id1, id2});

        statusCodeSteps.checkSuccessfulCodeStatus200(response);
        responseSteps.checkSuccessfulResponse(response);
        responseSteps.checkNameNewOrder(response);
        responseSteps.checkOrderNumberNewOrder(response);

        generalSteps.printResponseBodyToConsole(response);
    }

    @ParameterizedTest
    @MethodSource("creationOrderIndexesCredentialsProvider")
    @DisplayName("Создание заказа из двух ингредиентов С авторизацией")
    public void createOrderWithIngredientsIndexesWithAuthorised(int i1, int i2){

        userCreationMainStepsOrderCreation.sendPostRequestUserCreation(TEST_EMAIL,TEST_PASSWORD,TEST_NAME);
        postMainSteps.setAccessToken(userCreationMainStepsOrderCreation.getAccessToken());

        String id1 = postMainSteps.getIngredientIdByIndex(i1);
        String id2 = postMainSteps.getIngredientIdByIndex(i2);

        Response response =
                postMainSteps.sendPostRequestOrderCreationWithAuthorised(new String[]{id1, id2});

        statusCodeSteps.checkSuccessfulCodeStatus200(response);
        responseSteps.checkSuccessfulResponse(response);
        responseSteps.checkNameNewOrder(response);
        responseSteps.checkOrderNumberNewOrder(response);

        generalSteps.printResponseBodyToConsole(response);

    }

    @Test
    @DisplayName("Попытка создания заказа БЕЗ ингредиентов")
    public void createOrderWithoutIngredients(){

        Response response =
                postMainSteps.sendPostRequestOrderCreationWithoutAuthorised(new String[]{});

        statusCodeSteps.checkCodeStatusBadRequest400(response);
        responseSteps.checkUnsuccessfulResponse(response);
        messageSteps.checkMessageIngredientIsEmpty(response);

        generalSteps.printResponseBodyToConsole(response);
    }

    @Test
    @DisplayName("Попытка создания заказа с неверным хэшем ингредиента")
    public void createOrderIncorrectHashOfIngredient(){

        String id1 = postMainSteps.getIngredientIdByIndex(1);

        Response response =
                postMainSteps.sendPostRequestOrderCreationWithoutAuthorised(new String[]{id1 + 12345});

        statusCodeSteps.checkCodeStatusInternalServerError500(response);

        generalSteps.printResponseBodyToConsole(response);
    }
}
