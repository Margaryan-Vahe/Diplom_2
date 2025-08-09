package tests;

import api.client.UserClient;
import api.model.User;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertNotNull;

public class UserPatchTest {

    private final UserClient userClient = new UserClient();

    private User registeredUser;
    private String accessToken;

    @Before
    public void setUp() {
        registeredUser = new User(TestData.uniqEmail(), TestData.password(), TestData.name());
        Response create = userClient.register(registeredUser);
        create.then().statusCode(anyOf(is(200), is(201)))
                .body("success", is(true));
        accessToken = create.then().extract().path("accessToken");
        assertNotNull("accessToken должен вернуться при регистрации", accessToken);
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteMe(accessToken);
        }
    }

    @Test
    @DisplayName("PATCH /api/auth/user с авторизацией — любое поле можно изменить")
    @Description("Меняем name и email, ожидаем 200 и обновлённый объект user в ответе")
    public void shouldPatchUserWithAuth() {
        String newName = TestData.name();
        String newEmail = TestData.uniqEmail();

        Map<String, Object> patch = new HashMap<>();
        patch.put("name", newName);
        patch.put("email", newEmail);

        userClient.patchMe(accessToken, patch)
                .then().statusCode(200)
                .body("success", is(true))
                .body("user.name", equalTo(newName))
                .body("user.email", equalTo(newEmail.toLowerCase()));


        userClient.getMe(accessToken)
                .then().statusCode(200)
                .body("success", is(true))
                .body("user.name", equalTo(newName))
                .body("user.email", equalTo(newEmail.toLowerCase()));
    }

    @Test
    @DisplayName("PATCH /api/auth/user без авторизации — любое поле изменить нельзя, система возвращает ошибку")
    @Description("Пытаемся изменить name и email без токена: получаем 401 и убеждаемся, что данные не изменились")
    public void shouldNotPatchUserWithoutAuth_andNothingChanges() {
        String attemptedName = TestData.name();
        String attemptedEmail = TestData.uniqEmail();

        Map<String, Object> patch = new HashMap<>();
        patch.put("name", attemptedName);
        patch.put("email", attemptedEmail);

        userClient.patchMe(null, patch)
                .then().statusCode(401)
                .body("success", is(false))
                .body("message", anyOf(
                        equalToIgnoringCase("You should be authorised"),
                        containsString("authoris")
                ));

        userClient.getMe(accessToken)
                .then().statusCode(200)
                .body("success", is(true))
                .body("user.name", equalTo(registeredUser.name))
                .body("user.email", equalTo(registeredUser.email.toLowerCase()));
    }
}
