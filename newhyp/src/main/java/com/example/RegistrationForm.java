package com.example;

import javax.swing.*;
import java.awt.*;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class RegistrationForm {

    public static void main(String[] args) {
        JFrame frame = new JFrame("User Registration");
        frame.setSize(400, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(6, 2, 10, 10));
        frame.setLocationRelativeTo(null);

        JLabel nameLabel = new JLabel("Name:");
        JTextField nameField = new JTextField();

        JLabel emailLabel = new JLabel("Email:");
        JTextField emailField = new JTextField();

        JLabel passwordLabel = new JLabel("Password:");
        JPasswordField passwordField = new JPasswordField();

        JButton registerButton = new JButton("Register");
        JButton clearButton = new JButton("Clear");
        JButton forgotButton = new JButton("Forgot Password");
        JButton viewDetailsButton = new JButton("View Details");

        frame.add(nameLabel);
        frame.add(nameField);
        frame.add(emailLabel);
        frame.add(emailField);
        frame.add(passwordLabel);
        frame.add(passwordField);
        frame.add(clearButton);
        frame.add(forgotButton);
        frame.add(new JLabel()); // Filler
        frame.add(registerButton);
        frame.add(viewDetailsButton);

        frame.setVisible(true);

        registerButton.addActionListener(e -> {
            SwingUtilities.invokeLater(() -> {
                try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                    Transaction tx = session.beginTransaction();

                    String email = emailField.getText();
                    User existingUser = session.createQuery("FROM User WHERE email = :email", User.class)
                            .setParameter("email", email)
                            .uniqueResult();

                    if (existingUser != null) {
                        JOptionPane.showMessageDialog(frame, "User already exists!");
                    } else {
                        User user = new User();
                        user.setName(nameField.getText());
                        user.setEmail(email);
                        user.setPassword(new String(passwordField.getPassword()));
                        session.persist(user);
                        tx.commit();
                        JOptionPane.showMessageDialog(frame, "User registered successfully!");
                    }

                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage(), "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            });
        });

        clearButton.addActionListener(e -> {
            nameField.setText("");
            emailField.setText("");
            passwordField.setText("");
        });

        forgotButton.addActionListener(e -> {
            String email = JOptionPane.showInputDialog(frame, "Enter your registered email:");
            if (email != null && !email.trim().isEmpty()) {
                try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                    User user = session.createQuery("FROM User WHERE email = :email", User.class)
                            .setParameter("email", email)
                            .uniqueResult();
                    if (user != null) {
                        JOptionPane.showMessageDialog(frame, "Your password is: " + user.getPassword());
                    } else {
                        JOptionPane.showMessageDialog(frame, "No user found with this email.");
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage(), "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        viewDetailsButton.addActionListener(e -> {
            String nameInput = JOptionPane.showInputDialog(frame, "Enter your name:");
            if (nameInput != null && !nameInput.trim().isEmpty()) {
                try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                    User user = session.createQuery("FROM User WHERE name = :name", User.class)
                            .setParameter("name", nameInput)
                            .uniqueResult();
                    if (user != null) {
                        JOptionPane.showMessageDialog(frame,
                                "Name: " + user.getName() + "\nEmail: " + user.getEmail() + "\nPassword: "
                                        + user.getPassword());
                    } else {
                        JOptionPane.showMessageDialog(frame, "No user found with this name.");
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage(), "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}
