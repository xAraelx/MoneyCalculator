package software.ulpgc.moneycalculator.application.ui;

import software.ulpgc.moneycalculator.architecture.control.ViewFXChartCommand;
import software.ulpgc.moneycalculator.architecture.io.Storer;
import software.ulpgc.moneycalculator.architecture.model.Currency;
import software.ulpgc.moneycalculator.architecture.model.DateRange;
import software.ulpgc.moneycalculator.architecture.model.ExchangeRate;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.List;
import java.util.function.ToIntFunction;

public class ViewFXChartCommandPanel extends CommandPanel {
    private final JPanel chartPanel;
    private final ViewFXChartCommand command;

    public ViewFXChartCommandPanel(Storer storer) {
        super(storer);
        List<Currency> currencies = storer.loadAllCurrencies();

        this.setLayout(new BorderLayout());
        LocalDateSupplierCalendar dateSupplierCalendar = new LocalDateSupplierCalendar(false);
        this.add(dateSupplierCalendar,  BorderLayout.NORTH);

        JPanel bufferPanel = new JPanel(new BorderLayout());
        this.add(bufferPanel, BorderLayout.CENTER);

        JPanel midPanel = new JPanel(new GridBagLayout());
        bufferPanel.add(midPanel, BorderLayout.NORTH);
        SupplierComboBox<Currency> fromSupplierComboBox = SupplierComboBox.createWith(currencies, new Font("Segos UI", Font.PLAIN, 12));
        midPanel.add(fromSupplierComboBox);
        SupplierComboBox<Currency> toSupplierComboBox = SupplierComboBox.createWith(currencies, new Font("Segos UI", Font.PLAIN, 12));
        midPanel.add(toSupplierComboBox);
        SupplierComboBox<DateRange> dateRangeBox = SupplierComboBox.createWith(Arrays.asList(DateRange.values()), new Font("Segos UI", Font.PLAIN, 12));
        midPanel.add(dateRangeBox);

        JPanel buttonWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonWrapper.add(viewChartButton());
        bufferPanel.add(buttonWrapper, BorderLayout.CENTER);

        chartPanel = new JPanel(new BorderLayout());
        this.add(chartPanel, BorderLayout.SOUTH);

        command = new ViewFXChartCommand(fromSupplierComboBox,
                dateSupplierCalendar,
                dateRangeBox,
                toSupplierComboBox,
                this::showHistory,
                storer);

        showChartPanel();
    }

    public void showChartPanel() {
        try {
            command.execute();
        } catch (Exception e) {
            System.err.println(e.getMessage());
            JOptionPane.showMessageDialog(chartPanel, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JButton viewChartButton() {
        JButton button = new JButton("View");
        button.addActionListener(_ -> showChartPanel());
        return button;
    }

    private void showHistory(List<ExchangeRate> exchangeRates, DateRange range) {
        String title = "History exchange rates" + exchangeRates.getFirst().from() + "-" + exchangeRates.getLast().to();
        JFreeChart chart = ChartFactory.createXYLineChart(title, String.valueOf(range), "rate", collectionFrom(exchangeRates, range));
        NumberAxis rangeAxis = (NumberAxis) chart.getXYPlot().getRangeAxis();
        rangeAxis.setAutoRange(true);
        rangeAxis.setAutoRangeIncludesZero(false);
        chartPanel.removeAll();
        ChartPanel cPanel = new ChartPanel(chart);
        cPanel.setPreferredSize(new Dimension(400, 580));
        chartPanel.add(cPanel, BorderLayout.CENTER);
        chartPanel.revalidate();
        chartPanel.repaint();
    }

    private XYSeriesCollection collectionFrom(List<ExchangeRate> exchangeRates, DateRange range) {
        XYSeriesCollection collection = new XYSeriesCollection();
        collection.addSeries(seriesFrom(exchangeRates, range));
        return collection;
    }

    private XYSeries seriesFrom(List<ExchangeRate> exchangeRates, DateRange range) {
        XYSeries series = new XYSeries("ExchangeRate");
        ToIntFunction<ExchangeRate> timeOf = serializer(range);
        exchangeRates.forEach(exchangeRate -> series.add(timeOf.applyAsInt(exchangeRate), exchangeRate.rate()));
        return series;
    }

    private ToIntFunction<ExchangeRate> serializer(DateRange range) {
        return switch (range) {
            case MONTH -> (exRate) -> exRate.date().getMonthValue();
            case YEAR -> (exRate) -> exRate.date().getYear();
            case FIVE_YEARS -> (exRate) -> (exRate.date().getYear() / 5) * 5;
        };
    }
}
