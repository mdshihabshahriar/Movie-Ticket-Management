import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class MovieTicketBooking extends JFrame implements ActionListener {
    JPanel panel;
    JLabel nameLabel, phoneLabel, dateLabel, timeLabel, totalSeatsLabel, totalPriceLabel;
    JTextField nameTF, phoneTF;
    JComboBox<String> dateComboBox, timeComboBox;
    JButton backButton, confirmButton;
    JButton[][] seatButtons;
    Font myFont1, myFont2;
    Color availableColor, selectedColor, notAvailableColor;
    int totalSelectedSeats = 0;
    int totalPrice = 0;
    final int rows = 3; // 3 rows
    final int cols = 6; // 6 columns
    TicketDetailsList ticketDetailsList;
    TicketSellerList seller;
    MovieFileReader movieFileReader;
    String imagePath, movieName;

    public MovieTicketBooking(TicketSellerList seller, String imagePath, String movieName, TicketDetailsList ticketDetailsList, MovieFileReader movieFileReader) {
        super("Movie Ticket Booking");
        this.setSize(800, 600);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.seller = seller;
        this.imagePath = imagePath;
        this.movieName = movieName;
        this.ticketDetailsList = ticketDetailsList;
        this.movieFileReader = movieFileReader;

        // Initialize colors
        availableColor = Color.GREEN;
        selectedColor = Color.RED;
        notAvailableColor = Color.GRAY;

        // Fonts
        myFont1 = new Font("Arial", Font.BOLD, 16);
        myFont2 = new Font("Arial", Font.PLAIN, 14);

        // Panel
        panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(206, 185, 224));

        // Labels
        nameLabel = new JLabel("Name: ");
        nameLabel.setBounds(50, 80, 55, 30);
        nameLabel.setFont(myFont1);
        panel.add(nameLabel);

        phoneLabel = new JLabel("Phone: ");
        phoneLabel.setBounds(50, 120, 60, 30);
        phoneLabel.setFont(myFont1);
        panel.add(phoneLabel);

        dateLabel = new JLabel("Date: ");
        dateLabel.setBounds(50, 160, 50, 30);
        dateLabel.setFont(myFont1);
        panel.add(dateLabel);

        timeLabel = new JLabel("Time: ");
        timeLabel.setBounds(50, 200, 60, 30);
        timeLabel.setFont(myFont1);
        panel.add(timeLabel);

        totalSeatsLabel = new JLabel("Total Seats: 0");
        totalSeatsLabel.setBounds(50, 500, 150, 30);
        totalSeatsLabel.setFont(myFont1);
        panel.add(totalSeatsLabel);

        totalPriceLabel = new JLabel("Total Price: 0");
        totalPriceLabel.setBounds(50, 540, 150, 30);
        totalPriceLabel.setFont(myFont1);
        panel.add(totalPriceLabel);

        // Text Fields
        nameTF = new JTextField();
        nameTF.setBounds(110, 80, 200, 30);
        nameTF.setFont(myFont2);
        panel.add(nameTF);

        phoneTF = new JTextField();
        phoneTF.setBounds(110, 120, 200, 30);
        phoneTF.setFont(myFont2);
        panel.add(phoneTF);

        // ComboBoxes for Date and Time
        String[] dates = {"13 Jan 2025", "14 Jan 2025", "15 Jan 2025"};
        dateComboBox = new JComboBox<>(dates);
        dateComboBox.setBounds(110, 160, 200, 30);
        panel.add(dateComboBox);

        String[] times = {"11:00 AM", "3:00 PM", "6:00 PM"};
        timeComboBox = new JComboBox<>(times);
        timeComboBox.setBounds(110, 200, 120, 30);
        panel.add(timeComboBox);

        // Seat Buttons
        seatButtons = new JButton[rows][cols];
        initializeSeats();

        // Buttons
        backButton = new JButton("Back");
        backButton.setBounds(30, 20, 100, 30);
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.addActionListener(this);
        panel.add(backButton);

        confirmButton = new JButton("Confirm");
        confirmButton.setBounds(630, 500, 120, 50);
        confirmButton.setFont(new Font("Arial", Font.BOLD, 14));
        confirmButton.addActionListener(this);
        panel.add(confirmButton);

        this.add(panel);
        this.setVisible(true);
    }

    public void initializeSeats() {
        int x = 300, y = 250;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                seatButtons[i][j] = new JButton("S" + (i * cols + j + 1));
                seatButtons[i][j].setBounds(x + j * 70, y + i * 70, 60, 60);
                seatButtons[i][j].setBackground(availableColor);
                seatButtons[i][j].setFont(myFont2);
                seatButtons[i][j].addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        handleSeatSelection((JButton) e.getSource());
                    }
                });
                panel.add(seatButtons[i][j]);
            }
        }
    }

    public void handleSeatSelection(JButton seatButton) {
        if (seatButton.getBackground() == availableColor) {
            if (totalSelectedSeats < 10) {
                seatButton.setBackground(selectedColor);
                totalSelectedSeats++;
                totalPrice += 500; // Price for a single seat
            } else {
                JOptionPane.showMessageDialog(this, "You can select up to 10 seats only.");
            }
        } else if (seatButton.getBackground() == selectedColor) {
            seatButton.setBackground(availableColor);
            totalSelectedSeats--;
            totalPrice -= 500;
        }
        updateLabels();
    }

    public void updateLabels() {
        totalSeatsLabel.setText("Total Seats: " + totalSelectedSeats);
        totalPriceLabel.setText("Total Price: " + totalPrice);
    }

    public void actionPerformed(ActionEvent ae) {
        String command = ae.getActionCommand();
        
        if ("Back".equals(command)) {
            if (seller != null) {
                Home home = new Home(seller, movieFileReader);
                home.setVisible(true);
            }
        }
        else if ("Confirm".equals(command)) {
            String name = nameTF.getText().trim();
            String phone = phoneTF.getText().trim();
            String date = (String) dateComboBox.getSelectedItem();
            String time = (String) timeComboBox.getSelectedItem();
            String seatNo = getSelectedSeats();
            
            if (name.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in your Name and Phone.");
                return;
            }

            MovieReceipt receipt = new MovieReceipt(this, name, phone, date, time, seatNo, seller, imagePath, movieName, ticketDetailsList, movieFileReader);
            this.setVisible(false);
            receipt.setVisible(true);
        }
    }

    // Method to get selected seat numbers
    public String getSelectedSeats() {
        StringBuilder selectedSeats = new StringBuilder();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (seatButtons[i][j].getBackground() == selectedColor) {
                    selectedSeats.append("S").append(i * cols + j + 1).append(", ");
                }
            }
        }
        if (selectedSeats.length() > 0) {
            selectedSeats.setLength(selectedSeats.length() - 2); // Remove trailing comma and space
        }
        return selectedSeats.toString();
    }

}
