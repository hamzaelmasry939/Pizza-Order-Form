import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;

public class PizzaGUIFrame extends JFrame {

    // --- Crust ---
    private JRadioButton thinBtn, regularBtn, deepDishBtn;
    private ButtonGroup crustGroup;

    // --- Size ---
    private JComboBox<String> sizeCombo;

    // --- Toppings ---
    private JCheckBox pepperoniBox, mushroomsBox, onionsBox,
            sausageBox, baconBox, jalapenosBox,
            pineappleBox;

    // --- Receipt ---
    private JTextArea receiptArea;

    // --- Size prices ---
    private static final String[] SIZES  = {"Small", "Medium", "Large", "Super"};
    private static final double[] PRICES = {8.00, 12.00, 16.00, 20.00};
    private static final double   TAX    = 0.07;
    private static final double   TOPPING_COST = 1.00;

    public PizzaGUIFrame() {
        setTitle("Pizza Order");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // ── Root layout: top area + receipt + buttons ──────────────
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top area: crust + size on the left, toppings on the right
        JPanel topPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        topPanel.add(buildLeftColumn());
        topPanel.add(buildToppingsPanel());

        add(topPanel,          BorderLayout.NORTH);
        add(buildReceiptPanel(), BorderLayout.CENTER);
        add(buildButtonPanel(),  BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ── Left column: crust on top, size below ──────────────────────
    private JPanel buildLeftColumn() {
        JPanel col = new JPanel(new GridLayout(2, 1, 0, 10));
        col.add(buildCrustPanel());
        col.add(buildSizePanel());
        return col;
    }

    // ── Crust panel ────────────────────────────────────────────────
    private JPanel buildCrustPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 1));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Crust",
                TitledBorder.LEFT, TitledBorder.TOP));

        thinBtn     = new JRadioButton("Thin");
        regularBtn  = new JRadioButton("Regular");
        deepDishBtn = new JRadioButton("Deep-dish");
        regularBtn.setSelected(true);

        crustGroup = new ButtonGroup();
        crustGroup.add(thinBtn);
        crustGroup.add(regularBtn);
        crustGroup.add(deepDishBtn);

        panel.add(thinBtn);
        panel.add(regularBtn);
        panel.add(deepDishBtn);
        return panel;
    }

    // ── Size panel ─────────────────────────────────────────────────
    private JPanel buildSizePanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Size",
                TitledBorder.LEFT, TitledBorder.TOP));

        sizeCombo = new JComboBox<>(SIZES);
        panel.add(sizeCombo);
        return panel;
    }

    // ── Toppings panel ─────────────────────────────────────────────
    private JPanel buildToppingsPanel() {
        JPanel panel = new JPanel(new GridLayout(7, 1));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Toppings ($1.00 each)",
                TitledBorder.LEFT, TitledBorder.TOP));

        pepperoniBox = new JCheckBox("Pepperoni");
        mushroomsBox = new JCheckBox("Mushrooms");
        onionsBox    = new JCheckBox("Onions");
        sausageBox   = new JCheckBox("Sausage");
        baconBox     = new JCheckBox("Bacon");
        jalapenosBox = new JCheckBox("Jalapeños");
        pineappleBox = new JCheckBox("Pineapple (you monster)");

        panel.add(pepperoniBox);
        panel.add(mushroomsBox);
        panel.add(onionsBox);
        panel.add(sausageBox);
        panel.add(baconBox);
        panel.add(jalapenosBox);
        panel.add(pineappleBox);
        return panel;
    }

    // ── Receipt panel ──────────────────────────────────────────────
    private JPanel buildReceiptPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Order Receipt",
                TitledBorder.LEFT, TitledBorder.TOP));

        receiptArea = new JTextArea(14, 40);
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        panel.add(new JScrollPane(receiptArea), BorderLayout.CENTER);
        return panel;
    }

    // ── Button panel ───────────────────────────────────────────────
    private JPanel buildButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));

        JButton orderBtn = new JButton("Order");
        JButton clearBtn = new JButton("Clear");
        JButton quitBtn  = new JButton("Quit");

        orderBtn.addActionListener(e -> buildOrder());
        clearBtn.addActionListener(e -> clearForm());
        quitBtn.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to quit?",
                    "Quit",
                    JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION)
                System.exit(0);
        });

        panel.add(orderBtn);
        panel.add(clearBtn);
        panel.add(quitBtn);
        return panel;
    }

    // ── Order logic ────────────────────────────────────────────────
    private void buildOrder() {
        // Validate crust
        String crust = "";
        if      (thinBtn.isSelected())     crust = "Thin";
        else if (regularBtn.isSelected())  crust = "Regular";
        else if (deepDishBtn.isSelected()) crust = "Deep-dish";

        if (crust.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please select a crust type.",
                    "Missing Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validate at least one topping
        JCheckBox[] boxes = {pepperoniBox, mushroomsBox, onionsBox,
                sausageBox, baconBox, jalapenosBox, pineappleBox};
        boolean anyTopping = false;
        for (JCheckBox cb : boxes) if (cb.isSelected()) { anyTopping = true; break; }

        if (!anyTopping) {
            JOptionPane.showMessageDialog(this,
                    "Please select at least one topping.",
                    "Missing Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Size + base price
        int sizeIdx    = sizeCombo.getSelectedIndex();
        String size    = SIZES[sizeIdx];
        double subTotal = PRICES[sizeIdx];

        // Build receipt
        StringBuilder sb = new StringBuilder();
        String divider = "=========================================\n";
        String line    = "-----------------------------------------\n";

        sb.append(divider);
        sb.append(String.format("%-28s %s%n", "Type of Crust:", crust));
        sb.append(String.format("%-28s %s   $%5.2f%n", "Size:", size, PRICES[sizeIdx]));
        sb.append(line);
        sb.append(String.format("%-28s%n", "Toppings:"));

        for (JCheckBox cb : boxes) {
            if (cb.isSelected()) {
                sb.append(String.format("  %-26s $%5.2f%n", cb.getText(), TOPPING_COST));
                subTotal += TOPPING_COST;
            }
        }

        double tax   = subTotal * TAX;
        double total = subTotal + tax;

        sb.append(line);
        sb.append(String.format("%-28s $%5.2f%n", "Sub-total:", subTotal));
        sb.append(String.format("%-28s $%5.2f%n", "Tax (7%):", tax));
        sb.append(line);
        sb.append(String.format("%-28s $%5.2f%n", "Total:", total));
        sb.append(divider);

        receiptArea.setText(sb.toString());
    }

    // ── Clear form ─────────────────────────────────────────────────
    private void clearForm() {
        regularBtn.setSelected(true);
        sizeCombo.setSelectedIndex(0);

        JCheckBox[] boxes = {pepperoniBox, mushroomsBox, onionsBox,
                sausageBox, baconBox, jalapenosBox, pineappleBox};
        for (JCheckBox cb : boxes) cb.setSelected(false);

        receiptArea.setText("");
    }
}