package ru.checkcurrency;

import io.quarkus.runtime.StartupEvent;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;

/**
 * В dev-режиме Quarkus на корне и на неизвестном пути показывает Dev UI:
 * версии, расширения и список маршрутов. Эти ответы закрыты и в dev, и в jar.
 */
@ApplicationScoped
public class FrameworkSurfaceFilter {
  public void register(@Observes Router router) {
    router.routeWithRegex("^/$|^/q(?:/.*)?$").order(Integer.MIN_VALUE).handler(context -> endEmpty(context, 404));
  }

  public void replaceNotFoundPage(@Observes StartupEvent event, Router router) {
    router.errorHandler(404, context -> endEmpty(context, 404));
    router.errorHandler(500, context -> endEmpty(context, 500));
  }

  private static void endEmpty(RoutingContext context, int status) {
    if (!context.response().ended()) {
      context.response().setStatusCode(status).end();
    }
  }
}
