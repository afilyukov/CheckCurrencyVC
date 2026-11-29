package ru.checkcurrency.JsonParsers;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;
import tools.jackson.databind.JsonNode;

/**
 * Json Parser for processing json received from Gyphi API
 */
@ApplicationScoped
public class GifParser {

  /**
   * Getting the total count of gifs found by the search query
   */
  public int getTotalCount(JsonNode node) {
    if (node.has("pagination")) {
      if (node.get("pagination").has("total_count")) {
        return Integer.parseInt(node.get("pagination").get("total_count").toString());
      }
    }
    return 0;
  }

  /**
   * Getting the url of a gif
   */
  public String getGifUrl(JsonNode node) {
    return Optional.ofNullable(node)
        .map(n -> n.get("data"))
        .map(data -> data.get(0))
        .map(first -> first.get("images"))
        .map(images -> images.get("original"))
        .map(original -> original.get("url"))
        .map(JsonNode::toString)
        .orElse(null);
  }
}
