package steps.userchangedata;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import pojomodels.UserChangeDataPojo;
import steps.usercreation.UserCreationMainSteps;

import static io.restassured.RestAssured.given;

public class UserChangeDataMainSteps extends UserCreationMainSteps {

    @Step("Изменение данных пользователя в системе по эндпоиту /auth/user")
    public Response sendPatchRequestChangeData(String email, String password, String name){

        UserChangeDataPojo userChangeDataPojo =
                new UserChangeDataPojo(email, password, name);

        if (accessToken == null || accessToken.isBlank()) {
            throw new IllegalStateException("accessToken пустой. Сначала зарегистрируйтесь или авторизуйтесь!");
        }

        String token = accessToken.startsWith("Bearer ")
                ? accessToken.substring("Bearer ".length()).trim()
                : accessToken.trim();

               return given()
                        .header("Content-type", "application/json")
                        .auth().oauth2(token)
                        .and()
                        .body(userChangeDataPojo)
                        .when()
                        .patch(apiUserInformation);
    }

    @Step("Изменение данных пользователя БЕЗ email в системе по эндпоиту /auth/user")
    public Response sendPatchRequestChangeDataWithoutEmail(String password, String name){

        UserChangeDataPojo userChangeDataPojo =
                new UserChangeDataPojo(password, name);

        if (accessToken == null || accessToken.isBlank()) {
            throw new IllegalStateException("accessToken пустой. Сначала зарегистрируйтесь или авторизуйтесь!");
        }

        String token = accessToken.startsWith("Bearer ")
                ? accessToken.substring("Bearer ".length()).trim()
                : accessToken.trim();

        return given()
                .header("Content-type", "application/json")
                .auth().oauth2(token)
                .and()
                .body(userChangeDataPojo)
                .when()
                .patch(apiUserInformation);
    }

    @Step("Изменение данных пользователя БЕЗ авторизации в системе по эндпоиту /auth/user")
    public Response sendPatchRequestChangeDataWithoutAuthorised(String email, String password, String name){

        UserChangeDataPojo userChangeDataPojo =
                new UserChangeDataPojo(email, password, name);

        return given()
                .header("Content-type", "application/json")
                .and()
                .body(userChangeDataPojo)
                .when()
                .patch(apiUserInformation);
    }
}
