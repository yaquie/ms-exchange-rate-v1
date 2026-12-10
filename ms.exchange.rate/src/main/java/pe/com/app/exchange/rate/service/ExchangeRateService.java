package pe.com.app.exchange.rate.service;

import pe.com.app.exchange.rate.model.RequestCoin;
import pe.com.app.exchange.rate.model.ResponseCoin;
import pe.com.app.exchange.rate.model.Transaccion;
import io.smallrye.mutiny.Uni;

public interface ExchangeRateService {
	Uni<ResponseCoin> convertAmount(RequestCoin request);
	Uni<Transaccion> getTransaccion(Long id);
	Uni<Transaccion> saveTransaccion(Transaccion transaccion);
}
