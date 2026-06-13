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
import com.feevale.util.Constant;

public class ImagePanel extends RoundedPanel {
    // Cor do painel
    private static final Color PANEL_COLOR = Color.BLACK;
    // Cor da borda
    private static final Color BORDER_COLOR = Color.DARK_GRAY;
    // Cor do título da borda
    private static final Color TITLE_BORDER_COLOR = Constant.FOREGROUND_COLOR;

    /**
     * Construtor do painel de imagem
     *
     * @param title  Título exibido na borda do painel
     * @param radius Raio de arredondamento do painel
     */
    public ImagePanel(String title, int radius) {
        super(PANEL_COLOR, radius);
        setLayout(new BorderLayout());
        setBorder(
                BorderFactory.createTitledBorder(
                        new RoundedBorder(BORDER_COLOR, radius, 2),
                        title,
                        0,
                        0,
                        null,
                        TITLE_BORDER_COLOR));
    }
}