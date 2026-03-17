/*
**===========================================================================
**  @file    ImagePanel.java
**  @author  Eduardo Lorscheiter
**  @class   Processamento Digital de Imagens
**  @date    Fevereiro/2026 a Junho/2026
**  @version 1.0
**  @brief   Trabalho 1 - Sistema de Processamento Digital de Imagens
**===========================================================================
*/

package com.feevale.ui.panel;

import java.awt.BorderLayout;
import java.awt.Color;

import javax.swing.BorderFactory;

import com.feevale.ui.border.RoundedBorder;

public class ImagePanel extends RoundedPanel {
    /**
     * Construtor do painel de imagem
     *
     * @param title  Título exibido na borda do painel
     * @param radius Raio de arredondamento dos cantos do painel
     */
    public ImagePanel(String title, int radius) {
        super(radius, Color.BLACK);
        setLayout(new BorderLayout());
        setBorder(
                BorderFactory.createTitledBorder(
                        new RoundedBorder(radius, Color.DARK_GRAY, 2),
                        title,
                        0,
                        0,
                        null,
                        Color.WHITE));
    }
}