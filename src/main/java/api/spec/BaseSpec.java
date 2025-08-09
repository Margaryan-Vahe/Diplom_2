package api.spec;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.specification.RequestSpecification;

import static io.restassured.http.ContentType.JSON;

public class BaseSpec {

    private static final AllureRestAssured ALLURE = new AllureRestAssured();

    public static RequestSpecification base() {
        return new RequestSpecBuilder()
                .setBaseUri(Endpoints.BASE_URL)
                .setContentType(JSON)
                .setAccept(JSON)
                .addFilter(ALLURE)
                .log(LogDetail.METHOD)
                .log(LogDetail.URI)
                .build();
    }

    public static RequestSpecification auth(String accessToken) {
        return base().header("Authorization", accessToken);
    }
}
