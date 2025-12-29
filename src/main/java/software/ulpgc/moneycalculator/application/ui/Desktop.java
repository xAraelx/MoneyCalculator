package software.ulpgc.moneycalculator.application.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Desktop extends JFrame {
    private final JPanel mainPanel;
    private final JPanel subMenuPanel;


    public Desktop() {
        this.setTitle("Money Calculator");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(1200, 800);
        this.setResizable(false);
        this.setLocationRelativeTo(null);
        this.setLayout(new BorderLayout());

        this.subMenuPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 25, 0));
        this.subMenuPanel.setOpaque(false);
        this.getContentPane().add(sidePanel(), BorderLayout.NORTH);
        mainPanel = new JPanel(new CardLayout());
        this.getContentPane().add(mainPanel, BorderLayout.CENTER);

        this.setVisible(true);
    }

    private JPanel sidePanel() {
        JPanel sidePanel = new JPanel(new BorderLayout());
        sidePanel.setPreferredSize(new Dimension(250, 90));
        sidePanel.setOpaque(false);
        sidePanel.setBorder(BorderFactory.createEmptyBorder(15, 40, 10, 40));
        sidePanel.add(titlePanel(), BorderLayout.NORTH);
        sidePanel.add(this.subMenuPanel, BorderLayout.CENTER);
        return sidePanel;
    }

    private JPanel titlePanel() {
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.add(titleLabel(), BorderLayout.CENTER);
        return titlePanel;
    }

    private JLabel titleLabel() {
        JLabel titleLabel = new JLabel("Money Calculator");
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 30));
        titleLabel.setForeground(Color.WHITE);
        return titleLabel;
    }

    public void addCommand(String name, CommandPanel commandPanel, boolean show) {
        this.mainPanel.add(commandPanel, name);
        this.subMenuPanel.add(commandPanelButton(name));
        if (show) ((CardLayout) this.mainPanel.getLayout()).show(this.mainPanel, name);
        this.revalidate();
        this.repaint();
    }

    private JButton commandPanelButton(String name) {
        JButton button = new JButton(name);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(null);
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setMargin(new Insets(6, 22, 6, 22));
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(Color.DARK_GRAY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(Color.GRAY);
            }
        });

        button.addActionListener(_ -> {
            ((CardLayout) this.mainPanel.getLayout()).show(this.mainPanel, name);
            revalidate();
            repaint();
        });
        return button;
    }

    private Runnable onClose;
    public void onClose(Runnable func) {
        this.onClose = func;
    }

    @Override
    public void removeNotify() {
        super.removeNotify();
        onClose.run();
    }
}
