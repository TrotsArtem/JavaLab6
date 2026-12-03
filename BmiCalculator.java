import javax.swing.*;
import java.awt.*;

public class BmiCalculator extends JFrame {
    private final JTextField heightField = new JTextField(10);
    private final JTextField weightField = new JTextField(10);
    private final JLabel resultLabel = new JLabel("ІМТ: —", SwingConstants.CENTER);
    private final JLabel verdictLabel = new JLabel("Вердикт: —", SwingConstants.CENTER);

    public BmiCalculator() {
        super("Калькулятор ІМТ");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Зріст (см):"));
        form.add(heightField);
        form.add(new JLabel("Вага (кг):"));
        form.add(weightField);

        JButton calcButton = new JButton("Розрахувати ІМТ");
        calcButton.addActionListener(e -> calculate());

        resultLabel.setFont(resultLabel.getFont().deriveFont(Font.BOLD, 18f));
        verdictLabel.setFont(verdictLabel.getFont().deriveFont(Font.BOLD, 16f));

        JPanel output = new JPanel(new GridLayout(2, 1, 4, 4));
        output.add(resultLabel);
        output.add(verdictLabel);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        root.add(form, BorderLayout.NORTH);
        root.add(calcButton, BorderLayout.CENTER);
        root.add(output, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(calcButton);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    private void calculate() {
        double heightCm, weightKg;
        try {
            heightCm = Double.parseDouble(heightField.getText().trim().replace(',', '.'));
            weightKg = Double.parseDouble(weightField.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            showError("Введіть числові значення зросту та ваги.");
            return;
        }
        if (heightCm < 50 || heightCm > 250) {
            showError("Зріст має бути в межах 50–250 см.");
            return;
        }
        if (weightKg < 10 || weightKg > 300) {
            showError("Вага має бути в межах 10–300 кг.");
            return;
        }

        double heightM = heightCm / 100.0;
        double bmi = weightKg / (heightM * heightM);

        String verdict;
        Color color;
        if (bmi < 16) { verdict = "Виражений дефіцит маси"; color = new Color(0xC0392B); }
        else if (bmi < 18.5) { verdict = "Недостатня вага"; color = new Color(0xE67E22); }
        else if (bmi < 25) { verdict = "Норма"; color = new Color(0x27AE60); }
        else if (bmi < 30) { verdict = "Надлишкова вага"; color = new Color(0xE67E22); }
        else if (bmi < 35) { verdict = "Ожиріння І ступеня"; color = new Color(0xD35400); }
        else if (bmi < 40) { verdict = "Ожиріння ІІ ступеня"; color = new Color(0xC0392B); }
        else { verdict = "Ожиріння ІІІ ступеня"; color = new Color(0x922B21); }

        resultLabel.setText(String.format("ІМТ: %.1f", bmi));
        verdictLabel.setText("Вердикт: " + verdict);
        verdictLabel.setForeground(color);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Помилка введення", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BmiCalculator().setVisible(true));
    }
}
