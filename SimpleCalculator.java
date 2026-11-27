import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Simple Calculator
 * ---------------------------------------------------------------
 * A Java Swing GUI mini project that demonstrates:
 *   1. Event Sources   : buttons, check box, frame, text area
 *   2. Event Listeners : ActionListener, ItemListener, KeyListener, MouseListener, WindowListener
 *   3. Event Handling  : the code that runs when the user clicks / types / hovers
 *   4. Event Manager   : the inner class "EventManager" which registers and handles ALL events
 *                        in one central place.
 *
 * Features: + - x / , % , sqrt , square , 1/x , sign change , backspace , C / CE,
 *           calculation history, keyboard support, dark mode, divide-by-zero handling.
 *
 * Compile : javac SimpleCalculator.java
 * Run     : java SimpleCalculator
 */
public class SimpleCalculator extends JFrame {

    // Each key = { label shown on button, action command, type }
    // Types: N = number, O = operator, F = function, E = equals
    private static final String[][] KEYS = {
            {"\u221A", "sqrt", "F"}, {"x\u00B2", "sq", "F"}, {"1/x", "inv", "F"}, {"CE", "CE", "F"},
            {"C", "C", "F"}, {"\u2190", "back", "F"}, {"%", "pct", "F"}, {"\u00F7", "/", "O"},
            {"7", "7", "N"}, {"8", "8", "N"}, {"9", "9", "N"}, {"\u00D7", "*", "O"},
            {"4", "4", "N"}, {"5", "5", "N"}, {"6", "6", "N"}, {"\u2212", "-", "O"},
            {"1", "1", "N"}, {"2", "2", "N"}, {"3", "3", "N"}, {"+", "+", "O"},
            {"\u00B1", "neg", "N"}, {"0", "0", "N"}, {".", ".", "N"}, {"=", "=", "E"}
    };

    // ------------------------- GUI Components -------------------------
    private JTextField display;
    private JLabel lblExpr;
    private JTextArea history;
    private JScrollPane historyScroll;
    private JButton btnClearHistory, btnExit;
    private JCheckBox chkDark;
    private JPanel leftPanel, keypad, displayPanel, historyPanel, bottomPanel;
    private final List<JButton> keyButtons = new ArrayList<>();

    // ------------------------- Calculator State -------------------------
    private String current = "0";     // number currently shown on the display
    private double operand1 = 0;      // first operand
    private String operator = null;   // pending operator (+ - * /)
    private boolean newInput = true;  // true -> next digit starts a new number
    private boolean error = false;    // true when display shows an error message

    // The Event Manager object (handles every event of this application)
    private EventManager eventManager;

    // ------------------------- Constructor -------------------------
    public SimpleCalculator() {
        setTitle("Simple Calculator");
        setSize(640, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE); // closing is handled by the WindowListener
        setLayout(new BorderLayout(8, 8));
        setFocusable(true); // the frame receives keyboard events

        initComponents();

        eventManager = new EventManager();
        eventManager.registerListeners();

        applyTheme(false);
    }

