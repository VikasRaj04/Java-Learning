 import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MiniUnitConverter extends JFrame implements ActionListener {
    JLabel lblInput, lblResult;
    JTextField txtInput;
    JComboBox<String> cmbFrom, cmbTo;
    JButton btnConvert;

    MiniUnitConverter() {
        setTitle("Mini Unit Converter");
        setSize(400, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5,5,5,5);

        lblInput = new JLabel("Value:");
        lblInput.setForeground(new Color(25, 25, 112));
        c.gridx=0; c.gridy=0; add(lblInput, c);

        txtInput = new JTextField(10);
        c.gridx=1; add(txtInput, c);

        cmbFrom = new JComboBox<>(new String[]{"Meters","Kilometers","Centimeters"});
        c.gridx=0; c.gridy=1; add(cmbFrom, c);

        cmbTo = new JComboBox<>(new String[]{"Meters","Kilometers","Centimeters"});
        c.gridx=1; add(cmbTo, c);

        btnConvert = new JButton("Convert");
        btnConvert.setBackground(new Color(60,179,113));
        btnConvert.setForeground(Color.WHITE);
        c.gridx=0; c.gridy=2; c.gridwidth=2; add(btnConvert, c);
        btnConvert.addActionListener(this);

        lblResult = new JLabel("Result: ");
        lblResult.setForeground(new Color(178,34,34));
        c.gridy=3; add(lblResult, c);

        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        try {
            double val = Double.parseDouble(txtInput.getText());
            String from = (String)cmbFrom.getSelectedItem();
            String to = (String)cmbTo.getSelectedItem();
            double res = val;

            // convert to meters first
            if(from.equals("Kilometers")) res *= 1000;
            if(from.equals("Centimeters")) res /= 100;

            // convert to target
            if(to.equals("Kilometers")) res /= 1000;
            if(to.equals("Centimeters")) res *= 100;

            lblResult.setText("Result: " + res + " " + to);
        } catch(Exception ex) {
            lblResult.setText("Invalid input!");
        }
    }

    public static void main(String[] args) {
        new MiniUnitConverter();
    }
}