package auth.web;

import auth.AuthApplicationTests;
import org.junit.Test;

import static io.restassured.RestAssured.given;


public class InternalRestControllerTests extends AuthApplicationTests {

    @Test
    public void testGetUser() {
        given()
                .queryParam("username", "123456")
                .get("/internal/user")
                .then().log().all()
                .statusCode(200);
    }

    @Test
    public void testGetUserByPublicId() {
        given()
                .get("/internal/user/{publicId}", "bb874ce2-dc46-4f11-8915-c1d644f236df")
                .then().log().all()
                .statusCode(200);
    }

    @Test
    public void testValidateUserHasRole() {
        given()
                .queryParam("roleName", "ROLE_ADMIN")
                .queryParam("userPublicId", "bb874ce2-dc46-4f11-8915-c1d644f236df")
                .get("/internal/validateUserHasRole")
                .then().log().all()
                .statusCode(200);
    }
}
