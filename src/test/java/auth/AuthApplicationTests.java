package auth;

import auth.application.config.oauth2.Oauth2Settings;
import auth.dto.datatypes.TypeOfUser;
import auth.dto.request.CreateUserDTO;
import auth.dto.request.RoleDto;
import com.fasterxml.jackson.databind.JsonNode;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import jakarta.servlet.Filter;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@RunWith(SpringRunner.class)
@ContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public abstract class AuthApplicationTests {
    private final SecurityMockMvcRequestPostProcessors.UserRequestPostProcessor adminCredentials = SecurityMockMvcRequestPostProcessors.user("userAdmin").roles("ALL");
    @Value("${local.server.port}")
    public int port;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private Filter springSecurityFilterChain;

    public MockMvc mvc;

    @Before
    public void setUpGlobal() throws IOException {
        RestAssuredMockMvc.enableLoggingOfRequestAndResponseIfValidationFails();
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        RestAssured.port = port;

        mvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    public String getToken() {
//        CreateUserDTO createUserDTO = new CreateUserDTO();
//        createUserDTO.setUserName("testuser");
//        createUserDTO.setFirstName("Test Firstname");
//        createUserDTO.setLastName("Test Lastname");
//        createUserDTO.setOtherName("Test Othername");
//        createUserDTO.setContactEmail("test@mail.com");
//        createUserDTO.setContactPhonenumber("+2547291057862");
//        createUserDTO.setPassword("123456789");

        CreateUserDTO req = new CreateUserDTO();
        req.setFirstName("user1");
        req.setLastName("user2");
        req.setOtherName("Other name");
        req.setContactEmail("user1@admin.com");
        req.setUserNationalId("90876343");
        req.setContactPhoneNumber("07563425");
        req.setTypeOfUser(TypeOfUser.INTERNAL);

        String publicId = given()
                .contentType(ContentType.JSON)
                .body(req).log().all()
                .post("/users")
                .then().log().all()
                .statusCode(200)
                .extract().path("publicId");

//        JsonNode userq = RestAssuredMockMvc
//                .given()
//                .mockMvc(mvc)
//                .auth().with(adminCredentials)
//                .contentType(ContentType.JSON)
//                .body(createUserDTO).log().all()
//                .post("/users")
//                .then()
//                .statusCode(200)
//                .body(containsString("Test Firstname"))
//                .body(not(hasProperty("password")))
//                .body("verifiedEmail", equalTo(false))
//                .body("verifiedPhonenumber", equalTo(false))
//                .extract().as(JsonNode.class);

        JsonNode user = given()
                .get("/users/{publicId}", publicId)
                .then()
                .statusCode(200)
                .extract().as(JsonNode.class);

        RoleDto roleDto = new RoleDto("ROLE_ADMIN");
        given()
                .contentType("application/json")
                .body(roleDto).log().all()
                .put("/users/{publicId}/assignRole", UUID.fromString(publicId))
                .then().log().all()
                .statusCode(200);

//        given()
//                .post("/auth/profile")
//                .then().log().all()
//                .statusCode(401);

        Map<String, String> tokenAccessPayload = new HashMap<>();
        tokenAccessPayload.put("grant_type", Oauth2Settings.GRANT_TYPE_PASSWORD);
        tokenAccessPayload.put("username", user.get("userName").asText());
        tokenAccessPayload.put("password", user.get("userNationalId").asText());
        tokenAccessPayload.put("scope", "* openid");

        String accessToken = given()
                .header("Authorization", "Basic " + Base64.getEncoder().encodeToString("browser-client:secret".getBytes(StandardCharsets.UTF_8)))
                .formParams(tokenAccessPayload).log().all()
                .post("/oauth2/token")
                .then()
                .statusCode(200)
                .body("access_token", notNullValue())
                .body("token_type", notNullValue())
                .body("expires_in", notNullValue())
                .extract().path("access_token");
        return accessToken;
    }

}
