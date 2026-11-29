package ru.checkcurrency.Controllers;

import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import ru.checkcurrency.Services.CurrencyRatesService;
import ru.checkcurrency.Services.GifService;

/**
 * Check currency controller
 */
@Path("/check")
public class CheckCurrencyVCRatesController {
  private final GifService gifService;
  private final CurrencyRatesService currencyRatesService;
  private final String richKey;
  private final String brokeKey;
  private final String nothingKey;

  @Inject
  public CheckCurrencyVCRatesController(
      GifService gifService,
      CurrencyRatesService currencyRatesService,
      @ConfigProperty(name = "gyphi.api.search.rich") String richKey,
      @ConfigProperty(name = "gyphi.api.search.broke") String brokeKey,
      @ConfigProperty(name = "gyphi.api.search.nothing") String nothingKey) {
    this.gifService = gifService;
    this.currencyRatesService = currencyRatesService;
    this.richKey = richKey;
    this.brokeKey = brokeKey;
    this.nothingKey = nothingKey;
  }

  /**
   * Endpoint to display a gif according to the growth/fall of the currency rate
   */
  @GET
  @Path("/currency")
  @Produces(MediaType.TEXT_HTML)
  public String getCurrency(@QueryParam("cmpr") String cmpr) {
    if (cmpr == null) {
      throw new BadRequestException("Required query parameter 'cmpr' is not present");
    }
    double diffCurrency = currencyRatesService.getMoney(cmpr);
    String gifUrlTag = "<img src=%s/>";
    if (diffCurrency > 0) {
      return String.format(gifUrlTag, gifService.getGif(richKey));
    } else if (diffCurrency < 0) {
      return String.format(gifUrlTag, gifService.getGif(brokeKey));
    } else {
      return String.format(gifUrlTag, gifService.getGif(nothingKey));
    }
  }
}
