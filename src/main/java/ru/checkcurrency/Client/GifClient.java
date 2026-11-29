package ru.checkcurrency.Client;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import tools.jackson.databind.JsonNode;

/**
 * Gyphi API inferface
 */
@RegisterRestClient(configKey = "giphy")
public interface GifClient {
  /**
   * The requesting method  to get a gif by search query
   */
  @GET
  @Path("/search")
  JsonNode getGifRequest(@QueryParam("api_key") String appId,
      @QueryParam("q") String searchName,
      @QueryParam("offset") int offset,
      @QueryParam("limit") int limit);
}
