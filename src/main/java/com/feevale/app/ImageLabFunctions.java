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
import java.util.Arrays;

import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.feevale.util.Constant;

public class ImageLabFunctions {
    // Referência para a janela principal
    private JFrame parent;

    // Tipos de espelhamento
    public enum MirrorType {
        HORIZONTALLY,
        VERTICALLY
    }

    // Tipos de filtro passa baixa
    public enum LowPassFilterType {
        MEAN,
        MODE,
        MEDIAN,
        GAUSSIAN
    }

    // Tipos de filtro passa alta
    public enum HighPassFilterType {
        ROBERTS,
        SOBEL,
        KIRSCH,
        ROBINSON,
        MARR_HILDRETH,
        CANNY
    }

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
        fileChooser.setDialogTitle(Constant.SYSTEM_NAME + " - Selecionar imagem");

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
     * @param image Imagem que será salva
     * @return True se salvou com sucesso, false caso contrário
     */
    public boolean saveImage(BufferedImage image) {
        if (!isImageValid(image))
            return false;

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle(Constant.SYSTEM_NAME + " - Salvar imagem");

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
                ImageIO.write(image, "png", fileToSave);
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
     * Realiza uma translação em imagem
     * 
     * @param originalImage Imagem original que será transladada
     * @param displacementX Deslocamento no eixo X
     * @param displacementY Deslocamento no eixo Y
     * @return Imagem transladada
     */
    public BufferedImage translate(BufferedImage originalImage, double displacementX, double displacementY) {
        // Matriz de translação
        double[][] matrix = {
                { 1, 0, displacementX },
                { 0, 1, displacementY },
                { 0, 0, 1 }
        };

        return applyGeometricTransformation(originalImage, matrix);
    }

    /**
     * Realiza uma rotação em imagem
     * 
     * @param originalImage Imagem original que será rotacionada
     * @param angle         Ângulo para rotação
     * @return Imagem rotacionada
     */
    public BufferedImage rotate(BufferedImage originalImage, double angle) {
        // Matriz de rotação
        double radius = Math.toRadians(angle);
        double[][] matrix = {
                { Math.cos(radius), -Math.sin(radius), 0 },
                { Math.sin(radius), Math.cos(radius), 0 },
                { 0, 0, 1 }
        };

        return applyGeometricTransformation(originalImage, matrix);
    }

    /**
     * Realiza um espelhamento em imagem
     * 
     * @param originalImage Imagem original que será espelhada
     * @param mirrorType    Tipo de espelhamento (Horizontal ou Vertical)
     * @return Imagem espelhada
     */
    public BufferedImage mirror(BufferedImage originalImage, MirrorType mirrorType) {
        switch (mirrorType) {
            case HORIZONTALLY:
                return mirrorHorizontally(originalImage);
            case VERTICALLY:
                return mirrorVertically(originalImage);
            default:
                return originalImage;
        }
    }

    /**
     * Realiza um espelhamento horizontal em imagem
     * 
     * @param originalImage Imagem original que será espelhada horizontalmente
     * @return Imagem espelhada horizontalmente
     */
    private BufferedImage mirrorHorizontally(BufferedImage originalImage) {
        // Matriz de espelhamento horizontal
        double[][] matrix = {
                { -1, 0, 0 },
                { 0, 1, 0 },
                { 0, 0, 1 }
        };

        return applyGeometricTransformation(originalImage, matrix);
    }

    /**
     * Realiza um espelhamento vertical em imagem
     * 
     * @param originalImage Imagem original que será espelhada verticalmente
     * @return Imagem espelhada verticalmente
     */
    private BufferedImage mirrorVertically(BufferedImage originalImage) {
        // Matriz de espelhamento vertical
        double[][] matrix = {
                { 1, 0, 0 },
                { 0, -1, 0 },
                { 0, 0, 1 }
        };

        return applyGeometricTransformation(originalImage, matrix);
    }

    /**
     * Realiza um escalonamento (aumento ou diminuição) em imagem
     * 
     * @param originalImage Imagem original que será escalonada
     * @param proportionX   Proporção de aumento ou diminuição no eixo X
     * @param proportionY   Proporção de aumento ou diminuição no eixo Y
     * @return Imagem escalonada
     */
    public BufferedImage scale(BufferedImage originalImage, double proportionX, double proportionY) {
        // Matriz de escalonamento
        double[][] matrix = {
                { proportionX, 0, 0 },
                { 0, proportionY, 0 },
                { 0, 0, 1 }
        };

        return applyGeometricTransformation(originalImage, matrix);
    }

    /**
     * Aplica uma transformação geométrica em imagem
     * 
     * Obs.: Utiliza backward mapping para evitar buracos na imagem resultante
     * 
     * @param originalImage Imagem original que será transformada
     * @param T             Matriz da transformação geométrica a ser aplicada
     * @return Imagem transformada
     */
    private BufferedImage applyGeometricTransformation(BufferedImage originalImage, double[][] T) {
        if (!isImageValid(originalImage))
            return null;

        // Dimensões da imagem original
        int widthX = originalImage.getWidth();
        int heightY = originalImage.getHeight();

        // Cria a imagem como cópia da imagem original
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
     * Aplica o filtro de escala de cinza em imagem
     * 
     * @param originalImage Imagem original que será aplicada a escala de cinza
     * @param weightR       Peso da cor Red (vermelho)
     * @param weightG       Peso da cor Green (verde)
     * @param weightB       Peso da cor Blue (azul)
     * @return Imagem com a escala de cinza aplicada
     */
    public BufferedImage grayscale(BufferedImage originalImage, double weightR, double weightG, double weightB) {
        if (!isImageValid(originalImage))
            return null;

        // Dimensões da imagem original
        int widthX = originalImage.getWidth();
        int heightY = originalImage.getHeight();

        // Cria a imagem como cópia da imagem original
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
                int gray = (int) (weightR * r + weightG * g + weightB * b) / 3;

                // Seta o novo RGB do pixel
                int newRGB = (getAlpha(rgb) << 24) | (gray << 16) | (gray << 8) | gray;
                transformedImage.setRGB(x, y, newRGB);
            }
        }

        return transformedImage;
    }

