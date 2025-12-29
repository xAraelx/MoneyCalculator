package software.ulpgc.moneycalculator.application;

import com.formdev.flatlaf.intellijthemes.FlatOneDarkIJTheme;
import software.ulpgc.moneycalculator.application.io.DataBaseStorer;
import software.ulpgc.moneycalculator.application.io.WebServiceLoader;
import software.ulpgc.moneycalculator.application.ui.Desktop;
import software.ulpgc.moneycalculator.application.ui.ExchangeMoneyCommandPanel;
import software.ulpgc.moneycalculator.application.ui.ViewFXChartCommandPanel;
import software.ulpgc.moneycalculator.architecture.io.Store;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {
    static void main() {
        FlatOneDarkIJTheme.setup();
        Desktop desktop = new Desktop();
        WebServiceLoader webService = new WebServiceLoader();
        try {
            Connection connection = DriverManager.getConnection("jdbc:sqlite:calculator.db");
            Store store = new Store(webService, webService, new DataBaseStorer(connection));
            desktop.addCommand("Exchange money", new ExchangeMoneyCommandPanel(store), true);
            desktop.addCommand("View history", new ViewFXChartCommandPanel(store), false);
            desktop.onClose(() -> {
                try {
                    connection.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }
}
