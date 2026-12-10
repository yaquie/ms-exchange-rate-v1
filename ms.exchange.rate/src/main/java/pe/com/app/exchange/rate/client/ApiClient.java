package pe.com.app.exchange.rate.client;

import java.util.Map;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import io.smallrye.mutiny.Uni;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import io.quarkus.runtime.annotations.RegisterForReflection;

/**
 * Exchange rates API client.
 * Replaces the old RestTemplate-based implementation with the
 * Quarkus/MicroProfile REST Client.
 */
@RegisterRestClient(configKey = "exchange-rates-api")
@ApplicationScoped
@RegisterForReflection
public class ApiClient {

	@Inject
	@RestClient
	ExchangeRatesRestClient restClient;

	/**
	 * REST client interface for the external exchange rates API.
	 */
	@RegisterRestClient(configKey = "exchange-rates-api")
	public interface ExchangeRatesRestClient {
		@jakarta.ws.rs.GET
		@jakarta.ws.rs.Path("/api/exchange/rates")
		Uni<java.util.Map<String, Double>> getRates();
	}

	public Uni<Map<String, Double>> getApiClient() {
		return restClient.getRates();
	}
}
