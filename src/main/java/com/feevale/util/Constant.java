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

import java.awt.Image;

import javax.swing.ImageIcon;

public class Constant {
    // Nome do sistema
    public static final String SYSTEM_NAME = "ImageLab®";
    // Nome do autor
    public static final String AUTHOR_NAME = "Autor: Eduardo Lorscheiter (0401876)";
    // Ícone do sistema
    public static final Image SYSTEM_ICON = new ImageIcon(Constant.class.getResource("/images/ImageLab.png")).getImage();

    // Construtor privado para impedir instâncias diretas
    private Constant() {
        // Não faz nada
        return;
    }
}