/*
**===========================================================================
**  @file    ImageLabFunctions.java
**  @author  Eduardo Lorscheiter
**  @class   Processamento Digital de Imagens
**  @date    Fevereiro/2026 a Junho/2026
**  @version 1.0
**  @brief   Trabalho 1 - Sistema de Processamento Digital de Imagens
**===========================================================================
*/

package com.feevale;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ImageLabFunctions {
    // Referência para a janela principal
    private JFrame parent;

    /**
     * Construtor da classe de funções do ImageLab
     * 
     * @param parent Referência para a janela principal
     */
    public ImageLabFunctions(JFrame parent) {
        this.parent = parent;
    }

    /***********************************************************************************************
     * Funções para os itens do menu 1 - Arquivo
     ***********************************************************************************************/
    /**
     * Seleciona uma imagem pelo explorador de arquivos
     *
     * @return Imagem selecionada ou null se nenhuma imagem for escolhida
     */
    public BufferedImage openImage() {
        // Abre o JFileChooser na pasta "images" do projeto
        File imagesDir = new File("images");
        JFileChooser fileChooser = new JFileChooser(imagesDir);
        fileChooser.setDialogTitle("Selecionar imagem");

        // Define os filtros para os tipos de arquivos de imagem suportados
        FileNameExtensionFilter filter = new FileNameExtensionFilter(
                "Imagens (*.png, *.jpg, *.jpeg, *.bmp)",
                "png", "jpg", "jpeg", "bmp");
        fileChooser.setFileFilter(filter);

        fileChooser.setAcceptAllFileFilterUsed(false);
        if (fileChooser.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = fileChooser.getSelectedFile();
                return ImageIO.read(file);
            } catch (IOException e) {
                showMessage("Erro ao abrir imagem.");
            }
        }

        return null;
    }

    /**
     * Salva uma imagem pelo explorador de arquivos
     *
     * @param originalImage Imagem que será salva
     * @return true se salvou com sucesso, false caso contrário
     */
    public boolean saveImage(BufferedImage originalImage) {
        if (!isImageValid(originalImage))
            return false;

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Salvar imagem");

        // Define o filtro para PNG
        FileNameExtensionFilter filter = new FileNameExtensionFilter("PNG Images", "png");
        fileChooser.setFileFilter(filter);

        if (fileChooser.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            // Garante que o arquivo tenha extensão .png
            if (!fileToSave.getName().toLowerCase().endsWith(".png")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".png");
            }

            try {
                ImageIO.write(originalImage, "png", fileToSave);
                showMessage("Imagem salva com sucesso!");
                return true;
            } catch (IOException e) {
                showMessage("Erro ao salvar imagem.");
                e.printStackTrace();
                return false;
            }
        }

        return false;
    }

    public void about(BufferedImage originalImage) {
        showMessage("Sobre");
    }

    /***********************************************************************************************
     * Funções para os itens do menu 2 - Transformações Geométricas
     ***********************************************************************************************/
    public BufferedImage translate(BufferedImage originalImage) {
        if (!isImageValid(originalImage))
            return null;

        showMessage("Transladar");
        return null;
    }

    public BufferedImage rotate(BufferedImage originalImage) {
        if (!isImageValid(originalImage))
            return null;

        showMessage("Rotacionar");
        return null;
    }

    public BufferedImage mirror(BufferedImage originalImage) {
        if (!isImageValid(originalImage))
            return null;

        showMessage("Espelhar");
        return null;
    }

    public BufferedImage enlarge(BufferedImage originalImage) {
        if (!isImageValid(originalImage))
            return null;

        showMessage("Aumentar");
        return null;
    }

    public BufferedImage reduce(BufferedImage originalImage) {
        if (!isImageValid(originalImage))
            return null;

        showMessage("Diminuir");
        return null;
    }

    /***********************************************************************************************
     * Funções para os itens do menu 3 - Filtros
     ***********************************************************************************************/
    public BufferedImage grayscale(BufferedImage originalImage) {
        if (!isImageValid(originalImage))
            return null;

        showMessage("Grayscale");
        return null;
    }

    public BufferedImage lowPass(BufferedImage originalImage) {
        if (!isImageValid(originalImage))
            return null;

        showMessage("Passa Baixa");
        return null;
    }

    public BufferedImage highPass(BufferedImage originalImage) {
        if (!isImageValid(originalImage))
            return null;

        showMessage("Passa Alta");
        return null;
    }

    public BufferedImage threshold(BufferedImage originalImage) {
        if (!isImageValid(originalImage))
            return null;

        showMessage("Threshold");
        return null;
    }

    /***********************************************************************************************
     * Funções para os itens do menu 4 - Morfologia Matemática
     ***********************************************************************************************/
    public BufferedImage dilation(BufferedImage originalImage) {
        if (!isImageValid(originalImage))
            return null;

        showMessage("Dilatação");
        return null;
    }

    public BufferedImage erosion(BufferedImage originalImage) {
        if (!isImageValid(originalImage))
            return null;

        showMessage("Erosão");
        return null;
    }

    public BufferedImage opening(BufferedImage originalImage) {
        if (!isImageValid(originalImage))
            return null;

        showMessage("Abertura");
        return null;
    }

    public BufferedImage closing(BufferedImage originalImage) {
        if (!isImageValid(originalImage))
            return null;

        showMessage("Fechamento");
        return null;
    }

    public BufferedImage thinning(BufferedImage originalImage) {
        if (!isImageValid(originalImage))
            return null;

        showMessage("Afinamento");
        return null;
    }

    /***********************************************************************************************
     * Funções para os itens do menu 5 - Extração de Características
     ***********************************************************************************************/
    public BufferedImage challenge(BufferedImage originalImage) {
        if (!isImageValid(originalImage))
            return null;

        showMessage("Desafio");
        return null;
    }

    /***********************************************************************************************
     * Funções gerais
     ***********************************************************************************************/
    /**
     * Valida se existe imagem carregada
     * 
     * @param image Imagem a ser validada
     * @return true se a imagem for válida, false caso contrário
     */
    private boolean isImageValid(BufferedImage image) {
        if (image == null) {
            showMessage("Nenhuma imagem carregada.");
            return false;
        }
        return true;
    }

    /**
     * Mensagem de informação para o usuário
     * 
     * @param message Texto da mensagem a ser exibida
     */
    private void showMessage(String message) {
        JOptionPane.showMessageDialog(parent, message, "Informação", JOptionPane.INFORMATION_MESSAGE);
    }
}
