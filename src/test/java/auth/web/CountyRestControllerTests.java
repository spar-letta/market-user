package auth.web;

import auth.AuthApplicationTests;
import org.junit.Test;

import java.util.UUID;

import static io.restassured.RestAssured.given;

public class CountyRestControllerTests extends AuthApplicationTests {

    @Test
    public void getCounties() {

        String token = getToken();
        String countyPublicId = given()
                .header("Authorization", "Bearer " + token)
                .get("/counties")
                .then().log().all()
                .statusCode(200)
                .extract().path("content[21].publicId");

        given()
                .header("Authorization", "Bearer " + token)
                .get("/counties/{countyPublicId}/subCounties", UUID.fromString(countyPublicId))
                .then().log().all()
                .statusCode(200);
    }


}