    /**
     * Aplica o filtro de contraste em imagem
     * 
     * @param originalImage Imagem original que será aplicado o contraste
     * @param contrast      Fator de contraste (ex: 1.0 = normal, > 1 aumenta, < 1
     *                      diminui)
     * @return Imagem com o contraste ajustado
     */
    public BufferedImage contrast(BufferedImage originalImage, double contrast) {
        return applyContrastBrightnessFilter(originalImage, contrast, 0);
    }

    /**
     * Aplica o filtro de brilho em imagem
     * 
     * @param originalImage Imagem original que será aplicado o brilho
     * @param brightness    Valor de brilho (-255 a +255)
     * @return Imagem com o brilho ajustado
     */
    public BufferedImage brightness(BufferedImage originalImage, int brightness) {
        return applyContrastBrightnessFilter(originalImage, 1, brightness);
    }

    /**
     * Aplica o filtro de contraste e brilho em imagem
     * 
     * Obs.: Se o contraste for 1, o contraste não é alterado
     * Obs.: Se o brilho for 0, o brilho não é alterado
     * 
     * @param originalImage Imagem original que será transformada
     * @param contrast      Fator de contraste
     * @param brightness    Valor de brilho
     * @return Imagem transformada
     */
    private BufferedImage applyContrastBrightnessFilter(BufferedImage originalImage, double contrast, int brightness) {
        if (!isImageValid(originalImage))
            return null;

        // Dimensões da imagem original
        int widthX = originalImage.getWidth();
        int heightY = originalImage.getHeight();

        // Cria a imagem como cópia da imagem original
        BufferedImage transformedImage = new BufferedImage(widthX, heightY, originalImage.getType());

        // Percorre os pixels da imagem de origem
        for (int y = 0; y < heightY; y++) {
            for (int x = 0; x < widthX; x++) {
                // Encontra os valores RGB do pixel
                int rgb = originalImage.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                // Aplica a fórmula do contraste e do brilho
                r = limitValue((int) (contrast * r + brightness));
                g = limitValue((int) (contrast * g + brightness));
                b = limitValue((int) (contrast * b + brightness));

                // Seta o novo RGB do pixel
                int newRGB = (getAlpha(rgb) << 24) | (r << 16) | (g << 8) | b;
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
        if (value > Constant.MAX_PIXEL_VALUE)
            return Constant.MAX_PIXEL_VALUE;
        if (value < Constant.MIN_PIXEL_VALUE)
            return Constant.MIN_PIXEL_VALUE;
        return value;
    }

    /**
     * Aplica o filtro passa baixa em imagem
     * 
     * @param originalImage Imagem original que será aplicado o filtro passa baixa
     * @param filterType    Tipo de filtro passa baixa (Média, Moda, Mediana ou
     *                      Gaussiano)
     * @return Imagem com filtro passa baixa aplicado
     */
    public BufferedImage lowPass(BufferedImage originalImage, LowPassFilterType filterType) {
        BufferedImage grayImage = ensureGray(originalImage);

        switch (filterType) {
            case MEAN:
                return meanLowPassFilter(grayImage);
            case MODE:
                return modeLowPassFilter(grayImage);
            case MEDIAN:
                return medianLowPassFilter(grayImage);
            case GAUSSIAN:
                return gaussianLowPassFilter(grayImage);
            default:
                return originalImage;
        }
    }

    /**
     * Aplica o filtro passa baixa da média em imagem
     * 
     * @param grayImage Imagem em tons de cinza que será aplicado o filtro
     * @return Imagem com filtro passa baixa da média aplicado
     */
    private BufferedImage meanLowPassFilter(BufferedImage grayImage) {
        // Máscara da média
        int[][] mask = {
                { 1, 1, 1 },
                { 1, 1, 1 },
                { 1, 1, 1 }
        };

        return applyMeanGaussianLowPassFilter(grayImage, mask, 9);
    }

    /**
     * Aplica o filtro passa baixa da moda em imagem
     * 
     * @param grayImage Imagem em tons de cinza que será aplicado o filtro
     * @return Imagem com filtro passa baixa da moda aplicado
     */
    private BufferedImage modeLowPassFilter(BufferedImage grayImage) {
        if (!isImageValid(grayImage))
            return null;

        // Dimensões da imagem original
        int widthX = grayImage.getWidth();
        int heightY = grayImage.getHeight();

        // Cria a imagem como cópia da imagem original
        BufferedImage transformedImage = new BufferedImage(widthX, heightY, grayImage.getType());

        // Percorre os pixels da imagem de origem
        // Obs.: Pula as bordas para evitar acessar pixels fora da imagem
        for (int y = 1; y < heightY - 1; y++) {
            for (int x = 1; x < widthX - 1; x++) {
                // Calcula a moda dos valores da vizinhança
                int[] values = getNeighborhoodValues(grayImage, y, x);
                int mode = getMode(values);

                // Seta o novo RGB do pixel
                int rgb = grayImage.getRGB(x, y);
                int newRGB = (getAlpha(rgb) << 24) | (mode << 16) | (mode << 8) | mode;
                transformedImage.setRGB(x, y, newRGB);
            }
        }

        return transformedImage;
    }

    /**
     * Retorna o valor da moda (valor mais frequente) de um array de inteiros
     * 
     * @param values Array de inteiros para calcular a moda
     * @return Valor da moda
     */
    private int getMode(int[] values) {
        int[] frequency = new int[256];

        for (int value : values) {
            frequency[value]++;
        }

        int mode = values[0];
        int maxFreq = 0;

        for (int i = 0; i < 256; i++) {
            if (frequency[i] > maxFreq) {
                maxFreq = frequency[i];
                mode = i;
            }
        }

        return mode;
    }

    /**
     * Aplica o filtro passa baixa da mediana em imagem
     * 
     * @param grayImage Imagem em tons de cinza que será aplicado o filtro
     * @return Imagem com filtro passa baixa da mediana aplicado
     */
    private BufferedImage medianLowPassFilter(BufferedImage grayImage) {
        if (!isImageValid(grayImage))
            return null;

        // Dimensões da imagem original
        int widthX = grayImage.getWidth();
        int heightY = grayImage.getHeight();

        // Cria a imagem como cópia da imagem original
        BufferedImage transformedImage = new BufferedImage(widthX, heightY, grayImage.getType());

        // Percorre os pixels da imagem de origem
        // Obs.: Pula as bordas para evitar acessar pixels fora da imagem
        for (int y = 1; y < heightY - 1; y++) {
            for (int x = 1; x < widthX - 1; x++) {
                // Calcula a mediana dos valores da vizinhança
                int[] values = getNeighborhoodValues(grayImage, y, x);
                Arrays.sort(values);
                int median = values[4];

                // Seta o novo RGB do pixel
                int rgb = grayImage.getRGB(x, y);
                int newRGB = (getAlpha(rgb) << 24) | (median << 16) | (median << 8) | median;
                transformedImage.setRGB(x, y, newRGB);
            }
        }

        return transformedImage;
    }

    /**
     * Obtém os valores de cinza dos pixels da vizinhança 3x3 ao redor do pixel
     * 
     * @param grayImage Imagem em tons de cinza que será aplicado o filtro
     * @param y         Posição Y do pixel central da vizinhança
     * @param x         Posição X do pixel central da vizinhança
     * @return Array de inteiros com os valores de cinza dos pixels da vizinhança
     */
    private int[] getNeighborhoodValues(BufferedImage grayImage, int y, int x) {
        // Vetor para armazenar os 9 valores da vizinhança 3x3
        int[] values = new int[9];
        int index = 0;

        // Percorre a vizinhança 3x3 ao redor do pixel atual
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                int rgb = grayImage.getRGB(x + i, y + j);
                values[index++] = rgb & 0xFF;
            }
        }

        return values;
    }

