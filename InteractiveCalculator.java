
package interactivecalculator;
  
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class InteractiveCalculator extends JFrame implements ActionListener {
    // violet clair
    private static final Color BG_COLOR = new Color(243, 236, 255);
    private static final Color PANEL_COLOR = new Color(231, 218, 252);
    private static final Color NUM_BTN_COLOR = new Color(255, 255, 255);
    private static final Color OP_BTN_COLOR = new Color(157, 114, 240);
    private static final Color ACTION_BTN_COLOR = new Color(214, 195, 248);
    private static final Color TEXT_COLOR = new Color(56, 36, 92);
    private static final Color OP_TEXT_COLOR = Color.WHITE;
    private static final Color MUTED_TEXT = new Color(118, 92, 160);

    private final JLabel expressionLabel;
    private final JTextField displayField;
    private final DefaultListModel<String> historyModel;
    private final JDialog historyDialog;
    private String expression = "";
    private boolean startNewNumber = true;

    public InteractiveCalculator() {
        super("Interactive Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(340, 500);
        setMinimumSize(new Dimension(320, 470));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(6, 6));
        root.setBackground(BG_COLOR);
        root.setBorder(new EmptyBorder(8, 8, 8, 8));
        setContentPane(root);

        historyModel = new DefaultListModel<>();
        loadHistory();
        historyDialog = createHistoryDialog();

        // bouton History + écran d'affichage
        JPanel topSection = new JPanel(new BorderLayout(8, 8));
        topSection.setBackground(BG_COLOR);

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        topBar.setBackground(BG_COLOR);

        AnimatedButton historyBtn = new AnimatedButton("History", ACTION_BTN_COLOR, TEXT_COLOR);
        historyBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        historyBtn.setPreferredSize(new Dimension(95, 32));
        historyBtn.addActionListener(e -> {
            historyDialog.setLocationRelativeTo(this);
            historyDialog.setVisible(!historyDialog.isVisible());
        });
        topBar.add(historyBtn);

        JPanel displayPanel = new JPanel(new BorderLayout(4, 4));
        displayPanel.setBackground(PANEL_COLOR);
        displayPanel.setBorder(new EmptyBorder(12, 14, 12, 14));

        expressionLabel = new JLabel(" ");
        expressionLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        expressionLabel.setForeground(MUTED_TEXT);
        expressionLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        displayField = new JTextField("0");
        displayField.setEditable(false);
        displayField.setBorder(null);
        displayField.setBackground(PANEL_COLOR);
        displayField.setForeground(TEXT_COLOR);
        displayField.setFont(new Font("SansSerif", Font.BOLD, 34));
        displayField.setHorizontalAlignment(SwingConstants.RIGHT);

        displayPanel.add(expressionLabel, BorderLayout.NORTH);
        displayPanel.add(displayField, BorderLayout.CENTER);

        topSection.add(topBar, BorderLayout.NORTH);
        topSection.add(displayPanel, BorderLayout.CENTER);
        root.add(topSection, BorderLayout.NORTH);

        JPanel keypadPanel = new JPanel(new GridLayout(5, 4, 3, 3));
        keypadPanel.setBackground(BG_COLOR);

        String[] keys = {
            "C", "DEL", "%", "\u00F7",
            "7", "8", "9", "\u00D7",
            "4", "5", "6", "-",
            "1", "2", "3", "+",
            "+/-", "0", ".", "="
        };

        for (String key : keys) {
            boolean isOp = "\u00F7\u00D7-+=".contains(key);
            Color baseColor = chooseButtonColor(key);
            Color textColor = isOp ? OP_TEXT_COLOR : TEXT_COLOR;
            AnimatedButton button = new AnimatedButton(key, baseColor, textColor);
            button.addActionListener(this);
            keypadPanel.add(button);
        }

        root.add(keypadPanel, BorderLayout.CENTER);
    }

    private JDialog createHistoryDialog() {
        JDialog dialog = new JDialog(this, "History", false);
        dialog.setSize(280, 340);
        dialog.getContentPane().setBackground(BG_COLOR);

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBackground(BG_COLOR);
        content.setBorder(new EmptyBorder(12, 12, 12, 12));

        JList<String> historyList = new JList<>(historyModel);
        historyList.setBackground(PANEL_COLOR);
        historyList.setForeground(TEXT_COLOR);
        historyList.setFont(new Font("Monospaced", Font.PLAIN, 13));
        historyList.setSelectionBackground(OP_BTN_COLOR);
        historyList.setSelectionForeground(OP_TEXT_COLOR);

        JScrollPane scrollPane = new JScrollPane(historyList);
        scrollPane.setBorder(BorderFactory.createLineBorder(ACTION_BTN_COLOR));
        scrollPane.getViewport().setBackground(PANEL_COLOR);

        AnimatedButton clearHistoryBtn = new AnimatedButton("Clear History", OP_BTN_COLOR, OP_TEXT_COLOR);
        clearHistoryBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        clearHistoryBtn.addActionListener(e -> {
            historyModel.clear();
            saveHistory();
        });
        content.add(scrollPane, BorderLayout.CENTER);
        content.add(clearHistoryBtn, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        return dialog;
    }

    private Color chooseButtonColor(String key) {
        if ("\u00F7\u00D7-+=".contains(key)) {
            return OP_BTN_COLOR;
        }
        if (key.equals("C") || key.equals("DEL") || key.equals("%")) {
            return ACTION_BTN_COLOR;
        }
        return NUM_BTN_COLOR;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        if ("0123456789".contains(cmd)) {
            if (startNewNumber || displayField.getText().equals("0")) {
                displayField.setText(cmd);
                startNewNumber = false;
            } else {
                displayField.setText(displayField.getText() + cmd);
            }
            return;
        }

        switch (cmd) {
            case ".":
                if (startNewNumber) {
                    displayField.setText("0.");
                    startNewNumber = false;
                } else if (!displayField.getText().contains(".")) {
                    displayField.setText(displayField.getText() + ".");
                }
                break;
            case "C":
                expression = "";
                startNewNumber = true;
                expressionLabel.setText(" ");
                displayField.setText("0");
                break;
            case "DEL":
                if (!startNewNumber) {
                    String current = displayField.getText();
                    if (current.length() <= 1 || (current.length() == 2 && current.startsWith("-"))) {
                        displayField.setText("0");
                        startNewNumber = true;
                    } else {
                        displayField.setText(current.substring(0, current.length() - 1));
                    }
                }
                break;
            case "+":
            case "-":
            case "\u00D7":
            case "\u00F7":
                if (startNewNumber && !expression.isEmpty()) {
                    // Remplace le dernier opérateur si l'utilisateur change d'avis
                    expression = expression.substring(0, expression.length() - 2) + cmd + " ";
                } else {
                    expression += formatNumber(parseDisplay()) + " " + cmd + " ";
                }
                expressionLabel.setText(expression.trim());
                startNewNumber = true;
                break;
            case "=":
                if (!expression.isEmpty()) {
                    computeResult();
                }
                break;
            default:
                break;
        }
    } 
    
    private void computeResult() {
        String fullExpr = expression + formatNumber(parseDisplay());
        String[] tokens = fullExpr.trim().split("\\s+");
        if (tokens.length < 3) {
            return;
        }
        try {
            java.util.List<Double> values = new java.util.ArrayList<>();
            java.util.List<String> ops = new java.util.ArrayList<>();
            
            for (int i = 0; i < tokens.length; i++) {
                if (i % 2 == 0) {
                    values.add(Double.parseDouble(tokens[i]));
                } else {
                    ops.add(tokens[i]);
                }
            }
     //  multiplication (×) et division (÷) en priorité
         for (int i = 0; i < ops.size(); ) {
             String op = ops.get(i);
             if (op.equals("\u00D7") || op.equals("\u00F7")) {
                 double a = values.get(i);
                 double b = values.get(i + 1);
                 if (op.equals("\u00F7") && b == 0) {
                     expressionLabel.setText(fullExpr);
                     displayField.setText("Error");
                     expression = "";
                     startNewNumber = true;
                     return;
                 }
                 double res = op.equals("\u00D7") ? a * b : a / b;
                 values.set(i, res);
                 values.remove(i + 1);
                 ops.remove(i);
             } else {
                 i++;
             }
         }

        //  addition (+) et soustraction (-) de gauche à droite
        double result = values.get(0);
        for (int i = 0; i < ops.size(); i++) {
            double b = values.get(i + 1);
            result = ops.get(i).equals("+") ? result + b : result - b;
        }

        String resText = formatNumber(result);
        expressionLabel.setText(fullExpr + " =");
        displayField.setText(resText);
        historyModel.add(0, fullExpr + " = " + resText);
        saveHistory();

        expression = "";
        startNewNumber = true;
        } catch (NumberFormatException ex) {
        displayField.setText("Error");
        expression = "";
        startNewNumber = true;
        }
    }

   private static final java.nio.file.Path HISTORY_FILE =
    java.nio.file.Paths.get(System.getProperty("user.home"), ".calculator_history.txt"); 
   private void loadHistory() {
       System.out.println("LOAD depuis : " + HISTORY_FILE.toAbsolutePath());
      if (!java.nio.file.Files.exists(HISTORY_FILE)) {
         System.out.println("Fichier pas encore cree.");
         return;
      }
     try {
        for (String line : java.nio.file.Files.readAllLines(HISTORY_FILE, java.nio.charset.StandardCharsets.UTF_8)) {
            if (!line.trim().isEmpty()) {
                historyModel.addElement(line);
            }
        }
        System.out.println("Lignes chargees : " + historyModel.size());
     } catch (java.io.IOException ex) {
        ex.printStackTrace();
     }
    }
   
   private void saveHistory() {
      try {
        java.util.List<String> lines = new java.util.ArrayList<>();
        for (int i = 0; i < historyModel.size(); i++) {
            lines.add(historyModel.getElementAt(i));
        }
        java.nio.file.Files.write(HISTORY_FILE, lines, java.nio.charset.StandardCharsets.UTF_8);
        System.out.println("SAVE OK (" + lines.size() + " lignes) -> " + HISTORY_FILE.toAbsolutePath());
       } catch (java.io.IOException ex) {
        ex.printStackTrace();
      }
    }


    private double parseDisplay() {
        try {
            return Double.parseDouble(displayField.getText());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
    private String formatNumber(double value) {
        if (value == (long) value) {
            return String.valueOf((long) value);
        }

        return java.math.BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }
    private static class AnimatedButton extends JButton {
        private final Color baseColor;
        private float flashAlpha = 0f;
        private final Timer animTimer;
        AnimatedButton(String text, Color baseColor, Color textColor) {
            super(text);
            this.baseColor = baseColor;
            setForeground(textColor);
            setFont(new Font("SansSerif", Font.BOLD, 21));
            setMargin(new Insets(0, 0, 0, 0));

            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            animTimer = new Timer(16, e -> {
                flashAlpha -= 0.08f;
                if (flashAlpha <= 0f) {
                    flashAlpha = 0f;
                    ((Timer) e.getSource()).stop();
                }
                repaint();
            });
            addActionListener(e -> {
                flashAlpha = 0.45f;
                animTimer.restart();
            });
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = getModel().isRollover() ? baseColor.darker() : baseColor;
            int inset = getModel().isPressed() ? 2 : 0;
            int w = getWidth() - inset * 2;
            int h = getHeight() - inset * 2;
            if (getText().length() <= 3) {
                int size = Math.max(Math.min(w, h), Math.min(getWidth(), getHeight()));
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;
                g2.setColor(fill);
                g2.fillOval(x, y, size, size);
                if (flashAlpha > 0f) {
                    g2.setColor(new Color(255, 255, 255, Math.min(255, (int) (flashAlpha * 255))));
                    g2.fillOval(x, y, size, size);
                }
            } else {
                g2.setColor(fill);
                g2.fillRoundRect(inset, inset, w, h, h, h);
                if (flashAlpha > 0f) {
                    g2.setColor(new Color(255, 255, 255, Math.min(255, (int) (flashAlpha * 255))));
                    g2.fillRoundRect(inset, inset, w, h, h, h);
                }
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new InteractiveCalculator().setVisible(true));
    }
}