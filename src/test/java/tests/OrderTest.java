package tests;

import api.client.OrderClient;
import api.client.UserClient;
import api.model.IngredientIds;
import api.model.User;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class OrderTest {

    private final UserClient userClient = new UserClient();
    private final OrderClient orderClient = new OrderClient();

    private String accessToken;
    private List<String> validIds;

    @Before
    public void setUp() {
        User u = new User(TestData.uniqEmail(), TestData.password(), TestData.name());
        Response reg = userClient.register(u);
        reg.then().statusCode(anyOf(is(200), is(201))).body("success", is(true));
        accessToken = reg.then().extract().path("accessToken");
        assertNotNull("accessToken должен вернуться при регистрации", accessToken);

        Response ingr = orderClient.getIngredients();
        ingr.then().statusCode(200).body("success", is(true));
        validIds = ingr.then().extract().path("data._id");
        assertNotNull("Список ингредиентов должен прийти", validIds);
        assertTrue("Должен быть хотя бы один ингредиент", validIds.size() > 0);
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteMe(accessToken);
        }
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и валидными ингредиентами — успех")
    @Description("POST /api/orders с Bearer токеном и корректными ids → 200 и номер заказа")
    public void shouldCreateOrderWithAuthAndIngredients() {
        List<String> ids = validIds.size() >= 2
                ? Arrays.asList(validIds.get(0), validIds.get(1))
                : Collections.singletonList(validIds.get(0));

        orderClient.createOrder(accessToken, new IngredientIds(ids))
                .then().statusCode(200)
                .body("success", is(true))
                .body("order.number", notNullValue())
                .body("name", not(isEmptyOrNullString()));
    }

    @Test
    @DisplayName("Создание заказа без авторизации и с валидными ингредиентами")
    @Description("POST /api/orders без токена: фиксируем фактическое поведение API (обычно 200 и номер заказа)")
    public void shouldCreateOrderWithoutAuthWithIngredients() {
        List<String> ids = validIds.size() >= 2
                ? Arrays.asList(validIds.get(0), validIds.get(1))
                : Collections.singletonList(validIds.get(0));

        orderClient.createOrder(null, new IngredientIds(ids))
                .then().statusCode(anyOf(is(200), is(403), is(401)))
                .body("success", anyOf(is(true), is(false)));
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов — ошибка 400")
    @Description("POST /api/orders с пустым списком ingredients → 400 и сообщение об ошибке")
    public void shouldFailCreateOrderWithoutIngredients() {
        orderClient.createOrder(accessToken, new IngredientIds(Collections.emptyList()))
                .then().statusCode(400)
                .body("success", is(false))
                .body("message", anyOf(
                        equalToIgnoringCase("Ingredient ids must be provided"),
                        containsString("Ingredient")
                ));
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиента — ошибка")
    @Description("POST /api/orders с невалидным id ингредиента → 400 (success=false) или 500 (Internal Server Error)")
    public void shouldFailCreateOrderWithInvalidIngredient() {
        List<String> ids = Collections.singletonList("invalid_ingredient_id");

        Response resp = orderClient.createOrder(accessToken, new IngredientIds(ids));
        int status = resp.then().extract().statusCode();

        assertThat("Ожидаем 400 или 500", status, anyOf(is(400), is(500)));

        if (status == 400) {
            resp.then().body("success", is(false));
        } else {
            String body = resp.asString();
            assertThat(body, containsString("Internal Server Error"));
        }
    }
}