    /**
     * Aplica o filtro passa baixa de gauss em imagem
     * 
     * @param grayImage Imagem em tons de cinza que será aplicado o filtro
     * @return Imagem com filtro passa baixa de gauss aplicado
     */
    private BufferedImage gaussianLowPassFilter(BufferedImage grayImage) {
        // Máscara da gaussiana
        int[][] mask = {
                { 1, 2, 1 },
                { 2, 4, 2 },
                { 1, 2, 1 }
        };

        return applyMeanGaussianLowPassFilter(grayImage, mask, 16);
    }

    /**
     * Aplica um filtro passa baixa da média ou de gauss em imagem
     * 
     * @param grayImage Imagem em tons de cinza que será filtrada
     * @param mask      Máscara de convolução a ser aplicada
     * @param divisor   Divisor para normalização do resultado
     * @return Imagem filtrada pela média ou por gauss
     */
    private BufferedImage applyMeanGaussianLowPassFilter(BufferedImage grayImage, int[][] mask, int divisor) {
        if (!isImageValid(grayImage))
            return null;

        // Dimensões da imagem original
        int widthX = grayImage.getWidth();
        int heightY = grayImage.getHeight();

        // Cria a imagem como cópia da imagem original
        BufferedImage transformedImage = new BufferedImage(widthX, heightY, grayImage.getType());

        // Percorre os pixels da imagem de origem
        // Obs.: Pula as bordas para evitar acessar pixels fora da imagem
        for (int y = 1; y < heightY - 1; y++) {
            for (int x = 1; x < widthX - 1; x++) {
                // Calcula a soma da convolução entre a máscara e os pixels da vizinhança
                int sum = 0;
                // Percorre a máscara
                for (int i = 0; i < mask.length; i++) {
                    for (int j = 0; j < mask.length; j++) {
                        // Calcula as coordenadas do pixel correspondente na imagem original
                        int pixelX = x + i - 1;
                        int pixelY = y + j - 1;

                        // Verifica se o pixel calculado está dentro da imagem original
                        if (pixelX >= 0 && pixelX < widthX && pixelY >= 0 && pixelY < heightY) {
                            int rgb = grayImage.getRGB(pixelX, pixelY);
                            int gray = rgb & 0xFF;

                            sum += gray * mask[i][j];
                        }
                    }
                }

                // Calcula o novo valor do pixel dividindo a soma pelo divisor do filtro
                int newValue = sum / divisor;
                newValue = Math.max(Constant.MIN_PIXEL_VALUE, Math.min(Constant.MAX_PIXEL_VALUE, newValue));

                // Seta o novo RGB do pixel
                int rgb = grayImage.getRGB(x, y);
                int newRGB = (getAlpha(rgb) << 24) | (newValue << 16) | (newValue << 8) | newValue;
                transformedImage.setRGB(x, y, newRGB);
            }
        }

        return transformedImage;
    }

