package software.ulpgc.moneycalculator.application.io;

import software.ulpgc.moneycalculator.architecture.io.Storer;
import software.ulpgc.moneycalculator.architecture.model.Currency;
import software.ulpgc.moneycalculator.architecture.model.ExchangeRate;

import java.sql.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class DataBaseStorer extends Storer {
    private final Connection connection;

    public DataBaseStorer(Connection connection) throws SQLException {
        this.connection = connection;
        this.createTablesIfNotExists();
    }

    private void createTablesIfNotExists() throws SQLException {
        connection.createStatement().execute("CREATE TABLE IF NOT EXISTS currencies (code TEXT PRIMARY KEY, name TEXT, symbol TEXT)");
        connection.createStatement().execute("CREATE TABLE IF NOT EXISTS " +
                "exchangeRates (date DATE, fromCode TEXT, toCode TEXT, rate REAL, " +
                "PRIMARY KEY (date, fromCode, toCode), " +
                "FOREIGN KEY (fromCode) REFERENCES currencies(code), FOREIGN KEY (toCode) REFERENCES currencies(code))");
    }

    @Override
    public List<Currency> loadAllCurrencies() {
        try {
            return currenciesIn(searchCurrenciesResult());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private List<Currency> currenciesIn(ResultSet resultSet) {
        return Stream.generate(()-> nextCurrencyIn(resultSet)).onClose(()-> close(resultSet)).takeWhile(Objects::nonNull).toList();
    }

    private void close(ResultSet resultSet) {
        try {
            resultSet.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Currency nextCurrencyIn(ResultSet resultSet) {
        try {
            return resultSet.next()? currencieIn(resultSet):null;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Currency currencieIn(ResultSet resultSet) throws SQLException {
        return new Currency(resultSet.getString(1),resultSet.getString(2),resultSet.getString(3));
    }

    private ResultSet searchCurrenciesResult() throws SQLException {
        return connection.createStatement().executeQuery("SELECT * FROM currencies");
    }

    @Override
    public void saveAllCurrency(List<Currency> currencys) {
        try {
            PreparedStatement statement = connection.prepareStatement("INSERT INTO currencies (code, name, symbol) VALUES (?, ?, ?)");
            currencys.forEach(currency -> {
                try {
                    statement.setString(1, currency.code());
                    statement.setString(2, currency.name());
                    statement.setString(3, currency.symbol());
                    statement.addBatch();
                } catch (SQLException e) {
                    System.err.println(e.getMessage());
                }
            });
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean isSavedCurrency() {
        try (ResultSet resultSet = searchCurrenciesResult()){
            return resultSet.next();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
            return false;
        }
    }

    @Override
    public ExchangeRate loadExchangeRate(Currency from, Currency to, LocalDate date) {
        try {
            PreparedStatement statement = connection.prepareStatement("SELECT rate FROM exchangeRates WHERE date=? AND fromCode=? AND toCode=?");
            statement.setDate(1, Date.valueOf(date));
            statement.setString(2, from.code());
            statement.setString(3, to.code());
            ResultSet result = statement.executeQuery();
            result.next();
            return new ExchangeRate(date, from, to, result.getDouble(1));
        } catch (SQLException e) {
            System.err.println(e.getMessage());
            return new ExchangeRate(date, from, to, 1);
        }
    }

    @Override
    public void saveExchangeRate(ExchangeRate exchangeRate) {
        try {
            PreparedStatement statement = connection.prepareStatement("INSERT INTO exchangeRates (date, fromCode, toCode, rate) VALUES (?, ?, ?, ?)");
            statement.setDate(1, Date.valueOf(exchangeRate.date()));
            statement.setString(2, exchangeRate.from().code());
            statement.setString(3, exchangeRate.to().code());
            statement.setDouble(4, exchangeRate.rate());
            statement.execute();
        } catch(SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    @Override
    public boolean isSavedExchangeRate(Currency from, Currency to, LocalDate date) {
        try {
            PreparedStatement statement = connection.prepareStatement("SELECT rate FROM exchangeRates WHERE date=? AND fromCode=? AND toCode=?");
            statement.setDate(1, Date.valueOf(date));
            statement.setString(2, from.code());
            statement.setString(3, to.code());
            ResultSet result = statement.executeQuery();
            return result.next();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
            return false;
        }
    }
}
