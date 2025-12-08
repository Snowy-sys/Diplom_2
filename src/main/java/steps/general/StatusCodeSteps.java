package steps.general;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static org.apache.http.HttpStatus.*;

public class StatusCodeSteps {

    @Step("Проверка статуса кода 403")
    public void checkCodeStatusWithErrorInFieldsOrWithoutFields403(Response response){
        response.then().statusCode(SC_FORBIDDEN);
    }

    @Step("Проверка статуса кода 200")
    public void checkSuccessfulCodeStatus200(Response response){
        response.then().statusCode(SC_OK);
    }

    @Step("Проверка статуса кода 201")
    public void checkSuccessfulCodeStatus201(Response response){
        response.then().statusCode(SC_CREATED);
    }

    @Step("Проверка статуса кода 401")
    public void checkCodeStatusUnauthorized401(Response response){
        response.then().statusCode(SC_UNAUTHORIZED);
    }

    @Step("Проверка статуса кода 500")
    public void checkCodeStatusInternalServerError500(Response response){
        response.then().statusCode(SC_INTERNAL_SERVER_ERROR);
    }

    @Step("Проверка статуса кода 400")
    public void checkCodeStatusBadRequest400(Response response){
        response.then().statusCode(SC_BAD_REQUEST);
    }

}
