package ru.checkcurrency.Services;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.InternalServerErrorException;
import java.util.Optional;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import ru.checkcurrency.Client.GifClient;
import ru.checkcurrency.JsonParsers.GifParser;
import tools.jackson.databind.JsonNode;

/**
 * Service for working with gifs
 */
@ApplicationScoped
public class GifService {
  private final GifClient gifClient;
  private final GifParser gifParser;
  private final String appId;
  private int countOffset;
  private static final int REQUEST_LIMIT = 1;

  @Inject
  public GifService(@RestClient GifClient gifClient, GifParser gifParser,
      @ConfigProperty(name = "gyphi.api.key", defaultValue = "") String appId) {
    this.gifClient = gifClient;
    this.gifParser = gifParser;
    this.appId = appId;
  }

  /**
   * The method of obtaining a gif url by name @searchName
   */
  public String getGif(String searchName) {
    JsonNode node = gifClient.getGifRequest(appId, searchName, countOffset, REQUEST_LIMIT);
    int totalCount = gifParser.getTotalCount(node);
    if (totalCount <= 0) {
      throw new InternalServerErrorException("Gif not found");
    }
    countOffset = (int) (Math.random() * totalCount) % 4999;
    return Optional.ofNullable(gifParser.getGifUrl(node))
        .orElseThrow(() -> new InternalServerErrorException("Gif API not found"));
  }
}
