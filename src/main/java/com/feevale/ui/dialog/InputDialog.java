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
import java.awt.Dimension;
import java.awt.FlowLayout;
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

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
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

    /**
     * Inicializa o diálogo de entrada com múltiplos campos
     * 
     * @param title Título do diálogo
     */
    public InputDialog(String title) {
        this.title = title;

        panel = new JPanel(new GridBagLayout());

        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
    }

    /**
     * Adiciona um campo slider no diálogo
     * 
     * @param label Rótulo do campo
     */
    public JSlider addSlider(String label, int min, int max, int initialValue) {
        addLabel(label);

        JSlider slider = new JSlider(min, max, initialValue);
        panel.add(slider, gbc);

        JTextField field = addField("Valor", String.valueOf(initialValue));

        final boolean[] updating = { false };

        // Slider "para" Campo
        slider.addChangeListener(e -> {
            if (updating[0])
                return;
            updating[0] = true;
            field.setText(String.valueOf(slider.getValue()));
            updating[0] = false;
        });

        // Campo "para" Slider
        field.getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                if (updating[0])
                    return;

                try {
                    updating[0] = true;
                    int value = Integer.parseInt(field.getText());
                    value = Math.max(min, Math.min(max, value));
                    slider.setValue(value);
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

        return slider;
    }

    /**
     * Adiciona um campo de texto no diálogo
     * 
     * @param label Rótulo do campo
     */
    public JTextField addField(String label, String defaultValue) {
        addLabel(label);

        JTextField field = new JTextField(defaultValue, 10);
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new NumericFilter());
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                ((JTextField) e.getComponent()).selectAll();
            }
        });
        panel.add(field, gbc);
        fields.add(field);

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
        panel.add(new JLabel(label), gbc);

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
        dialog.setIconImage(Constant.systemIcon);
        dialog.setLayout(new BorderLayout());

        // Painel central do diálogo
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        centerPanel.add(panel, BorderLayout.CENTER);

        // Separador do diálogo
        centerPanel.add(new JSeparator(), BorderLayout.SOUTH);

        dialog.add(centerPanel, BorderLayout.CENTER);

        // Painel de botões do diálogo
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCancel = new JButton("✗ Cancelar");
        btnCancel.setMnemonic(KeyEvent.VK_C);

        JButton btnOk = new JButton("✓ OK");
        btnOk.setMnemonic(KeyEvent.VK_O);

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
                if (!fields.isEmpty()) {
                    JTextField first = fields.get(0);
                    first.requestFocusInWindow();
                    first.selectAll();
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
                "Entrada inválida",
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