package ru.checkcurrency.Services;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.WebApplicationException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import ru.checkcurrency.Client.ExchangeClient;
import ru.checkcurrency.JsonParsers.CurrencyRatesParser;
import tools.jackson.databind.JsonNode;

/**
 * Service to work with currency exchange rates0000211
 */
@ApplicationScoped
public class CurrencyRatesService {
  private final ExchangeClient exchangeClient;
  private final CurrencyRatesParser currencyRatesParser;
  private final String appId;
  private final String base;
  private List<String> listCurrency;

  @Inject
  public CurrencyRatesService(@RestClient ExchangeClient exchangeClient, CurrencyRatesParser currencyRatesParser,
      @ConfigProperty(name = "exchange.api.id", defaultValue = "") String appId,
      @ConfigProperty(name = "exchange.base") String base) {
    this.exchangeClient = exchangeClient;
    this.currencyRatesParser = currencyRatesParser;
    this.appId = appId;
    this.base = base;
  }

  /**
   * Method to get the difference between today's rate and yesterday's rate
   */
  public Double getMoney(String desCurrency) {
    LocalDate yesterday = LocalDate.now().minusDays(1);

    JsonNode todayCurrRates = exchangeClient.getTodayRatesRequest(appId, base);
    JsonNode yesterdayCurrRates = exchangeClient.getYesterdayRatesRequest(appId, base, yesterday.toString());

    requireNonNullWithException(todayCurrRates, new InternalServerErrorException("Today currencies are not found"));
    requireNonNullWithException(yesterdayCurrRates, new InternalServerErrorException("Yesterday currencies are not found"));

    if (listCurrency == null || listCurrency.isEmpty()) {
      listCurrency = currencyRatesParser.getAllCurrencies(todayCurrRates);
    }

    if (!listCurrency.contains(desCurrency)) {
      throw new BadRequestException("This currency does not exist");
    }

    Double todayCurrency = currencyRatesParser.getCurrency(todayCurrRates, desCurrency);
    Double yesterdayCurrency = currencyRatesParser.getCurrency(yesterdayCurrRates, desCurrency);

    return todayCurrency - yesterdayCurrency;
  }

  private void requireNonNullWithException(Object obj, WebApplicationException exception) {
    Optional.ofNullable(obj).orElseThrow(() -> exception);
  }
}
