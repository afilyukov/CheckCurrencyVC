package ru.checkcurrency.Controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import jakarta.ws.rs.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.checkcurrency.Services.CurrencyRatesService;
import ru.checkcurrency.Services.GifService;

class CheckCurrencyVCRatesControllerTest {
	private GifService gifService;
	private CurrencyRatesService currencyRatesService;
	private CheckCurrencyVCRatesController controller;

	@BeforeEach
	void setUp() {
		gifService = mock(GifService.class);
		currencyRatesService = mock(CurrencyRatesService.class);
		controller = new CheckCurrencyVCRatesController(
				gifService, currencyRatesService, "rich", "broke", "nothing");
	}

	@Test
	void noParamsPassed() {
		assertThrows(BadRequestException.class, () -> controller.getCurrency(null));

		verifyNoInteractions(gifService, currencyRatesService);
	}

	@Test
	void showsRichGifWhenRateGrows() {
		when(currencyRatesService.getMoney("RUB")).thenReturn(0.5d);
		when(gifService.getGif("rich")).thenReturn("https://example/rich.gif");

		assertEquals("<img src=https://example/rich.gif/>", controller.getCurrency("RUB"));

		verify(gifService).getGif("rich");
	}

	@Test
	void showsBrokeGifWhenRateFalls() {
		when(currencyRatesService.getMoney("EUR")).thenReturn(-0.1d);
		when(gifService.getGif("broke")).thenReturn("https://example/broke.gif");

		assertEquals("<img src=https://example/broke.gif/>", controller.getCurrency("EUR"));
	}

	@Test
	void showsNothingGifWhenRateStays() {
		when(currencyRatesService.getMoney("GBP")).thenReturn(0d);
		when(gifService.getGif("nothing")).thenReturn("https://example/same.gif");

		assertEquals("<img src=https://example/same.gif/>", controller.getCurrency("GBP"));
	}

	@Test
	void unknownCurrency() {
		when(currencyRatesService.getMoney("RUB1")).thenThrow(
				new BadRequestException("This currency does not exist"));

		assertThrows(BadRequestException.class, () -> controller.getCurrency("RUB1"));

		verifyNoInteractions(gifService);
	}
}
