import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class EventHandling {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(EventHandling::createUI);
    }

    static void createUI() {
        // ---------- Frame ----------
        JFrame f = new JFrame("Event Handling — College Program");
        f.setSize(600, 360);
        f.setLocationRelativeTo(null);
        f.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        // ---------- Panel with GridBagLayout ----------
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        // ---------- Components ----------
        JLabel lblTitle = new JLabel("Event Handling");
        lblTitle.setFont(lblTitle.getFont().deriveFont(Font.BOLD, 18f));
        JLabel lblStatus = new JLabel("Status: Ready");
        JTextField txtInput = new JTextField();
        JButton btnAction = new JButton("Submit");
        JCheckBox chkBold = new JCheckBox("Bold Label");
        JRadioButton rbRed = new JRadioButton("Red"), rbBlue = new JRadioButton("Blue");
        ButtonGroup bg = new ButtonGroup();
        bg.add(rbRed);
        bg.add(rbBlue);
        JComboBox<String> combo = new JComboBox<>(new String[] { "Select", "Java", "Python", "C++" });
        JTextArea area = new JTextArea(6, 30);
        area.setEditable(false);
        JScrollPane sp = new JScrollPane(area);

        // ---------- Layout ----------
        int y = 0;
        c.gridx = 0;
        c.gridy = y++;
        c.gridwidth = 3;
        p.add(lblTitle, c);
        c.gridwidth = 1;
        c.gridy = y;
        p.add(new JLabel("Input:"), c);
        c.gridx = 1;
        p.add(txtInput, c);
        c.gridx = 2;
        p.add(btnAction, c);
        y++;
        c.gridx = 0;
        c.gridy = y;
        p.add(chkBold, c);
        c.gridx = 1;
        JPanel rPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        rPanel.add(rbRed);
        rPanel.add(rbBlue);
        p.add(rPanel, c);
        c.gridx = 2;
        p.add(combo, c);
        y++;
        c.gridx = 0;
        c.gridy = y++;
        c.gridwidth = 3;
        p.add(lblStatus, c);
        c.gridy = y++;
        c.fill = GridBagConstraints.BOTH;
        p.add(sp, c);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridwidth = 1;

        // ---------- ActionEvent ----------
        ActionListener act = e -> {
            String src = e.getSource() == btnAction ? "Button" : "TextField";
            String text = txtInput.getText().trim();
            lblStatus.setText("Status: " + src + " => " + (text.isEmpty() ? "<empty>" : text));
            area.append(src + " fired. Text: " + text + "\n");
        };
        btnAction.addActionListener(act);
        txtInput.addActionListener(act);

        // ---------- ItemEvent ----------
        chkBold.addItemListener(e -> lblTitle.setFont(lblTitle.getFont().deriveFont(
                e.getStateChange() == ItemEvent.SELECTED ? Font.BOLD : Font.PLAIN, 18f)));
        rbRed.addItemListener(e -> {
            if (rbRed.isSelected()) {
                lblStatus.setForeground(Color.RED);
                area.append("Color RED\n");
            }
        });
        rbBlue.addItemListener(e -> {
            if (rbBlue.isSelected()) {
                lblStatus.setForeground(Color.BLUE);
                area.append("Color BLUE\n");
            }
        });
        combo.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED && combo.getSelectedIndex() > 0) {
                area.append("Combo selected: " + combo.getSelectedItem() + "\n");
                lblStatus.setText("Status: Selected " + combo.getSelectedItem());
            }
        });

        // ---------- KeyEvent ----------
        txtInput.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                lblStatus.setText("KeyTyped: " + e.getKeyChar());
            }

            public void keyPressed(KeyEvent e) {
                if (e.isControlDown() && e.getKeyCode() == KeyEvent.VK_L) {
                    area.setText("");
                    lblStatus.setText("Log cleared (Ctrl+L)");
                }
            }
        });

        // ---------- MouseEvent + MouseMotionEvent ----------
        p.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                lblStatus.setText("Mouse clicked (" + e.getX() + "," + e.getY() + ")");
                area.append("Mouse clicked at " + e.getX() + "," + e.getY() + "\n");
            }

            public void mouseEntered(MouseEvent e) {
                lblStatus.setText("Mouse entered panel");
            }

            public void mouseExited(MouseEvent e) {
                lblStatus.setText("Mouse exited panel");
            }
        });
        p.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) {
                lblTitle.setText("Mouse at " + e.getX() + "," + e.getY());
            }

            public void mouseDragged(MouseEvent e) {
                lblStatus.setText("Dragging...");
            }
        });

        // ---------- WindowEvent ----------
        f.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                if (JOptionPane.showConfirmDialog(f, "Exit?", "Confirm", JOptionPane.YES_NO_OPTION) == 0)
                    f.dispose();
            }

            public void windowOpened(WindowEvent e) {
                lblStatus.setText("Window opened");
            }

            public void windowIconified(WindowEvent e) {
                lblStatus.setText("Window minimized");
            }

            public void windowDeiconified(WindowEvent e) {
                lblStatus.setText("Window restored");
            }
        });

        txtInput.requestFocusInWindow();
        f.setContentPane(p);
        f.setVisible(true);
    }
}
