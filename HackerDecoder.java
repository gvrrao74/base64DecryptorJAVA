package Hacker;
// IMPORTANT: If this file is in a subfolder (e.g., 'Hacoer'), UNCOMMENT and edit the line below.
// If it's in the main folder, keep this line commented out.
// package YourSubfolder; 

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Base64;
import java.util.Random;

public class HackerDecoder extends JFrame {

    // --- Style Constants ---
    private static final Color BACKGROUND_COLOR = Color.BLACK;
    private static final Color FOREGROUND_COLOR = new Color(50, 255, 50); // Bright Green (RGB)
    private static final Font MONOSPACE_FONT = new Font("Consolas", Font.PLAIN, 14); 

    // --- Timing Constants (for slow reveal effect) ---
    private static final int BINARY_NOISE_DURATION_MS = 1000;
    private static final int REVEAL_DELAY_MS = 50;

    // --- GUI Components and State ---
    private JTextArea inputArea;
    private JTextArea resultOutputArea;
    private JButton decryptButton;
    private Timer timer;
    
    private String finalDecodedText = "";
    private int revealIndex = 0;
    private long noiseStartTime = 0;
    private Random random = new Random();

    public HackerDecoder() {
        super("::: Base64 DECRYPTOR - ACCESS GRANTED :::");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 400); 
        setLayout(new BorderLayout(15, 15)); 
        getContentPane().setBackground(BACKGROUND_COLOR);

        // --- 1. Initialize Components ---
        
        // Input Area Setup
        inputArea = new JTextArea(7, 40);
        styleComponent(inputArea);
        inputArea.setLineWrap(true);      // Enable line wrapping
        inputArea.setWrapStyleWord(true); // Wrap at word boundaries

        inputArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(FOREGROUND_COLOR, 1), 
                "ENTER ENCODED BASE64 STREAM:", 
                0, 0, MONOSPACE_FONT.deriveFont(Font.BOLD, 12f), FOREGROUND_COLOR
            ),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        JScrollPane inputScrollPane = new JScrollPane(inputArea);
        inputScrollPane.getViewport().setBackground(BACKGROUND_COLOR);
        inputScrollPane.getVerticalScrollBar().setUI(new CustomScrollbarUI(FOREGROUND_COLOR));


        // Result Output Area Setup (Scrollable, Non-editable)
        resultOutputArea = new JTextArea(5, 40);
        styleComponent(resultOutputArea);
        resultOutputArea.setEditable(false); 
        resultOutputArea.setLineWrap(true);
        resultOutputArea.setWrapStyleWord(true);
        resultOutputArea.setFont(MONOSPACE_FONT.deriveFont(Font.BOLD, 16f)); 
        
        JScrollPane outputScrollPane = new JScrollPane(resultOutputArea);
        outputScrollPane.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(FOREGROUND_COLOR, 1), 
                "DECRYPTED_OUTPUT:", 
                0, 0, MONOSPACE_FONT.deriveFont(Font.BOLD, 12f), FOREGROUND_COLOR
            ),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        outputScrollPane.getViewport().setBackground(BACKGROUND_COLOR); 
        outputScrollPane.getVerticalScrollBar().setUI(new CustomScrollbarUI(FOREGROUND_COLOR));


        // Decrypt Button Setup
        decryptButton = new JButton(">>> EXECUTE DECRYPTION <<<");
        decryptButton.setBackground(FOREGROUND_COLOR);
        decryptButton.setForeground(BACKGROUND_COLOR);
        decryptButton.setFont(MONOSPACE_FONT.deriveFont(Font.BOLD, 16f)); 

        // --- 2. Action Listener ---
        decryptButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (timer != null && timer.isRunning()) {
                    timer.stop();
                }
                decryptBase64();
            }
        });

        // --- 3. Layout Organization (BorderLayout for flexible resizing) ---
        
        // Input Panel (NORTH)
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBackground(BACKGROUND_COLOR);
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15)); 
        inputPanel.add(inputScrollPane, BorderLayout.CENTER); 

        // Button Panel (SOUTH - wrapped to keep button size)
        JPanel buttonWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonWrapper.setBackground(BACKGROUND_COLOR);
        buttonWrapper.add(decryptButton);

        // Output Panel (CENTER - This expands to fill the screen)
        JPanel outputPanel = new JPanel(new BorderLayout());
        outputPanel.setBackground(BACKGROUND_COLOR);
        outputPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 10, 15));
        outputPanel.add(outputScrollPane, BorderLayout.CENTER); 

        // --- 4. Add Panels to the Main Frame ---
        add(inputPanel, BorderLayout.NORTH);       // Fixed height at the top
        add(outputPanel, BorderLayout.CENTER);     // Expands to fill available space
        add(buttonWrapper, BorderLayout.SOUTH);    // Fixed height at the bottom
        
        setLocationRelativeTo(null); 
        setVisible(true);
    }
    
    /** Applies the background, foreground, and font style to a component. */
    private void styleComponent(JComponent comp) {
        comp.setBackground(BACKGROUND_COLOR);
        comp.setForeground(FOREGROUND_COLOR);
        comp.setFont(MONOSPACE_FONT);
        if (comp instanceof JTextArea) {
            ((JTextArea) comp).setCaretColor(FOREGROUND_COLOR);
        }
    }

    // --- CORE SLOW DECODER LOGIC ---

    private void decryptBase64() {
        String encodedString = inputArea.getText().trim();
        decryptButton.setEnabled(false);
        resultOutputArea.setForeground(FOREGROUND_COLOR);
        resultOutputArea.setText("");

        if (encodedString.isEmpty()) {
            resultOutputArea.setText("ERROR: NO INPUT DETECTED.");
            resultOutputArea.setForeground(Color.RED);
            decryptButton.setEnabled(true);
            return;
        }

        try {
            Base64.Decoder decoder = Base64.getDecoder();
            byte[] decodedBytes = decoder.decode(encodedString);
            finalDecodedText = new String(decodedBytes, "UTF-8");

            revealIndex = 0;
            noiseStartTime = System.currentTimeMillis();
            
            timer = new Timer(REVEAL_DELAY_MS, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    processSlowReveal();
                }
            });
            timer.start();

        } catch (IllegalArgumentException e) {
            resultOutputArea.setText("FATAL_ERROR: INVALID BASE64 ENCODING.");
            resultOutputArea.setForeground(Color.RED); 
            decryptButton.setEnabled(true);
        } catch (Exception e) {
            resultOutputArea.setText("FATAL_ERROR: UNEXPECTED SYSTEM FAULT.");
            resultOutputArea.setForeground(Color.RED); 
            decryptButton.setEnabled(true);
        }
    }
    
    private void processSlowReveal() {
        long elapsedTime = System.currentTimeMillis() - noiseStartTime;
        
        if (elapsedTime < BINARY_NOISE_DURATION_MS) {
            // PHASE 1: Display Binary Noise
            resultOutputArea.setText("DECRYPTING... " + generateRandomBinary(finalDecodedText.length()));
        } else if (revealIndex <= finalDecodedText.length()) {
            // PHASE 2: Slowly reveal the actual text
            String revealedPart = finalDecodedText.substring(0, revealIndex);
            
            int remainingLength = finalDecodedText.length() - revealIndex;
            String placeholder = generateRandomBinary(remainingLength);
            
            // Append a short placeholder to show it's still "processing"
            String display = revealedPart;
            if (remainingLength > 0) {
                display += " [" + placeholder.substring(0, Math.min(10, placeholder.length())) + "...]";
            }
            
            resultOutputArea.setText(display);
            resultOutputArea.setCaretPosition(resultOutputArea.getDocument().getLength());
            
            revealIndex++;
        } else {
            // PHASE 3: Finished
            timer.stop();
            resultOutputArea.setText(finalDecodedText);
            decryptButton.setEnabled(true);
        }
    }
    
    private String generateRandomBinary(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(2));
        }
        return sb.toString();
    }

    // --- Custom Scrollbar UI Class (Matches the hacker theme) ---
    private static class CustomScrollbarUI extends BasicScrollBarUI {
        private Color thumbColor;

        public CustomScrollbarUI(Color thumbColor) {
            this.thumbColor = thumbColor;
        }

        protected void configureScrollBarColors(Color thumbColor) {
            this.thumbColor = thumbColor;
            this.trackColor = BACKGROUND_COLOR;
        }
        
        @Override
        protected JButton createDecreaseButton(int orientation) {
            return createZeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createZeroButton();
        }

        private JButton createZeroButton() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            button.setMinimumSize(new Dimension(0, 0));
            button.setMaximumSize(new Dimension(0, 0));
            return button;
        }
        
        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            g.setColor(thumbColor);
            g.fillRect(thumbBounds.x, thumbBounds.y, thumbBounds.width, thumbBounds.height);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Ignore L&F errors
        }
        SwingUtilities.invokeLater(() -> new HackerDecoder());
    }
}