    /**
     * Aplica o filtro passa alta em imagem
     * 
     * @param originalImage Imagem original que será aplicado o filtro passa alta
     * @param filterType    Tipo de filtro passa alta (Roberts, Sobel, Kirsch,
     *                      Robinson, Marr & Hildreth e Canny)
     * @param threshold     Valor de threshold para o filtro (0 a 255)
     * @return Imagem com filtro passa alta aplicado
     */
    public BufferedImage highPass(BufferedImage originalImage, HighPassFilterType filterType, int threshold) {
        BufferedImage grayImage = ensureGray(originalImage);

        switch (filterType) {
            case ROBERTS:
                return robertsHighPassFilter(grayImage, threshold);
            case SOBEL:
                return sobelHighPassFilter(grayImage, threshold);
            case KIRSCH:
                return kirschHighPassFilter(grayImage, threshold);
            case ROBINSON:
                return robinsonHighPassFilter(grayImage, threshold);
            case MARR_HILDRETH:
                return marrHildrethHighPassFilter(grayImage, threshold);
            case CANNY:
                return cannyHighPassFilter(grayImage, threshold);
            default:
                return originalImage;
        }
    }

    /**
     * Aplica o filtro passa alta de Roberts em imagem
     * 
     * @param grayImage Imagem em tons de cinza que será aplicado o filtro
     * @param threshold Valor de threshold para o filtro (0 a 255)
     * @return Imagem com filtro passa alta de Roberts aplicado
     */
    private BufferedImage robertsHighPassFilter(BufferedImage grayImage, int threshold) {
        // Matriz kernel X
        int[][] xKernel = {
                { 0, 0, 0 },
                { 0, -1, 0 },
                { 0, 0, 1 }
        };
        // Matriz kernel Y
        int[][] yKernel = {
                { 0, 0, 0 },
                { 0, 0, -1 },
                { 0, 1, 0 }
        };

        return robertsSobelMarrHildrethHighPassFilter(grayImage, threshold, xKernel, yKernel);
    }

    /**
     * Aplica o filtro passa alta de Sobel em imagem
     * 
     * @param grayImage Imagem em tons de cinza que será aplicado o filtro
     * @param threshold Valor de threshold para o filtro (0 a 255)
     * @return Imagem com filtro passa alta de Sobel aplicado
     */
    private BufferedImage sobelHighPassFilter(BufferedImage grayImage, int threshold) {
        // Matriz kernel X
        int[][] xKernel = {
                { 1, 0, -1 },
                { 2, 0, -2 },
                { 1, 0, -1 }
        };
        // Matriz kernel Y
        int[][] yKernel = {
                { 1, 2, 1 },
                { 2, 0, -2 },
                { -1, -2, -1 }
        };

        return robertsSobelMarrHildrethHighPassFilter(grayImage, threshold, xKernel, yKernel);
    }

