/*
**===========================================================================
**  @file    DebugBuilder.java
**  @author  Eduardo Lorscheiter
**  @class   Processamento Digital de Imagens
**  @date    Fevereiro/2026 a Junho/2026
**  @version 1.0
**  @brief   Trabalho 1 - Sistema de Processamento Digital de Imagens
**===========================================================================
*/

package com.feevale.util;

import javax.swing.JFrame;

public class DebugBuilder {
    // Referência para a janela principal
    private JFrame parent;

    private final StringBuilder builder = new StringBuilder();
    private final boolean enabled;

    /**
     * Cria uma nova instância do gerador de debug.
     *
     * @param parent  Referência para a janela principal
     * @param enabled Define se as mensagens de depuração devem ser registradas
     */
    public DebugBuilder(JFrame parent, boolean enabled) {
        this.parent = parent;
        this.enabled = enabled;
        separator();
    }

    /**
     * Adiciona um valor ao log de depuração
     *
     * @param value Valor a ser adicionado
     */
    public void append(int value) {
        if (enabled)
            builder.append(String.valueOf(value));
    }

    /**
     * Adiciona um valor ao log de depuração seguido de uma quebra de linha
     *
     * @param value Valor a ser adicionado
     */
    public void appendLine(int value) {
        if (enabled)
            builder.append(String.valueOf(value)).append("\n");
    }

    /**
     * Adiciona um valor ao log de depuração
     *
     * @param value Valor a ser adicionado
     */
    public void append(double value) {
        if (enabled)
            builder.append(String.valueOf(value));
    }

    /**
     * Adiciona um valor ao log de depuração seguido de uma quebra de linha
     *
     * @param value Valor a ser adicionado
     */
    public void appendLine(double value) {
        if (enabled)
            builder.append(String.valueOf(value)).append("\n");
    }

    /**
     * Adiciona um texto ao log de depuração
     *
     * @param text Texto a ser adicionado
     */
    public void append(String text) {
        if (enabled)
            builder.append(text);
    }

    /**
     * Adiciona um texto ao log de depuração seguido de uma quebra de linha
     *
     * @param text Texto a ser adicionado
     */
    public void appendLine(String text) {
        if (enabled)
            builder.append(text).append("\n");
    }

    /**
     * Adiciona um separador visual ao log de depuração
     *
     * O separador auxilia na organização e leitura das informações geradas
     */
    public void separator() {
        if (enabled)
            builder.append("-----------------------------------\n");
    }

    /**
     * Verifica se o modo de depuração está habilitado
     *
     * @return True se o debug estiver habilitado, false caso contrário
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Exibe todo o conteúdo de debug acumulado
     */
    public void show() {
        if (enabled) {
            Message.showInfo(parent, " - Debug", builder.toString());
        }
    }
}