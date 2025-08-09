package tests;

import api.client.UserClient;
import api.model.User;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class RegisterTest {

    private final UserClient userClient = new UserClient();

    private String createdAccessToken;
    private User baseUser;

    @Before
    public void setUp() {
        baseUser = new User(TestData.uniqEmail(), TestData.password(), TestData.name());
        createdAccessToken = null;
    }

    @After
    public void tearDown() {
        if (createdAccessToken != null) {
            userClient.deleteMe(createdAccessToken);
        }
    }

    @Test
    @DisplayName("Создание уникального пользователя")
    @Description("Успешная регистрация: 200/201, success=true, присутствуют токены и объект user")
    public void shouldCreateUniqueUser() {
        Response resp = userClient.register(baseUser);
        resp.then().statusCode(anyOf(is(200), is(201)))
                .body("success", is(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue())
                .body("user.email", equalTo(baseUser.email.toLowerCase()));

        JsonPath jp = resp.then().extract().jsonPath();
        createdAccessToken = jp.getString("accessToken");
        assertNotNull("accessToken должен вернуться", createdAccessToken);
    }

    @Test
    @DisplayName("Создание пользователя, который уже зарегистрирован")
    @Description("Повторная регистрация должна вернуть 403 и сообщение об ошибке")
    public void shouldRejectExistingUser() {
        Response first = userClient.register(baseUser);
        first.then().statusCode(anyOf(is(200), is(201)));
        createdAccessToken = first.then().extract().path("accessToken");

        userClient.register(new User(baseUser.email, baseUser.password, baseUser.name))
                .then().statusCode(403)
                .body("success", is(false))
                .body("message", anyOf(
                        equalToIgnoringCase("User already exists"),
                        containsString("already exists")
                ));
    }

    @Test
    @DisplayName("Создание пользователя без обязательного поля")
    @Description("Пропуск email/password/name должен приводить к 403 с сообщением о необходимости полей")
    public void shouldFailWhenRequiredFieldMissing() {
        User withoutName = new User(TestData.uniqEmail(), TestData.password(), null);

        userClient.register(withoutName)
                .then().statusCode(403)
                .body("success", is(false))
                .body("message", anyOf(
                        equalToIgnoringCase("Email, password and name are required fields"),
                        containsString("required")
                ));
    }
}