    /**
     * Aplica o filtro passa alta de Kirsch em imagem
     * 
     * @param grayImage Imagem em tons de cinza que será aplicado o filtro
     * @param threshold Valor de threshold para o filtro (0 a 255)
     * @return Imagem com filtro passa alta de Kirsch aplicado
     */
    private BufferedImage kirschHighPassFilter(BufferedImage grayImage, int threshold) {
        // Máscaras de Kirsch para as 8 direções
        int[][] mask1 = {
                { 5, -3, -3 },
                { 5, 0, -3 },
                { 5, -3, -3 }
        };
        int[][] mask2 = {
                { -3, -3, -3 },
                { 5, 0, -3 },
                { 5, 5, -3 }
        };
        int[][] mask3 = {
                { -3, -3, -3 },
                { -3, 0, -3 },
                { 5, 5, 5 }
        };
        int[][] mask4 = {
                { -3, -3, -3 },
                { -3, 0, 5 },
                { -3, 5, 5 }
        };
        int[][] mask5 = {
                { -3, -3, 5 },
                { -3, 0, 5 },
                { -3, -3, 5 }
        };
        int[][] mask6 = {
                { -3, 5, 5 },
                { -3, 0, 5 },
                { -3, -3, -3 }
        };
        int[][] mask7 = {
                { 5, 5, 5 },
                { -3, 0, -3 },
                { -3, -3, -3 }
        };
        int[][] mask8 = {
                { 5, 5, -3 },
                { 5, 0, -3 },
                { -3, -3, -3 }
        };

        return kirschRobinsonHighPassFilter(grayImage, threshold, mask1, mask2, mask3, mask4, mask5, mask6, mask7,
                mask8);
    }

    /**
     * Aplica o filtro passa alta de Robinson em imagem
     * 
     * @param grayImage Imagem em tons de cinza que será aplicado o filtro
     * @param threshold Valor de threshold para o filtro (0 a 255)
     * @return Imagem com filtro passa alta de Robinson aplicado
     */
    private BufferedImage robinsonHighPassFilter(BufferedImage grayImage, int threshold) {
        // Máscaras de Robinson para as 8 direções
        int[][] mask1 = {
                { 1, 0, -1 },
                { 2, 0, -2 },
                { 1, 0, -1 }
        };
        int[][] mask2 = {
                { 0, -1, -2 },
                { 1, 0, -1 },
                { 2, 1, 0 }
        };
        int[][] mask3 = {
                { -1, -2, -1 },
                { 0, 0, 0 },
                { 1, 2, 1 }
        };
        int[][] mask4 = {
                { -2, -1, 0 },
                { -1, 0, 1 },
                { 0, 1, 2 }
        };
        int[][] mask5 = {
                { -1, 0, 1 },
                { -2, 0, 2 },
                { -1, 0, 1 }
        };
        int[][] mask6 = {
                { 0, 1, 2 },
                { -1, 0, 1 },
                { -2, -1, 0 }
        };
        int[][] mask7 = {
                { 1, 2, 1 },
                { 0, 0, 0 },
                { -1, -2, -1 }
        };
        int[][] mask8 = {
                { 2, 1, 0 },
                { 1, 0, -1 },
                { 0, -1, -2 }
        };

        return kirschRobinsonHighPassFilter(grayImage, threshold, mask1, mask2, mask3, mask4, mask5, mask6, mask7,
                mask8);
    }

    /**
     * Aplica um filtro passa alta de Kirsch ou Robinson em imagem
     * 
     * @param grayImage Imagem em tons de cinza que será aplicado o filtro
     * @param threshold Valor de threshold para o filtro (0 a 255)
     * @param mask[1-8] Máscaras de Kirsch ou de Robinson para as 8 direções
     * @return Imagem com filtro passa alta de Kirsch ou Robinson aplicado
     */
    private BufferedImage kirschRobinsonHighPassFilter(BufferedImage grayImage, int threshold, int[][] mask1,
            int[][] mask2, int[][] mask3, int[][] mask4, int[][] mask5, int[][] mask6, int[][] mask7, int[][] mask8) {
        if (!isImageValid(grayImage))
            return null;

        // Variáveis para armazenar os gradientes das 8 direções e o valor final do
        // pixel
        double gm1, gm2, gm3, gm4, gm5, gm6, gm7, gm8, g;

        // Dimensões da imagem original
        int widthX = grayImage.getWidth();
        int heightY = grayImage.getHeight();

        // Cria a imagem como cópia da imagem original
        BufferedImage transformedImage = new BufferedImage(widthX, heightY, grayImage.getType());

        // Percorre os pixels da imagem de origem
        // Obs.: Pula as bordas para evitar acessar pixels fora da imagem
        for (int y = 1; y < heightY - 1; y++) {
            for (int x = 1; x < widthX - 1; x++) {
                // Calcula os gradientes no eixo X e Y usando as máscaras de Roberts ou Sobel
                gm1 = gm2 = gm3 = gm4 = gm5 = gm6 = gm7 = gm8 = g = 0;
                // Percorre a máscara
                for (int i = 0; i < mask1.length; i++) {
                    for (int j = 0; j < mask1.length; j++) {
                        // Calcula as coordenadas do pixel correspondente na imagem original
                        int pixelX = x + i - 1;
                        int pixelY = y + j - 1;

                        // Recupera o valor de cinza do pixel correspondente
                        int gray = grayImage.getRGB(pixelX, pixelY) & 0xFF;

                        // Calcula os gradientes multiplicando o valor do pixel pelo valor da máscara
                        gm1 += gray * mask1[i][j];
                        gm2 += gray * mask2[i][j];
                        gm3 += gray * mask3[i][j];
                        gm4 += gray * mask4[i][j];
                        gm5 += gray * mask5[i][j];
                        gm6 += gray * mask6[i][j];
                        gm7 += gray * mask7[i][j];
                        gm8 += gray * mask8[i][j];
                    }
                }

                // Calcula a magnitude do gradiente usando o maior valor entre os gradientes das
                // 8 direções
                g = gm1;
                if (gm2 > g)
                    g = gm2;
                if (gm3 > g)
                    g = gm3;
                if (gm4 > g)
                    g = gm4;
                if (gm5 > g)
                    g = gm5;
                if (gm6 > g)
                    g = gm6;
                if (gm7 > g)
                    g = gm7;
                if (gm8 > g)
                    g = gm8;
                if (g > threshold)
                    g = Constant.MAX_PIXEL_VALUE;

                // Seta o novo RGB do pixel
                int rgb = grayImage.getRGB(x, y);
                int newRGB = (getAlpha(rgb) << 24) | ((int) g << 16) | ((int) g << 8) | (int) g;
                transformedImage.setRGB(x, y, newRGB);
            }
        }

        return transformedImage;
    }

