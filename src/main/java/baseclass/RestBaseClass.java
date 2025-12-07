package baseclass;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

public class RestBaseClass {

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru/api";
    }

    // Эндпоинты
    public String apiUserCreation = "/auth/register";
    public String apiUserInformation = "/auth/user";
    public String apiUserLogin = "/auth/login";

    // Тестовые данные для регистрации и авторизации
    protected static final String TEST_EMAIL = "AuthTest@yandex.ru";
    protected static final String TEST_PASSWORD = "AuthTestPassword";
    protected static final String TEST_NAME = "AuthTester";

    /*Методы для параметризации класса UserCreationTest*/
    private static Stream<Arguments> creationUserCredentialsProvider() {
        return Stream.of(
                Arguments.of("", TEST_PASSWORD, TEST_NAME),
                Arguments.of(TEST_EMAIL, "", TEST_NAME),
                Arguments.of(TEST_EMAIL, TEST_PASSWORD, "")
        );
    }

    /*Методы для параметризации класса UserLoginTest*/
    private static Stream<Arguments> logInUncorrectCredentialsProvider() {
        return Stream.of(
                Arguments.of(TEST_EMAIL + 1, TEST_PASSWORD),
                Arguments.of(TEST_EMAIL, TEST_PASSWORD + 1)
        );
    }

}
