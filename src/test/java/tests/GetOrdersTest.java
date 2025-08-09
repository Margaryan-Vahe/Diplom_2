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

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class GetOrdersTest {

    private final UserClient userClient = new UserClient();
    private final OrderClient orderClient = new OrderClient();

    private String accessToken;
    private List<String> validId;

    @Before
    public void setUp() {
        User u = new User(TestData.uniqEmail(), TestData.password(), TestData.name());
        Response reg = userClient.register(u);
        reg.then().statusCode(anyOf(is(200), is(201))).body("success", is(true));
        accessToken = reg.then().extract().path("accessToken");
        assertNotNull("accessToken должен вернуться при регистрации", accessToken);

        Response ingr = orderClient.getIngredients();
        ingr.then().statusCode(200).body("success", is(true));
        validId = ingr.then().extract().path("data._id");
        assertNotNull("Список ингредиентов должен прийти", validId);
        assertTrue("Должен быть хотя бы один ингредиент", validId.size() > 0);

        List<String> ids = validId.size() >= 2
                ? Arrays.asList(validId.get(0), validId.get(1))
                : Collections.singletonList(validId.get(0));

        orderClient.createOrder(accessToken, new IngredientIds(ids))
                .then().statusCode(anyOf(is(200), is(201)))
                .body("success", is(true));
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteMe(accessToken);
        }
    }

    @Test
    @DisplayName("GET /api/orders — авторизованный пользователь получает список своих заказов")
    @Description("Ожидаем 200, success=true, массив orders не пуст, присутствуют total и totalToday")
    public void shouldGetOrdersWithAuth() {
        orderClient.getUserOrders(accessToken)
                .then().statusCode(200)
                .body("success", is(true))
                .body("orders", notNullValue())
                .body("orders.size()", greaterThan(0))
                .body("total", notNullValue())
                .body("totalToday", notNullValue());
    }

    @Test
    @DisplayName("GET /api/orders — неавторизованный пользователь получает 401")
    @Description("Без заголовка Authorization ожидаем 401 и сообщение об ошибке")
    public void shouldFailGetOrdersWithoutAuth() {
        orderClient.getUserOrders(null)
                .then().statusCode(401)
                .body("success", is(false))
                .body("message", anyOf(
                        equalToIgnoringCase("You should be authorised"),
                        containsString("authoris")
                ));
    }
}
