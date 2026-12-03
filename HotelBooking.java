import javax.swing.*;
import java.awt.*;

public class HotelBooking extends JFrame {
    private static final int PRICE_STANDARD = 1000;
    private static final int PRICE_LUX = 2500;
    private static final int PRICE_BREAKFAST = 150;
    private static final int PRICE_TRANSFER = 300;
    private static final int PRICE_PARKING = 100;

    private final JTextField nameField = new JTextField(20);
    private final JComboBox<String> roomBox = new JComboBox<>(new String[]{"Стандарт", "Люкс"});
    private final JSpinner nightsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 60, 1));
    private final JCheckBox breakfastCheck = new JCheckBox("Сніданок (150 грн/доба)");
    private final JCheckBox transferCheck = new JCheckBox("Трансфер (300 грн)");
    private final JCheckBox parkingCheck = new JCheckBox("Парковка (100 грн/доба)");
    private final JRadioButton cashRadio = new JRadioButton("Готівка", true);
    private final JRadioButton cardRadio = new JRadioButton("Картка");

    public HotelBooking() {
        super("Бронювання номера в готелі");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Бронювання номера", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        add(title, BorderLayout.NORTH);

        add(buildFormPanel(), BorderLayout.CENTER);
        add(buildButtonPanel(), BorderLayout.SOUTH);

        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; c.weightx = 0;
        panel.add(new JLabel("ПІБ гостя:"), c);
        c.gridx = 1; c.weightx = 1;
        panel.add(nameField, c);

        c.gridx = 0; c.gridy = 1; c.weightx = 0;
        panel.add(new JLabel("Тип номера:"), c);
        c.gridx = 1; c.weightx = 1;
        panel.add(roomBox, c);

        c.gridx = 0; c.gridy = 2; c.weightx = 0;
        panel.add(new JLabel("Кількість діб:"), c);
        c.gridx = 1; c.weightx = 1;
        panel.add(nightsSpinner, c);

        JPanel extras = new JPanel(new GridLayout(3, 1));
        extras.setBorder(BorderFactory.createTitledBorder("Додаткові послуги"));
        extras.add(breakfastCheck);
        extras.add(transferCheck);
        extras.add(parkingCheck);
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2;
        panel.add(extras, c);

        ButtonGroup group = new ButtonGroup();
        group.add(cashRadio);
        group.add(cardRadio);
        JPanel payment = new JPanel(new GridLayout(1, 2));
        payment.setBorder(BorderFactory.createTitledBorder("Спосіб оплати"));
        payment.add(cashRadio);
        payment.add(cardRadio);
        c.gridy = 4;
        panel.add(payment, c);

        return panel;
    }

    private JPanel buildButtonPanel() {
        JButton bookButton = new JButton("Забронювати");
        JButton resetButton = new JButton("Скинути");
        bookButton.addActionListener(e -> book());
        resetButton.addActionListener(e -> reset());

        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 15, 15, 15));
        panel.add(bookButton);
        panel.add(resetButton);
        return panel;
    }

    private void book() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Вкажіть ПІБ гостя.",
                    "Помилка", JOptionPane.WARNING_MESSAGE);
            nameField.requestFocus();
            return;
        }

        int nights = (Integer) nightsSpinner.getValue();
        boolean lux = roomBox.getSelectedIndex() == 1;
        int roomPrice = lux ? PRICE_LUX : PRICE_STANDARD;

        StringBuilder sb = new StringBuilder();
        sb.append("Гість: ").append(name).append('\n');
        sb.append("Номер: ").append(roomBox.getSelectedItem()).append('\n');
        sb.append("Діб: ").append(nights).append("\n\n");

        int total = roomPrice * nights;
        sb.append(String.format("Проживання: %d x %d = %d грн%n", roomPrice, nights, total));

        if (breakfastCheck.isSelected()) {
            int cost = PRICE_BREAKFAST * nights;
            total += cost;
            sb.append(String.format("Сніданок: %d грн%n", cost));
        }
        if (transferCheck.isSelected()) {
            total += PRICE_TRANSFER;
            sb.append(String.format("Трансфер: %d грн%n", PRICE_TRANSFER));
        }
        if (parkingCheck.isSelected()) {
            int cost = PRICE_PARKING * nights;
            total += cost;
            sb.append(String.format("Парковка: %d грн%n", cost));
        }

        sb.append("\nОплата: ").append(cashRadio.isSelected() ? "готівка" : "картка").append('\n');
        sb.append("\nРАЗОМ ДО СПЛАТИ: ").append(total).append(" грн");

        showSummaryDialog(sb.toString());
    }

    private void showSummaryDialog(String text) {
        JDialog dialog = new JDialog(this, "Підсумок бронювання", true);
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton ok = new JButton("OK");
        ok.addActionListener(e -> dialog.dispose());

        dialog.setLayout(new BorderLayout(5, 5));
        dialog.add(new JScrollPane(area), BorderLayout.CENTER);
        JPanel south = new JPanel();
        south.add(ok);
        dialog.add(south, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void reset() {
        nameField.setText("");
        roomBox.setSelectedIndex(0);
        nightsSpinner.setValue(1);
        breakfastCheck.setSelected(false);
        transferCheck.setSelected(false);
        parkingCheck.setSelected(false);
        cashRadio.setSelected(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HotelBooking().setVisible(true));
    }
}