    // ------------------------- Build the UI -------------------------
    private void initComponents() {
        // ---- Display area ----
        lblExpr = new JLabel(" ", JLabel.RIGHT);
        lblExpr.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));

        display = new JTextField("0");
        display.setEditable(false);
        display.setFocusable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 30));
        display.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        displayPanel = new JPanel(new BorderLayout(0, 2));
        displayPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));
        displayPanel.add(lblExpr, BorderLayout.NORTH);
        displayPanel.add(display, BorderLayout.CENTER);

        // ---- Keypad ----
        keypad = new JPanel(new GridLayout(6, 4, 6, 6));
        keypad.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
        for (String[] k : KEYS) {
            JButton b = new JButton(k[0]);
            b.setActionCommand(k[1]);
            b.putClientProperty("type", k[2]);
            b.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
            b.setFocusable(false);
            b.setOpaque(true);
            b.setBorderPainted(false);
            keyButtons.add(b);
            keypad.add(b);
        }

        leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(displayPanel, BorderLayout.NORTH);
        leftPanel.add(keypad, BorderLayout.CENTER);
        add(leftPanel, BorderLayout.CENTER);

        // ---- History panel (right) ----
        history = new JTextArea();
        history.setEditable(false);
        history.setFocusable(false);
        history.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        historyScroll = new JScrollPane(history);
        historyScroll.setPreferredSize(new Dimension(220, 100));

        btnClearHistory = new JButton("Clear History");
        btnClearHistory.setFocusable(false);

        historyPanel = new JPanel(new BorderLayout(4, 4));
        historyPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), "History",
                TitledBorder.LEFT, TitledBorder.TOP, new Font(Font.SANS_SERIF, Font.BOLD, 13)));
        historyPanel.add(historyScroll, BorderLayout.CENTER);
        historyPanel.add(btnClearHistory, BorderLayout.SOUTH);
        add(historyPanel, BorderLayout.EAST);

        // ---- Bottom bar ----
        chkDark = new JCheckBox("Dark Mode");
        chkDark.setFocusable(false);
        btnExit = new JButton("Exit");
        btnExit.setFocusable(false);

        bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 5));
        bottomPanel.add(chkDark);
        bottomPanel.add(btnExit);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    // =====================================================================
    //                         EVENT MANAGER
    //  One central class that registers listeners and handles the events.
    //  - ActionListener : calculator buttons, Clear History, Exit
    //  - ItemListener   : Dark Mode check box
    //  - KeyListener    : type numbers / operators from the keyboard
    //  - MouseListener  : hover effect on calculator buttons
    //  - WindowListener : confirm before closing the window
    // =====================================================================
    private class EventManager implements ActionListener, ItemListener {

        // ---- Step 1: Register (attach) listeners to the event sources ----
        void registerListeners() {
            MouseAdapter hover = new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    JButton b = (JButton) e.getSource();
                    Color base = (Color) b.getClientProperty("base");
                    if (base != null) b.setBackground(hoverColor(base));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    JButton b = (JButton) e.getSource();
                    Color base = (Color) b.getClientProperty("base");
                    if (base != null) b.setBackground(base);
                }
            };

            for (JButton b : keyButtons) {
                b.addActionListener(this);   // Action event
                b.addMouseListener(hover);   // Mouse event
            }
            btnClearHistory.addActionListener(this);
            btnExit.addActionListener(this);
            chkDark.addItemListener(this);   // Item event

            // Key event: keyboard support
            addKeyListener(new KeyAdapter() {
                @Override
                public void keyTyped(KeyEvent e) {
                    char c = e.getKeyChar();
                    if (c >= '0' && c <= '9') process(String.valueOf(c));
                    else if (c == '+' || c == '-' || c == '*' || c == '/') process(String.valueOf(c));
                    else if (c == '.') process(".");
                    else if (c == '=' || c == '\n') process("=");
                    else if (c == '%') process("pct");
                    else if (c == '\b') process("back");
                    else if (c == 27 || c == 'c' || c == 'C') process("C");
                }
            });

            // Window event: confirm before closing
            addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    confirmExit();
                }
            });
        }

        // ---- Step 2: Handle ActionEvents ----
        @Override
        public void actionPerformed(ActionEvent e) {
            Object source = e.getSource();

            if (source == btnExit) {
                confirmExit();
            } else if (source == btnClearHistory) {
                history.setText("");
            } else {
                process(e.getActionCommand()); // a calculator button was clicked
            }
        }

        // ---- Step 3: Handle ItemEvents ----
        @Override
        public void itemStateChanged(ItemEvent e) {
            if (e.getSource() == chkDark) {
                applyTheme(e.getStateChange() == ItemEvent.SELECTED);
            }
        }
    }

    // ------------------------- Calculator Logic -------------------------

    /** Central method: every button click or key press ends up here. */
    private void process(String cmd) {
        if (error) resetAll(); // any input after an error starts fresh

        try {
            switch (cmd) {
                case "0": case "1": case "2": case "3": case "4":
                case "5": case "6": case "7": case "8": case "9":
                    inputDigit(cmd);
                    break;
                case ".":
                    inputDot();
                    break;
                case "+": case "-": case "*": case "/":
                    inputOperator(cmd);
                    break;
                case "=":
                    calculateResult();
                    break;
                case "C":
                    resetAll();
                    break;
                case "CE":
                    current = "0";
                    newInput = true;
                    break;
                case "back":
                    backspace();
                    break;
                case "neg":
                    negate();
                    break;
                case "pct":
                    percent();
                    break;
                case "sqrt": case "sq": case "inv":
                    unary(cmd);
                    break;
                default:
                    break;
            }
        } catch (ArithmeticException ex) {
            showError(ex.getMessage());
            return;
        }
        display.setText(current);
    }

    private void inputDigit(String d) {
        if (newInput) {
            current = d;
            newInput = false;
        } else if (current.equals("0")) {
            current = d;
        } else if (current.length() < 15) {
            current += d;
        }
    }

    private void inputDot() {
        if (newInput) {
            current = "0.";
            newInput = false;
        } else if (!current.contains(".")) {
            current += ".";
        }
    }

    private void inputOperator(String op) {
        if (operator != null && !newInput) {
            // chained calculation: 5 + 3 + ...  -> compute 5 + 3 first
            double result = calc(operand1, parse(current), operator);
            operand1 = result;
            current = format(result);
        } else if (operator == null) {
            operand1 = parse(current);
        }
        operator = op;
        newInput = true;
        lblExpr.setText(format(operand1) + " " + symbol(op));
    }

    private void calculateResult() {
        if (operator == null) return;

        double b = parse(current);
        double result = calc(operand1, b, operator);
        String expr = format(operand1) + " " + symbol(operator) + " " + format(b);

        current = format(result);
        lblExpr.setText(expr + " =");
        addHistory(expr + " = " + current);

        operator = null;
        newInput = true;
    }

    private void unary(String cmd) {
        double v = parse(current);
        double r;
        String label;

        if (cmd.equals("sqrt")) {
            if (v < 0) throw new ArithmeticException("Invalid input");
            r = Math.sqrt(v);
            label = "\u221A(" + format(v) + ")";
        } else if (cmd.equals("sq")) {
            r = v * v;
            label = format(v) + "\u00B2";
        } else { // inv
            if (v == 0) throw new ArithmeticException("Divide by zero");
            r = 1 / v;
            label = "1/(" + format(v) + ")";
        }

        current = format(r);
        newInput = true;
        addHistory(label + " = " + current);
        if (operator == null) lblExpr.setText(label + " =");
    }

    private void percent() {
        double v = parse(current);
        // with a pending operator: 200 + 10%  ->  10% of 200
        double r = (operator != null) ? operand1 * v / 100 : v / 100;
        current = format(r);
        newInput = true;
    }

    private void negate() {
        if (current.equals("0")) return;
        current = current.startsWith("-") ? current.substring(1) : "-" + current;
    }

    private void backspace() {
        if (newInput) return; // do not edit a result
        if (current.length() > 1 && !(current.length() == 2 && current.startsWith("-"))) {
            current = current.substring(0, current.length() - 1);
        } else {
            current = "0";
        }
    }

    private double calc(double a, double b, String op) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/":
                if (b == 0) throw new ArithmeticException("Divide by zero");
                return a / b;
            default:  return b;
        }
    }

    private void resetAll() {
        current = "0";
        operand1 = 0;
        operator = null;
        newInput = true;
        error = false;
        lblExpr.setText(" ");
        display.setText("0");
    }

    private void showError(String msg) {
        error = true;
        current = "0";
        operator = null;
        newInput = true;
        lblExpr.setText(" ");
        display.setText(msg);
    }

    // ------------------------- Helper Methods -------------------------

    private double parse(String s) {
        return Double.parseDouble(s);
    }

    /** Converts a double to a clean string (no trailing zeros, no 0.30000000000000004). */
    private String format(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v)) throw new ArithmeticException("Invalid input");
        String s = BigDecimal.valueOf(v).setScale(10, RoundingMode.HALF_UP)
                .stripTrailingZeros().toPlainString();
        if (s.length() > 16) s = String.format("%.8E", v);
        return s;
    }

    private String symbol(String op) {
        switch (op) {
            case "*": return "\u00D7";
            case "/": return "\u00F7";
            case "-": return "\u2212";
            default:  return op;
        }
    }

    private void addHistory(String line) {
        history.append(line + "\n");
        history.setCaretPosition(history.getDocument().getLength());
    }

    private void confirmExit() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to exit?", "Exit", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    // ------------------------- Theme (Light / Dark) -------------------------

    private void applyTheme(boolean dark) {
        Color bg      = dark ? new Color(32, 33, 36)    : new Color(238, 238, 238);
        Color dispBg  = dark ? new Color(20, 20, 20)    : Color.WHITE;
        Color text    = dark ? Color.WHITE              : Color.BLACK;
        Color numBg   = dark ? new Color(70, 73, 77)    : new Color(250, 250, 250);
        Color funcBg  = dark ? new Color(100, 100, 100) : new Color(215, 215, 215);
        Color opBg    = new Color(255, 152, 0);
        Color eqBg    = new Color(0, 150, 136);

        getContentPane().setBackground(bg);
        for (JPanel p : new JPanel[]{leftPanel, keypad, displayPanel, historyPanel, bottomPanel}) {
            p.setBackground(bg);
        }
        display.setBackground(dispBg);
        display.setForeground(text);
        lblExpr.setForeground(dark ? Color.LIGHT_GRAY : Color.DARK_GRAY);
        history.setBackground(dispBg);
        history.setForeground(text);
        chkDark.setBackground(bg);
        chkDark.setForeground(text);
        ((TitledBorder) historyPanel.getBorder()).setTitleColor(text);
        historyPanel.repaint();

        for (JButton b : keyButtons) {
            String type = (String) b.getClientProperty("type");
            Color base;
            Color fg = text;
            if (type.equals("O"))      { base = opBg;  fg = Color.WHITE; }
            else if (type.equals("E")) { base = eqBg;  fg = Color.WHITE; }
            else if (type.equals("F")) { base = funcBg; }
            else                       { base = numBg; }
            b.putClientProperty("base", base);
            b.setBackground(base);
            b.setForeground(fg);
        }
    }

    private Color hoverColor(Color c) {
        int brightness = (c.getRed() + c.getGreen() + c.getBlue()) / 3;
        return brightness > 200 ? c.darker() : c.brighter();
    }

    // ------------------------- main -------------------------
    public static void main(String[] args) {
        // Metal look & feel so that button colors are shown on every OS
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) { }

        SwingUtilities.invokeLater(() -> {
            SimpleCalculator calc = new SimpleCalculator();
            calc.setVisible(true);
            calc.requestFocusInWindow();
        });
    }
}