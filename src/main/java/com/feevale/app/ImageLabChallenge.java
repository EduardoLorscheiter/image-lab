/*
**===========================================================================
**  @file    ImageLabChallenge.java
**  @author  Eduardo Lorscheiter
**  @class   Processamento Digital de Imagens
**  @date    Fevereiro/2026 a Junho/2026
**  @version 1.0
**  @brief   Trabalho 1 - Sistema de Processamento Digital de Imagens
**===========================================================================
*/

package com.feevale.app;

import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.LinkedList;
import java.util.Queue;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import com.feevale.util.Constant;

public class ImageLabChallenge {
    // Constantes para as cores
    private static final String RED = "RED";
    private static final String GREEN = "GREEN";
    private static final String BLUE = "BLUE";
    private static final String YELLOW = "YELLOW";
    private static final String WHITE = "WHITE";

    // Referência para a janela principal
    private JFrame parent;

    // Funções de manipulação de imagens
    private ImageLabFunctions imageLabFunctions;

    /**
     * Construtor da classe de funções do ImageLab
     * 
     * @param parent            Referência para a janela principal
     * @param imageLabFunctions Referência para as funções do ImageLab
     */
    public ImageLabChallenge(JFrame parent, ImageLabFunctions imageLabFunctions) {
        this.parent = parent;
        this.imageLabFunctions = imageLabFunctions;
    }

    /***********************************************************************************************
     * Funções para o desafio 1
     ***********************************************************************************************/
    /**
     * Extração de Características - Desafio 1
     * 
     * O desafio consiste em ler uma imagem contendo um relógio analógico. O
     * programa deve identificar o horário indicado pelos ponteiros (hora e minuto)
     * e apresentar o resultado em formato digital.
     * 
     * Exemplos:
     * Imagem com ponteiro das horas em 3 e minutos em 12
     * R: 03:00
     * Imagem com ponteiro das horas em 7 e minutos em 6
     * R: 07:30
     * Imagem com ponteiro das horas em 10 e minutos em 3
     * R: 10:15
     * 
     * @param originalImage Imagem original
     */
    public BufferedImage challenge1(BufferedImage originalImage) {
        showMessage("Desafio 1");
        return null;
    }

    /***********************************************************************************************
     * Funções para o desafio 2
     ***********************************************************************************************/
    /**
     * Extração de Características - Desafio 2
     * 
     * Faça um programa que leia uma imagem contendo objetos coloridos (círculos ou
     * quadrados) e indique a quantidade de objetos por cor.
     * 
     * Exemplos:
     * 3 objetos vermelhos, 2 azuis, 5 verdes
     * 1 objeto amarelo, 4 vermelhos, 2 azuis
     * 6 verdes, 3 amarelos
     * 
     * @param originalImage Imagem original
     */
    public BufferedImage challenge2(BufferedImage originalImage) {
        // Dimensões da imagem original
        int widthX = originalImage.getWidth();
        int heightY = originalImage.getHeight();

        // Matriz para marcar os pixels já visitados
        boolean[][] visited = new boolean[widthX][heightY];

        // Contadores para as cores
        int redCount = 0;
        int greenCount = 0;
        int blueCount = 0;
        int yellowCount = 0;

        // Percorre os pixels da imagem de origem
        for (int y = 0; y < heightY; y++) {
            for (int x = 0; x < widthX; x++) {
                // Se o pixel já foi visitado
                if (visited[x][y])
                    continue;

                // Encontra os valores RGB do pixel
                int rgb = originalImage.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                // Detecta a cor predominante com base nos valores RGB
                String color = detectColor(r, g, b);

                // Se não for uma cor válida, ignora o pixel
                if (color == null)
                    continue;

                // Realiza o preenchimento de região para contar o tamanho do objeto
                int size = floodFillChallenge2(originalImage, visited, x, y, color);

                // Ignora ruído pequeno (áreas com menos de 50 pixels)
                if (size < 50)
                    continue;

                switch (color) {
                    case RED:
                        redCount++;
                        break;
                    case GREEN:
                        greenCount++;
                        break;
                    case BLUE:
                        blueCount++;
                        break;
                    case YELLOW:
                        yellowCount++;
                        break;
                }
            }
        }

        showMessage(redCount + " vermelhos, "
                + blueCount + " azuis, "
                + greenCount + " verdes, "
                + yellowCount + " amarelos");

        return originalImage;
    }

