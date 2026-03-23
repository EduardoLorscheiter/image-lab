/*
**===========================================================================
**  @file    NumericFilter.java
**  @author  Eduardo Lorscheiter
**  @class   Processamento Digital de Imagens
**  @date    Fevereiro/2026 a Junho/2026
**  @version 1.0
**  @brief   Trabalho 1 - Sistema de Processamento Digital de Imagens
**===========================================================================
*/

package com.feevale.util;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class NumericFilter extends DocumentFilter {
    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
            throws BadLocationException {

        String newText = new StringBuilder(fb.getDocument().getText(0, fb.getDocument().getLength()))
                .insert(offset, string)
                .toString();

        if (isValid(newText)) {
            super.insertString(fb, offset, string, attr);
        }
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
            throws BadLocationException {

        String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
        String newText = new StringBuilder(currentText)
                .replace(offset, offset + length, text)
                .toString();

        if (isValid(newText)) {
            super.replace(fb, offset, length, text, attrs);
        }
    }

    /**
     * Valida se o texto informado representa um número válido de acordo
     * com o padrão definido (inteiro ou decimal, positivo ou negativo)
     *
     * @param text Texto a ser validado
     * @return True se for um número válido ou uma entrada parcial válida
     */
    private boolean isValid(String text) {
        return text.matches("-?\\d*(\\.\\d*)?");
    }
}