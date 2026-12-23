package com.gulsah.calculator.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.gulsah.calculator.converter.NumberWordService;

@SuppressWarnings("serial")
public class CalculatorWindow extends JFrame {
	private final int CHAR_COUNT = 40;
    private final NumberWordService converter;
    private Locale locale;
    private ResourceBundle messages;

    private final JTextField first = new JTextField(CHAR_COUNT);
    private final JTextField second = new JTextField(CHAR_COUNT);
    private final JTextField result = new JTextField(CHAR_COUNT);
    private final JLabel numeric = new JLabel(" ");
    private final JLabel firstLabel = new JLabel();
    private final JLabel secondLabel = new JLabel();
    private final JLabel resultLabel = new JLabel();
    private final JComboBox<String> languageBox = new JComboBox<>(new String[] {"Türkçe", "English"});
    private static final Border ERROR_BORDER = BorderFactory.createLineBorder(Color.RED, 2);
    private final Border normalBorder = first.getBorder();
    
    public CalculatorWindow(NumberWordService converter, Locale locale) {
        this.converter = converter;
        this.locale = locale;

        result.setEditable(false);
        result.setFont(result.getFont().deriveFont(Font.BOLD, 15f));
        result.setBackground(new Color(245, 245, 245));

        numeric.setHorizontalAlignment(SwingConstants.CENTER);
        numeric.setForeground(Color.GRAY);

        languageBox.setSelectedIndex(locale.getLanguage().equals("en") ? 1 : 0);
        languageBox.addActionListener(_ -> changeLanguage(
                languageBox.getSelectedIndex() == 1 ? Locale.ENGLISH : Locale.forLanguageTag("tr-TR")));
        
        JPanel buttons = new JPanel(new FlowLayout());
        addButton(buttons, "+");
        addButton(buttons, "-");
        addButton(buttons, "×");
        addButton(buttons, "÷");

        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        top.add(languageBox);
                
        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 20, 16, 20));
        
        panel.add(firstLabel);
        panel.add(first);
        panel.add(secondLabel);
        panel.add(second);
        panel.add(buttons);
        panel.add(resultLabel);
        panel.add(result);
        panel.add(numeric);
        
        setLabelTexts();
        clearErrorOnEdit(first);
        clearErrorOnEdit(second);
                
        add(top, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);
        
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }
    
    private void clearErrorOnEdit(JTextField field) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { field.setBorder(normalBorder); }
            public void removeUpdate(DocumentEvent e) { field.setBorder(normalBorder); }
            public void changedUpdate(DocumentEvent e) { }
        });
    }
    
    private Long readNumber(JTextField field) {
        try {
            long value = converter.toNumber(field.getText(), locale);
            field.setBorder(normalBorder);
            return value;
        } catch (IllegalArgumentException e) {
            field.setBorder(ERROR_BORDER);
            return null;
        }
    }

    private void changeLanguage(Locale newLocale) {
        translate(first, newLocale);
        translate(second, newLocale);
        // error messages are not numbers, so remember which one is shown and translate it below
        String errorKey = null;
        if (result.getText().equals(messages.getString("invalid"))) {
            errorKey = "invalid";
        } else if (result.getText().equals(messages.getString("mathError"))) {
            errorKey = "mathError";
        } else {
            translate(result, newLocale);
        }
        
        locale = newLocale;
        setLabelTexts();
        if (errorKey != null) {
            result.setText(messages.getString(errorKey));
        }
        pack();
    }
    
    // Returns false if the field does not contain a valid number in the current language
    private boolean translate(JTextField field, Locale newLocale) {
        if (field.getText().isBlank()) {
            return true;
        }
        try {
            long value = converter.toNumber(field.getText(), locale);
            field.setText(converter.toWords(value, newLocale));
            return true;
        } catch (IllegalArgumentException e) {
            // not a valid number in the old language; leave the text as typed
            return false;
        }
    }
    
    private void setLabelTexts() {
        messages = ResourceBundle.getBundle("com.gulsah.calculator.ui.messages",
                locale, CalculatorWindow.class.getClassLoader());
        
        setTitle(messages.getString("title"));
        
        firstLabel.setText(messages.getString("first"));
        secondLabel.setText(messages.getString("second"));
        resultLabel.setText(messages.getString("result"));
    }
    
    private void addButton(JPanel panel, String symbol) {
        JButton button = new JButton(symbol);
        button.addActionListener(_ -> calculate(symbol));
        button.setFont(button.getFont().deriveFont(Font.PLAIN, 18f));
        button.setPreferredSize(new Dimension(56, 36));
        panel.add(button);
    }
    
    private void formatNumericField(Long a, Long b, String symbol, Long arithmeticResult) {
        NumberFormat format = NumberFormat.getIntegerInstance(locale);
        String text = format.format(a) + " " + symbol + " " + format.format(b);
        if (arithmeticResult != null) {
            text += " = " + format.format(arithmeticResult);
        }
        numeric.setText(text);
    }

    private void calculate(String symbol) {
    	Long a = null;
    	Long b = null;
    	
        try {
        	a = readNumber(first);
        	b = readNumber(second);
        	long arithmeticResult = 0;
        	
        	if (a == null || b == null) {
        	    throw new IllegalArgumentException("Invalid input");
        	}
        	
            switch(symbol) {
            case "+":
            	arithmeticResult = Math.addExact(a, b);
            	break;
            case "-":
            	arithmeticResult = Math.subtractExact(a, b);
            	break;
            case "×":
            	arithmeticResult = Math.multiplyExact(a, b);
            	break;
            case "÷":
            	arithmeticResult = a / b;
            	break;
            default: 
            	throw new IllegalStateException("Unknown operation: " + symbol);
            }
            
            result.setText(converter.toWords(arithmeticResult, locale));
            formatNumericField(a, b, symbol, arithmeticResult);
            
        } catch (IllegalArgumentException e) {
        	numeric.setText(" ");
            result.setText(messages.getString("invalid"));
            
        } catch (ArithmeticException e) {
        	formatNumericField(a, b, symbol, null);
            // Division by zero or overflow
            result.setText(messages.getString("mathError"));
        }
    }
    
}