    /**
     * Realiza o preenchimento de região (flood fill) na imagem
     * 
     * @param image       Imagem a ser processada
     * @param visited     Matriz para marcar os pixels já visitados
     * @param startX      Coordenada X do ponto inicial
     * @param startY      Coordenada Y do ponto inicial
     * @param targetColor Cor alvo para o preenchimento
     * @return Tamanho da região preenchida
     */
    private int floodFillChallenge2(BufferedImage image,
            boolean[][] visited,
            int startX,
            int startY,
            String targetColor) {

        // Dimensões da imagem
        int width = image.getWidth();
        int height = image.getHeight();

        // Fila para a busca em largura
        Queue<Point> queue = new LinkedList<>();

        // Adiciona o ponto inicial à fila
        queue.add(new Point(startX, startY));

        // Contador para o tamanho da região
        int count = 0;

        // Enquanto a fila não estiver vazia
        while (!queue.isEmpty()) {
            // Remove o próximo ponto da fila, salvando suas coordenadas
            Point p = queue.poll();
            int x = p.x;
            int y = p.y;

            // Se as coordenadas estiverem fora dos limites da imagem, ignora o ponto
            if (x < 0 || y < 0 || x >= width || y >= height)
                continue;

            // Se o pixel já foi visitado, ignora o ponto
            if (visited[x][y])
                continue;

            // Encontra os valores RGB do pixel
            int rgb = image.getRGB(x, y);
            int r = (rgb >> 16) & 0xFF;
            int g = (rgb >> 8) & 0xFF;
            int b = rgb & 0xFF;

            // Detecta a cor predominante com base nos valores RG
            String color = detectColor(r, g, b);

            // Se não for uma cor válida ou a cor alvo, ignora o pixel
            if (color == null || !color.equals(targetColor))
                continue;

            // Indica que o pixel foi visitado
            visited[x][y] = true;

            // Incrementa o contador para o tamanho da região
            count++;

            // Adiciona os pixels vizinhos à fila
            queue.add(new Point(x + 1, y));
            queue.add(new Point(x - 1, y));
            queue.add(new Point(x, y + 1));
            queue.add(new Point(x, y - 1));
        }

        return count;
    }

    /***********************************************************************************************
     * Funções para o desafio 3
     ***********************************************************************************************/
    /**
     * Extração de Características - Desafio 3
     * 
     * Faça um programa que leia uma imagem contendo letras do alfabeto (A–Z),
     * possivelmente com ruído, e indique quais letras estão presentes na imagem
     * (sem repetição).
     * 
     * Exemplos:
     * Imagem com A, B, A, C
     * R: A, B, C
     * Imagem com X, Y, Z
     * R: X, Y, Z
     * Imagem com M, M, M
     * R: M
     * 
     * @param originalImage Imagem original
     */
    public BufferedImage challenge3(BufferedImage originalImage) {
        showMessage("Desafio 3");
        return null;
    }

    /***********************************************************************************************
     * Funções para o desafio 4
     ***********************************************************************************************/
    /**
     * Extração de Características - Desafio 4
     * 
     * Faça um programa que leia uma imagem contendo uma sequência de placas de
     * trânsito e identifique o tipo de cada placa.
     * Tipos possíveis:
     * • Pare
     * • Velocidade máxima
     * • Proibido estacionar
     * • Sentido obrigatório
     * 
     * Exemplo:
     * Imagem com 3 placas: Pare, Velocidade máxima, Pare
     * R: Pare, Velocidade máxima, Pare
     * 
     * @param originalImage Imagem original
     */
    public BufferedImage challenge4(BufferedImage originalImage) {
        showMessage("Desafio 5");
        return null;
    }


    /***********************************************************************************************
     * Funções para o desafio 5
     ***********************************************************************************************/
    /**
     * Extração de Características - Desafio 5
     * 
     * Faça um programa que leia uma imagem contendo barras verticais (como um
     * gráfico simples) e informe qual é a barra mais alta e qual é a mais baixa.
     * 
     * Exemplos:
     * Alturas: 10, 20, 5, 15
     * R: Maior = 20 | Menor = 5
     * Alturas: 7, 7, 7
     * R: Maior = 7 | Menor = 7
     * 
     * @param originalImage Imagem original
     */
    public BufferedImage challenge5(BufferedImage originalImage) {
        showMessage("Desafio 5");
        return null;
    }

    /***********************************************************************************************
     * Funções gerais
     ***********************************************************************************************/
    /**
     * Detecta a cor predominante com base nos valores RGB
     * 
     * @param r Valor do canal vermelho (0-255)
     * @param g Valor do canal verde (0-255)
     * @param b Valor do canal azul (0-255)
     * @return String representando a cor detectada
     */
    private String detectColor(int r, int g, int b) {

        // Cor vermelha
        if (r > 150 && g < 100 && b < 100)
            return RED;

        // Cor verde
        if (g > 120 && r < 120 && b < 120)
            return GREEN;

        // Cor azul
        if (b > 150 && r < 120 && g < 120)
            return BLUE;

        // Cor amarela
        if (r > 150 && g > 150 && b < 120)
            return YELLOW;

        // Cor branca
        if (r > 240 && g > 240 && b > 240)
            return WHITE;

        return null;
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
