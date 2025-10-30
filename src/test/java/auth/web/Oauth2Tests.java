package auth.web;

import auth.AuthApplicationTests;
import auth.dto.datatypes.TypeOfUser;
import auth.dto.request.CreateCountyUserDTO;
import auth.dto.request.CreateUserDTO;
import auth.dto.request.RoleDto;
import io.restassured.http.ContentType;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@Slf4j
public class Oauth2Tests extends AuthApplicationTests {
    @Test
    public void standardEndpoints() {
        given()
                .get("/.well-known/openid-configuration")
                .then().log().all()
                .statusCode(200);

        given()
                .get("/oauth2/jwks")
                .then().log().all()
                .statusCode(200);
    }

    @Test
    public void testLogin() {
        String token = getToken();
        given()
                .header("Authorization", "Bearer " + token).log().all()
                .get("/profile")
                .then().log().all()
                .statusCode(200)
                .body("firstName", equalTo("user1"))
                .body("lastName", equalTo("user2"))
                .body("otherName", equalTo("Other name"))
                .body("userName", equalTo("user1@admin.com"))
                .body("contactEmail", equalTo("user1@admin.com"))
                .body("contactPhonenumber", equalTo("07563425"))
                .body("verifiedEmail", equalTo(false))
                .body("verifiedPhonenumber", equalTo(false));

        Map<String, String> introspectPayload = new HashMap<>();
        introspectPayload.put("token", token);

        given()
                .header("Authorization", "Basic " + Base64.getEncoder().encodeToString("browser-client:secret".getBytes(StandardCharsets.UTF_8)))
                .formParams(introspectPayload)
                .post("/oauth2/introspect")
                .then()
                .statusCode(200);
    }

    @Test
    public void testGetAllRoleWorks() {
        String token = getToken();
        given()
                .header("Authorization", "Bearer " + token).log().all()
                .get("/users")
                .then().log().all()
                .statusCode(200);

    }

    @Test
    public void testGetRoleWorks() {
        String token = getToken();
        given()
                .header("Authorization", "Bearer " + token).log().all()
                .get("/users/{publicId}", "bb874ce2-dc46-4f11-8915-c1d644f236df")
                .then().log().all()
                .statusCode(200);
    }

    @Test
    public void testAddRoleToUser() {
        RoleDto roleDto = new RoleDto("ROLE_ADMIN");
        given()
                .contentType("application/json")
                .body(roleDto).log().all()
                .put("/users/{publicId}/assignRole", "bb874ce2-dc46-4f11-8915-c1d644f236df")
                .then().log().all()
                .statusCode(200);
    }

    @Test
    public void testGetUsersWorks() {
        String token = getToken();
        given()
                .header("Authorization", "Bearer " + token).log().all()
                .queryParam("roleName", "ROLE_SECRETARY")
                .get("/users")
                .then().log().all()
                .statusCode(200);
    }

    @Test
    public void testCreatePublicNormalUserWorks(){
        CreateUserDTO req = new CreateUserDTO();
        req.setFirstName("user1");
        req.setLastName("user2");
        req.setOtherName("Other name");
        req.setUserName("user1user1");
        req.setContactEmail("user1@admin.com");
        req.setPassword("123user!u");
        req.setUserNationalId("90876343");
        req.setTypeOfUser(TypeOfUser.PUBLIC_NORMAL);

        given()
                .contentType(ContentType.JSON)
                .body(req).log().all()
                .post("/users")
                .then().log().all()
                .statusCode(200);
    }

    @Test
    public void testCreateInternalUserWorks(){
        CreateUserDTO req = new CreateUserDTO();
        req.setFirstName("user1");
        req.setLastName("user2");
        req.setOtherName("Other name");
        req.setContactEmail("user1@admin.com");
        req.setUserNationalId("90876343");
        req.setContactPhoneNumber("07563425");
        req.setTypeOfUser(TypeOfUser.INTERNAL);

        given()
                .contentType(ContentType.JSON)
                .body(req).log().all()
                .post("/users")
                .then().log().all()
                .statusCode(200);
    }

    @Test
    public void testCreateCountyOfficerUserWorks(){

        String token = getToken();
        String countyPublicId = given()
                .header("Authorization", "Bearer " + token)
                .queryParam("countyName", "Tharaka-Nithi")
                .get("/counties")
                .then().log().all()
                .statusCode(200)
                .body("content.size()", equalTo(1))
                .extract().path("content[0].publicId");

        CreateCountyUserDTO req = new CreateCountyUserDTO(
                "county1",
                "county2",
                "Other name",
                "county1@admin.com",
                "0708765432",
                "90876342",
                UUID.fromString(countyPublicId),
                null,
                TypeOfUser.COUNTY_COOPERATIVE_OFFICER
        );

        given()
                .contentType(ContentType.JSON)
                .body(req).log().all()
                .post("/users/countyUser")
                .then().log().all()
                .statusCode(200);
    }

    @Test
    public void testCheckUseNameWorks() {
        given()
                .queryParam("userName", "booker")
                .get("/users/checkUserName")
                .then().log().all()
                .statusCode(200);
    }


}
