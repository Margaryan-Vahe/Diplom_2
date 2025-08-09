package tests;

import api.client.UserClient;
import api.model.Credentials;
import api.model.User;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertNotNull;

public class LoginTest {

    private final UserClient userClient = new UserClient();

    private User baseUser;
    private String registeredAccessToken;

    @Before
    public void setUp() {
        baseUser = new User(TestData.uniqEmail(), TestData.password(), TestData.name());
        Response create = userClient.register(baseUser);
        create.then().statusCode(anyOf(is(200), is(201)))
                .body("success", is(true));
        registeredAccessToken = create.then().extract().path("accessToken");
        assertNotNull("accessToken должен вернуться при регистрации", registeredAccessToken);
    }

    @After
    public void tearDown() {
        if (registeredAccessToken != null) {
            userClient.deleteMe(registeredAccessToken);
        }
    }

    @Test
    @DisplayName("Успешный логин существующим пользователем")
    @Description("POST /api/auth/login -> 200, success=true, присутствуют accessToken/refreshToken и объект user")
    public void shouldLoginWithValidCredentials() {
        Credentials creds = new Credentials(baseUser.email, baseUser.password);

        Response resp = userClient.login(creds);
        resp.then().statusCode(200)
                .body("success", is(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue())
                .body("user.email", equalTo(baseUser.email.toLowerCase()));

        String loginAccessToken = resp.then().extract().path("accessToken");
        assertNotNull("accessToken должен вернуться при логине", loginAccessToken);
    }

    @Test
    @DisplayName("Логин с неверными данными")
    @Description("POST /api/auth/login -> 401, success=false, корректное сообщение об ошибке")
    public void shouldFailLoginWithInvalidCredentials() {
        Credentials wrong = new Credentials(baseUser.email, "Wrong" + baseUser.password);

        userClient.login(wrong)
                .then().statusCode(401)
                .body("success", is(false))
                .body("message", anyOf(
                        equalToIgnoringCase("email or password are incorrect"),
                        containsString("incorrect")
                ));
    }
}
