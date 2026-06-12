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

import java.awt.Component;

import javax.swing.JDialog;
import javax.swing.JOptionPane;

public final class Message {
    // Construtor privado para impedir instâncias diretas
    private Message() {
        // Não faz nada
        return;
    }

    /**
     * Exibe uma mensagem informativa em uma caixa de diálogo
     *
     * @param parent  Componente pai da janela de diálogo
     * @param title   Título complementar exibido na barra da janela
     * @param message Mensagem que será apresentada
     */
    public static void showInfo(Component parent, String title, String message) {
        if (title == null)
            title = " - Informação";

        JOptionPane optionPane = new JOptionPane(message, JOptionPane.INFORMATION_MESSAGE);
        JDialog dialog = optionPane.createDialog(parent, Constant.SYSTEM_NAME + title);
        dialog.setIconImage(Constant.SYSTEM_ICON);
        dialog.setVisible(true);
    }
}