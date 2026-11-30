
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class SupplyAuditorGUI extends JFrame {

    private static final Color NAVY = new Color(43, 75, 116);
    private static final Color BLUE = new Color(91, 139, 195);
    private static final Color PALE = new Color(235, 243, 253);
    private static final Color BG = new Color(246, 248, 252);
    private static final Color TEXT = new Color(48, 65, 86);

    private final PharmacySystemManager manager =
        new PharmacySystemManager();

    private User currentUser;

    private CardLayout rootLayout;
    private JPanel root;

    private DefaultTableModel inventoryModel;
    private DefaultTableModel batchModel;
    private DefaultTableModel salesModel;
    private DefaultTableModel auditModel;

    private JTable inventoryTable;
    private JTable batchTable;
    private JTable salesTable;
    private JTable auditTable;

    private JTextArea alertsArea;
    private JTextArea reportArea;

    private JLabel dashboardGreeting;
    private JLabel medicineCount;
    private JLabel salesCount;
    private JLabel alertCount;
    private JLabel auditCount;
    private JLabel userBadge;

    public SupplyAuditorGUI() {

        setTitle("PharmaCare | Supply Auditor for Pharmacies");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 700));
        setSize(1250, 800);
        setLocationRelativeTo(null);

        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) {
                exitApplication();
            }
        });

        rootLayout = new CardLayout();
        root = new JPanel(rootLayout);

        root.add(buildWelcomeScreen(), "WELCOME");

        setContentPane(root);
    }

    private JPanel buildWelcomeScreen() {

        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(PALE);

        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(new Color(218, 229, 243)),
            new EmptyBorder(35, 45, 35, 45)
        ));

        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(430, 520));

        JLabel icon = new JLabel("✚");
        icon.setFont(new Font("SansSerif", Font.BOLD, 42));
        icon.setForeground(BLUE);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("PharmaCare");
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(NAVY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
            "SUPPLY AUDITOR FOR PHARMACIES"
        );
        subtitle.setFont(new Font("SansSerif", Font.BOLD, 10));
        subtitle.setForeground(new Color(119, 143, 171));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel welcome = new JLabel(
            "Welcome to your pharmacy workspace"
        );
        welcome.setFont(new Font("SansSerif", Font.BOLD, 16));
        welcome.setForeground(TEXT);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel info = new JLabel(
            "Sign in or create an account to get started."
        );
        info.setForeground(Color.GRAY);
        info.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton login = primaryButton("Log In");
        JButton register = softButton("Create an Account");

        login.setAlignmentX(Component.CENTER_ALIGNMENT);
        register.setAlignmentX(Component.CENTER_ALIGNMENT);

        login.addActionListener(e -> showLoginDialog());
        register.addActionListener(e -> showRegistrationDialog());

        card.add(Box.createVerticalStrut(15));
        card.add(icon);
        card.add(Box.createVerticalStrut(5));
        card.add(title);
        card.add(subtitle);
        card.add(Box.createVerticalStrut(28));
        card.add(welcome);
        card.add(Box.createVerticalStrut(8));
        card.add(info);
        card.add(Box.createVerticalStrut(30));
        card.add(login);
        card.add(Box.createVerticalStrut(12));
        card.add(register);

        JLabel saved = new JLabel(
            "Your accounts and pharmacy records are saved on this computer."
        );
        saved.setFont(new Font("SansSerif", Font.PLAIN, 10));
        saved.setForeground(new Color(130, 145, 163));
        saved.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(Box.createVerticalStrut(28));
        card.add(saved);

        outer.add(card);

        return outer;
    }

    private void showLoginDialog() {

        JTextField username = new JTextField(20);
        JPasswordField password = new JPasswordField(20);

        JPanel panel = formPanel();

        addField(panel, "Username", username);
        addField(panel, "Password", password);

        int result = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Log in to PharmaCare",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {

            User user = manager.authenticate(
                username.getText(),
                new String(password.getPassword())
            );

            if (user == null) {
                error("Incorrect username or password.");
            } else {
                openWorkspace(user);
            }
        }
    }

    private void showRegistrationDialog() {

        JTextField name = new JTextField(20);
        JTextField username = new JTextField(20);
        JTextField extra = new JTextField(20);

        JPasswordField pass = new JPasswordField(20);
        JPasswordField confirm = new JPasswordField(20);

        JComboBox<String> role = new JComboBox<>(
            new String[]{"Pharmacist", "Inventory Auditor"}
        );

        JLabel extraLabel = new JLabel(
            "License number (optional)"
        );

        JPanel panel = formPanel();

        addField(panel, "Full name", name);
        addField(panel, "Username", username);
        addField(panel, "Password (at least 6 characters)", pass);
        addField(panel, "Confirm password", confirm);
        addField(panel, "Account role", role);
        addField(panel, extraLabel, extra);

        role.addActionListener(e -> {
            extraLabel.setText(
                "Pharmacist".equals(role.getSelectedItem())
                    ? "License number (optional)"
                    : "Assigned section"
            );
        });

        int result = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Create your PharmaCare account",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {

            if (!Arrays.equals(
                pass.getPassword(),
                confirm.getPassword()
            )) {
                error("Passwords do not match.");
                return;
            }

            try {

                User user = manager.registerAccount(
                    name.getText(),
                    username.getText(),
                    new String(pass.getPassword()),
                    (String) role.getSelectedItem(),
                    extra.getText()
                );

                JOptionPane.showMessageDialog(
                    this,
                    "Account created successfully!\n" +
                    "Your User ID: " + user.getUserID() +
                    "\nPlease keep this ID for your records.",
                    "Registration Complete",
                    JOptionPane.INFORMATION_MESSAGE
                );

                openWorkspace(user);

            } catch (Exception ex) {
                error(ex.getMessage());
            }
        }
    }

    private JPanel formPanel() {

        JPanel panel = new JPanel(
            new GridLayout(0, 1, 5, 5)
        );

        panel.setBorder(new EmptyBorder(8, 8, 8, 8));
        panel.setBackground(Color.WHITE);

        return panel;
    }

    private void addField(
        JPanel panel,
        String label,
        JComponent field
    ) {
        JLabel l = new JLabel(label);
        addField(panel, l, field);
    }

    private void addField(
        JPanel panel,
        JLabel label,
        JComponent field
    ) {

        JPanel row = new JPanel(new BorderLayout(5, 4));
        row.setBackground(Color.WHITE);

        label.setForeground(TEXT);

        row.add(label, BorderLayout.NORTH);
        row.add(field, BorderLayout.CENTER);

        panel.add(row);
    }

    private void openWorkspace(User user) {

        currentUser = user;

        JPanel workspace = buildWorkspace();

        root.add(workspace, "WORKSPACE");

        rootLayout.show(root, "WORKSPACE");

        refreshAllViews();
    }

    private JPanel buildWorkspace() {

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG);

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(16, 22, 16, 22));

        JLabel brand = new JLabel("✚  PHARMACARE");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 19));

        userBadge = new JLabel();
        userBadge.setForeground(new Color(225, 235, 247));

        header.add(brand, BorderLayout.WEST);
        header.add(userBadge, BorderLayout.EAST);

        main.add(header, BorderLayout.NORTH);

        JPanel sidebar = new JPanel();

        sidebar.setBackground(new Color(239, 244, 251));
        sidebar.setBorder(new EmptyBorder(18, 12, 18, 12));
        sidebar.setPreferredSize(new Dimension(215, 0));

        sidebar.setLayout(
            new BoxLayout(sidebar, BoxLayout.Y_AXIS)
        );

        JLabel nav = new JLabel("  WORKSPACE");

        nav.setForeground(new Color(119, 139, 162));
        nav.setFont(new Font("SansSerif", Font.BOLD, 10));

        sidebar.add(nav);
        sidebar.add(Box.createVerticalStrut(12));

        JPanel content = new JPanel(new CardLayout());
        content.setBackground(BG);

        addNav(
            sidebar, content,
            "Dashboard", "DASH", buildDashboard()
        );

        addNav(
            sidebar, content,
            "Medicine Inventory", "INVENTORY", buildInventory()
        );

        if (currentUser instanceof Pharmacist) {

            addNav(
                sidebar, content,
                "Sales & Dispensing", "SALES", buildSales()
            );

        }

        if (currentUser instanceof Auditor) {

            addNav(
                sidebar, content,
                "Stock Auditing", "AUDIT", buildAudit()
            );

        }

        addNav(
            sidebar, content,
            "Alerts", "ALERTS", buildAlerts()
        );

        addNav(
            sidebar, content,
            "Reports", "REPORTS", buildReports()
        );

        sidebar.add(Box.createVerticalGlue());

        JButton logout = menuButton("↪   Log Out");

        logout.addActionListener(e -> logout());

        sidebar.add(logout);

        main.add(sidebar, BorderLayout.WEST);
        main.add(content, BorderLayout.CENTER);

        return main;
    }

    private void addNav(
        JPanel side,
        JPanel content,
        String label,
        String key,
        JPanel panel
    ) {

        JButton button = menuButton("  " + label);

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.addActionListener(e -> {

            ((CardLayout) content.getLayout()).show(
                content, key
            );

            refreshAllViews();
        });

        side.add(button);
        side.add(Box.createVerticalStrut(5));

        content.add(panel, key);
    }

    private JPanel buildDashboard() {

        JPanel panel = pagePanel();

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        dashboardGreeting = new JLabel("Welcome!");

        dashboardGreeting.setFont(
            new Font("SansSerif", Font.BOLD, 25)
        );

        dashboardGreeting.setForeground(NAVY);

        top.add(dashboardGreeting, BorderLayout.NORTH);

        JLabel sub = new JLabel(
            currentUser instanceof Pharmacist
                ? "Here is your pharmacy's current overview."
                : "Review stock levels and keep inventory records accurate."
        );

        sub.setForeground(Color.GRAY);

        top.add(sub, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);

        JPanel cards = new JPanel(
            new GridLayout(1, 4, 14, 14)
        );

        cards.setOpaque(false);

        medicineCount = statValue(
            cards, "Medicines", BLUE
        );

        salesCount = statValue(
            cards,
            currentUser instanceof Pharmacist
                ? "Sales recorded"
                : "Audits recorded",
            new Color(74, 145, 116)
        );

        alertCount = statValue(
            cards, "Active alerts",
            new Color(190, 139, 65)
        );

        auditCount = statValue(
            cards, "Your User ID", NAVY
        );

        JPanel center = new JPanel(
            new BorderLayout(0, 15)
        );

        center.setOpaque(false);
        center.add(cards, BorderLayout.NORTH);

        String guideText;

        if (currentUser instanceof Pharmacist) {

            guideText =
                "GETTING STARTED\n\n" +
                "1. Open Medicine Inventory to add a medicine and its first batch.\n\n" +
                "2. Use Receive Stock when more units arrive for an existing medicine.\n\n" +
                "3. Open Sales & Dispensing to record a sale. Stock is deducted from the earliest-expiring valid batch first.\n\n" +
                "4. Check Alerts regularly for low or expired stock.\n\n" +
                "5. Export reports when needed.";

        } else {

            guideText =
                "GETTING STARTED\n\n" +
                "1. Open Medicine Inventory to review recorded medicines and batches.\n\n" +
                "2. Conduct a physical count using Stock Auditing.\n\n" +
                "3. Compare the actual shelf count with the system quantity.\n\n" +
                "4. Review previous audit findings and discrepancies.\n\n" +
                "5. Check Alerts and export reports when needed.";
        }

        JTextArea guide = new JTextArea(guideText);

        guide.setEditable(false);
        guide.setFont(new Font("SansSerif", Font.PLAIN, 14));
        guide.setForeground(TEXT);
        guide.setBackground(Color.WHITE);

        guide.setBorder(new CompoundBorder(
            new LineBorder(new Color(224, 232, 242)),
            new EmptyBorder(22, 22, 22, 22)
        ));

        center.add(guide, BorderLayout.CENTER);

        panel.add(center, BorderLayout.CENTER);

        return panel;
    }

    private JLabel statValue(
        JPanel panel,
        String label,
        Color color
    ) {

        JPanel card = new JPanel();

        card.setLayout(
            new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBackground(Color.WHITE);

        card.setBorder(new CompoundBorder(
            new LineBorder(new Color(225, 233, 243)),
            new EmptyBorder(15, 16, 15, 16)
        ));

        JLabel l = new JLabel(label);
        l.setForeground(Color.GRAY);

        JLabel value = new JLabel("0");
        value.setForeground(color);

        value.setFont(
            new Font("SansSerif", Font.BOLD, 25)
        );

        card.add(l);
        card.add(Box.createVerticalStrut(9));
        card.add(value);

        panel.add(card);

        return value;
    }

    private JPanel buildInventory() {

        JPanel panel = pagePanel();

        panel.add(
            heading(
                "Medicine Inventory",
                "Medicine records and their individual stock batches."
            ),
            BorderLayout.NORTH
        );

        inventoryModel = model(
            "Medicine ID",
            "Medicine Name",
            "Category",
            "Unit Price",
            "Total Stock",
            "Nearest Expiry",
            "Status"
        );

        inventoryTable = table(inventoryModel);

        batchModel = model(
            "Batch ID",
            "Medicine ID",
            "Quantity",
            "Manufactured",
            "Expires",
            "Days Remaining"
        );

        batchTable = table(batchModel);

        JSplitPane split = new JSplitPane(
            JSplitPane.VERTICAL_SPLIT,
            new JScrollPane(inventoryTable),
            new JScrollPane(batchTable)
        );

        split.setResizeWeight(0.55);
        split.setBorder(null);

        panel.add(split, BorderLayout.CENTER);

        JPanel actions = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 5)
        );

        actions.setBackground(BG);

        JButton remove = softButton(
            "Remove Selected Medicine"
        );

        if (currentUser instanceof Pharmacist) {

            JButton add = primaryButton("＋ Add Medicine");
            JButton receive = softButton("Receive Stock");

            actions.add(add);
            actions.add(receive);

            add.addActionListener(
                e -> addMedicineDialog()
            );

            receive.addActionListener(
                e -> receiveStockDialog()
            );
        }

        actions.add(remove);

        remove.addActionListener(
            e -> removeSelectedMedicine()
        );

        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildSales() {

        JPanel panel = pagePanel();

        panel.add(
            heading(
                "Sales & Dispensing",
                "Record a sale. Stock is automatically deducted from valid batches."
            ),
            BorderLayout.NORTH
        );

        salesModel = model(
            "Transaction ID",
            "Medicine ID",
            "Quantity Sold",
            "Total (₱)",
            "Pharmacist ID",
            "Date & Time"
        );

        salesTable = table(salesModel);

        panel.add(
            new JScrollPane(salesTable),
            BorderLayout.CENTER
        );

        JPanel form = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 8)
        );

        form.setBackground(BG);

        JComboBox<String> product = productCombo();
        JTextField qty = new JTextField(7);

        JButton sell = primaryButton("Process Sale");

        form.add(new JLabel("Medicine:"));
        form.add(product);
        form.add(new JLabel("Quantity:"));
        form.add(qty);
        form.add(sell);

        sell.addActionListener(e -> {

            try {

                String id = (String) product.getSelectedItem();

                if (id == null) {
                    throw new IllegalArgumentException(
                        "Add a medicine first."
                    );
                }

                SaleRecord sale = manager.processSale(
                    id,
                    Integer.parseInt(qty.getText().trim()),
                    currentUser.getUserID()
                );

                qty.setText("");

                refreshAllViews();

                JOptionPane.showMessageDialog(
                    this,
                    sale.getReceiptDetails(),
                    "Sale completed",
                    JOptionPane.INFORMATION_MESSAGE
                );

            } catch (Exception ex) {
                error(ex.getMessage());
            }
        });

        panel.add(form, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildAudit() {

        JPanel panel = pagePanel();

        panel.add(
            heading(
                "Stock Auditing",
                "Enter the physical shelf count to compare it with the system quantity."
            ),
            BorderLayout.NORTH
        );

        auditModel = model(
            "Audit ID",
            "Date",
            "Auditor ID",
            "Findings",
            "Status"
        );

        auditTable = table(auditModel);

        panel.add(
            new JScrollPane(auditTable),
            BorderLayout.CENTER
        );

        JPanel form = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 8)
        );

        form.setBackground(BG);

        JComboBox<String> product = productCombo();
        JTextField count = new JTextField(8);

        JButton audit = primaryButton(
            "Record Physical Count"
        );

        form.add(new JLabel("Medicine:"));
        form.add(product);
        form.add(new JLabel("Actual shelf count:"));
        form.add(count);
        form.add(audit);

        audit.addActionListener(e -> {

            try {

                String id = (String) product.getSelectedItem();

                if (id == null) {
                    throw new IllegalArgumentException(
                        "There are no medicines to audit."
                    );
                }

                AuditRecord record = manager.recordAudit(
                    (Auditor) currentUser,
                    id,
                    Integer.parseInt(count.getText().trim())
                );

                count.setText("");

                refreshAllViews();

                JOptionPane.showMessageDialog(
                    this,
                    record.generateSummaryLine(),
                    "Audit saved",
                    JOptionPane.INFORMATION_MESSAGE
                );

            } catch (Exception ex) {
                error(ex.getMessage());
            }
        });

        panel.add(form, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildAlerts() {

        JPanel panel = pagePanel();

        panel.add(
            heading(
                "Inventory Alerts",
                "Expired batches, upcoming expirations, and low-stock medicines."
            ),
            BorderLayout.NORTH
        );

        alertsArea = new JTextArea();

        styleTextArea(alertsArea);

        panel.add(
            new JScrollPane(alertsArea),
            BorderLayout.CENTER
        );

        return panel;
    }

    private JPanel buildReports() {

        JPanel panel = pagePanel();

        panel.add(
            heading(
                "Reports & Records",
                "Review and export the saved pharmacy records."
            ),
            BorderLayout.NORTH
        );

        reportArea = new JTextArea();

        styleTextArea(reportArea);

        panel.add(
            new JScrollPane(reportArea),
            BorderLayout.CENTER
        );

        JButton export = primaryButton(
            "Export Report as TXT"
        );

        export.addActionListener(e -> {

            JFileChooser chooser = new JFileChooser();

            chooser.setSelectedFile(
                new File("PharmaCare_Report.txt")
            );

            if (chooser.showSaveDialog(this) ==
                JFileChooser.APPROVE_OPTION) {

                try (Writer writer = new FileWriter(
                    chooser.getSelectedFile()
                )) {

                    writer.write(reportArea.getText());

                    JOptionPane.showMessageDialog(
                        this,
                        "Report exported successfully."
                    );

                } catch (IOException ex) {

                    error(
                        "Could not export report: " +
                        ex.getMessage()
                    );
                }
            }
        });

        JPanel bottom = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        bottom.setBackground(BG);
        bottom.add(export);

        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel pagePanel() {

        JPanel panel = new JPanel(
            new BorderLayout(14, 14)
        );

        panel.setBackground(BG);

        panel.setBorder(
            new EmptyBorder(24, 24, 22, 24)
        );

        return panel;
    }

    private JPanel heading(
        String title,
        String subtitle
    ) {

        JPanel panel = new JPanel();

        panel.setOpaque(false);

        panel.setLayout(
            new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        JLabel t = new JLabel(title);

        t.setFont(
            new Font("SansSerif", Font.BOLD, 23)
        );

        t.setForeground(NAVY);

        JLabel s = new JLabel(subtitle);
        s.setForeground(Color.GRAY);

        panel.add(t);
        panel.add(Box.createVerticalStrut(5));
        panel.add(s);
        panel.add(Box.createVerticalStrut(14));

        return panel;
    }

    private DefaultTableModel model(String... columns) {

        return new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable table(DefaultTableModel model) {

        JTable table = new JTable(model);

        table.setRowHeight(29);

        table.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );

        table.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        table.getTableHeader().setBackground(PALE);
        table.getTableHeader().setForeground(NAVY);

        table.setSelectionBackground(
            new Color(218, 232, 250)
        );

        table.setGridColor(
            new Color(232, 237, 244)
        );

        return table;
    }

    private void styleTextArea(JTextArea area) {

        area.setEditable(false);

        area.setFont(
            new Font("Monospaced", Font.PLAIN, 12)
        );

        area.setForeground(TEXT);
        area.setBackground(Color.WHITE);

        area.setBorder(
            new EmptyBorder(15, 15, 15, 15)
        );
    }

    private JButton primaryButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);

        button.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        button.setFocusPainted(false);

        button.setBorder(
            new EmptyBorder(10, 16, 10, 16)
        );

        return button;
    }

    private JButton softButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(PALE);
        button.setForeground(NAVY);

        button.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        button.setFocusPainted(false);

        button.setBorder(
            new EmptyBorder(10, 16, 10, 16)
        );

        return button;
    }

    private JButton menuButton(String text) {

        JButton button = new JButton(text);

        button.setHorizontalAlignment(
            SwingConstants.LEFT
        );

        button.setMaximumSize(
            new Dimension(190, 42)
        );

        button.setBackground(
            new Color(239, 244, 251)
        );

        button.setForeground(TEXT);

        button.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        button.setFocusPainted(false);

        button.setBorder(
            new EmptyBorder(11, 10, 11, 8)
        );

        return button;
    }

    private JComboBox<String> productCombo() {

        java.util.List<String> ids = new ArrayList<>();

        for (Product product : manager.getAllProducts()) {
            ids.add(product.getProductID());
        }

        return new JComboBox<>(
            ids.toArray(new String[0])
        );
    }

    private void addMedicineDialog() {

        JTextField id = new JTextField(
            "MED-" + (manager.getAllProducts().size() + 1)
        );

        JTextField name = new JTextField();
        JTextField category = new JTextField("General");
        JTextField price = new JTextField();
        JTextField qty = new JTextField();

        JTextField mfg = new JTextField(
            LocalDate.now().toString()
        );

        JTextField expiry = new JTextField(
            LocalDate.now().plusYears(1).toString()
        );

        JPanel panel = formPanel();

        addField(panel, "Medicine ID (unique)", id);
        addField(panel, "Medicine name", name);
        addField(panel, "Category", category);
        addField(panel, "Unit price (₱)", price);
        addField(panel, "Starting quantity", qty);

        addField(
            panel,
            "Manufacture date (YYYY-MM-DD)",
            mfg
        );

        addField(
            panel,
            "Expiration date (YYYY-MM-DD)",
            expiry
        );

        if (JOptionPane.showConfirmDialog(
            this,
            panel,
            "Add Medicine and First Batch",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        ) == JOptionPane.OK_OPTION) {

            try {

                int quantity = Integer.parseInt(
                    qty.getText().trim()
                );

                double unitPrice = Double.parseDouble(
                    price.getText().trim()
                );

                LocalDate manufactureDate =
                    LocalDate.parse(mfg.getText().trim());

                LocalDate expirationDate =
                    LocalDate.parse(expiry.getText().trim());

                if (!expirationDate.isAfter(manufactureDate)) {
                    throw new IllegalArgumentException(
                        "Expiration date must be after manufacture date."
                    );
                }

                Product product = new Product(
                    id.getText().trim(),
                    name.getText().trim(),
                    category.getText().trim(),
                    unitPrice,
                    quantity,
                    expirationDate
                );

                InventoryBatch batch = new InventoryBatch(
                    "BCH-" +
                    UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase(),
                    product.getProductID(),
                    quantity,
                    manufactureDate,
                    expirationDate
                );

                manager.addProductWithBatch(product, batch);

                refreshAllViews();

                JOptionPane.showMessageDialog(
                    this,
                    "Medicine and first batch saved successfully."
                );

            } catch (Exception ex) {

                error(
                    "Please check your entries. " +
                    ex.getMessage()
                );
            }
        }
    }

    private void receiveStockDialog() {

        if (manager.getAllProducts().isEmpty()) {
            error("Add a medicine before receiving stock.");
            return;
        }

        JComboBox<String> product = productCombo();

        JTextField qty = new JTextField();

        JTextField mfg = new JTextField(
            LocalDate.now().toString()
        );

        JTextField expiry = new JTextField(
            LocalDate.now().plusYears(1).toString()
        );

        JPanel panel = formPanel();

        addField(panel, "Medicine", product);
        addField(panel, "Quantity received", qty);

        addField(
            panel,
            "Manufacture date (YYYY-MM-DD)",
            mfg
        );

        addField(
            panel,
            "Expiration date (YYYY-MM-DD)",
            expiry
        );

        if (JOptionPane.showConfirmDialog(
            this,
            panel,
            "Receive Additional Stock",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        ) == JOptionPane.OK_OPTION) {

            try {

                manager.receiveStock(
                    (String) product.getSelectedItem(),
                    Integer.parseInt(qty.getText().trim()),
                    LocalDate.parse(mfg.getText().trim()),
                    LocalDate.parse(expiry.getText().trim())
                );

                refreshAllViews();

                JOptionPane.showMessageDialog(
                    this,
                    "New batch received and saved."
                );

            } catch (Exception ex) {
                error(ex.getMessage());
            }
        }
    }

    private void removeSelectedMedicine() {

        int row = inventoryTable.getSelectedRow();

        if (row < 0) {
            error(
                "Select a medicine from the inventory table first."
            );
            return;
        }

        int modelRow = inventoryTable.convertRowIndexToModel(row);

        String id = String.valueOf(
            inventoryModel.getValueAt(modelRow, 0)
        );

        String name = String.valueOf(
            inventoryModel.getValueAt(modelRow, 1)
        );

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Permanently remove " + name +
            " and all its batch records?\n" +
            "Existing sales and audit history will remain saved.",
            "Confirm Medicine Removal",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {

            try {

                manager.removeProduct(id);
                refreshAllViews();

            } catch (Exception ex) {
                error(ex.getMessage());
            }
        }
    }

    private void refreshAllViews() {

        if (currentUser == null) return;

        userBadge.setText(
            currentUser.getName() +
            "  |  " +
            currentUser.getRole() +
            "  |  " +
            currentUser.getUserID() +
            "   "
        );

        if (dashboardGreeting != null) {
            dashboardGreeting.setText(
                "Welcome, " + currentUser.getName() + "!"
            );
        }

        int total = manager.getAllProducts().size();

        if (medicineCount != null) {
            medicineCount.setText(String.valueOf(total));
        }

        if (salesCount != null) {
            salesCount.setText(
                String.valueOf(
                    currentUser instanceof Pharmacist
                        ? manager.getAllSales().size()
                        : manager.getAllAuditRecords().size()
                )
            );
        }

        if (alertCount != null) {
            alertCount.setText(
                String.valueOf(
                    manager.checkExpirationAndLowStockAlerts().size()
                )
            );
        }

        if (auditCount != null) {
            auditCount.setText(currentUser.getUserID());
        }

        if (inventoryModel != null) {

            inventoryModel.setRowCount(0);

            for (Product product : manager.getAllProducts()) {

                String status = product.isLowStock()
                    ? "LOW STOCK"
                    : "OK";

                boolean expired = false;
                boolean soon = false;

                for (InventoryBatch batch :
                     manager.getBatchesForProduct(
                         product.getProductID()
                     )) {

                    if (batch.getQuantity() > 0) {

                        if (batch.isExpired()) {
                            expired = true;

                        } else if (batch.getRemainingDays() <= 30) {
                            soon = true;
                        }
                    }
                }

                if (expired) {
                    status = "EXPIRED BATCH";
                } else if (soon) {
                    status = "EXPIRING SOON";
                }

                inventoryModel.addRow(new Object[]{
                    product.getProductID(),
                    product.getName(),
                    product.getCategory(),
                    String.format("₱%.2f", product.getUnitPrice()),
                    product.getStockQuantity(),
                    product.getExpirationDate(),
                    status
                });
            }
        }

        if (batchModel != null) {

            batchModel.setRowCount(0);

            for (InventoryBatch batch : manager.getAllBatches()) {

                batchModel.addRow(new Object[]{
                    batch.getBatchID(),
                    batch.getProductID(),
                    batch.getQuantity(),
                    batch.getManufactureDate(),
                    batch.getExpiryDate(),
                    batch.getRemainingDays()
                });
            }
        }

        if (salesModel != null) {

            salesModel.setRowCount(0);

            for (SaleRecord sale : manager.getAllSales()) {

                salesModel.addRow(new Object[]{
                    sale.getTransactionID(),
                    sale.getProductID(),
                    sale.getQuantitySold(),
                    String.format("₱%.2f", sale.getTotalPrice()),
                    sale.getPharmacistId(),
                    sale.getSaleDate()
                });
            }
        }

        if (auditModel != null) {

            auditModel.setRowCount(0);

            for (AuditRecord audit : manager.getAllAuditRecords()) {

                auditModel.addRow(new Object[]{
                    audit.getAuditID(),
                    audit.getDate(),
                    audit.getAuditorID(),
                    String.join("; ", audit.getDiscrepancyList()),
                    audit.getStatus()
                });
            }
        }

        if (alertsArea != null) {

            java.util.List<String> alerts =
                manager.checkExpirationAndLowStockAlerts();

            alertsArea.setText(
                alerts.isEmpty()
                    ? "No active inventory alerts."
                    : String.join("\n\n", alerts)
            );
        }

        if (reportArea != null) {
            reportArea.setText(
                manager.generateAuditReportText()
            );
        }
    }

    private void logout() {

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Log out of your account? Your saved records will remain on this computer.",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            currentUser = null;

            root.remove(root.getComponentCount() - 1);

            rootLayout.show(root, "WELCOME");
        }
    }

    private void exitApplication() {

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Close PharmaCare? All changes are saved automatically.",
            "Exit",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            try {

                manager.saveData();

            } catch (Exception ex) {

                error(ex.getMessage());
                return;
            }

            dispose();
            System.exit(0);
        }
    }

    private void error(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Please check",
            JOptionPane.WARNING_MESSAGE
        );
    }

    public static void main(String[] args) {

        try {

            UIManager.setLookAndFeel(
                UIManager.getSystemLookAndFeelClassName()
            );

        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() ->
            new SupplyAuditorGUI().setVisible(true)
        );
    }
}
