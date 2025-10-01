 import java.awt.*;
import java.awt.event.*;

public class AWTFormGUI extends Frame implements ActionListener {
    Label lblHeader, lblName, lblGender, lblCountry, lblHobbies;
    TextField txtName;
    CheckboxGroup genderGroup;
    Checkbox male, female;
    Choice countryChoice;
    List hobbiesList;
    Button btnSubmit, btnClear;
    TextArea txtArea;

    AWTFormGUI() {
        setTitle("AWT GUI");
        setSize(550, 500);
        setLayout(new BorderLayout(10, 10)); // spacing between panels
        setBackground(new Color(230, 230, 250)); // light lavender background

        // Header
        lblHeader = new Label("AWT GUI Form", Label.CENTER);
        lblHeader.setFont(new Font("Arial", Font.BOLD, 20));
        lblHeader.setForeground(new Color(25, 25, 112)); // dark blue
        add(lblHeader, BorderLayout.NORTH);

        // Center Panel for Form Inputs with padding
        Panel centerWrapper = new Panel(new BorderLayout());
        Panel center = new Panel();
        center.setLayout(new GridLayout(5, 2, 10, 10));
        center.setBackground(new Color(245, 245, 255)); // off-white panel
        centerWrapper.add(center, BorderLayout.CENTER);
        add(centerWrapper, BorderLayout.CENTER);

        // Name
        lblName = new Label("Name:");
        lblName.setForeground(new Color(75, 0, 130));
        txtName = new TextField();
        center.add(lblName); center.add(txtName);

        // Gender
        lblGender = new Label("Gender:");
        lblGender.setForeground(new Color(75, 0, 130));
        Panel genderPanel = new Panel(new FlowLayout(FlowLayout.LEFT));
        genderGroup = new CheckboxGroup();
        male = new Checkbox("Male", genderGroup, false);
        female = new Checkbox("Female", genderGroup, false);
        genderPanel.add(male); genderPanel.add(female);
        center.add(lblGender); center.add(genderPanel);

        // Country
        lblCountry = new Label("Country:");
        lblCountry.setForeground(new Color(75, 0, 130));
        countryChoice = new Choice();
        countryChoice.add("India"); countryChoice.add("USA"); countryChoice.add("UK"); 
        countryChoice.add("Australia"); countryChoice.add("Canada"); 
        center.add(lblCountry); center.add(countryChoice);

        // Hobbies
        lblHobbies = new Label("Hobbies:");
        lblHobbies.setForeground(new Color(75, 0, 130));
        hobbiesList = new List(6, true); // 6 rows visible
        hobbiesList.add("Reading"); hobbiesList.add("Coding"); hobbiesList.add("Gaming"); 
        hobbiesList.add("Travelling"); hobbiesList.add("Music"); hobbiesList.add("Cooking");
        center.add(lblHobbies); center.add(hobbiesList);

        // South Panel for Buttons & Output
        Panel south = new Panel(new BorderLayout(10,10));
        Panel btnPanel = new Panel();
        btnSubmit = new Button("Submit");
        btnSubmit.setBackground(new Color(60, 179, 113)); // medium sea green
        btnClear = new Button("Clear");
        btnClear.setBackground(new Color(255, 99, 71)); // tomato
        btnPanel.add(btnSubmit); btnPanel.add(btnClear);
        south.add(btnPanel, BorderLayout.NORTH);

        txtArea = new TextArea(5, 40);
        txtArea.setEditable(false);
        txtArea.setBackground(new Color(255, 248, 220)); // cornsilk
        south.add(txtArea, BorderLayout.CENTER);

        add(south, BorderLayout.SOUTH);

        // Button Events
        btnSubmit.addActionListener(this);
        btnClear.addActionListener(this);

        // Window Closing
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) { dispose(); }
        });

        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSubmit) {
            String name = txtName.getText();
            String gender = genderGroup.getSelectedCheckbox() != null ? genderGroup.getSelectedCheckbox().getLabel() : "Not selected";
            String country = countryChoice.getSelectedItem();
            String[] hobbies = hobbiesList.getSelectedItems();
            StringBuilder hobbyStr = new StringBuilder();
            for (String h : hobbies) hobbyStr.append(h).append(", ");
            txtArea.setText("Name: " + name + "\nGender: " + gender + "\nCountry: " + country + "\nHobbies: " + hobbyStr);
        } else if (e.getSource() == btnClear) {
            txtName.setText("");
            genderGroup.setSelectedCheckbox(null);
            countryChoice.select(0);
            // hobbiesList.deselectAll();
            txtArea.setText("");
        }
    }

    public static void main(String[] args) {
        new AWTFormGUI();
    }
}