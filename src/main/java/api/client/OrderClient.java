package api.client;

import api.model.IngredientIds;
import api.spec.BaseSpec;
import api.spec.Endpoints;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static api.spec.Endpoints.BASE_URL;
import static io.restassured.RestAssured.given;

public class OrderClient {

    @Step("Получить список ингредиентов")
    public Response getIngredients() {
        return given().spec(BaseSpec.base())
                .when().get(Endpoints.INGREDIENTS);
    }

    @Step("Создать заказ")
    public Response createOrder(String accessToken, IngredientIds ids) {
        return given().spec(accessToken == null ? BaseSpec.base() : BaseSpec.auth(accessToken))
                .body(ids)
                .when().post(Endpoints.ORDERS);
    }

    @Step("Получить заказы текущего пользователя")
    public Response getUserOrders(String token) {
        RequestSpecification spec = given().baseUri(BASE_URL).basePath("/api/orders");
        if (token != null) {
            spec.header("Authorization", token);
        }
        return spec.when().get();
    }
}
