package api.client;

import api.model.Credentials;
import api.model.User;
import api.spec.BaseSpec;
import api.spec.Endpoints;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class UserClient {

    @Step("Регистрация пользователя")
    public Response register(User user) {
        return given().spec(BaseSpec.base())
                .body(user)
                .when().post(Endpoints.REGISTER);
    }

    @Step("Логин пользователя")
    public Response login(Credentials creds) {
        return given().spec(BaseSpec.base())
                .body(creds)
                .when().post(Endpoints.LOGIN);
    }

    @Step("Получить профиль текущего пользователя")
    public Response getMe(String accessToken) {
        return given().spec(BaseSpec.auth(accessToken))
                .when().get(Endpoints.USER);
    }

    @Step("Обновить профиль пользователя")
    public Response patchMe(String accessToken, Object patchBody) {
        return given().spec(accessToken == null ? BaseSpec.base() : BaseSpec.auth(accessToken))
                .body(patchBody)
                .when().patch(Endpoints.USER);
    }

    @Step("Удалить пользователя (очистка данных)")
    public Response deleteMe(String accessToken) {
        return given().spec(BaseSpec.auth(accessToken))
                .when().delete(Endpoints.USER);
    }
}
