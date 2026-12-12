import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.TreeSet;

public class Main extends JFrame {

    // Попълни своите данни тук:
    private static final String PROJECT_TOPIC = "Система за управление на автомобили (CarManagement)";
    private static final String STUDENT_NAME = "Рахим Мюмюн";
    private static final String FACULTY_NUMBER = "Фак. № 24180030";
    private static final String SPECIALTY = "Бизнес информатика и комуникации";
    private static final String COURSE = "3 курс";
    private static final String STREAM = "199 поток";
    private static final String GROUP_NUMBER = "Група: 1971";

    private static final Color BG_PAGE = new Color(248, 250, 252);
    private static final Color BG_SURFACE = Color.WHITE;
    private static final Color BG_ROW_ALT = new Color(248, 250, 252);
    private static final Color BG_ROW_HOVER = new Color(239, 246, 255);
    private static final Color BG_SUBTLE = new Color(241, 245, 249);
    private static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    private static final Color TEXT_SECONDARY = new Color(51, 65, 85);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color BORDER_SOFT = new Color(226, 232, 240);
    private static final Color BORDER_INPUT = new Color(203, 213, 225);
    private static final Color ACCENT_PRIMARY = new Color(29, 78, 216);
    private static final Color ACCENT_SOFT_BG = new Color(219, 234, 254);
    private static final Color DANGER_TEXT = new Color(153, 27, 27);
    private static final Color DANGER_BG = new Color(254, 242, 242);
    private static final Color DANGER_BORDER = new Color(254, 202, 202);

    private JTable carTable;
    private DefaultTableModel tableModel;
    private CarDAO carDAO;
    private int hoveredRow = -1;

    private JTextField searchField;
    private JTextField minPriceField;
    private JTextField maxPriceField;
    private JTextField fromYearField;
    private JTextField toYearField;

    private JComboBox<String> brandFilter;
    private JComboBox<String> sortFilter;

    private JLabel totalCarsLabel;
    private JLabel averagePriceLabel;
    private JLabel mostExpensiveLabel;
    private JLabel cheapestLabel;

    private ArrayList<Car> allCars = new ArrayList<>();

