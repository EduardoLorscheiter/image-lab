/*
**===========================================================================
**  @file    DialogUtils.java
**  @author  Eduardo Lorscheiter
**  @class   Processamento Digital de Imagens
**  @date    Fevereiro/2026 a Junho/2026
**  @version 1.0
**  @brief   Trabalho 1 - Sistema de Processamento Digital de Imagens
**===========================================================================
*/

package com.feevale.util;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.border.Border;

public final class DialogUtils {
    // Label do botão [Cancelar]
    private static final String LBL_CANCEL = "✗ Cancelar";
    // Label do botão [Ok]
    private static final String LBL_OK = "✓ Ok";

    // Cor padrão para o plano de fundo dos botões
    private static final Color BACKGROUND_BUTTON_COLOR = new Color(60, 63, 65);
    // Cor padrão para o primeiro plano dos botões
    private static final Color FOREGROUND_BUTTON_COLOR = Constant.FOREGROUND_COLOR;

    // Construtor privado para impedir instâncias diretas
    private DialogUtils() {
        // Não faz nada
        return;
    }

    /**
     * Cria um diálogo
     * 
     * @param parent Referência para a janela principal
     * @param title  Título da janela de diálogo
     * @param modal  Indica se a janela é um modal
     * @return Objeto JDialog com o diálogo criado
     */
    public static JDialog createDialog(JFrame parent, String title, boolean modal) {
        JDialog dialog = new JDialog(parent, Constant.SYSTEM_NAME + " - " + title, modal);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setIconImage(Constant.SYSTEM_ICON);
        dialog.setLayout(new BorderLayout());

        return dialog;
    }

    /**
     * Cria um separador
     * 
     * @return Objeto JSeparator para o separador
     */
    public static JSeparator createSeparator() {
        JSeparator separator = new JSeparator();
        separator.setForeground(Constant.FOREGROUND_COLOR);
        separator.setPreferredSize(new Dimension(1, 1));

        return separator;
    }

    /**
     * Cria um painel simples
     * 
     * @return Objeto JPanel para o painel simples
     */
    public static JPanel createSimplePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(Constant.BACKGROUND_COLOR);

        return panel;
    }

    /**
     * Cria um painel de botões
     * 
     * @return Objeto JPanel para o painel de botões
     */
    public static JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setBackground(Constant.BACKGROUND_COLOR);

        return panel;
    }

    /**
     * Cria um botão [Cancelar]
     * 
     * @return Objeto JButton do botão [Cancelar]
     */
    public static JButton createCancelButton() {
        return createButton(LBL_CANCEL, KeyEvent.VK_C);
    }

    /**
     * Cria um botão [Ok]
     * 
     * @return Objeto JButton do botão [Ok]
     */
    public static JButton createOkButton() {
        return createButton(LBL_OK, KeyEvent.VK_O);
    }

    /**
     * Cria um botão estilizado
     * 
     * @param caption  Texto do botão
     * @param keyEvent Tecla de atalho para o botão
     * @return Objeto JButton do botão estilizado
     */
    public static JButton createButton(String caption, int keyEvent) {
        Border normalBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Constant.BORDER_NO_FOCUS_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10));
        Border hoverBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Constant.BORDER_WITH_FOCUS_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JButton button = new JButton(caption);
        button.setMnemonic(keyEvent);
        button.setBackground(BACKGROUND_BUTTON_COLOR);
        button.setForeground(FOREGROUND_BUTTON_COLOR);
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
}