package ru.checkcurrency.Client;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import tools.jackson.databind.JsonNode;

/**
 * Openexchangerates API interface
 */
@RegisterRestClient(configKey = "exchange")
public interface ExchangeClient {
  /**
   * Request method to get today's exchange rate
   */
  @GET
  @Path("/latest.json")
  JsonNode getTodayRatesRequest(@QueryParam("app_id") String appId, @QueryParam("base") String base);

  /**
   * Query method to get yesterday's exchange rate
   */
  @GET
  @Path("/historical/{yesterdayDate}.json")
  JsonNode getYesterdayRatesRequest(@QueryParam("app_id") String appId,
      @QueryParam("base") String base,
      @PathParam("yesterdayDate") String date);
}
