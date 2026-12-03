import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.regex.Pattern;

public class StudentJournal extends JFrame {
    private static final int COL_AVG = 4;

    private final DefaultTableModel model;
    private final JTable table;
    private final TableRowSorter<DefaultTableModel> sorter;

    private final JTextField nameField = new JTextField(12);
    private final JTextField subjectField = new JTextField(10);
    private final JTextField grade1Field = new JTextField(4);
    private final JTextField grade2Field = new JTextField(4);
    private final JTextField searchField = new JTextField(12);

    private boolean honorsOnly = false;

    public StudentJournal() {
        super("Журнал успішності студентів");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        model = new DefaultTableModel(new String[]{"Студент", "Предмет", "Оцінка 1", "Оцінка 2", "Середній бал"}, 0) {
            @Override
            public Class<?> getColumnClass(int col) {
                return col >= 2 ? Number.class : String.class;
            }

            @Override
            public boolean isCellEditable(int row, int col) {
                return col != COL_AVG;
            }

            @Override
            public void setValueAt(Object value, int row, int col) {
                if (col == 2 || col == 3) {
                    int grade;
                    try {
                        grade = Integer.parseInt(String.valueOf(value).trim());
                    } catch (NumberFormatException e) {
                        showError("Оцінка має бути цілим числом від 0 до 100.");
                        return;
                    }
                    if (grade < 0 || grade > 100) {
                        showError("Оцінка має бути в межах 0–100.");
                        return;
                    }
                    super.setValueAt(grade, row, col);
                    recalcAverage(row);
                } else {
                    super.setValueAt(value, row, col);
                }
            }

            private void recalcAverage(int row) {
                int g1 = ((Number) getValueAt(row, 2)).intValue();
                int g2 = ((Number) getValueAt(row, 3)).intValue();
                super.setValueAt((g1 + g2) / 2.0, row, COL_AVG);
            }
        };

        table = new JTable(model);
        table.setRowHeight(24);
        table.setFillsViewportHeight(true);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        setJMenuBar(buildMenuBar());
        setLayout(new BorderLayout(8, 8));
        add(buildTopPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        addStudent("Іваненко Іван", "Математика", 95, 90);
        addStudent("Петренко Олена", "Фізика", 78, 85);
        addStudent("Коваль Максим", "Інформатика", 100, 92);

        setSize(750, 450);
        setLocationRelativeTo(null);
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");
        JMenuItem exitItem = new JMenuItem("Вийти");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);

        JMenu viewMenu = new JMenu("Перегляд");
        JMenuItem honorsItem = new JMenuItem("Показати відмінників");
        honorsItem.addActionListener(e -> { honorsOnly = true; applyFilter(); });
        JMenuItem allItem = new JMenuItem("Показати всіх");
        allItem.addActionListener(e -> { honorsOnly = false; applyFilter(); });
        viewMenu.add(honorsItem);
        viewMenu.add(allItem);

        bar.add(fileMenu);
        bar.add(viewMenu);
        return bar;
    }

    private JPanel buildTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Додати запис"));
        panel.add(new JLabel("Студент:"));
        panel.add(nameField);
        panel.add(new JLabel("Предмет:"));
        panel.add(subjectField);
        panel.add(new JLabel("Оцінка 1:"));
        panel.add(grade1Field);
        panel.add(new JLabel("Оцінка 2:"));
        panel.add(grade2Field);
        JButton addButton = new JButton("Додати");
        addButton.addActionListener(e -> onAdd());
        panel.add(addButton);
        return panel;
    }

    private JPanel buildBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        JButton deleteButton = new JButton("Видалити студента");
        deleteButton.addActionListener(e -> onDelete());
        panel.add(deleteButton);

        panel.add(new JLabel("   Пошук за ім'ям:"));
        panel.add(searchField);
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
        });
        return panel;
    }

    private void onAdd() {
        String name = nameField.getText().trim();
        String subject = subjectField.getText().trim();
        if (name.isEmpty() || subject.isEmpty()) {
            showError("Заповніть поля «Студент» та «Предмет».");
            return;
        }
        int g1, g2;
        try {
            g1 = Integer.parseInt(grade1Field.getText().trim());
            g2 = Integer.parseInt(grade2Field.getText().trim());
        } catch (NumberFormatException e) {
            showError("Оцінки мають бути цілими числами.");
            return;
        }
        if (g1 < 0 || g1 > 100 || g2 < 0 || g2 > 100) {
            showError("Оцінки мають бути в межах 0–100.");
            return;
        }
        addStudent(name, subject, g1, g2);
        nameField.setText("");
        subjectField.setText("");
        grade1Field.setText("");
        grade2Field.setText("");
        nameField.requestFocus();
    }

    private void addStudent(String name, String subject, int g1, int g2) {
        model.addRow(new Object[]{name, subject, g1, g2, (g1 + g2) / 2.0});
    }

    private void onDelete() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            showError("Виберіть студента в таблиці.");
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        int answer = JOptionPane.showConfirmDialog(this,
                "Видалити «" + model.getValueAt(modelRow, 0) + "»?",
                "Підтвердження", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            model.removeRow(modelRow);
        }
    }

    private void applyFilter() {
        final String text = searchField.getText().trim();
        final Pattern pattern = text.isEmpty() ? null
                : Pattern.compile(Pattern.quote(text), Pattern.CASE_INSENSITIVE);

        sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                if (honorsOnly && ((Number) entry.getValue(COL_AVG)).doubleValue() < 90) {
                    return false;
                }
                return pattern == null || pattern.matcher(entry.getStringValue(0)).find();
            }
        });
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Помилка", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentJournal().setVisible(true));
    }
}
