package pe.com.app.exchange.rate.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.smallrye.mutiny.Uni;
import io.smallrye.common.annotation.Blocking;
import pe.com.app.exchange.rate.model.RequestCoin;
import pe.com.app.exchange.rate.model.ResponseCoin;
import pe.com.app.exchange.rate.model.Transaccion;
import pe.com.app.exchange.rate.service.ExchangeRateService;
import pe.com.app.exchange.rate.util.DomainExceptions;
import pe.com.app.exchange.rate.util.RateConstant;

@Path("/exchange")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Blocking
public class ExchangeRateController {
	private static final Logger logger = LoggerFactory.getLogger(ExchangeRateController.class);

	@Inject
	ExchangeRateService exchangeRateService;

	@GET
	@Path("/currency")
	@CircuitBreaker(requestVolumeThreshold = 10, failureRatio = 0.50, delay = 5000, successThreshold = 3)
	@Fallback(fallbackMethod = "fallbackGetApiClient")
	public Uni<Response> getCurrency(RequestCoin request) {
		logger.info("Iniciando el proceso de tipo de cambio.");
		return exchangeRateService.convertAmount(request)
				.onItem().transform(response -> Response.ok(response).build())
				.onFailure().recoverWithItem(this::handleException);
	}

	@GET
	@Path("/transaccion/{id}")
	public Uni<Response> getTransaccion(@PathParam("id") Long id) {
		logger.info("controller: " + id);
		return exchangeRateService.getTransaccion(id)
				.onItem().transform(transaccion -> {
					if (transaccion == null) {
						return Response.noContent().build();
					}
					return Response.ok(transaccion).build();
				});
	}

	@POST
	@Path("/transaccion")
	public Uni<Response> saveTransaccion(Transaccion transaccion) {
		logger.info("controller: " + transaccion.getOriginalCurrency());
		return exchangeRateService.saveTransaccion(transaccion)
				.onItem().transform(response -> Response.ok(response).build());
	}

	private Response handleException(Throwable throwable) {
		if (throwable instanceof DomainExceptions) {
			DomainExceptions exception = (DomainExceptions) throwable;
			return Response.status(Response.Status.CONFLICT)
					.header("code", exception.getCode())
					.header("mesage", exception.getMessage())
					.build();
		}
		logger.error("Handle exception: " + throwable.getMessage());
		return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
	}

	public Uni<Response> fallbackGetApiClient(RequestCoin request, Throwable throwable) {
		logger.info("Reestableciendo nuestro servicio. " + throwable.getMessage());
		return Uni.createFrom().item(
				Response.status(Response.Status.SERVICE_UNAVAILABLE)
						.header("code", RateConstant.COD_EX0002)
						.header("mesage", RateConstant.SMS_EX0002)
						.build());
	}
}
