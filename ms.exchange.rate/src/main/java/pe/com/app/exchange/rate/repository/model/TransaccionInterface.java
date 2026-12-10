package pe.com.app.exchange.rate.repository.model;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import pe.com.app.exchange.rate.model.Transaccion;

@ApplicationScoped
public class TransaccionInterface implements PanacheRepository<Transaccion> {
}
