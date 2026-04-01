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
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicSliderUI;
import javax.swing.text.AbstractDocument;

import com.feevale.util.Constant;
import com.feevale.util.NumericFilter;

public class InputDialog {
    // Cores para o diálogo
    private static final Color DIALOG_BACKGROUND_COLOR = Color.DARK_GRAY;
    private static final Color DIALOG_FOREGROUND_COLOR = Color.WHITE;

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
        panel.setBackground(DIALOG_BACKGROUND_COLOR);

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
        field.setForeground(DIALOG_FOREGROUND_COLOR);
        field.setCaretColor(DIALOG_FOREGROUND_COLOR);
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
        jLabel.setForeground(DIALOG_FOREGROUND_COLOR);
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
     */
    public String[] show() {
        JDialog dialog = new JDialog((JFrame) null, Constant.SYSTEM_NAME + " - " + title, true);
        dialog.setIconImage(Constant.SYSTEM_ICON);
        dialog.setLayout(new BorderLayout());
        dialog.setBackground(DIALOG_BACKGROUND_COLOR);

        // Painel central do diálogo
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        centerPanel.setBackground(DIALOG_BACKGROUND_COLOR);

        centerPanel.add(panel, BorderLayout.CENTER);

        // Separador do diálogo
        JSeparator separator = new JSeparator();
        separator.setForeground(DIALOG_FOREGROUND_COLOR);
        centerPanel.add(separator, BorderLayout.SOUTH);

        dialog.add(centerPanel, BorderLayout.CENTER);

        // Painel de botões do diálogo
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(DIALOG_BACKGROUND_COLOR);
        JButton btnCancel = new JButton("✗ Cancelar");
        btnCancel.setMnemonic(KeyEvent.VK_C);
        btnCancel.setBackground(new Color(60, 63, 65));
        btnCancel.setForeground(DIALOG_FOREGROUND_COLOR);
        btnCancel.setFocusPainted(false);

        JButton btnOk = new JButton("✓ OK");
        btnOk.setMnemonic(KeyEvent.VK_O);
        btnOk.setBackground(new Color(60, 63, 65));
        btnOk.setForeground(DIALOG_FOREGROUND_COLOR);
        btnOk.setFocusPainted(false);

        Dimension size = btnOk.getPreferredSize();
        size = new Dimension(
                Math.max(size.width, btnCancel.getPreferredSize().width),
                Math.max(size.height, btnCancel.getPreferredSize().height));

        btnOk.setPreferredSize(size);
        btnCancel.setPreferredSize(size);

        buttonPanel.add(btnCancel);
        buttonPanel.add(btnOk);

        dialog.add(buttonPanel, BorderLayout.SOUTH);

        // Captura o resultado da aceitação
        final String[][] result = new String[1][];

        btnOk.addActionListener(e -> {
            result[0] = collectValues();
            if (result[0] != null) {
                dialog.dispose();
            }
        });

        btnCancel.addActionListener(e -> {
            result[0] = null;
            dialog.dispose();
        });

        dialog.pack();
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
        });
        dialog.setVisible(true);

        return result[0];
    }

    /**
     * Coleta os dados aceitos no diálogo
     * 
     * @return Lista de dados aceitos no diálogo
     */
    private String[] collectValues() {
        String[] values = new String[fields.size() + combos.size()];

        int index = 0;

        for (int i = 0; i < fields.size(); i++) {
            String value = fields.get(i).getText().trim();

            if (!isNumeric(value)) {
                showValidationError(labels.get(i));
                focusField(fields.get(i));
                return null;
            }

            values[index++] = value;
        }

        for (JComboBox<String> combo : combos) {
            values[index++] = (String) combo.getSelectedItem();
        }

        return values;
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