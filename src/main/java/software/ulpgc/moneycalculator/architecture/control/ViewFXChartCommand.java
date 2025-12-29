package software.ulpgc.moneycalculator.architecture.control;

import software.ulpgc.moneycalculator.architecture.exceptions.ExceptAPICallException;
import software.ulpgc.moneycalculator.architecture.io.ExchangeRateLoader;
import software.ulpgc.moneycalculator.architecture.model.Currency;
import software.ulpgc.moneycalculator.architecture.model.DateRange;
import software.ulpgc.moneycalculator.architecture.model.ExchangeRate;

import java.time.LocalDate;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import java.util.stream.Stream;

public record ViewFXChartCommand (Supplier<Currency> fromCurrencySupplier,
                                  Supplier<LocalDate> dateSupplier,
                                  Supplier<DateRange> dateRangeSupplier,
                                  Supplier<Currency> toCurrencySupplier,
                                  BiConsumer<List<ExchangeRate>, DateRange> historicConsumer,
                                  ExchangeRateLoader exchangeRateLoader) implements Command {
    @Override
    public void execute() throws ExceptAPICallException {
        List<LocalDate> dates = dateRangeStream(dateSupplier.get(), LocalDate.now().minusDays(1), dateRangeSupplier.get());
        if(dates.size() > 10) throw new ExceptAPICallException("Too many dates for the date range");
        historicConsumer.accept(dates.stream().map(this::exchangeRateFrom).toList(), dateRangeSupplier.get());
    }

    private List<LocalDate> dateRangeStream(LocalDate from, LocalDate to, DateRange dateRange) {
        from = normalize(from, dateRange);
        LocalDate finalTo = normalize(to, dateRange);

        if (from.isAfter(finalTo)) {
            return List.of();
        }
        return Stream.iterate(from,
                date -> !date.isAfter(finalTo),
                date -> increment(date, dateRange)).toList();
    }

    private LocalDate normalize(LocalDate date, DateRange dateRange) {
        return switch (dateRange) {
            case MONTH  -> date.withDayOfMonth(1);
            case YEAR   -> date.withDayOfYear(1);
            case FIVE_YEARS -> date.withYear((date.getYear()/5) * 5).withDayOfYear(1);
        };
    }

    private LocalDate increment(LocalDate date, DateRange dateRange) {
        return switch (dateRange) {
            case MONTH  -> date.plusMonths(1);
            case YEAR   -> date.plusYears(1);
            case FIVE_YEARS -> date.plusYears(5);
        };
    }
    private ExchangeRate exchangeRateFrom(LocalDate date) {
        return exchangeRateLoader.loadExchangeRate(fromCurrencySupplier.get(), toCurrencySupplier.get(), date);
    }
}
