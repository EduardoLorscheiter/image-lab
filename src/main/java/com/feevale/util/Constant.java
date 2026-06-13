/*
**===========================================================================
**  @file    Constant.java
**  @author  Eduardo Lorscheiter
**  @class   Processamento Digital de Imagens
**  @date    Fevereiro/2026 a Junho/2026
**  @version 1.0
**  @brief   Trabalho 1 - Sistema de Processamento Digital de Imagens
**===========================================================================
*/

package com.feevale.util;

import java.awt.Color;
import java.awt.Image;

import javax.swing.ImageIcon;

public class Constant {
    // Nome do sistema
    public static final String SYSTEM_NAME = "ImageLab®";
    // Nome do autor
    public static final String AUTHOR_NAME = "Autor: Eduardo Lorscheiter (0401876)";
    // Ícone do sistema
    public static final Image SYSTEM_ICON = new ImageIcon(Constant.class.getResource("/images/ImageLab.png")).getImage();

    // Valor máximo para pixels em imagens RGB
    public static final int MAX_PIXEL_VALUE = 255;
    // Valor médio para pixels em imagens RGB
    public static final int MID_PIXEL_VALUE = (int) Math.ceil(Constant.MAX_PIXEL_VALUE / 2.0);
    // Valor mínimo para pixels em imagens RGB
    public static final int MIN_PIXEL_VALUE = 0;

    // Cor padrão para o plano de fundo
    public static final Color BACKGROUND_COLOR = Color.DARK_GRAY;
    // Cor padrão para o primeiro plano
    public static final Color FOREGROUND_COLOR = Color.WHITE;

    // Cor padrão para borda de objetos sem foco
    public static final Color BORDER_NO_FOCUS_COLOR = Color.GRAY;
    // Cor padrão para borda de objetos com foco
    public static final Color BORDER_WITH_FOCUS_COLOR = FOREGROUND_COLOR;

    // Construtor privado para impedir instâncias diretas
    private Constant() {
        // Não faz nada
        return;
    }
}