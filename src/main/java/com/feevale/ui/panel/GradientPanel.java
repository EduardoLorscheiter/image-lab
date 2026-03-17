/*
**===========================================================================
**  @file    GradientPanel.java
**  @author  Eduardo Lorscheiter
**  @class   Processamento Digital de Imagens
**  @date    Fevereiro/2026 a Junho/2026
**  @version 1.0
**  @brief   Trabalho 1 - Sistema de Processamento Digital de Imagens
**===========================================================================
*/

package com.feevale.ui.panel;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

public class GradientPanel extends JPanel {
    // Cor aplicada na região superior do painel
    private Color colorTop;
    // Cor aplicada na região inferior do painel
    private Color colorBottom;

    /**
     * Construtor do painel com degradê vertical
     *
     * @param colorTop    Cor inicial do degradê (topo)
     * @param colorBottom Cor final do degradê (base)
     */
    public GradientPanel(Color colorTop, Color colorBottom) {
        this.colorTop = colorTop;
        this.colorBottom = colorBottom;
        setOpaque(false);
    }

    /**
     * Renderiza o fundo em degradê
     *
     * @param g Contexto gráfico
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        GradientPaint gradient = new GradientPaint(
                0, 0, colorTop,
                0, getHeight(), colorBottom);
        g2.setPaint(gradient);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    };
}