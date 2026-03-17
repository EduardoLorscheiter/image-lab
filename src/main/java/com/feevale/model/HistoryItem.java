/*
**===========================================================================
**  @file    HistoryItem.java
**  @author  Eduardo Lorscheiter
**  @class   Processamento Digital de Imagens
**  @date    Fevereiro/2026 a Junho/2026
**  @version 1.0
**  @brief   Trabalho 1 - Sistema de Processamento Digital de Imagens
**===========================================================================
*/

package com.feevale.model;

import java.awt.image.BufferedImage;

public class HistoryItem {
    // Imagem a ser armazenada no histórico
    private BufferedImage image;
    // Nome da operação aplicada à imagem
    private String operation;

     /**
     *  Construtor de criação de um novo item de histórico
     *
     * @param image     Imagem a ser armazenada no histórico
     * @param operation Nome da operação aplicada à imagem
     */
    public HistoryItem(BufferedImage image, String operation) {
        this.image = image;
        this.operation = operation;
    }

    /**
     * Retorna a imagem armazenada no histórico
     * 
     * @return Imagem a ser armazenada no histórico
     */
    public BufferedImage getImage() {
        return image;
    }

    /**
     * Retorna o nome da operação armazenada no histórico
     * 
     * @return Nome da operação aplicada à imagem
     */
    public String getOperation() {
        return operation;
    }
}