/*
**===========================================================================
**  @file    RoundedPanel.java
**  @author  Eduardo Lorscheiter
**  @class   Processamento Digital de Imagens
**  @date    Fevereiro/2026 a Junho/2026
**  @version 1.0
**  @brief   Trabalho 1 - Sistema de Processamento Digital de Imagens
**===========================================================================
*/

package com.feevale.ui.panel;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

public class RoundedPanel extends JPanel {
    // Raio de arredondamento dos cantos do painel
    private int radius;
    // Cor de fundo do painel
    private Color backgroundColor;

    /**
     * Construtor do painel arredondado
     *
     * @param radius          Raio de arredondamento dos cantos do painel
     * @param backgroundColor Cor de fundo do painel
     */
    public RoundedPanel(int radius, Color backgroundColor) {
        this.radius = radius;
        this.backgroundColor = backgroundColor;
        setOpaque(false);
    }

    /**
     * Desenha o conteúdo visual do painel
     *
     * @param g Contexto gráfico
     */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(backgroundColor);
        g2.fillRoundRect(
                0,
                0,
                getWidth(),
                getHeight(),
                radius,
                radius);
        g2.dispose();

        super.paintComponent(g);
    }
}
