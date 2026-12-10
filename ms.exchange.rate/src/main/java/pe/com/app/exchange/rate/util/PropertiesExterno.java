package pe.com.app.exchange.rate.util;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkus.runtime.annotations.RegisterForReflection;

import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
@RegisterForReflection
public class PropertiesExterno {

	@ConfigProperty(name = "rate.cuppon.discount", defaultValue = "0.005")
	private String discount;

	@ConfigProperty(name = "rate.cuppon", defaultValue = "ABC")
	private String cuppon;

	public String getDiscount() {
		return discount;
	}

	public String getCuppon() {
		return cuppon;
	}
}