    /**
     * Aplica o filtro passa alta de Marr & Hildreth em imagem
     * 
     * @param grayImage Imagem em tons de cinza que será aplicado o filtro
     * @param threshold Valor de threshold para o filtro (0 a 255)
     * @return Imagem com filtro passa alta de Marr & Hildreth aplicado
     */
    private BufferedImage marrHildrethHighPassFilter(BufferedImage grayImage, int threshold) {
        // Matriz kernel X
        int[][] xKernel = {
                { -1, 0, 1 },
                { -2, 0, 2 },
                { -1, 0, 1 }
        };
        // Matriz kernel Y
        int[][] yKernel = {
                { 1, 2, 1 },
                { 0, 0, 0 },
                { -1, -2, -1 }
        };

        return robertsSobelMarrHildrethHighPassFilter(grayImage, threshold, xKernel, yKernel);
    }

    /**
     * Aplica um filtro passa alta de Roberts, Marr & Hildreth ou Sobel em imagem
     * 
     * @param grayImage Imagem em tons de cinza que será aplicado o filtro
     * @param threshold Valor de threshold para o filtro (0 a 255)
     * @param xKernel   Matriz kernel para o cálculo do gradiente no eixo X
     * @param yKernel   Matriz kernel para o cálculo do gradiente no eixo Y
     * @return Imagem com filtro passa alta de Roberts, Marr & Hildreth ou Sobel
     *         aplicado
     */
    private BufferedImage robertsSobelMarrHildrethHighPassFilter(BufferedImage grayImage, int threshold,
            int[][] xKernel, int[][] yKernel) {
        if (!isImageValid(grayImage))
            return null;

        // Variáveis para armazenar os gradientes no eixo X e Y e o valor final do pixel
        double gx, gy, g;

        // Dimensões da imagem original
        int widthX = grayImage.getWidth();
        int heightY = grayImage.getHeight();

        // Cria a imagem como cópia da imagem original
        BufferedImage transformedImage = new BufferedImage(widthX, heightY, grayImage.getType());

        // Percorre os pixels da imagem de origem
        // Obs.: Pula as bordas para evitar acessar pixels fora da imagem
        for (int y = 1; y < heightY - 1; y++) {
            for (int x = 1; x < widthX - 1; x++) {
                // Calcula os gradientes no eixo X e Y usando as máscaras de Roberts, Marr &
                // Hildreth ou Sobel
                gx = gy = g = 0;
                // Percorre a máscara
                for (int i = 0; i < xKernel.length; i++) {
                    for (int j = 0; j < xKernel.length; j++) {
                        // Calcula as coordenadas do pixel correspondente na imagem original
                        int pixelX = x + i - 1;
                        int pixelY = y + j - 1;

                        // Recupera o valor de cinza do pixel correspondente
                        int gray = grayImage.getRGB(pixelX, pixelY) & 0xFF;

                        // Calcula os gradientes multiplicando o valor do pixel pelo valor da máscara
                        gx += gray * xKernel[i][j];
                        gy += gray * yKernel[i][j];
                    }
                }

                // Calcula a magnitude do gradiente
                g = Math.sqrt(Math.pow(gx, 2) + Math.pow(gy, 2));
                if (g > threshold)
                    g = Constant.MAX_PIXEL_VALUE;

                // Seta o novo RGB do pixel
                int rgb = grayImage.getRGB(x, y);
                int newRGB = (getAlpha(rgb) << 24) | ((int) g << 16) | ((int) g << 8) | (int) g;
                transformedImage.setRGB(x, y, newRGB);
            }
        }

        return transformedImage;
    }

