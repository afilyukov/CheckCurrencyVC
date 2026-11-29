package ru.checkcurrency.JsonParsers;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;
import tools.jackson.databind.JsonNode;

/**
 * Parser for processing JSON received from openexchangerates API
 */
@ApplicationScoped
public class CurrencyRatesParser {
  /**
   * Getting a currency exchange rate method
   */
  public Double getCurrency(JsonNode node, String comparedCurrency) {
    return Optional.of(node)
        .filter(n -> n.has("rates") && n.get("rates").has(comparedCurrency))
        .map(n -> Double.parseDouble(n.get("rates").get(comparedCurrency).toString()))
        .orElse(null);
  }

  /**
   * Getting all currency exchange rates method
   */
  public List<String> getAllCurrencies(JsonNode node) {
    return Optional.ofNullable(node.get("rates"))
        .map(rates -> List.copyOf(rates.propertyNames()))
        .orElse(List.of());
  }
}
