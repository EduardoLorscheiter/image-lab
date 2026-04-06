/*
**===========================================================================
**  @file    InputDialog.java
**  @author  Eduardo Lorscheiter
**  @class   Processamento Digital de Imagens
**  @date    Fevereiro/2026 a Junho/2026
**  @version 1.0
**  @brief   Trabalho 1 - Sistema de Processamento Digital de Imagens
**===========================================================================
*/

package com.feevale.ui.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicSliderUI;
import javax.swing.text.AbstractDocument;

import com.feevale.util.Constant;
import com.feevale.util.NumericFilter;

public class InputDialog {
    // Título do diálogo
    private String title;
    // Painel do diálogo
    private JPanel panel;

    // Restrições do GridBag
    private GridBagConstraints gbc;
    // Linha inicial do diálogo
    private int row = 0;

    // Lista de campos de texto do diálogo
    private List<JTextField> fields = new ArrayList<>();
    // Lista de campos combo-box do diálogo
    private List<JComboBox<String>> combos = new ArrayList<>();
    // Lista de labels dos campos do diálogo
    private List<String> labels = new ArrayList<>();
    // Lista de componentes para controle do foco no diálogo
    private List<JComponent> focusOrder = new ArrayList<>();

    /**
     * Inicializa o diálogo de entrada com múltiplos campos
     * 
     * @param title Título do diálogo
     */
    public InputDialog(String title) {
        this.title = title;

        panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.DARK_GRAY);

        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
    }

    /**
     * Adiciona um campo slider associado a um campo de texto no diálogo
     * 
     * @param label        Rótulo do campo
     * @param min          Valor mínimo para o slider
     * @param max          Valor máximo para o slider
     * @param initialValue Valor inicial do slider
     * @param scale        Escala de conversão entre o slider e o campo de texto
     * @return Objeto SliderField para manipulação do slider e do campo de texto
     */
    public SliderField addSliderField(String label, int min, int max, int initialValue, double scale) {
        JSlider slider = addSlider(label, min, max, initialValue);
        JTextField field = addField("Valor", String.valueOf(initialValue * scale));

        final boolean[] updating = { false };

        // Slider -> Campo
        slider.addChangeListener(e -> {
            if (updating[0])
                return;

            updating[0] = true;
            double value = slider.getValue() * scale;
            field.setText(String.format(Locale.US, "%.4f", value));
            updating[0] = false;
        });

        // Campo -> Slider
        field.getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                if (updating[0])
                    return;

                try {
                    updating[0] = true;
                    double value = Double.parseDouble(field.getText());
                    int intValue = (int) Math.round(value / scale);
                    intValue = Math.max(min, Math.min(max, intValue));
                    slider.setValue(intValue);
                } catch (NumberFormatException ignored) {
                } finally {
                    updating[0] = false;
                }
            }

            public void insertUpdate(DocumentEvent e) {
                update();
            }

            public void removeUpdate(DocumentEvent e) {
                update();
            }

            public void changedUpdate(DocumentEvent e) {
                update();
            }
        });

        return new SliderField(slider, field, scale);
    }

    /**
     * Adiciona um campo slider no diálogo
     * 
     * @param label        Rótulo do campo
     * @param min          Valor mínimo para o slider
     * @param max          Valor máximo para o slider
     * @param initialValue Valor inicial do slider
     * @return Objeto JSlider para manipulação do slider
     */
    public JSlider addSlider(String label, int min, int max, int initialValue) {
        addLabel(label);

        JSlider slider = new JSlider(min, max, initialValue);
        slider.setOpaque(false);
        slider.setUI(new BasicSliderUI(slider) {
            @Override
            public void paint(Graphics g, JComponent c) {
                paintTrack(g);
                paintThumb(g);
            }

            @Override
            public void paintTrack(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;

                int cy = (trackRect.height / 2) - 2;
                int trackY = trackRect.y + cy;

                // Parte "vazia"
                g2.setColor(Color.GRAY);
                g2.fillRect(trackRect.x, trackY, trackRect.width, 4);

                // Parte "preenchida"
                g2.setColor(Color.WHITE);
                int filled = thumbRect.x - trackRect.x;
                g2.fillRect(trackRect.x, trackY, filled, 4);
            }
        });
        panel.add(slider, gbc);
        focusOrder.add(slider);

        return slider;
    }

    /**
     * Adiciona um campo de texto no diálogo
     * 
     * @param label        Rótulo do campo
     * @param initialValue Valor inicial do campo de texto
     * @return Objeto JTextField para manipulação do campo de texto
     */
    public JTextField addField(String label, String initialValue) {
        addLabel(label);

        JTextField field = new JTextField(initialValue, 10);
        field.setBackground(Color.GRAY);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setSelectionColor(Color.LIGHT_GRAY);
        field.setSelectedTextColor(Color.BLACK);
        field.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new NumericFilter());
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                ((JTextField) e.getComponent()).selectAll();
            }
        });
        panel.add(field, gbc);
        fields.add(field);
        focusOrder.add(field);

        return field;
    }

    /**
     * Adiciona um campo combo-box no diálogo
     * 
     * @param label Rótulo do campo
     */
    public JComboBox<String> addCombo(String label, String... options) {
        addLabel(label);

        JComboBox<String> combo = new JComboBox<>(options);
        panel.add(combo, gbc);
        combos.add(combo);
        focusOrder.add(combo);

        return combo;
    }

    /**
     * Adiciona a label do campo no diálogo
     * 
     * @param label Rótulo do campo
     */
    private void addLabel(String label) {
        labels.add(label);

        // Adiciona o rótulo ao diálogo na linha atual
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.weightx = 0;
        JLabel jLabel = new JLabel(label);
        jLabel.setForeground(Color.WHITE);
        panel.add(jLabel, gbc);

        // Prepara o GridBag para adicionar o campo aceitável
        gbc.gridx = 1;
        gbc.weightx = 1;
    }

    /***********************************************************************************************
     * Cria e exibe o diálogo com os campos inseridos
     ***********************************************************************************************/
    /**
     * Exibe o diálogo de entrada com múltiplos campos
     * 
     * @return True se confirmou a entrada de dados, false caso contrário
     */
    public boolean show() {
        // Indica se confirmou a aceitação
        final boolean[] confirmed = { false };

        JDialog dialog = new JDialog((JFrame) null, Constant.SYSTEM_NAME + " - " + title, true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setIconImage(Constant.SYSTEM_ICON);
        dialog.setLayout(new BorderLayout());
        dialog.setBackground(Color.DARK_GRAY);

        // Painel central do diálogo
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        centerPanel.setBackground(Color.DARK_GRAY);
        centerPanel.add(panel, BorderLayout.CENTER);

        // Separador do diálogo
        JSeparator separator = new JSeparator();
        separator.setForeground(Color.WHITE);
        centerPanel.add(separator, BorderLayout.SOUTH);
        dialog.add(centerPanel, BorderLayout.CENTER);

        // Painel de botões do diálogo
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.DARK_GRAY);
        JButton btnCancel = createButton("✗ Cancelar", KeyEvent.VK_C);
        btnCancel.addActionListener(e -> {
            confirmed[0] = false;
            dialog.dispose();
        });
        JButton btnOk = createButton("✓ OK", KeyEvent.VK_O);
        btnOk.addActionListener(e -> {
            if (validateFields()) {
                confirmed[0] = true;
                dialog.dispose();
            }
        });
        buttonPanel.add(btnCancel);
        buttonPanel.add(btnOk);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        // Exibe o diálogo
        dialog.pack();
        dialog.setMinimumSize(new Dimension(300, dialog.getHeight()));
        dialog.setLocationRelativeTo(null);
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                if (!focusOrder.isEmpty()) {
                    JComponent first = focusOrder.get(0);
                    first.requestFocusInWindow();
                    if (first instanceof JTextField) {
                        ((JTextField) first).selectAll();
                    }
                }
            }

            @Override
            public void windowClosing(WindowEvent e) {
                confirmed[0] = false;
            }
        });
        dialog.setVisible(true);

        return confirmed[0];
    }

    /**
     * Cria um botão estilizado para o diálogo
     * 
     * @param caption  Texto do botão
     * @param keyEvent Tecla de atalho para o botão
     * @return Objeto JButton estilizado para o diálogo
     */
    private JButton createButton(String caption, int keyEvent) {
        Border normalBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10));
        Border hoverBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.WHITE, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JButton button = new JButton(caption);
        button.setMnemonic(keyEvent);
        button.setBackground(new Color(60, 63, 65));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(normalBorder);
        button.setPreferredSize(new Dimension(90, 30));
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setBorder(hoverBorder);
            }

            public void mouseExited(MouseEvent evt) {
                button.setBorder(normalBorder);
            }
        });
        return button;
    }

    /**
     * Válida se foram aceitos dados válidos no diálogo
     * 
     * @return True se os dados forem válidos, false caso contrário
     */
    private boolean validateFields() {
        for (int f = 0; f < fields.size(); f++) {
            String value = fields.get(f).getText().trim();

            if (!isNumeric(value)) {
                showValidationError(labels.get(f));
                focusField(fields.get(f));
                return false;
            }
        }
        return true;
    }

    /**
     * Exibe mensagem de erro de validação
     * 
     * @param label Label em que ocorreu o erro
     */
    private static void showValidationError(String label) {
        JOptionPane.showMessageDialog(
                null,
                "O campo \"" + label + "\" não foi informado!",
                Constant.SYSTEM_NAME + " - Entrada inválida",
                JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Seta o foco para um campo
     * 
     * @param field Campo que deve receber o foco
     */
    private static void focusField(JTextField field) {
        SwingUtilities.invokeLater(() -> {
            field.requestFocusInWindow();
            field.selectAll();
        });
    }

    /**
     * Verifica se uma String representa um número válido
     *
     * @param value String a ser validada
     * @return True se for número válido, false caso contrário
     */
    private static boolean isNumeric(String value) {
        try {
            Double.parseDouble(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}