    /**
     * Aplica um filtro passa alta de Canny em imagem
     * 
     * @param grayImage Imagem em tons de cinza que será aplicado o filtro
     * @param threshold Valor de threshold para o filtro (0 a 255)
     * @return Imagem com filtro passa alta de Canny aplicado
     */
    private BufferedImage cannyHighPassFilter(BufferedImage grayImage, int threshold) {
        if (!isImageValid(grayImage))
            return null;

        // Variáveis para armazenar os gradientes no eixo X e Y e o valor final do pixel
        double gx, gy;

        // Dimensões da imagem original
        int widthX = grayImage.getWidth();
        int heightY = grayImage.getHeight();

        // Cria a imagem como cópia da imagem original
        BufferedImage transformedImage = new BufferedImage(widthX, heightY, grayImage.getType());

        // 1ª etapa: Suavização: Aplicar o filtro Gaussiano para suavizar a imagem

        // Aplica o filtro de gauss para suavizar a imagem e reduzir o ruído antes de
        // calcular os gradientes
        BufferedImage gaussianImage = gaussianLowPassFilter(grayImage);

        // 2ª etapa: Cálculo dos Gradientes: Calcular as derivadas Gx e Gy usando o
        // filtro de Sobel

        // Matriz kernel X
        int[][] xKernel = {
                { 1, 0, -1 },
                { 2, 0, -2 },
                { 1, 0, -1 }
        };
        // Matriz kernel Y
        int[][] yKernel = {
                { 1, 2, 1 },
                { 2, 0, -2 },
                { -1, -2, -1 }
        };

        // Matrizes para armazenar a magnitude e a direção do gradiente
        double[][] gradient = new double[widthX][heightY];
        double[][] direction = new double[widthX][heightY];

        // Percorre os pixels da imagem de origem
        // Obs.: Pula as bordas para evitar acessar pixels fora da imagem
        for (int y = 1; y < heightY - 1; y++) {
            for (int x = 1; x < widthX - 1; x++) {
                // Calcula os gradientes no eixo X e Y usando a máscara de Sobel
                gx = gy = 0;
                // Percorre a máscara
                for (int i = 0; i < xKernel.length; i++) {
                    for (int j = 0; j < xKernel.length; j++) {
                        // Calcula as coordenadas do pixel correspondente na imagem original
                        int pixelX = x + i - 1;
                        int pixelY = y + j - 1;

                        // Recupera o valor de cinza do pixel correspondente
                        int gray = gaussianImage.getRGB(pixelX, pixelY) & 0xFF;

                        // Calcula os gradientes multiplicando o valor do pixel pelo valor da máscara
                        gx += gray * xKernel[i][j];
                        gy += gray * yKernel[i][j];
                    }
                }

                gradient[x][y] = Math.sqrt(Math.pow(gx, 2) + Math.pow(gy, 2));
                direction[x][y] = Math.atan2(gy, gx);
            }
        }

        // 3ª etapa: Supressão de Não-Máximos: Para cada pixel, verificar seus vizinhos
        // na direção do gradiente. Se o pixel atual for maior que seus vizinhos,
        // mantê-lo como uma possível borda; caso contrário, descartá-lo

        // Matriz para armazenar os valores após a supressão de não-máximos
        double[][] suppressed = new double[widthX][heightY];

        // Percorre os pixels da imagem de origem
        // Obs.: Pula as bordas para evitar acessar pixels fora da imagem
        for (int y = 1; y < heightY - 1; y++) {
            for (int x = 1; x < widthX - 1; x++) {
                // Converte o ângulo do gradiente de radianos para graus
                double angle = direction[x][y] * (180 / Math.PI);
                if (angle < 0)
                    angle += 180;

                double q = 255, r = 255;

                // Se o ângulo for mais ou menos "Horizontal" (-); 0° ou 180°
                if ((angle >= 0 && angle < 22.5) || (angle >= 157.5 && angle <= 180)) {
                    q = gradient[x + 1][y];
                    r = gradient[x - 1][y];
                    // Se o ângulo for mais ou menos "Diagonal" (/); 45°
                } else if (angle >= 22.5 && angle < 67.5) {
                    q = gradient[x + 1][y - 1];
                    r = gradient[x - 1][y + 1];
                    // Se o ângulo for mais ou menos "Vertical" (|); 90°
                } else if (angle >= 67.5 && angle < 112.5) {
                    q = gradient[x][y + 1];
                    r = gradient[x][y - 1];
                    // Se o ângulo for mais ou menos "Diagonal" (\); 135°
                } else if (angle >= 112.5 && angle < 157.5) {
                    q = gradient[x - 1][y - 1];
                    r = gradient[x + 1][y + 1];
                }

                if (gradient[x][y] >= q && gradient[x][y] >= r) {
                    suppressed[x][y] = gradient[x][y];
                } else {
                    suppressed[x][y] = 0;
                }
            }
        }

        // 4ª etapa: Limiar Histerese: Aplicar dois limiares: T_alto e T_baixo.

        // Percorre os pixels da imagem de origem
        // Obs.: Pula as bordas para evitar acessar pixels fora da imagem
        for (int y = 1; y < heightY - 1; y++) {
            for (int x = 1; x < widthX - 1; x++) {

                double value = suppressed[x][y];

                int finalValue;
                if (value > threshold) {
                    // Borda forte
                    finalValue = Constant.MAX_PIXEL_VALUE;
                } else if (value >= threshold / 2 && value <= threshold) {
                    // Borda fraca
                    finalValue = 128;
                } else {
                    // Descartar
                    finalValue = Constant.MIN_PIXEL_VALUE;
                }

                int rgb = grayImage.getRGB(x, y);
                int newRGB = (getAlpha(rgb) << 24) | (finalValue << 16) | (finalValue << 8) | finalValue;
                transformedImage.setRGB(x, y, newRGB);
            }
        }

        // Percorre os pixels da imagem de origem
        // Obs.: Pula as bordas para evitar acessar pixels fora da imagem
        for (int y = 1; y < heightY - 1; y++) {
            for (int x = 1; x < widthX - 1; x++) {

                int value = transformedImage.getRGB(x, y) & 0xFF;

                // Se for o pixel fraco
                if (value == 128) {
                    boolean connected = false;

                    for (int i = -1; i <= 1 && !connected; i++) {
                        for (int j = -1; j <= 1; j++) {
                            int neighbor = transformedImage.getRGB(x + i, y + j) & 0xFF;
                            if (neighbor == Constant.MAX_PIXEL_VALUE) {
                                connected = true;
                                break;
                            }
                        }
                    }

                    int finalValue = connected ? Constant.MAX_PIXEL_VALUE : Constant.MIN_PIXEL_VALUE;

                    int rgb = grayImage.getRGB(x, y);
                    int newRGB = (getAlpha(rgb) << 24) | (finalValue << 16) | (finalValue << 8) | finalValue;
                    transformedImage.setRGB(x, y, newRGB);
                }
            }
        }

        return transformedImage;
    }

