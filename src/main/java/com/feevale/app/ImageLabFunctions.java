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

package com.feevale.app;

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
     * @return True se salvou com sucesso, false caso contrário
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

    /**
     * Exibe uma descrição com a explicação do sistema
     */
    public void about() {
        new ImageLabAbout(parent).setVisible(true);
    }

    /***********************************************************************************************
     * Funções para os itens do menu 2 - Transformações Geométricas
     ***********************************************************************************************/
    /**
     * Realiza uma translação
     * 
     * @param originalImage Imagem original que será transladada
     * @param displacementX Deslocamento no eixo X
     * @param displacementY Deslocamento no eixo Y
     * @return Imagem transladada
     */
    public BufferedImage translate(BufferedImage originalImage, double displacementX, double displacementY) {
        if (!isImageValid(originalImage))
            return null;

        // Matriz de translação
        double[][] matrixPixel = {
                { 1, 0, displacementX },
                { 0, 1, displacementY },
                { 0, 0, 1 }
        };

        return applyTransformation(originalImage, matrixPixel);
    }

    /**
     * Realiza uma rotação
     * 
     * @param originalImage Imagem original que será rotacionada
     * @param angle         Ângulo para rotação
     * @return Imagem rotacionada
     */
    public BufferedImage rotate(BufferedImage originalImage, double angle) {
        if (!isImageValid(originalImage))
            return null;

        double radius = Math.toRadians(angle);

        // Matriz de rotação
        double[][] matrixPixel = {
                { Math.cos(radius), -Math.sin(radius), 0 },
                { Math.sin(radius), Math.cos(radius), 0 },
                { 0, 0, 1 }
        };

        return applyTransformation(originalImage, matrixPixel);
    }

    /**
     * Realiza um espelhamento horizontal
     * 
     * @param originalImage Imagem original que será espelhada horizontalmente
     * @return Imagem espelhada horizontalmente
     */
    public BufferedImage mirrorHorizontally(BufferedImage originalImage) {
        if (!isImageValid(originalImage))
            return null;

        // Matriz de espelhamento horizontal
        double[][] matrixPixel = {
                { -1, 0, 0 },
                { 0, 1, 0 },
                { 0, 0, 1 }
        };

        return applyTransformation(originalImage, matrixPixel);
    }

    /**
     * Realiza um espelhamento vertical
     * 
     * @param originalImage Imagem original que será espelhada verticalmente
     * @return Imagem espelhada verticalmente
     */
    public BufferedImage mirrorVertically(BufferedImage originalImage) {
        if (!isImageValid(originalImage))
            return null;

        // Matriz de espelhamento vertical
        double[][] matrixPixel = {
                { 1, 0, 0 },
                { 0, -1, 0 },
                { 0, 0, 1 }
        };

        return applyTransformation(originalImage, matrixPixel);
    }

    /**
     * Realiza um escalonamento (aumento ou diminuição)
     * 
     * @param originalImage Imagem original que será escalonada
     * @param proportionX   Proporção de aumento ou diminuição no eixo X
     * @param proportionY   Proporção de aumento ou diminuição no eixo Y
     * @return Imagem escalonada
     */
    public BufferedImage scale(BufferedImage originalImage, double proportionX, double proportionY) {
        if (!isImageValid(originalImage))
            return null;

        // Matriz de escalonamento
        double[][] matrixPixel = {
                { proportionX, 0, 0 },
                { 0, proportionY, 0 },
                { 0, 0, 1 }
        };

        return applyTransformation(originalImage, matrixPixel);
    }

    /**
     * Aplica uma transformação geométrica utilizando backward mapping
     * para evitar buracos (holes) na imagem resultante
     * 
     * @param originalImage Imagem original que será transformada
     * @param T             Matriz de pixels da imagem original
     * @return Imagem transformada
     */
    private BufferedImage applyTransformation(BufferedImage originalImage, double[][] T) {
        if (!isImageValid(originalImage))
            return null;

        // Dimensões da imagem original
        int widthX = originalImage.getWidth();
        int heightY = originalImage.getHeight();

        // Cria a imagem transformada como uma cópia da imagem original
        BufferedImage transformedImage = new BufferedImage(widthX, heightY, originalImage.getType());

        // Centro da imagem original
        double halfX = widthX / 2.0;
        double halfY = heightY / 2.0;

        // Elementos da matriz de transformação
        double elementA = T[0][0];
        double elementB = T[0][1];
        double elementC = T[1][0];
        double elementD = T[1][1];
        double elementE = T[0][2];
        double elementF = T[1][2];

        // Determinante da matriz
        double detT = elementA * elementD - elementB * elementC;

        // Elementos da matriz inversa
        double elementIA = elementD / detT;
        double elementIB = -elementB / detT;
        double elementIC = -elementC / detT;
        double elementID = elementA / detT;
        double elementIE = (elementB * elementF - elementD * elementE) / detT;
        double elementIF = (elementC * elementE - elementA * elementF) / detT;

        // Pré-cálculo para reduzir operações dentro do loop
        double offsetX = elementIE + halfX;
        double offsetY = elementIF + halfY;

        // Percorre os pixels da imagem de destino
        for (int y = 0; y < heightY; y++) {
            // Ajusta a coordenada Y para o centro da imagem
            double tmpY = y - halfY;
            for (int x = 0; x < widthX; x++) {
                // Ajusta a coordenada X para o centro da imagem
                double tmpX = x - halfX;

                // Aplica a transformação inversa para descobrir a posição correspondente na
                // imagem original
                int srcX = (int) Math.round(elementIA * tmpX + elementIB * tmpY + offsetX);
                int srcY = (int) Math.round(elementIC * tmpX + elementID * tmpY + offsetY);

                // Verifica se o pixel calculado está dentro da imagem original
                if (srcX >= 0 && srcX < widthX && srcY >= 0 && srcY < heightY) {
                    // Copia o valor RGB da imagem original na imagem transformada
                    transformedImage.setRGB(x, y, originalImage.getRGB(srcX, srcY));
                }
            }
        }

        return transformedImage;
    }

    /***********************************************************************************************
     * Funções para os itens do menu 3 - Filtros
     ***********************************************************************************************/
    /**
     * Converte a imagem para escala de cinza
     * 
     * @param originalImage Imagem original que será aplicada a escala de cinza
     * @param weightR       Peso da cor Red
     * @param weightG       Peso da cor Green
     * @param weightB       Peso da cor Blue
     * @return Imagem com a escala de cinza aplicada
     */
    public BufferedImage grayscale(BufferedImage originalImage, double weightR, double weightG, double weightB) {
        if (!isImageValid(originalImage))
            return null;

        // Dimensões da imagem original
        int widthX = originalImage.getWidth();
        int heightY = originalImage.getHeight();

        // Cria a imagem transformada como uma cópia da imagem original
        BufferedImage transformedImage = new BufferedImage(widthX, heightY, originalImage.getType());

        // Percorre os pixels da imagem de origem
        for (int y = 0; y < heightY; y++) {
            for (int x = 0; x < widthX; x++) {
                // Encontra os valores RGB do pixel
                int rgb = originalImage.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                // Encontra o valor na escala de cinza do pixel
                int gray = 0;
                if (weightR == 0 && weightG == 0 && weightB == 0) {
                    gray = (int) (r + g + b);
                } else {
                    gray = (int) (weightR * r + weightG * g + weightB * b);
                }
                gray /= 3;

                // Seta o novo RGB do pixel
                int newRGB = (gray << 16) | (gray << 8) | gray;
                transformedImage.setRGB(x, y, newRGB);
            }
        }

        return transformedImage;
    }

    /**
     * Ajusta o brilho da imagem
     * 
     * @param originalImage Imagem original que será aplicado o brilho
     * @param brightness    Valor de brilho (-255 a +255)
     * @return Imagem com brilho ajustado
     */
    public BufferedImage brightness(BufferedImage originalImage, int brightness) {
        if (!isImageValid(originalImage))
            return null;

        return applyContrastBrightness(originalImage, 1, brightness);
    }

    /**
     * Ajusta o contraste da imagem
     * 
     * @param originalImage Imagem original que será aplicado o contraste
     * @param contrast      Fator de contraste (ex: 1.0 = normal, > 1 aumenta, < 1
     *                      diminui)
     * @return Imagem com contraste ajustado
     */
    public BufferedImage contrast(BufferedImage originalImage, double contrast) {
        if (!isImageValid(originalImage))
            return null;

        return applyContrastBrightness(originalImage, contrast, 0);
    }

    /**
     * Aplica o filtro de contraste e brilho
     * 
     * Obs.: Se o contraste for 1, o contraste não é alterado
     * Obs.: Se o brilho for 0, o brilho não é alterado
     * 
     * @param originalImage Imagem original que será transformada
     * @param contrast      Fator de contraste
     * @param brightness    Valor de brilho
     * @return Imagem transformada
     */
    public BufferedImage applyContrastBrightness(BufferedImage originalImage, double contrast, int brightness) {
        if (!isImageValid(originalImage))
            return null;

        // Dimensões da imagem original
        int widthX = originalImage.getWidth();
        int heightY = originalImage.getHeight();

        // Cria a imagem transformada como uma cópia da imagem original
        BufferedImage transformedImage = new BufferedImage(widthX, heightY, originalImage.getType());

        // Percorre os pixels da imagem de origem
        for (int y = 0; y < heightY; y++) {
            for (int x = 0; x < widthX; x++) {
                // Encontra os valores RGB do pixel
                int rgb = originalImage.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                // Aplica a fórmula do brilho e do contraste
                r = limitValue((int) (contrast * r + brightness));
                g = limitValue((int) (contrast * g + brightness));
                b = limitValue((int) (contrast * b + brightness));

                // Seta o novo RGB do pixel
                int newRGB = (r << 16) | (g << 8) | b;
                transformedImage.setRGB(x, y, newRGB);
            }
        }

        return transformedImage;
    }

    /**
     * Valor do ajuste no RGB do pixel
     * 
     * @param value Valor inicial do ajuste no RGB do pixel
     * @return Valor final do ajuste no RGB do pixel
     */
    private int limitValue(int value) {
        if (value > 255) return 255;
        if (value < 0) return 0;
        return value;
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
     * @return True se a imagem for válida, false caso contrário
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
