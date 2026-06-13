/*
**===========================================================================
**  @file    Message.java
**  @author  Eduardo Lorscheiter
**  @class   Processamento Digital de Imagens
**  @date    Fevereiro/2026 a Junho/2026
**  @version 1.0
**  @brief   Trabalho 1 - Sistema de Processamento Digital de Imagens
**===========================================================================
*/

package com.feevale.util;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;

public final class Message {
    // Ícone de informação
    private static final Icon INFO_ICON = UIManager.getIcon("OptionPane.informationIcon");
    // Ícone de aviso
    private static final Icon WARNING_ICON = UIManager.getIcon("OptionPane.warningIcon");
    // Ícone de erro
    private static final Icon ERROR_ICON = UIManager.getIcon("OptionPane.errorIcon");
    // Ícone de pergunta
    private static final Icon QUESTION_ICON = UIManager.getIcon("OptionPane.questionIcon");

    // Construtor privado para impedir instâncias diretas
    private Message() {
        // Não faz nada
        return;
    }

    /**
     * Exibe uma mensagem informativa
     * 
     * @param parent  Referência para a janela principal
     * @param title   Título complementar exibido na barra da janela
     * @param message Mensagem que será apresentada
     */
    public static void showInfo(JFrame parent, String title, String message) {
        if (title == null || title.isBlank())
            title = "Informação";

        showMessage(parent, title, message, INFO_ICON);
    }

    /**
     * Exibe uma mensagem de aviso
     */
    public static void showWarning(JFrame parent, String title, String message) {
        if (title == null || title.isBlank())
            title = "Aviso";

        showMessage(parent, title, message, WARNING_ICON);
    }

    /**
     * Exibe uma mensagem de erro
     * 
     * @param parent  Referência para a janela principal
     * @param title   Título complementar exibido na barra da janela
     * @param message Mensagem que será apresentada
     */
    public static void showError(JFrame parent, String title, String message) {
        if (title == null || title.isBlank())
            title = "Erro";

        showMessage(parent, title, message, ERROR_ICON);
    }

    /**
     * Exibe uma mensagem de pergunta
     * 
     * @param parent  Referência para a janela principal
     * @param title   Título complementar exibido na barra da janela
     * @param message Mensagem que será apresentada
     */
    public static void showQuestion(JFrame parent, String title, String message) {
        if (title == null || title.isBlank())
            title = "Pergunta";

        showMessage(parent, title, message, QUESTION_ICON);
    }

    /**
     * Exibe uma mensagem
     *
     * @param parent  Referência para a janela principal
     * @param title   Título complementar exibido na barra da janela
     * @param message Mensagem que será apresentada
     */
    private static void showMessage(JFrame parent, String title, String message, Icon icon) {
        // Diálogo principal
        JDialog dialog = DialogUtils.createDialog(parent, title, true);

        // Painel central do diálogo
        JPanel centerPanel = DialogUtils.createSimplePanel();
        JLabel lblIcon = new JLabel(icon);
        lblIcon.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        centerPanel.add(lblIcon, BorderLayout.WEST);
        JLabel lblMessage = new JLabel("<html>" + message.replace("\n", "<br>") + "</html>");
        lblMessage.setForeground(Constant.FOREGROUND_COLOR);
        centerPanel.add(lblMessage, BorderLayout.CENTER);
        dialog.add(centerPanel, BorderLayout.CENTER);

        // Painel de botões
        JPanel buttonPanel = DialogUtils.createButtonPanel();
        JButton btnOk = DialogUtils.createOkButton();
        btnOk.addActionListener(e -> dialog.dispose());
        buttonPanel.add(btnOk);
        dialog.getRootPane().setDefaultButton(btnOk);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        // Exibe diálogo
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                btnOk.requestFocusInWindow();
            }
        });
        dialog.pack();
        dialog.setMinimumSize(new Dimension(Math.max(250, dialog.getWidth()), dialog.getHeight()));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}