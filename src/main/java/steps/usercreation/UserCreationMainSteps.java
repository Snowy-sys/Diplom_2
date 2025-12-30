package steps.usercreation;

import baseclass.RestBaseClass;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import lombok.Getter;
import lombok.Setter;
import pojomodels.UserCreationPojo;

import static io.restassured.RestAssured.given;

public class UserCreationMainSteps extends RestBaseClass {

    protected String email;
    protected String password;
    protected String name;

    @Getter
    @Setter
    protected String accessToken;

    @Step("Создать нового пользователя по эндпоинту /auth/register")
    public Response sendPostRequestUserCreation(String email, String password, String name){

        this.email = email;
        this.password = password;
        this.name = name;

        UserCreationPojo userCreationPojo =
                new UserCreationPojo(email, password, name);

        Response response =
                given()
                        .header("Content-type", "application/json")
                        .and()
                        .body(userCreationPojo)
                        .when()
                        .post(apiUserCreation);

        String bearerToken = response.jsonPath().get("accessToken");

        if (bearerToken != null) {
            this.accessToken = bearerToken;
        }

        return response;
    }

    @Step("Удаление нового пользователя если он существует")
    public Response deleteUserIfExists() {

        if (accessToken == null || accessToken.isBlank()) {
            return null;
        }

        String token = accessToken.startsWith("Bearer ")
                ? accessToken.substring("Bearer ".length()).trim()
                : accessToken.trim();

        Response response = given()
                .header("Content-type", "application/json")
                .auth().oauth2(token)
                .when()
                .delete(apiUserInformation);

        return response;
    }
}
