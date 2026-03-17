/*
**===========================================================================
**  @file    RoundedBorder.java
**  @author  Eduardo Lorscheiter
**  @class   Processamento Digital de Imagens
**  @date    Fevereiro/2026 a Junho/2026
**  @version 1.0
**  @brief   Trabalho 1 - Sistema de Processamento Digital de Imagens
**===========================================================================
*/

package com.feevale.ui.border;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.border.AbstractBorder;

public class RoundedBorder extends AbstractBorder {
    // Raio de arredondamento dos cantos da borda
    private final int radius;
    // Cor da borda
    private final Color color;
    // Espessura da borda
    private final int thickness;

    /**
     * Construtor da borda arredondada
     *
     * @param radius    Raio de arredondamento dos cantos da borda
     * @param color     Cor da borda
     * @param thickness Espessura da borda em pixels
     */
    public RoundedBorder(int radius, Color color, int thickness) {
        this.radius = radius;
        this.color = color;
        this.thickness = thickness;
    }

    /**
     * Desenha a borda do componente
     *
     * @param c      Componente ao qual a borda pertence
     * @param g      Contexto gráfico
     * @param x      Posição X inicial
     * @param y      Posição Y inicial
     * @param width  Largura da área da borda
     * @param height Altura da área da borda
     */
    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(thickness));
        int offset = thickness / 2;
        g2.drawRoundRect(
                x + offset,
                y + offset,
                width - thickness,
                height - thickness,
                radius,
                radius);
        g2.dispose();
    }

    /**
     * Define o espaçamento interno (insets) da borda
     *
     * @param c Componente ao qual a borda pertence
     * @return Insets representando o espaçamento interno
     */
    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(
                thickness + 8,
                thickness + 8,
                thickness + 8,
                thickness + 8);
    }
}