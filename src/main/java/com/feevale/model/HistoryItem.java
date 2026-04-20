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
    // Imagem armazenada no histórico
    private BufferedImage image;
    // Operação aplicada à imagem
    private String operation;
    // Detalhes da operação aplicada à imagem
    private String detail;

    /**
     * Construtor de criação de um novo item de histórico
     *
     * @param image     Imagem armazenada no histórico
     * @param operation Operação aplicada à imagem
     * @param detail    Detalhes da operação aplicada à imagem
     */
    public HistoryItem(BufferedImage image, String operation, String detail) {
        this.image = image;
        this.operation = operation;
        this.detail = detail;
    }

    /**
     * Retorna a imagem armazenada no histórico
     * 
     * @return Imagem armazenada no histórico
     */
    public BufferedImage getImage() {
        return image;
    }

    /**
     * Retorna o nome da operação armazenada no histórico
     * 
     * @return Operação aplicada à imagem
     */
    public String getOperation() {
        return operation;
    }

    /**
     * Retorna os detalhes da operação armazenada no histórico
     * 
     * @return Detalhes da operação aplicada à imagem
     */
    public String getDetail() {
        return detail;
    }
}