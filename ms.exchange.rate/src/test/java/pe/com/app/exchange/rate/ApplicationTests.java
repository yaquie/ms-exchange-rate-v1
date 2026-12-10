package pe.com.app.exchange.rate;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
class ApplicationTests {

	@Test
	void contextLoads() {
		given()
				.when().get("/exchange/transaccion/1")
				.then()
				.statusCode(204);
	}
}