    /**
     * Aplica threshold na imagem
     * 
     * @param originalImage Imagem original que será aplicado o threshold
     * @param threshold     Valor de threshold (0 a 255)
     * @return Imagem com threshold aplicado
     */
    public BufferedImage threshold(BufferedImage originalImage, int threshold) {
        if (!isImageValid(originalImage))
            return null;

        // Garante que a imagem esteja em tons de cinza para aplicar o threshold
        BufferedImage grayImage = ensureGray(originalImage);

        // Dimensões da imagem original
        int widthX = originalImage.getWidth();
        int heightY = originalImage.getHeight();

        // Cria a imagem como cópia da imagem original
        BufferedImage transformedImage = new BufferedImage(widthX, heightY, originalImage.getType());

        // Percorre os pixels da imagem de origem
        for (int y = 0; y < heightY; y++) {
            for (int x = 0; x < widthX; x++) {
                // Converte para cinza
                int gray = grayImage.getRGB(x, y) & 0xFF;

                // Aplica threshold
                int value = (gray >= threshold) ? Constant.MAX_PIXEL_VALUE : Constant.MIN_PIXEL_VALUE;

                // Seta o novo RGB do pixel
                int rgb = grayImage.getRGB(x, y);
                int newRGB = (getAlpha(rgb) << 24) | (value << 16) | (value << 8) | value;
                transformedImage.setRGB(x, y, newRGB);
            }
        }

        return transformedImage;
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
     * Garante que a imagem esteja em tons de cinza
     * 
     * @param image Imagem a ser verificada
     * @return Imagem em tons de cinza
     */
    private BufferedImage ensureGray(BufferedImage image) {
        if (isGrayImage(image)) {
            return image;
        }
        return grayscale(image, 1, 1, 1);
    }

    /**
     * Verifica se a imagem está em tons de cinza
     * 
     * @param image Imagem a ser verificada
     * @return True se a imagem estiver em tons de cinza, false caso contrário
     */
    private boolean isGrayImage(BufferedImage image) {
        if (!isImageValid(image))
            return false;

        // Percorre os pixels da imagem
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                // Encontra os valores RGB do pixel
                int rgb = image.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                // Se os valores RGB são iguais (indicando que é um pixel em tons de cinza)
                if (r != g || g != b || r != b) {
                    return false;
                }
            }
        }

        return true;
    }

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
     * Obtém o valor do canal alpha (transparência) de um pixel
     * 
     * @param rgb Valor RGB do pixel
     * @return Valor do canal alpha (transparência)
     */
    private int getAlpha(int rgb) {
        return (rgb >> 24) & 0xFF;
    }

    /**
     * Mensagem de informação para o usuário
     * 
     * @param message Texto da mensagem a ser exibida
     */
    private void showMessage(String message) {
        JOptionPane.showMessageDialog(parent, message, Constant.SYSTEM_NAME + " - Informação",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
