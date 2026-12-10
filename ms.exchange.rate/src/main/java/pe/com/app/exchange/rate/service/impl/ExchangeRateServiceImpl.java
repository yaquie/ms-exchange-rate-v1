package pe.com.app.exchange.rate.service.impl;

import java.text.DecimalFormat;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.smallrye.mutiny.Uni;
import pe.com.app.exchange.rate.client.ApiClient;
import pe.com.app.exchange.rate.model.RequestCoin;
import pe.com.app.exchange.rate.model.ResponseCoin;
import pe.com.app.exchange.rate.model.Transaccion;
import pe.com.app.exchange.rate.repository.model.TransaccionInterface;
import pe.com.app.exchange.rate.service.ExchangeRateService;
import pe.com.app.exchange.rate.util.DomainExceptions;
import pe.com.app.exchange.rate.util.PropertiesExterno;
import pe.com.app.exchange.rate.util.RateConstant;

@ApplicationScoped
public class ExchangeRateServiceImpl implements ExchangeRateService {
	private static final Logger logger = LoggerFactory.getLogger(ExchangeRateServiceImpl.class);

	@Inject
	ApiClient apiClient;

	@Inject
	PropertiesExterno properties;

	@Inject
	TransaccionInterface transaccionInterface;

	public static boolean containUsd = false;

	@Override
	public Uni<ResponseCoin> convertAmount(RequestCoin request) {
		logger.info("Calculating exchange rate for: {} to {}", request.getOriginalCurrency(), request.getTargetCurrency());

		return getExchangeRate(request.getOriginalCurrency(), request.getTargetCurrency())
				.onItem().transform(exchangeRate -> {
					if (exchangeRate == 0.0) {
						throw new DomainExceptions(RateConstant.COD_EX0001, RateConstant.SMS_EX0001);
					}
					String totalAmount = String.valueOf(
							convertAmount(request.getAmount(), exchangeRate,
									request.getCuppon()));

					ResponseCoin response = new ResponseCoin();
					response.setAmount(request.getAmount());
					response.setTotalAmount(Double.parseDouble(totalAmount));
					response.setOriginalCurrency(request.getOriginalCurrency());
					response.setTargetCurrency(request.getTargetCurrency());
					response.setExchangeRate(exchangeRate);
					return response;
				});
	}

	@Override
	public Uni<Transaccion> getTransaccion(Long id) {
		logger.info("service: " + id);
		return Uni.createFrom().item(transaccionInterface.findById(id));
	}

	@Override
	@Transactional
	public Uni<Transaccion> saveTransaccion(Transaccion transaccion) {
		logger.info("service: " + transaccion.getOriginalCurrency());
		return Uni.createFrom().item(() -> {
			transaccionInterface.persist(transaccion);
			return transaccion;
		});
	}

	public Uni<Double> getExchangeRate(String originalCurrency, String targetCurrency) {
		String key = originalCurrency + "-" + targetCurrency;
		containUsd = key.contains("USD");
		logger.info("containUsd: " + containUsd);
		return apiClient.getApiClient()
				.map(rate -> rate.getOrDefault(key, 0.0));
	}

	public String convertAmount(Double amount, Double rateExhange, String cupon) {
		DecimalFormat decimalFormat = new DecimalFormat("##.###");
		if (cupon.equals(properties.getCuppon()) && containUsd) {
			logger.info("ingresando con cuppon!");
			return decimalFormat.format((amount * rateExhange) +
					(amount * rateExhange * Double.parseDouble(properties.getDiscount())));
		}
		return decimalFormat.format(amount * rateExhange);
	}
}
