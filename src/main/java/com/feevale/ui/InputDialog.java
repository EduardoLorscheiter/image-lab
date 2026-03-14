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

package com.feevale.ui;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import javax.swing.text.AbstractDocument;

public class InputDialog {
    /**
     * Exibe um diálogo de entrada com múltiplos campos de texto
     * 
     * @param title  Título do diálogo
     * @param labels Rótulos para cada campo de entrada
     * @return Array com os valores digitados
     */
    public static String[] show(String title, String... labels) {
        // Painel principal que será exibido dentro do JOptionPane
        JPanel panel = new JPanel(new GridBagLayout());
        JTextField[] fields = createFields(panel, labels);

        while (true) {
            // Exibe o diálogo contendo o painel criado
            int result = JOptionPane.showConfirmDialog(
                    null,
                    panel,
                    title,
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);

            if (result != JOptionPane.OK_OPTION)
                return null;

            // Array que armazenará os valores digitados
            String[] values = new String[labels.length];

            // Percorre todos os campos para ler e validar os valores
            for (int i = 0; i < fields.length; i++) {
                values[i] = fields[i].getText().trim();

                if (!isNumeric(values[i])) {
                    showValidationError(labels[i]);
                    focusField(fields[i]);
                    values = null;
                    break;
                }
            }

            if (values != null)
                return values;
        }
    }

    /**
     * Cria os campos de aceitação no painel principal
     *
     * @param panel  Painel principal
     * @param labels Literal dos campos
     * @return Lista de campos a serem aceitos
     */
    private static JTextField[] createFields(JPanel panel, String... labels) {
        // Array que armazenará os campos de texto criados dinamicamente
        JTextField[] fields = new JTextField[labels.length];

        // GridBagConstraints define como cada componente será posicionado
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Loop responsável por criar os rótulos e campos de entrada
        for (int i = 0; i < labels.length; i++) {
            // Adiciona o rótulo ao painel
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.weightx = 0;
            panel.add(new JLabel(labels[i]), gbc);

            // Adiciona o campo ao painel
            gbc.gridx = 1;
            gbc.weightx = 1;
            JTextField field = new JTextField("0", 10);
            ((AbstractDocument) field.getDocument()).setDocumentFilter(new NumericFilter());
            field.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    ((JTextField) e.getComponent()).selectAll();
                }
            });
            panel.add(field, gbc);

            // Adiciona o campo criado na lista
            fields[i] = field;
        }

        // Define foco automático no primeiro campo quando o diálogo aparecer
        fields[0].addAncestorListener(new AncestorListener() {
            @Override
            public void ancestorAdded(AncestorEvent event) {
                event.getComponent().requestFocusInWindow();
            }

            @Override
            public void ancestorRemoved(AncestorEvent event) {
            }

            @Override
            public void ancestorMoved(AncestorEvent event) {
            }
        });
        
        return fields;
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