    public Main() {

        applyModernTheme();
        carDAO = new CarDAO();

        setTitle(PROJECT_TOPIC + " | " + STUDENT_NAME + " (" + FACULTY_NUMBER + ")");
        setSize(1160, 770);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(BG_PAGE);
        setContentPane(rootPanel);

        // Главен панел на съдържанието, който ще се скролва по цялата страница
        JPanel contentPanel = new JPanel(new BorderLayout(12, 16));
        contentPanel.setBorder(
            BorderFactory.createEmptyBorder(18, 22, 24, 22)
        );
        contentPanel.setBackground(BG_PAGE);

        // Заглавие
        JLabel titleLabel = new JLabel(
            "Система за управление на автомобили"
        );

        titleLabel.setFont(createUiFont(Font.BOLD, 26));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(
            BorderFactory.createEmptyBorder(6, 8, 12, 8)
        );

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(BG_PAGE);
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        // Статистика
        JPanel statisticsPanel = new JPanel(
            new GridLayout(1, 4, 14, 0)
        );
        statisticsPanel.setBackground(BG_PAGE);

        totalCarsLabel = new JLabel("0", SwingConstants.CENTER);
        averagePriceLabel = new JLabel("0,00 €", SwingConstants.CENTER);
        mostExpensiveLabel = new JLabel("-", SwingConstants.CENTER);
        cheapestLabel = new JLabel("-", SwingConstants.CENTER);

        statisticsPanel.add(
            createStatCard("Общо автомобили", totalCarsLabel, ACCENT_PRIMARY)
        );

        statisticsPanel.add(
            createStatCard("Средна цена", averagePriceLabel, new Color(14, 116, 144))
        );

        statisticsPanel.add(
            createStatCard("Най-скъп автомобил", mostExpensiveLabel, new Color(79, 70, 229))
        );

        statisticsPanel.add(
            createStatCard("Най-евтин автомобил", cheapestLabel, new Color(21, 128, 61))
        );

        // Панел за търсене – центриран, с надпис над полето
        JPanel searchPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 0, 10)
        );
        searchPanel.setBackground(BG_PAGE);

        JPanel searchContentPanel = new JPanel();
        searchContentPanel.setLayout(
            new BoxLayout(searchContentPanel, BoxLayout.Y_AXIS)
        );
        searchContentPanel.setBackground(BG_PAGE);
        searchContentPanel.setPreferredSize(new Dimension(780, 90));
        searchContentPanel.setMaximumSize(new Dimension(780, 90));

        JLabel searchLabel = new JLabel("Търсене");
        searchLabel.setFont(createUiFont(Font.BOLD, 14));
        searchLabel.setForeground(TEXT_SECONDARY);
        searchLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        searchField = new JTextField();
        searchField.setFont(createUiFont(Font.PLAIN, 15));
        searchField.setPreferredSize(new Dimension(540, 44));
        searchField.setMinimumSize(new Dimension(200, 44));
        styleTextField(searchField);
        searchField.addActionListener(e -> applyFilters());

        JButton searchButton = new JButton("Търси");
        stylePrimaryButton(searchButton);
        searchButton.setPreferredSize(new Dimension(110, 44));
        searchButton.setMinimumSize(new Dimension(110, 44));
        searchButton.addActionListener(e -> applyFilters());

        JButton clearSearchButton = new JButton("Изчисти");
        styleSecondaryButton(clearSearchButton);
        clearSearchButton.setPreferredSize(new Dimension(110, 44));
        clearSearchButton.setMinimumSize(new Dimension(110, 44));
        clearSearchButton.addActionListener(e -> clearSearch());

        JPanel searchButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchButtonsPanel.setBackground(BG_PAGE);
        searchButtonsPanel.add(searchButton);
        searchButtonsPanel.add(clearSearchButton);

        JPanel searchControlsPanel = new JPanel(new BorderLayout(10, 0));
        searchControlsPanel.setBackground(BG_PAGE);
        searchControlsPanel.setMaximumSize(new Dimension(780, 44));
        searchControlsPanel.add(searchField, BorderLayout.CENTER);
        searchControlsPanel.add(searchButtonsPanel, BorderLayout.EAST);

        searchContentPanel.add(searchLabel);
        searchContentPanel.add(Box.createVerticalStrut(8));
        searchContentPanel.add(searchControlsPanel);
        searchPanel.add(searchContentPanel);

        // Основен панел „Филтриране и сортиране“, разделен на по-малки подпанели
        JPanel filterPanel = new JPanel(new BorderLayout(10, 12));
        filterPanel.setBackground(BG_SURFACE);
        filterPanel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                    BorderFactory.createLineBorder(BORDER_SOFT),
                    "Филтриране и сортиране"
                ),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
            )
        );

        JPanel filterBoxesRow = new JPanel(
            new GridLayout(1, 4, 12, 0)
        );
        filterBoxesRow.setBackground(BG_SURFACE);

        // 1. Подпанел: Марка
        JPanel brandBox = createFilterSubPanel("Марка");
        brandFilter = new JComboBox<>();
        brandFilter.addItem("Всички марки");
        styleComboBox(brandFilter);
        brandBox.add(brandFilter);

        // 2. Подпанел: Цена (€)
        JPanel priceBox = createFilterSubPanel("Цена (€)");
        minPriceField = new JTextField(6);
        maxPriceField = new JTextField(6);
        styleTextField(minPriceField);
        styleTextField(maxPriceField);
        priceBox.add(createMutedLabel("От:"));
        priceBox.add(minPriceField);
        priceBox.add(createMutedLabel("До:"));
        priceBox.add(maxPriceField);

        // 3. Подпанел: Година
        JPanel yearBox = createFilterSubPanel("Година");
        fromYearField = new JTextField(5);
        toYearField = new JTextField(5);
        styleTextField(fromYearField);
        styleTextField(toYearField);
        yearBox.add(createMutedLabel("От:"));
        yearBox.add(fromYearField);
        yearBox.add(createMutedLabel("До:"));
        yearBox.add(toYearField);

        // 4. Подпанел: Сортиране
        JPanel sortBox = createFilterSubPanel("Сортиране");
        String[] sortOptions = {
            "Без сортиране",
            "Цена: възходящо",
            "Цена: низходящо",
            "Година: възходящо",
            "Година: низходящо"
        };
        sortFilter = new JComboBox<>(sortOptions);
        styleComboBox(sortFilter);
        sortBox.add(sortFilter);

        filterBoxesRow.add(brandBox);
        filterBoxesRow.add(priceBox);
        filterBoxesRow.add(yearBox);
        filterBoxesRow.add(sortBox);

        // Панел с бутони за филтрите
        JPanel filterActionsRow = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );
        filterActionsRow.setBackground(BG_SURFACE);

        JButton filterButton = new JButton("Приложи");
        JButton clearButton = new JButton("Без филтър");
        stylePrimaryButton(filterButton);
        styleSecondaryButton(clearButton);

        filterButton.addActionListener(e -> applyFilters());
        clearButton.addActionListener(e -> clearFilters());

        filterActionsRow.add(filterButton);
        filterActionsRow.add(clearButton);

        filterPanel.add(filterBoxesRow, BorderLayout.CENTER);
        filterPanel.add(filterActionsRow, BorderLayout.SOUTH);

        // Горна част
        JPanel topPanel = new JPanel();
        topPanel.setLayout(
            new BoxLayout(topPanel, BoxLayout.Y_AXIS)
        );
        topPanel.setBackground(BG_PAGE);

        topPanel.add(titlePanel);
        topPanel.add(statisticsPanel);
        topPanel.add(Box.createVerticalStrut(12));
        topPanel.add(searchPanel);
        topPanel.add(filterPanel);

        contentPanel.add(topPanel, BorderLayout.NORTH);

        // Централна част: центрирано по-голямо заглавие над таблицата + таблица с обсег ~10 реда
        JPanel tableSectionPanel = new JPanel(new BorderLayout(0, 8));
        tableSectionPanel.setBackground(BG_PAGE);

        JLabel tableTitleLabel = new JLabel(
            "Таблица с автомобили",
            SwingConstants.CENTER
        );
        tableTitleLabel.setFont(createUiFont(Font.BOLD, 20));
        tableTitleLabel.setForeground(TEXT_PRIMARY);
        tableTitleLabel.setBorder(
            BorderFactory.createEmptyBorder(10, 4, 4, 4)
        );

        tableSectionPanel.add(tableTitleLabel, BorderLayout.NORTH);

        // Таблица
        String[] columns = {
            "ID", "Марка", "Модел", "Година", "Цена (€)"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        int rowHeight = 36;
        int visibleRows = 10;
        int headerHeight = 42;

        carTable = new JTable(tableModel);
        carTable.setRowHeight(rowHeight);
        carTable.setFont(createUiFont(Font.PLAIN, 14));
        carTable.setForeground(TEXT_SECONDARY);
        carTable.setBackground(BG_SURFACE);
        carTable.setSelectionBackground(ACCENT_SOFT_BG);
        carTable.setSelectionForeground(ACCENT_PRIMARY);
        carTable.setGridColor(BORDER_SOFT);
        carTable.setShowVerticalLines(false);
        carTable.setIntercellSpacing(new Dimension(0, 1));
        carTable.setFillsViewportHeight(true);

        styleTableColumnsAndRows();

        carTable.getTableHeader().setFont(
            createUiFont(Font.BOLD, 13)
        );
        carTable.getTableHeader().setBackground(BG_SUBTLE);
        carTable.getTableHeader().setForeground(TEXT_PRIMARY);
        carTable.getTableHeader().setPreferredSize(new Dimension(0, headerHeight));
        carTable.getTableHeader().setReorderingAllowed(false);
        carTable.getTableHeader().setBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_INPUT)
        );

        // Hover подсветка при движение на мишката над редовете
        carTable.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = carTable.rowAtPoint(e.getPoint());
                if (row != hoveredRow) {
                    hoveredRow = row;
                    carTable.repaint();
                }
            }
        });

        // Отваряне на подробности с двукратно кликване и нулиране на hover при напускане
        carTable.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                if (e.getClickCount() == 2
                        && SwingUtilities.isLeftMouseButton(e)) {

                    int row = carTable.rowAtPoint(e.getPoint());

                    if (row >= 0) {
                        carTable.setRowSelectionInterval(row, row);
                        showCarDetails();
                    }
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (hoveredRow != -1) {
                    hoveredRow = -1;
                    carTable.repaint();
                }
            }
        });

        // Вътрешен скрол на таблицата с обсег около 10 елемента
        JScrollPane tableScrollPane = new JScrollPane(carTable);
        tableScrollPane.setBorder(
            BorderFactory.createLineBorder(BORDER_INPUT)
        );
        tableScrollPane.getViewport().setBackground(BG_SURFACE);
        tableScrollPane.getVerticalScrollBar().setUnitIncrement(18);

        int tableViewportHeight = (rowHeight * visibleRows) + headerHeight + 2;
        tableScrollPane.setPreferredSize(new Dimension(0, tableViewportHeight));
        tableScrollPane.setMinimumSize(new Dimension(0, tableViewportHeight));
        tableScrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, tableViewportHeight));

        tableSectionPanel.add(tableScrollPane, BorderLayout.CENTER);
        contentPanel.add(tableSectionPanel, BorderLayout.CENTER);

        // Бутони за управление
        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 12, 8)
        );
        buttonPanel.setBackground(BG_PAGE);

        JButton addButton = new JButton("Добави автомобил");
        JButton editButton = new JButton("Редактирай автомобил");
        JButton deleteButton = new JButton("Изтрий автомобил");
        JButton detailsButton = new JButton("Подробности");

        stylePrimaryButton(addButton);
        styleSecondaryButton(editButton);
        styleDangerButton(deleteButton);
        styleSecondaryButton(detailsButton);

        addButton.addActionListener(e -> addCar());
        editButton.addActionListener(e -> editCar());
        deleteButton.addActionListener(e -> deleteCar());
        detailsButton.addActionListener(e -> showCarDetails());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(detailsButton);

        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Общ скрол на цялата страница
        JScrollPane pageScrollPane = new JScrollPane(contentPanel);
        pageScrollPane.setBorder(null);
        pageScrollPane.getVerticalScrollBar().setUnitIncrement(24);
        pageScrollPane.getHorizontalScrollBar().setUnitIncrement(24);
        pageScrollPane.setVerticalScrollBarPolicy(
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );
        pageScrollPane.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        rootPanel.add(pageScrollPane, BorderLayout.CENTER);

        // Меню
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SOFT));

        JMenu fileMenu = new JMenu("Файл");

        JMenuItem exitItem = new JMenuItem("Изход");
        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(exitItem);

        JMenu carsMenu = new JMenu("Автомобили");

        JMenuItem refreshItem = new JMenuItem("Обнови списъка");
        refreshItem.addActionListener(e -> loadCars());

        carsMenu.add(refreshItem);

        JMenu helpMenu = new JMenu("За проекта");

        JMenuItem aboutItem = new JMenuItem("За проекта (About)");
        aboutItem.addActionListener(e -> showAboutDialog());

        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(carsMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);

        loadCars();
    }

    // Диалогов прозорец About с данни за автора, обучението и темата на проекта
    private void showAboutDialog() {
        JPanel aboutPanel = new JPanel();
        aboutPanel.setLayout(new BoxLayout(aboutPanel, BoxLayout.Y_AXIS));
        aboutPanel.setBackground(BG_SURFACE);
        aboutPanel.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        aboutPanel.add(createAboutFieldGroup("Тема на проекта:", PROJECT_TOPIC, ACCENT_PRIMARY, true));
        aboutPanel.add(Box.createVerticalStrut(10));
        aboutPanel.add(createAboutFieldGroup("Имена:", STUDENT_NAME, TEXT_PRIMARY, false));
        aboutPanel.add(Box.createVerticalStrut(10));
        aboutPanel.add(createAboutFieldGroup("Факултетен номер:", FACULTY_NUMBER, TEXT_PRIMARY, false));
        aboutPanel.add(Box.createVerticalStrut(10));
        aboutPanel.add(createAboutFieldGroup("Специалност:", SPECIALTY, TEXT_PRIMARY, false));
        aboutPanel.add(Box.createVerticalStrut(10));

        JPanel academicRow = new JPanel(new GridLayout(1, 3, 12, 0));
        academicRow.setBackground(BG_SURFACE);
        academicRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        academicRow.add(createAboutFieldGroup("Курс:", COURSE, TEXT_PRIMARY, false));
        academicRow.add(createAboutFieldGroup("Поток:", STREAM, TEXT_PRIMARY, false));
        academicRow.add(createAboutFieldGroup("Група:", GROUP_NUMBER, TEXT_PRIMARY, false));
        aboutPanel.add(academicRow);

        JOptionPane.showMessageDialog(
            this,
            aboutPanel,
            "За проекта (About)",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private JPanel createAboutFieldGroup(String labelText, String valueText, Color valueColor, boolean boldValue) {
        JPanel group = new JPanel();
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setBackground(BG_SURFACE);
        group.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel(labelText);
        title.setFont(createUiFont(Font.BOLD, 12));
        title.setForeground(TEXT_MUTED);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel value = new JLabel(valueText);
        value.setFont(createUiFont(boldValue ? Font.BOLD : Font.PLAIN, boldValue ? 15 : 14));
        value.setForeground(valueColor);
        value.setAlignmentX(Component.LEFT_ALIGNMENT);

        group.add(title);
        group.add(Box.createVerticalStrut(2));
        group.add(value);
        return group;
    }

    // Визуално оформление на колоните, редуващите се редове и hover състоянието
    private void styleTableColumnsAndRows() {
        carTable.getColumnModel().getColumn(0).setPreferredWidth(65);
        carTable.getColumnModel().getColumn(0).setMaxWidth(90);
        carTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        carTable.getColumnModel().getColumn(2).setPreferredWidth(240);
        carTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        carTable.getColumnModel().getColumn(3).setMaxWidth(130);
        carTable.getColumnModel().getColumn(4).setPreferredWidth(150);

        for (int col = 0; col < carTable.getColumnCount(); col++) {
            final int columnIndex = col;
            carTable.getColumnModel().getColumn(col).setCellRenderer(
                new DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table, Object value, boolean isSelected,
                            boolean hasFocus, int row, int column) {

                        Component c = super.getTableCellRendererComponent(
                            table, value, isSelected, false, row, column
                        );

                        if (columnIndex == 0 || columnIndex == 3) {
                            setHorizontalAlignment(SwingConstants.CENTER);
                            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                        } else if (columnIndex == 4) {
                            setHorizontalAlignment(SwingConstants.RIGHT);
                            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 14));
                        } else {
                            setHorizontalAlignment(SwingConstants.LEFT);
                            setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 10));
                        }

                        if (value instanceof Number && columnIndex == 4) {
                            setText(formatPrice(((Number) value).doubleValue()));
                        }

                        boolean isHovered = (row == hoveredRow);

                        if (isSelected) {
                            c.setBackground(ACCENT_SOFT_BG);
                            c.setForeground(ACCENT_PRIMARY);
                            c.setFont(createUiFont(
                                columnIndex == 4 ? Font.BOLD : Font.PLAIN, 14
                            ));
                        } else if (isHovered) {
                            c.setBackground(BG_ROW_HOVER);
                            c.setForeground(columnIndex == 4 ? ACCENT_PRIMARY : TEXT_PRIMARY);
                            c.setFont(createUiFont(
                                columnIndex == 4 ? Font.BOLD : Font.PLAIN, 14
                            ));
                        } else {
                            c.setBackground(row % 2 == 0 ? BG_SURFACE : BG_ROW_ALT);
                            if (columnIndex == 4) {
                                c.setForeground(TEXT_PRIMARY);
                                c.setFont(createUiFont(Font.BOLD, 14));
                            } else if (columnIndex == 0) {
                                c.setForeground(TEXT_MUTED);
                                c.setFont(createUiFont(Font.PLAIN, 13));
                            } else {
                                c.setForeground(TEXT_SECONDARY);
                                c.setFont(createUiFont(Font.PLAIN, 14));
                            }
                        }

                        return c;
                    }
                }
            );
        }
    }

    // Избира наличен модерен шрифт с надежден резерв за кирилица
    private Font createUiFont(int style, int size) {
        String family = "SansSerif";
        for (String candidate : new String[]{"Segoe UI", "Inter", "Roboto"}) {
            Font testFont = new Font(candidate, style, size);
            if (testFont.canDisplay('А') && testFont.canDisplay('€')) {
                family = candidate;
                break;
            }
        }
        return new Font(family, style, size);
    }

    private JLabel createMutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(createUiFont(Font.PLAIN, 13));
        label.setForeground(TEXT_MUTED);
        return label;
    }

    // Помощен метод за отделен подпанел за конкретен филтър
    private JPanel createFilterSubPanel(String title) {
        JPanel subPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 8)
        );
        subPanel.setBackground(BG_PAGE);
        subPanel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                    BorderFactory.createLineBorder(BORDER_SOFT),
                    title
                ),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)
            )
        );
        return subPanel;
    }

    // Общ светъл, изчистен дизайн
    private void applyModernTheme() {
        UIManager.put("Panel.background", BG_PAGE);
        UIManager.put("OptionPane.background", BG_SURFACE);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("Button.font", createUiFont(Font.BOLD, 13));
        UIManager.put("Button.background", BG_SURFACE);
        UIManager.put("Button.foreground", TEXT_PRIMARY);
        UIManager.put("Button.focus", ACCENT_SOFT_BG);
        UIManager.put("TextField.font", createUiFont(Font.PLAIN, 13));
        UIManager.put("TextField.background", BG_SURFACE);
        UIManager.put("TextField.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground", ACCENT_PRIMARY);
        UIManager.put("ComboBox.font", createUiFont(Font.PLAIN, 13));
        UIManager.put("ComboBox.background", BG_SURFACE);
        UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
        UIManager.put("MenuBar.background", BG_SURFACE);
        UIManager.put("Menu.background", BG_SURFACE);
        UIManager.put("Menu.foreground", TEXT_PRIMARY);
        UIManager.put("MenuItem.background", BG_SURFACE);
        UIManager.put("MenuItem.foreground", TEXT_PRIMARY);
        UIManager.put("TitledBorder.titleColor", TEXT_SECONDARY);
        UIManager.put("TitledBorder.font", createUiFont(Font.BOLD, 12));
        UIManager.put("Separator.foreground", BORDER_SOFT);
    }

    private void styleTextField(JTextField field) {
        field.setFont(createUiFont(Font.PLAIN, 13));
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(BG_SURFACE);
        field.setCaretColor(ACCENT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_INPUT),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
    }

    private void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(createUiFont(Font.PLAIN, 13));
        comboBox.setForeground(TEXT_PRIMARY);
        comboBox.setBackground(BG_SURFACE);
    }

    private void stylePrimaryButton(JButton button) {
        button.setFont(createUiFont(Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(ACCENT_PRIMARY);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT_PRIMARY),
            BorderFactory.createEmptyBorder(9, 16, 9, 16)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
    }

    private void styleSecondaryButton(JButton button) {
        button.setFont(createUiFont(Font.BOLD, 13));
        button.setForeground(TEXT_SECONDARY);
        button.setBackground(BG_SURFACE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_INPUT),
            BorderFactory.createEmptyBorder(9, 16, 9, 16)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
    }

    private void styleDangerButton(JButton button) {
        button.setFont(createUiFont(Font.BOLD, 13));
        button.setForeground(DANGER_TEXT);
        button.setBackground(DANGER_BG);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DANGER_BORDER),
            BorderFactory.createEmptyBorder(9, 16, 9, 16)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
    }

    // Форматиране на цена с точно 2 знака след десетичната запетая
    private String formatPrice(double price) {
        DecimalFormatSymbols symbols =
            new DecimalFormatSymbols(Locale.forLanguageTag("bg-BG"));
        DecimalFormat formatter = new DecimalFormat("#,##0.00", symbols);
        return formatter.format(price) + " €";
    }

    // Преобразуване на въведена цена в число.
    // Поддържа например 1250,50; 1250.50 и форматираната цена 1 250,50 €.
    private double parsePrice(String value) {
        String normalized = value
            .replace("€", "")
            .replace("\u00A0", "")
            .replace(" ", "")
            .replace(",", ".")
            .trim();

        return Double.parseDouble(normalized);
    }

    // Създаване на карта със статистика с фина горна акцентна линия
    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {

        JPanel card = new JPanel(new BorderLayout(6, 10));

        card.setBackground(BG_SURFACE);

        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT),
                BorderFactory.createMatteBorder(3, 0, 0, 0, accentColor)
            ),
            BorderFactory.createEmptyBorder(14, 12, 16, 12)
        ));

        JLabel titleLabel = new JLabel(
            title, SwingConstants.CENTER
        );

        titleLabel.setFont(
            createUiFont(Font.PLAIN, 13)
        );

        titleLabel.setForeground(
            TEXT_MUTED
        );

        valueLabel.setFont(
            createUiFont(Font.BOLD, 18)
        );

        valueLabel.setForeground(
            TEXT_PRIMARY
        );

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    // Зареждане на всички автомобили
    private void loadCars() {

        allCars = carDAO.getAllCars();

        updateBrandFilter();

        applyFilters();
    }

    // Обновяване на списъка с марки
    private void updateBrandFilter() {

        String selectedBrand =
            (String) brandFilter.getSelectedItem();

        brandFilter.removeAllItems();
        brandFilter.addItem("Всички марки");

        TreeSet<String> brands = new TreeSet<>(
            String.CASE_INSENSITIVE_ORDER
        );

        for (Car car : allCars) {
            brands.add(car.getBrand());
        }

        for (String brand : brands) {
            brandFilter.addItem(brand);
        }

        if (selectedBrand != null) {
            brandFilter.setSelectedItem(selectedBrand);
        }

        if (brandFilter.getSelectedIndex() == -1) {
            brandFilter.setSelectedIndex(0);
        }
    }

    // Прилагане на филтрите и сортирането
    private void applyFilters() {

        try {

            String selectedBrand =
                (String) brandFilter.getSelectedItem();

            String searchText = searchField.getText()
                .trim().toLowerCase();

            String minPriceText = minPriceField.getText().trim();
            String maxPriceText = maxPriceField.getText().trim();

            String fromYearText = fromYearField.getText().trim();
            String toYearText = toYearField.getText().trim();

            Double minPrice = minPriceText.isEmpty()
                ? null
                : parsePrice(minPriceText);

            Double maxPrice = maxPriceText.isEmpty()
                ? null
                : parsePrice(maxPriceText);

            Integer fromYear = fromYearText.isEmpty()
                ? null
                : Integer.parseInt(fromYearText);

            Integer toYear = toYearText.isEmpty()
                ? null
                : Integer.parseInt(toYearText);

            if ((minPrice != null && minPrice < 0)
                    || (maxPrice != null && maxPrice < 0)) {

                JOptionPane.showMessageDialog(
                    this, "Цената не може да бъде отрицателна!"
                );
                return;
            }

            if (minPrice != null && maxPrice != null
                    && minPrice > maxPrice) {

                JOptionPane.showMessageDialog(
                    this,
                    "Минималната цена не може да е по-висока от максималната!"
                );
                return;
            }

            if (fromYear != null && toYear != null
                    && fromYear > toYear) {

                JOptionPane.showMessageDialog(
                    this,
                    "Началната година не може да е след крайната!"
                );
                return;
            }

            if ((fromYear != null
                    && (fromYear < 1886 || fromYear > 2100))
                    || (toYear != null
                    && (toYear < 1886 || toYear > 2100))) {

                JOptionPane.showMessageDialog(
                    this, "Въведи валидна година!"
                );
                return;
            }

            ArrayList<Car> filteredCars = new ArrayList<>();

            for (Car car : allCars) {

                boolean matches = true;

                // Филтър по марка
                if (selectedBrand != null
                        && !selectedBrand.equals("Всички марки")
                        && !car.getBrand().equalsIgnoreCase(selectedBrand)) {

                    matches = false;
                }

                // Търсене по марка или модел
                if (!car.getBrand().toLowerCase().contains(searchText)
                        && !car.getModel().toLowerCase().contains(searchText)) {

                    matches = false;
                }

                // Филтър по цена
                if (minPrice != null
                        && car.getPrice() < minPrice) {

                    matches = false;
                }

                if (maxPrice != null
                        && car.getPrice() > maxPrice) {

                    matches = false;
                }

                // Филтър по година
                if (fromYear != null
                        && car.getYear() < fromYear) {

                    matches = false;
                }

                if (toYear != null
                        && car.getYear() > toYear) {

                    matches = false;
                }

                if (matches) {
                    filteredCars.add(car);
                }
            }

            // Сортиране
            String sorting = (String) sortFilter.getSelectedItem();

            if (sorting != null) {

                switch (sorting) {

                    case "Цена: възходящо":
                        filteredCars.sort(
                            Comparator.comparingDouble(Car::getPrice)
                        );
                        break;

                    case "Цена: низходящо":
                        filteredCars.sort(
                            Comparator.comparingDouble(Car::getPrice)
                                .reversed()
                        );
                        break;

                    case "Година: възходящо":
                        filteredCars.sort(
                            Comparator.comparingInt(Car::getYear)
                        );
                        break;

                    case "Година: низходящо":
                        filteredCars.sort(
                            Comparator.comparingInt(Car::getYear)
                                .reversed()
                        );
                        break;
                }
            }

            displayCars(filteredCars);

            updateStatistics(filteredCars);

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Провери въведените стойности за цена и година!"
            );
        }
    }

    // Показване на автомобилите в таблицата
    private void displayCars(ArrayList<Car> cars) {

        hoveredRow = -1;
        tableModel.setRowCount(0);

        for (Car car : cars) {

            Object[] row = {
                car.getId(),
                car.getBrand(),
                car.getModel(),
                car.getYear(),
                car.getPrice()
            };

            tableModel.addRow(row);
        }
    }

    // Изчистване само на полето за търсене и обновяване на таблицата
    private void clearSearch() {
        searchField.setText("");
        applyFilters();
    }

    // Връщане към първоначалното състояние
    private void clearFilters() {

        searchField.setText("");

        minPriceField.setText("");
        maxPriceField.setText("");

        fromYearField.setText("");
        toYearField.setText("");

        brandFilter.setSelectedIndex(0);
        sortFilter.setSelectedIndex(0);

        applyFilters();
    }

    // Обновяване на статистиката
    private void updateStatistics(ArrayList<Car> cars) {

        int total = cars.size();

        totalCarsLabel.setText(String.valueOf(total));

        if (total == 0) {

            averagePriceLabel.setText(formatPrice(0));
            mostExpensiveLabel.setText("-");
            cheapestLabel.setText("-");

            return;
        }

        double sum = 0;

        Car mostExpensive = cars.get(0);
        Car cheapest = cars.get(0);

        for (Car car : cars) {

            sum += car.getPrice();

            if (car.getPrice() > mostExpensive.getPrice()) {
                mostExpensive = car;
            }

            if (car.getPrice() < cheapest.getPrice()) {
                cheapest = car;
            }
        }

        double average = sum / total;

        averagePriceLabel.setText(
            formatPrice(average)
        );

        mostExpensiveLabel.setText(
            mostExpensive.getBrand() + " " +
            mostExpensive.getModel() + " (" +
            formatPrice(mostExpensive.getPrice()) + ")"
        );

        cheapestLabel.setText(
            cheapest.getBrand() + " " +
            cheapest.getModel() + " (" +
            formatPrice(cheapest.getPrice()) + ")"
        );
    }

    // Добавяне на автомобил
    private void addCar() {

        JTextField brandField = new JTextField();
        JTextField modelField = new JTextField();
        JTextField yearField = new JTextField();
        JTextField priceField = new JTextField();

        Object[] fields = {
            "Марка:", brandField,
            "Модел:", modelField,
            "Година:", yearField,
            "Цена (€):", priceField
        };

        int option = JOptionPane.showConfirmDialog(
            this, fields, "Добавяне на автомобил",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (option == JOptionPane.OK_OPTION) {

            try {

                String brand = brandField.getText().trim();
                String model = modelField.getText().trim();

                if (brand.isEmpty() || model.isEmpty()
                        || yearField.getText().trim().isEmpty()
                        || priceField.getText().trim().isEmpty()) {

                    JOptionPane.showMessageDialog(
                        this, "Попълни всички полета!"
                    );
                    return;
                }

                int year = Integer.parseInt(
                    yearField.getText().trim()
                );

                double price = parsePrice(priceField.getText().trim());

                if (year < 1886 || year > 2100 || price <= 0) {

                    JOptionPane.showMessageDialog(
                        this, "Невалидна година или цена!"
                    );
                    return;
                }

                Car car = new Car(0, brand, model, year, price);

                if (carDAO.addCar(car)) {

                    JOptionPane.showMessageDialog(
                        this, "Автомобилът е добавен!"
                    );

                    loadCars();

                } else {

                    JOptionPane.showMessageDialog(
                        this, "Грешка при добавяне!"
                    );
                }

            } catch (NumberFormatException e) {

                JOptionPane.showMessageDialog(
                    this, "Годината и цената трябва да са числа!"
                );
            }
        }
    }

    // Редактиране на автомобил
    private void editCar() {

        int selectedRow = carTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this, "Първо избери автомобил!"
            );

            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);

        JTextField brandField = new JTextField(
            tableModel.getValueAt(selectedRow, 1).toString()
        );

        JTextField modelField = new JTextField(
            tableModel.getValueAt(selectedRow, 2).toString()
        );

        JTextField yearField = new JTextField(
            tableModel.getValueAt(selectedRow, 3).toString()
        );

        JTextField priceField = new JTextField(
            formatPrice(((Number) tableModel.getValueAt(selectedRow, 4)).doubleValue())
        );

        Object[] fields = {
            "Марка:", brandField,
            "Модел:", modelField,
            "Година:", yearField,
            "Цена (€):", priceField
        };

        int option = JOptionPane.showConfirmDialog(
            this, fields, "Редактиране на автомобил",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (option == JOptionPane.OK_OPTION) {

            try {

                String brand = brandField.getText().trim();
                String model = modelField.getText().trim();

                if (brand.isEmpty() || model.isEmpty()
                        || yearField.getText().trim().isEmpty()
                        || priceField.getText().trim().isEmpty()) {

                    JOptionPane.showMessageDialog(
                        this, "Попълни всички полета!"
                    );

                    return;
                }

                int year = Integer.parseInt(
                    yearField.getText().trim()
                );

                double price = parsePrice(priceField.getText().trim());

                if (year < 1886 || year > 2100 || price <= 0) {

                    JOptionPane.showMessageDialog(
                        this, "Невалидна година или цена!"
                    );

                    return;
                }

                Car car = new Car(id, brand, model, year, price);

                if (carDAO.updateCar(car)) {

                    JOptionPane.showMessageDialog(
                        this, "Автомобилът е редактиран!"
                    );

                    loadCars();

                } else {

                    JOptionPane.showMessageDialog(
                        this, "Грешка при редактиране!"
                    );
                }

            } catch (NumberFormatException e) {

                JOptionPane.showMessageDialog(
                    this, "Годината и цената трябва да са числа!"
                );
            }
        }
    }

    // Изтриване на автомобил
    private void deleteCar() {

        int selectedRow = carTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this, "Първо избери автомобил!"
            );

            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Сигурен ли си, че искаш да изтриеш този автомобил?",
            "Потвърждение",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            if (carDAO.deleteCar(id)) {

                JOptionPane.showMessageDialog(
                    this, "Автомобилът е изтрит!"
                );

                loadCars();

            } else {

                JOptionPane.showMessageDialog(
                    this, "Грешка при изтриване!"
                );
            }
        }
    }

    // Подробности за избран автомобил
    private void showCarDetails() {

        int selectedRow = carTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this, "Първо избери автомобил!"
            );

            return;
        }

        String id = tableModel.getValueAt(selectedRow, 0).toString();
        String brand = tableModel.getValueAt(selectedRow, 1).toString();
        String model = tableModel.getValueAt(selectedRow, 2).toString();
        String year = tableModel.getValueAt(selectedRow, 3).toString();
        String price = formatPrice(
            ((Number) tableModel.getValueAt(selectedRow, 4)).doubleValue()
        );

        String message =
            "ID: " + id + "\n" +
            "Марка: " + brand + "\n" +
            "Модел: " + model + "\n" +
            "Година: " + year + "\n" +
            "Цена: " + price;

        JOptionPane.showMessageDialog(
            this,
            message,
            "Подробности за автомобил",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}