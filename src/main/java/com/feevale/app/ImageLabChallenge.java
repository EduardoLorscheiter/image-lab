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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class ImageLabChallenge {
    // Constantes para as cores
    private static final String RED = "RED";
    private static final String GREEN = "GREEN";
    private static final String BLUE = "BLUE";
    private static final String YELLOW = "YELLOW";
    private static final String WHITE = "WHITE";
    private static final String BLACK = "BLACK";

    // Tamanho da imagem com o caractere encontrado
    private static final int CHARACTER_SIZE = 20;
    // Tamanho da imagem com a região da placa encontrada
    private static final int SIGN_SIZE = 50;

    // Pesos das características das letras
    private static final int WEAK_WEIGHT = 5;
    private static final int MEDIUM_WEIGHT = 10;
    private static final int STRONG_WEIGHT = 20;
    // Pesos para as penalidades
    private static final int LARGE_PENALTY = -15;

    // Funções de manipulação de imagens
    private ImageLabFunctions imageLabFunctions;

    // Indica se deve exibir o "debug"
    private static boolean showDebug = true;

    /**
     * Construtor da classe de funções do ImageLab
     * 
     * @param imageLabFunctions Referência para as funções do ImageLab
     */
    protected ImageLabChallenge(ImageLabFunctions imageLabFunctions) {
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
     * @return Mensagem resultante do desafio
     */
    protected String challenge1(BufferedImage originalImage) {
        return "Desafio 1";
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
     * @return Mensagem resultante do desafio
     */
    protected String challenge2(BufferedImage originalImage) {
        // Dimensões da imagem original
        int width = originalImage.getWidth();
        int height = originalImage.getHeight();

        // Matriz para marcar os pixels já visitados
        boolean[][] visited = new boolean[width][height];

        // Contadores para as cores
        int redCount = 0;
        int greenCount = 0;
        int blueCount = 0;
        int yellowCount = 0;

        // Percorre os pixels da imagem original
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // Se o pixel já foi visitado, ignora o pixel
                if (visited[x][y])
                    continue;

                // Detecta a cor predominante no pixel
                String color = detectColor(originalImage, x, y);

                // Se não for uma cor válida, ignora o pixel
                if (color == null)
                    continue;

                // Extrai o objeto da imagem
                ImageRegion objectRegion = floodFillObject(originalImage, visited, x, y, color);

                // Ignora ruído pequeno (áreas com menos de 20 pixels)
                if (objectRegion.size < 20)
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

        return redCount + " vermelho(s), " +
                blueCount + " azul(is), " +
                greenCount + " verde(s), " +
                yellowCount + " amarelo(s)";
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
     * @return Mensagem resultante do desafio
     */
    protected String challenge3(BufferedImage originalImage) {
        // Dimensões da imagem original
        int width = originalImage.getWidth();
        int height = originalImage.getHeight();

        // Matriz para marcar os pixels já visitados
        boolean[][] visited = new boolean[width][height];

        // Letras detectadas
        StringBuilder detectedLetters = new StringBuilder();

        // Percorre os pixels da imagem original
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // Se o pixel já foi visitado, ignora o pixel
                if (visited[x][y])
                    continue;

                // Se o pixel não for preto, ignora o pixel
                if (!isBlackPixel(originalImage, x, y))
                    continue;

                // Extrai a letra da imagem
                ImageRegion letterRegion = floodFillLetter(originalImage, visited, x, y);

                // Ignora ruído pequeno (áreas com menos de 20 pixels)
                if (letterRegion.size < 20)
                    continue;

                // Recorta a região da letra da imagem
                BufferedImage cropped = cropRegion(originalImage, letterRegion);

                // Redimensiona a imagem contendo a letra
                BufferedImage normalized = resizeImage(cropped, CHARACTER_SIZE, CHARACTER_SIZE);

                // Reconhece a letra
                char letter = recognizeLetter(normalized);

                // Se reconheceu uma letra válida
                if (letter != '?') {
                    // Verifica se a letra já existe na lista de letras detectadas
                    if (detectedLetters.indexOf(String.valueOf(letter)) == -1) {
                        if (detectedLetters.length() > 0)
                            detectedLetters.append(", ");
                        detectedLetters.append(letter);
                    }
                }
            }
        }

        return detectedLetters.length() == 0 ? "Nenhuma letra detectada!" : detectedLetters.toString();
    }

    /**
     * Realiza o preenchimento da letra (flood fill) na imagem
     * 
     * @param image   Imagem a ser processada
     * @param visited Matriz para marcar os pixels já visitados
     * @param startX  Coordenada X do pixel inicial
     * @param startY  Coordenada Y do pixel inicial
     * @return Objeto contendo os dados da região da letra
     */
    private ImageRegion floodFillLetter(BufferedImage image, boolean[][] visited, int startX, int startY) {
        return floodFillColor(image, visited, startX, startY, BLACK);
    }

    /**
     * Reconhece a letra presente na imagem
     * 
     * @param image Imagem contendo a letra a ser reconhecida
     * @return Letra reconhecida
     */
    private char recognizeLetter(BufferedImage image) {
        // Dimensões da imagem com a letra
        int width = image.getWidth();
        int height = image.getHeight();

        // Conta o número de buracos na letra
        int holes = countHolesCharacter(image);

        // Calcula a quantidade de pixels de regiões importantes
        int top = countBlackPixelsInRegion(image, 0, 0, width, 4);
        int middle = countBlackPixelsInRegion(image, 0, height / 2 - 2, width, height / 2 + 2);
        int bottom = countBlackPixelsInRegion(image, 0, height - 4, width, height);
        int center = countBlackPixelsInRegion(image, width / 3, height / 3, (width / 3) * 2, (height / 3) * 2);

        // Calcula a projeção (quantidade de pixels) de cada linha e coluna da imagem
        int[] horizontal = horizontalProjection(image);
        int[] vertical = verticalProjection(image);

        // Scores por letra
        CharacterScore letA = new CharacterScore('A');
        CharacterScore letB = new CharacterScore('B');
        CharacterScore letC = new CharacterScore('C');
        CharacterScore letM = new CharacterScore('M');
        CharacterScore letX = new CharacterScore('X');
        CharacterScore letY = new CharacterScore('Y');
        CharacterScore letZ = new CharacterScore('Z');

        // Letra A
        if (holes == 1)
            letA.score += STRONG_WEIGHT;
        if (holes != 1)
            letA.score += LARGE_PENALTY;
        if (top < middle && middle < bottom)
            letA.score += MEDIUM_WEIGHT;
        if (horizontal[2] < horizontal[12])
            letA.score += MEDIUM_WEIGHT;

        // Letra B
        if (holes >= 2)
            letB.score += STRONG_WEIGHT;
        if (holes < 2)
            letB.score += LARGE_PENALTY;
        if (vertical[2] > vertical[width - 3])
            letB.score += WEAK_WEIGHT;

        // Letra C
        if (holes == 0)
            letC.score += MEDIUM_WEIGHT;
        if (holes != 0)
            letC.score += LARGE_PENALTY;
        if (middle < top && middle < bottom)
            letC.score += MEDIUM_WEIGHT;
        if (center < 15)
            letC.score += MEDIUM_WEIGHT;
        if (vertical[2] > 12 && vertical[width - 2] <= 10)
            letC.score += STRONG_WEIGHT;

        // Letra M
        if (holes == 0)
            letM.score += MEDIUM_WEIGHT;
        if (holes != 0)
            letM.score += LARGE_PENALTY;
        if (center > 30)
            letM.score += STRONG_WEIGHT;
        if (vertical[2] > 15 && vertical[width - 2] > 15)
            letM.score += STRONG_WEIGHT;

        // Letra X
        if (holes == 0)
            letX.score += MEDIUM_WEIGHT;
        if (holes != 0)
            letX.score += LARGE_PENALTY;
        if (middle < top && middle < bottom)
            letX.score += MEDIUM_WEIGHT;
        if (center > 30)
            letX.score += STRONG_WEIGHT;
        if (horizontal[2] > horizontal[10] && horizontal[width - 2] > horizontal[10])
            letX.score += MEDIUM_WEIGHT;

        // Letra Y
        if (holes == 0)
            letY.score += MEDIUM_WEIGHT;
        if (holes != 0)
            letY.score += LARGE_PENALTY;
        if (center > 30)
            letY.score += STRONG_WEIGHT;
        if (horizontal[2] > horizontal[10] && horizontal[10] > horizontal[18])
            letY.score += MEDIUM_WEIGHT;
        if (vertical[width / 2] > 10)
            letY.score += WEAK_WEIGHT;

        // Letra Z
        if (holes == 0)
            letZ.score += MEDIUM_WEIGHT;
        if (holes != 0)
            letZ.score += LARGE_PENALTY;
        if (middle < top && middle < bottom)
            letZ.score += MEDIUM_WEIGHT;
        if (center > 25 && center < 30)
            letZ.score += MEDIUM_WEIGHT;
        if (horizontal[1] > 15 && horizontal[10] < 10 && horizontal[18] > 15)
            letZ.score += STRONG_WEIGHT;

        // Encontra a letra com o maior score
        CharacterScore best = letA;
        CharacterScore[] scores = { letB, letC, letM, letX, letY, letZ };
        for (CharacterScore score : scores) {
            if (score.score > best.score)
                best = score;
        }

        // Se exibe informações de debug
        if (showDebug) {
            StringBuilder debug = new StringBuilder();
            debug.append(matrixToString(image));
            debug.append("-----------------------------------\n");
            debug.append("Score por letra:\n");
            debug.append("A: ").append(letA.score).append("\n");
            debug.append("B: ").append(letB.score).append("\n");
            debug.append("C: ").append(letC.score).append("\n");
            debug.append("M: ").append(letM.score).append("\n");
            debug.append("X: ").append(letX.score).append("\n");
            debug.append("Y: ").append(letY.score).append("\n");
            debug.append("Z: ").append(letZ.score).append("\n");
            debug.append("Best Score: ").append(best.character).append("-").append(best.score).append("\n");
            debug.append("-----------------------------------\n");
            debug.append("Dados extraídos:\n");
            debug.append("Holes: ").append(holes).append("\n");
            debug.append("Top: ").append(top).append("\n");
            debug.append("Middle: ").append(middle).append("\n");
            debug.append("Bottom: ").append(bottom).append("\n");
            debug.append("Center: ").append(center).append("\n");
            imageLabFunctions.showMessage(debug.toString());
        }

        // Se o melhor score for muito baixo, considera como letra não reconhecida
        if (best.score < 5)
            return '?';

        return best.character;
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
     * @return Mensagem resultante do desafio
     */
    protected String challenge4(BufferedImage originalImage) {
        // Dimensões da imagem original
        int width = originalImage.getWidth();
        int height = originalImage.getHeight();

        // Matriz para marcar os pixels já visitados
        boolean[][] visited = new boolean[width][height];

        // Placas detectadas
        StringBuilder detectedSigns = new StringBuilder();

        // Percorre os pixels da imagem original
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // Se o pixel já foi visitado, ignora o pixel
                if (visited[x][y])
                    continue;

                // Se o pixel não for vermelho, ignora o pixel
                if (!isRedPixel(originalImage, x, y))
                    continue;

                // Extrai a região da placa da imagem
                ImageRegion signRegion = floodFillSign(originalImage, visited, x, y);

                // Marca toda a bounding box da região extraída como visitada
                // Obs.: Já processou esta placa inteira. Não precisa mais procurar regiões
                // dentro dela.
                for (int yy = signRegion.minY; yy <= signRegion.maxY; yy++) {
                    for (int xx = signRegion.minX; xx <= signRegion.maxX; xx++) {
                        visited[xx][yy] = true;
                    }
                }

                // Ignora ruído pequeno (áreas com menos de 100 pixels)
                if (signRegion.size < 100)
                    continue;

                // Recorta a região placa da imagem
                BufferedImage cropped = cropRegion(originalImage, signRegion);

                // Redimensiona a imagem contendo a região da placa
                BufferedImage normalized = resizeImage(cropped, SIGN_SIZE, SIGN_SIZE);

                // Reconhece a placa
                String sign = recognizeSign(normalized);

                // Adiciona ao resultado
                if (!sign.equals(null)) {
                    if (detectedSigns.length() > 0)
                        detectedSigns.append(", ");
                    detectedSigns.append(sign);
                }
            }
        }

        return detectedSigns.length() == 0 ? "Nenhuma placa detectada!" : detectedSigns.toString();
    }

    /**
     * Realiza o preenchimento da placa (flood fill) na imagem
     * 
     * @param image   Imagem a ser processada
     * @param visited Matriz para marcar os pixels já visitados
     * @param startX  Coordenada X do pixel inicial
     * @param startY  Coordenada Y do pixel inicial
     * @return Objeto contendo os dados da região da placa
     */
    private ImageRegion floodFillSign(BufferedImage image, boolean[][] visited, int startX, int startY) {
        return floodFillColor(image, visited, startX, startY, RED);
    }

    /**
     * Reconhece a placa presente na imagem
     * 
     * @param image Imagem contendo a placa a ser reconhecida
     * @return Placa reconhecida
     */
    private String recognizeSign(BufferedImage image) {
        // Extrai características importantes da placa
        boolean octagon = isOctagon(image);
        boolean diagonal = hasDiagonalStripe(image);
        boolean verticalBlackLine = hasVerticalBlackLine(image);

        // Se exibe informações de debug
        if (showDebug) {
            StringBuilder debug = new StringBuilder();
            debug.append(signMatrixToString(image));
            debug.append("Dados extraídos:\n");
            debug.append("Octagon: ").append(octagon).append("\n");
            debug.append("Diagonal: ").append(diagonal).append("\n");
            debug.append("VerticalBlackLine: ").append(verticalBlackLine).append("\n");
            imageLabFunctions.showMessage(debug.toString());
        }

        // Placa de "Pare"
        if (octagon && isPareSign(image))
            return "Pare";

        if (diagonal) {
            // Placa de "Sentido proibido"
            if (verticalBlackLine)
                return "Sentido proibido";

            // Placa de "Proibido estacionar"
            return "Proibido estacionar";
        }

        // Placa de "Velocidade máxima"
        if (isSpeedSign(image))
            return "Velocidade máxima";

        return null;
    }

    /**
     * Verifica se a forma da placa se parece com um octógono
     *
     * @param image Imagem da placa normalizada
     * @return True se a forma se parece com um octógono, false caso contrário
     */
    private boolean isOctagon(BufferedImage image) {
        // Linhas localizadas próximas ao topo e à base da placa
        int yTop = image.getHeight() / 6;
        int yBottom = image.getHeight() * 5 / 6;

        // Maior sequência contínua de pixels vermelhos na região superior e inferior
        int topRun = longestHorizontalRedRun(image, yTop);
        int bottomRun = longestHorizontalRedRun(image, yBottom);

        // Converte os comprimentos para porcentagem da largura total da imagem
        double topRatio = (double) topRun / image.getWidth();
        double bottomRatio = (double) bottomRun / image.getWidth();

        // Considera que é um octógono se o topo e a base da placa ocupar em mais de 55%
        // das linhas próximas ao topo e à base da imagem
        return topRatio > 0.55 && bottomRatio > 0.55;
    }

    /**
     * Obtém o maior trecho contínuo de pixels vermelhos em uma linha horizontal da
     * imagem
     *
     * @param image Imagem da placa normalizada
     * @param y     Linha horizontal a ser analisada
     * @return Quantidade máxima de pixels vermelhos consecutivos
     */
    private int longestHorizontalRedRun(BufferedImage image, int y) {
        // Maior sequência encontrada
        int longest = 0;

        // Sequência atual em andamento
        int current = 0;

        // Percorre todos os pixels da linha horizontal
        for (int x = 0; x < image.getWidth(); x++) {
            // Se o pixel for vermelho
            if (isRedPixel(image, x, y)) {
                // Continua a sequência atual
                current++;

                // Atualiza o maior valor encontrado
                if (current > longest)
                    longest = current;
            } else {
                // Se encontrou outra cor, reinicia a contagem
                current = 0;
            }
        }

        return longest;
    }

    /**
     * Verifica se há uma faixa diagonal vermelha na placa
     * 
     * @param image Imagem da placa normalizada
     * @return True se há uma diagonal vermelha na placa, false caso contrário
     */
    private boolean hasDiagonalStripe(BufferedImage image) {
        // Define a região central da imagem no eixo X (25% a 75%)
        int centerStartX = image.getWidth() / 4;
        int centerEndX = image.getWidth() / 4 * 3;

        // Define a região central da imagem no eixo Y (25% a 75%)
        int centerStartY = image.getHeight() / 4;
        int centerEndY = image.getHeight() / 4 * 3;

        // Contador da sequência atual de linhas contendo vermelho
        int consecutiveRed = 0;

        // Maior sequência contínua de vermelho encontrada
        int maxConsecutiveRed = 0;

        // Percorre apenas as linhas centrais da imagem
        for (int y = centerStartY; y < centerEndY; y++) {
            // Calcula a posição X correspondente à diagonal principal
            int x = (int) ((double) y / image.getHeight() * image.getWidth());

            // Ignora pontos da diagonal que estejam fora da região central
            if (x < centerStartX || x > centerEndX)
                continue;

            // Indica se foi encontrado algum pixel vermelho próximo da diagonal
            boolean foundRed = false;

            // Verifica uma faixa de ±5 pixels ao redor da diagonal
            for (int offset = -5; offset <= 5; offset++) {
                // Calcula a posição horizontal do pixel a ser analisado
                int px = x + offset;

                // Evita acessar posições fora dos limites da imagem
                if (px < 0 || px >= image.getWidth())
                    continue;

                // Se o pixel for vermelho
                if (isRedPixel(image, px, y)) {
                    foundRed = true;
                    break;
                }
            }

            // Caso tenha encontrado vermelho nesta linha da diagonal
            if (foundRed) {
                // Incrementa o tamanho da sequência atual
                consecutiveRed++;

                // Atualiza o maior valor encontrado
                if (consecutiveRed > maxConsecutiveRed)
                    maxConsecutiveRed = consecutiveRed;
            } else {
                // Interrompe a sequência caso não haja vermelho
                consecutiveRed = 0;
            }
        }

        // Considera que existe uma faixa diagonal se a maior sequência vermelha ocupar
        // mais de 20% da altura da imagem
        return maxConsecutiveRed > image.getHeight() * 0.20;
    }

    /**
     * Verifica se há uma linha vertical preta na placa
     * 
     * @param image Imagem da placa normalizada
     * @return True se há uma linha vertical preta na placa, false caso contrário
     */
    private boolean hasVerticalBlackLine(BufferedImage image) {
        // Maior quantidade de pixels pretos encontrada em uma coluna
        int maxBlackInColumn = 0;

        // Define a região central da imagem no eixo X (33% a 66%)
        int centerStartX = image.getWidth() / 3;
        int centerEndX = image.getWidth() * 2 / 3;

        // Percorre apenas as colunas centrais da imagem
        for (int x = centerStartX; x < centerEndX; x++) {
            // Contador de pixels pretos da coluna atual
            int black = 0;

            // Percorre todos os pixels da coluna
            for (int y = 0; y < image.getHeight(); y++) {
                // Se o pixel for preto
                if (isBlackPixel(image, x, y))
                    black++;
            }

            // Atualiza o maior valor encontrado entre todas as colunas
            if (black > maxBlackInColumn)
                maxBlackInColumn = black;
        }

        // Considera que existe uma linha vertical se alguma coluna possuir mais de 40%
        // da altura da imagem composta por pixels pretos
        return maxBlackInColumn > image.getHeight() * 0.40;
    }

    /**
     * Gera a matriz de pixels da imagem em texto
     *
     * @param image Imagem a ser impressa
     * @return Texto contendo a matriz
     */
    private String signMatrixToString(BufferedImage image) {
        StringBuilder matrix = new StringBuilder();

        // Percorre os pixels da imagem
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if (isRedPixel(image, x, y))
                    matrix.append("R");
                else if (isWhitePixel(image, x, y))
                    matrix.append("W");
                else if (isBlackPixel(image, x, y))
                    matrix.append("B");
                else
                    matrix.append("?");
            }
            matrix.append("\n");
        }

        // Exibe a matriz no console
        System.out.println(matrix.toString());

        return matrix.toString();
    }

    /**
     * Verifica se a placa se parece com uma placa de "Pare"
     * 
     * @param image Imagem da placa normalizada
     * @return True se a placa se parece com uma placa de "Pare", false caso
     *         contrário
     */
    private boolean isPareSign(BufferedImage image) {
        // Quantidade de pixels encontrados
        int red = 0;
        int total = 0;

        // Percorre toda a imagem
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {

                total++;

                // Se o pixel for vermelho
                if (isRedPixel(image, x, y))
                    red++;
            }
        }

        // Calcula a proporção de vermelho na imagem
        double redRatio = (double) red / total;

        // Considera "Pare" se houver mais de 30% de vermelho e a placa não for
        // identificada como placa de "Velocidade máxima"
        return redRatio > 0.30 && !isSpeedSign(image);
    }

    /**
     * Verifica se a placa se parece com uma placa de "Velocidade máxima"
     * 
     * @param image Imagem da placa normalizada
     * @return True se a placa se parece com uma placa de "Velocidade máxima", false
     *         caso contrário
     */
    private boolean isSpeedSign(BufferedImage image) {
        // Define a região central da imagem no eixo X (25% a 75%)
        int centerStartX = image.getWidth() / 4;
        int centerEndX = image.getWidth() / 4 * 3;

        // Define a região central da imagem no eixo Y (25% a 75%)
        int centerStartY = image.getHeight() / 4;
        int centerEndY = image.getHeight() / 4 * 3;

        // Quantidade de pixels encontrados
        int white = 0;
        int black = 0;
        int total = 0;

        // Percorre toda a imagem
        for (int y = centerStartY; y < centerEndY; y++) {
            for (int x = centerStartX; x < centerEndX; x++) {

                total++;

                // Se o pixel for branco
                if (isWhitePixel(image, x, y))
                    white++;

                // Se o pixel for preto
                if (isBlackPixel(image, x, y))
                    black++;
            }
        }

        // Calcula a proporção de branco e preto na imagem
        double whiteRatio = (double) white / total;
        double blackRatio = (double) black / total;

        // Considera placa de "Velocidade máxima" quando:
        // - Há predominância de branco no centro (>55%)
        // - Existe uma quantidade mínima de preto (>3%),
        // correspondente aos números da placa
        return whiteRatio > 0.55 && blackRatio > 0.03;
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
     * @return Mensagem resultante do desafio
     */
    protected String challenge5(BufferedImage originalImage) {
        // Cria um StringBuilder para armazenar informações de debug
        StringBuilder debug = new StringBuilder();

        // Extrai a região de todos os números da imagem
        List<ImageRegion> numbers = findNumbers(originalImage);
        if (numbers.isEmpty())
            return "Nenhum número encontrado!";

        // Extrai os valores dos eixos da imagem
        List<AxisValue> axisValues = extractAxisValues(originalImage, debug);
        if (axisValues.isEmpty())
            return "Imagem não contém um gráfico válido!";

        // Extrai as barras da imagem
        List<ImageRegion> bars = findBars(originalImage, debug);
        if (bars.isEmpty())
            return "Nenhuma barra encontrada!";

        // Encontra a barra mais alta e a barra mais baixa
        ImageRegion tallestBar = findTallestBar(bars);
        ImageRegion shortestBar = findShortestBar(bars);

        // Encontra os valores mais próximos da barra mais alta e da barra mais baixa
        int maxValue = findClosestAxisValue(tallestBar.minY, axisValues);
        int minValue = findClosestAxisValue(shortestBar.minY, axisValues);

        // Se exibe informações de debug
        if (showDebug) {
            imageLabFunctions.showMessage(debug.toString());
        }

        return "Maior = " + maxValue + " | Menor = " + minValue;
    }

    /**
     * Extrai os valores dos eixos da imagem
     * 
     * @param image Imagem a ser processada
     * @param debug StringBuilder para armazenar informações de debug
     * @return Lista de objetos contendo os valores dos eixos e suas posições Y na
     *         imagem
     */
    private List<AxisValue> extractAxisValues(BufferedImage image, StringBuilder debug) {
        // Extrai a região de todos os números da imagem
        List<ImageRegion> numbers = findNumbers(image);

        // Adiciona ao debug as regiões encontradas
        debug.append("Regiões encontradas: " + numbers.size());
        debug.append("\n");
        for (ImageRegion number : numbers) {
            debug.append("X=" + number.minX +
                    " Y=" + number.minY +
                    " W=" + (number.maxX - number.minX + 1) +
                    " H=" + (number.maxY - number.minY + 1));
            debug.append("\n");
        }

        // Agrupa os números por linha da imagem
        // Ex.: Se houver números em várias linhas, cada linha será uma lista
        List<List<ImageRegion>> rows = groupByRow(numbers);

        // Adiciona ao debug as linhas encontradas
        debug.append("-------------------------------------\n");
        debug.append("Linhas: " + rows.size());
        debug.append("\n");
        for (List<ImageRegion> row : rows) {
            debug.append("Linha com " + row.size() + " dígitos");
            debug.append("\n");
        }

        // Lista de valores numéricos extraídos de cada linha da imagem
        List<AxisValue> axisValues = new ArrayList<>();

        // Percorre linha a linha das linhas de números encontradas na imagem
        for (List<ImageRegion> row : rows) {
            // Ordena as regiões encontradas pela coordenada X (da esquerda para a direita)
            row.sort(Comparator.comparingInt(r -> r.minX));

            // StringBuilder para concatenar os dígitos reconhecidos de cada linha e formar
            // o número
            StringBuilder number = new StringBuilder();

            int avgY = 0;

            // Percorre cada região da linha para reconhecer os dígitos e formar o número
            // completo
            for (ImageRegion region : row) {
                // Recorta a região do número da imagem
                BufferedImage digit = cropRegion(image, region);

                // Redimensiona a imagem contendo a região do número
                BufferedImage normalized = resizeImage(digit, CHARACTER_SIZE, CHARACTER_SIZE);

                // Reconhece o número
                char recognized = recognizeNumber(normalized);

                // Concatena o dígito reconhecido ao número da linha
                number.append(recognized);

                avgY += (region.minY + region.maxY) / 2;
            }

            avgY /= row.size();

            int value = Integer.parseInt(number.toString());

            axisValues.add(new AxisValue(value, avgY));
        }

        // Adiciona ao debug os valores extraídos
        debug.append("-------------------------------------\n");
        for (AxisValue axis : axisValues) {
            debug.append("Valor ")
                    .append(axis.value)
                    .append(" -> Y=")
                    .append(axis.y)
                    .append("\n");
        }

        return axisValues;
    }

    /**
     * Realiza a busca dos números (flood fill) na imagem
     * 
     * @param image Imagem a ser processada
     * @return Lista de objeto contendo os dados dos números
     */
    private List<ImageRegion> findNumbers(BufferedImage image) {
        // Largura do eixo
        int axisWidth = image.getWidth() / 5;

        // Matriz para marcar os pixels já visitados
        boolean[][] visited = new boolean[axisWidth][image.getHeight()];

        // Lista de objeto contendo os dados dos números
        List<ImageRegion> numbers = new ArrayList<>();

        // Percorre os pixels da imagem
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < axisWidth; x++) {
                // Se o pixel já foi visitado, ignora o pixel
                if (visited[x][y])
                    continue;

                // Se o pixel não for preto, ignora o pixel
                if (!isBlackPixel(image, x, y))
                    continue;

                // Extrai a região do número da imagem
                ImageRegion regionNumber = floodFillNumber(image, visited, x, y);

                // Ignora ruído pequeno (áreas com menos de 20 pixels)
                if (regionNumber.size < 20)
                    continue;

                // Adiciona o número localizado na lista de objeto contendo os dados dos números
                numbers.add(regionNumber);
            }
        }

        // Ordena as regiões encontradas pela coordenada Y (de cima para baixo)
        numbers.sort(Comparator.comparingInt(r -> r.minY));

        return numbers;
    }

    /**
     * Realiza o preenchimento do número (flood fill) na imagem
     * 
     * @param image   Imagem a ser processada
     * @param visited Matriz para marcar os pixels já visitados
     * @param startX  Coordenada X do pixel inicial
     * @param startY  Coordenada Y do pixel inicial
     * @return Objeto contendo os dados da região do número
     */
    private ImageRegion floodFillNumber(BufferedImage image, boolean[][] visited, int startX, int startY) {
        return floodFillColor(image, visited, startX, startY, BLACK);
    }

    /**
     * Agrupa os números por linha da imagem
     * 
     * @param regions Lista de objetos contendo os dados dos números encontrados na
     *                imagem
     * @return Lista de listas de objetos contendo os dados dos números
     */
    private List<List<ImageRegion>> groupByRow(List<ImageRegion> regions) {
        // Ordena as regiões encontradas pela coordenada Y (de cima para baixo)
        regions.sort(Comparator.comparingInt(r -> r.minY));

        // Lista das linhas identificadas
        List<List<ImageRegion>> rows = new ArrayList<>();

        // Percorre todas as regiões encontradas
        for (ImageRegion region : regions) {
            // Indica se a região já foi adicionada a alguma linha existente
            boolean added = false;

            // Verifica cada linha já criada
            for (List<ImageRegion> row : rows) {
                // Utiliza o primeiro elemento da linha como referência
                ImageRegion first = row.get(0);

                // Se a diferença vertical for pequena, considera que pertence à mesma linha
                if (Math.abs(region.minY - first.minY) < 20) {
                    row.add(region);
                    added = true;
                    break;
                }
            }

            // Caso a região não pertença a nenhuma linha existente, cria uma nova linha
            // para ela
            if (!added) {
                List<ImageRegion> newRow = new ArrayList<>();
                newRow.add(region);
                rows.add(newRow);
            }
        }

        return rows;
    }

    /**
     * Reconhece o número presente na imagem
     * 
     * @param image Imagem contendo o número a ser reconhecido
     * @return Número reconhecido
     */
    private char recognizeNumber(BufferedImage image) {
        // Dimensões da imagem com o número
        int width = image.getWidth();
        int height = image.getHeight();

        // Conta o número de buracos no número
        int holes = countHolesCharacter(image);

        // Calcula a quantidade de pixels de regiões importantes
        int top = countBlackPixelsInRegion(image, 0, 0, width, 4);
        int middle = countBlackPixelsInRegion(image, 0, height / 2 - 2, width, height / 2 + 2);
        int bottom = countBlackPixelsInRegion(image, 0, height - 4, width, height);
        int center = countBlackPixelsInRegion(image, width / 3, height / 3, (width / 3) * 2, (height / 3) * 2);

        // Calcula a projeção (quantidade de pixels) de cada linha e coluna da imagem
        int[] horizontal = horizontalProjection(image);
        int[] vertical = verticalProjection(image);

        // Scores por número
        CharacterScore num0 = new CharacterScore('0');
        CharacterScore num1 = new CharacterScore('1');
        CharacterScore num2 = new CharacterScore('2');
        CharacterScore num5 = new CharacterScore('5');
        CharacterScore num7 = new CharacterScore('7');

        // Número 0
        if (holes == 1)
            num0.score += STRONG_WEIGHT;
        if (holes != 1)
            num0.score += LARGE_PENALTY;
        if (center == 0)
            num0.score += STRONG_WEIGHT;
        if (horizontal[2] > horizontal[10])
            num0.score += MEDIUM_WEIGHT;

        // Número 1
        if (holes == 0)
            num1.score += MEDIUM_WEIGHT;
        if (holes != 0)
            num1.score += LARGE_PENALTY;
        if (middle < top && middle < bottom)
            num1.score += MEDIUM_WEIGHT;
        if (vertical[10] > 15 && vertical[12] > 15)
            num1.score += MEDIUM_WEIGHT;

        // Número 2
        if (holes == 0)
            num2.score += MEDIUM_WEIGHT;
        if (holes != 0)
            num2.score += LARGE_PENALTY;
        if (middle < top && middle < bottom)
            num2.score += MEDIUM_WEIGHT;
        if (center < 15)
            num2.score += MEDIUM_WEIGHT;

        // Número 5
        if (holes == 0)
            num5.score += MEDIUM_WEIGHT;
        if (holes != 0)
            num5.score += LARGE_PENALTY;
        if (top > 30 && middle > 30 && bottom > 30)
            num5.score += STRONG_WEIGHT;
        if (horizontal[2] < 5 && horizontal[width - 3] < 5)
            num5.score += MEDIUM_WEIGHT;

        // Número 7
        if (holes == 0)
            num7.score += MEDIUM_WEIGHT;
        if (holes != 0)
            num7.score += LARGE_PENALTY;
        if (top > middle && top > bottom)
            num7.score += MEDIUM_WEIGHT;
        if (center < 10)
            num7.score += MEDIUM_WEIGHT;
        if (horizontal[0] == horizontal[1])
            num7.score += STRONG_WEIGHT;

        // Encontra o número com o maior score
        CharacterScore best = num0;
        CharacterScore[] scores = { num1, num2, num5, num7 };
        for (CharacterScore score : scores) {
            if (score.score > best.score)
                best = score;
        }

        // Se exibe informações de debug
        if (showDebug) {
            StringBuilder debug = new StringBuilder();
            debug.append(matrixToString(image));
            debug.append("-----------------------------------\n");
            debug.append("Score por número:\n");
            debug.append("0: ").append(num0.score).append("\n");
            debug.append("1: ").append(num1.score).append("\n");
            debug.append("2: ").append(num2.score).append("\n");
            debug.append("5: ").append(num5.score).append("\n");
            debug.append("7: ").append(num7.score).append("\n");
            debug.append("Best Score: ").append(best.character).append("-").append(best.score).append("\n");
            debug.append("-----------------------------------\n");
            debug.append("Dados extraídos:\n");
            debug.append("Holes: ").append(holes).append("\n");
            debug.append("Top: ").append(top).append("\n");
            debug.append("Middle: ").append(middle).append("\n");
            debug.append("Bottom: ").append(bottom).append("\n");
            debug.append("Center: ").append(center).append("\n");
            imageLabFunctions.showMessage(debug.toString());
        }

        // Se o melhor score for muito baixo, considera como número não reconhecido
        if (best.score < 5)
            return '?';

        return best.character;
    }

    /**
     * Realiza a busca das barras (flood fill) na imagem
     * 
     * @param image Imagem a ser processada
     * @return Lista de objeto contendo os dados das barras
     */
    private List<ImageRegion> findBars(BufferedImage image, StringBuilder debug) {
        // Cria uma imagem com as características da imagem a ser processada
        BufferedImage thresholdImage = imageLabFunctions.createImage(image);

        // Aplica um threshold para deixar as barras pretas
        thresholdImage = imageLabFunctions.threshold(image, 180);

        // Dimensões da imagem a ser processada
        int width = image.getWidth();
        int height = image.getHeight();

        // Matriz para marcar os pixels já visitados
        boolean[][] visited = new boolean[width][height];

        // Lista de objeto contendo os dados das barras
        List<ImageRegion> bars = new ArrayList<>();

        // Percorre os pixels da imagem
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // Se o pixel já foi visitado, ignora o pixel
                if (visited[x][y])
                    continue;

                // Se o pixel não for preto, ignora o pixel
                if (!isBlackPixel(thresholdImage, x, y))
                    continue;

                // Detecta a cor predominante no pixel
                String color = detectColor(thresholdImage, x, y);

                // Extrai o objeto da imagem
                ImageRegion objectRegion = floodFillObject(thresholdImage, visited, x, y, color);

                // Ignora ruído pequeno (áreas com menos de 20 pixels)
                if (objectRegion.size < 20)
                    continue;

                // Se a região não for suficientemente alta, ignora a região (não é uma barra)
                if (objectRegion.maxY - objectRegion.minY < 50)
                    continue;

                bars.add(objectRegion);
            }
        }

        // Adiciona ao debug as barras encontradas
        debug.append("-------------------------------------\n");
        for (ImageRegion bar : bars) {
            debug.append("Barra: ")
                    .append("top=").append(bar.minY)
                    .append(" bottom=").append(bar.maxY)
                    .append(" height=").append(bar.maxY - bar.minY)
                    .append("\n");
        }

        return bars;
    }

    /**
     * Encontra a barra mais alta entre as barras encontradas
     *
     * @param bars Lista de barras encontradas
     * @return Objeto representando a barra mais alta
     */
    private ImageRegion findTallestBar(List<ImageRegion> bars) {
        // Maior barra encontrada
        ImageRegion tallest = null;

        // Percorre todas as barras detectadas
        for (ImageRegion bar : bars) {
            // Calcula a altura da barra atual
            int height = bar.maxY - bar.minY;

            // Se for a primeira barra ou a barra possui altura superior à atual maior barra
            if (tallest == null || height > (tallest.maxY - tallest.minY))
                tallest = bar;
        }

        return tallest;
    }

    /**
     * Encontra a barra mais baixa entre as barras encontradas
     *
     * @param bars Lista de barras encontradas
     * @return Objeto representando a barra mais baixa
     */
    private ImageRegion findShortestBar(List<ImageRegion> bars) {
        // Menor barra encontrada
        ImageRegion shortest = null;

        // Percorre todas as barras detectadas
        for (ImageRegion bar : bars) {
            // Calcula a altura da barra atual
            int height = bar.maxY - bar.minY;

            // Se for a primeira barra ou a barra possui altura inferior à atual menor barra
            if (shortest == null || height < (shortest.maxY - shortest.minY))
                shortest = bar;
        }

        return shortest;
    }

    /**
     * Encontra o valor do eixo Y mais próximo da posição informada
     * 
     * @param y          Coordenada Y para a qual se deseja encontrar um valor do
     *                   eixo
     * @param axisValues Lista de valores do eixo
     * @return Valor do eixo mais próximo
     */
    private int findClosestAxisValue(int y, List<AxisValue> axisValues) {
        // Assume inicialmente o primeiro valor da lista como o melhor candidato
        AxisValue best = axisValues.get(0);

        // Percorre todas as marcações do eixo
        for (AxisValue axis : axisValues) {
            // Se a marcação atual estiver mais próxima da coordenada informada
            if (Math.abs(axis.y - y) < Math.abs(best.y - y))
                best = axis;
        }

        return best.value;
    }

    /**
     * Representa uma marcação identificada no eixo Y do gráfico
     */
    private static class AxisValue {
        int value;
        int y;

        AxisValue(int value, int y) {
            this.value = value;
            this.y = y;
        }
    }

    /***********************************************************************************************
     * Funções gerais
     ***********************************************************************************************/
    /**
     * Realiza o preenchimento do objeto (flood fill) da imagem
     * 
     * @param image   Imagem a ser processada
     * @param visited Matriz para marcar os pixels já visitados
     * @param startX  Coordenada X do pixel inicial
     * @param startY  Coordenada Y do pixel inicial
     * @param color   Cor alvo para o preenchimento
     * @return Objeto contendo os dados da região do objeto
     */
    private ImageRegion floodFillObject(BufferedImage image, boolean[][] visited, int startX, int startY,
            String color) {
        return floodFillColor(image, visited, startX, startY, color);
    }

    /**
     * Realiza o preenchimento de uma região (flood fill) na imagem
     * 
     * @param image   Imagem a ser processada
     * @param visited Matriz para marcar os pixels já visitados
     * @param startX  Coordenada X do pixel inicial
     * @param startY  Coordenada Y do pixel inicial
     * @param color   Cor esperada para a região
     * @return Objeto contendo os dados da região
     */
    private ImageRegion floodFillColor(BufferedImage image, boolean[][] visited, int startX, int startY, String color) {
        // Fila do preenchimento
        Queue<Point> queue = new LinkedList<>();

        // Adiciona o pixel inicial à fila
        queue.add(new Point(startX, startY));

        // Valores mínimos e máximos do pixels da imagem
        int minX = startX;
        int minY = startY;
        int maxX = startX;
        int maxY = startY;

        // Contador para o tamanho da região
        int size = 0;

        // Enquanto a fila não estiver vazia
        while (!queue.isEmpty()) {
            // Remove o próximo ponto da fila, salvando suas coordenadas
            Point p = queue.poll();
            int x = p.x;
            int y = p.y;

            // Se as coordenadas estiverem fora dos limites da imagem, ignora o pixel
            if (isOutOfBounds(x, y, visited))
                continue;

            // Se o pixel já foi visitado, ignora o pixel
            if (visited[x][y])
                continue;

            // Se o pixel não for da cor esperada, ignora o pixel
            if (!isPixelColor(image, x, y, color))
                continue;

            // Indica que o pixel foi visitado
            visited[x][y] = true;

            // Incrementa o contador para o tamanho da região
            size++;

            if (x < minX)
                minX = x;

            if (y < minY)
                minY = y;

            if (x > maxX)
                maxX = x;

            if (y > maxY)
                maxY = y;

            // Adiciona os pixels vizinhos à fila
            addNeighbors(queue, x, y);
        }

        return new ImageRegion(minX, minY, maxX, maxY, size);
    }

    /**
     * Conta o número de buracos em um caractere
     * 
     * @param image Imagem contendo um caractere a ser analisada
     * @return Número de buracos em um caractere
     */
    private int countHolesCharacter(BufferedImage image) {
        // Dimensões da imagem
        int height = image.getHeight();
        int width = image.getWidth();

        // Matriz para marcar os pixels já visitados
        boolean[][] visited = new boolean[width][height];

        // Número de buracos encontrados
        int holes = 0;

        // Percorre os pixels da imagem
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // Se o pixel já foi visitado, ignora o pixel
                if (visited[x][y])
                    continue;

                // Se o pixel for preto, ignora o pixel
                if (isBlackPixel(image, x, y))
                    continue;

                // Extrai o buraco da imagem
                boolean touchesBorder = floodFillHole(image, visited, x, y);

                // Se o preenchimento não tocou a borda
                if (!touchesBorder)
                    holes++;
            }
        }

        return holes;
    }

    /**
     * Realiza o preenchimento de buracos (flood fill) na imagem
     * 
     * @param image   Imagem a ser processada
     * @param visited Matriz para marcar os pixels já visitados
     * @param startX  Coordenada X do pixel inicial
     * @param startY  Coordenada Y do pixel inicial
     * @return Se o preenchimento tocou a borda
     */
    private boolean floodFillHole(BufferedImage image, boolean[][] visited, int startX, int startY) {
        // Dimensões da imagem
        int width = image.getWidth();
        int height = image.getHeight();

        // Fila do preenchimento
        Queue<Point> queue = new LinkedList<>();

        // Adiciona o pixel inicial à fila
        queue.add(new Point(startX, startY));

        // Indica se a região encosta em alguma borda da imagem
        boolean touchesBorder = false;

        // Enquanto a fila não estiver vazia
        while (!queue.isEmpty()) {
            // Remove o próximo ponto da fila, salvando suas coordenadas
            Point p = queue.poll();
            int x = p.x;
            int y = p.y;

            // Se as coordenadas estiverem fora dos limites da imagem, ignora o pixel
            if (isOutOfBounds(x, y, visited))
                continue;

            // Se o pixel já foi visitado, ignora o pixel
            if (visited[x][y])
                continue;

            // Se o pixel for preto, ignora o pixel
            if (isBlackPixel(image, x, y))
                continue;

            // Indica que o pixel foi visitado
            visited[x][y] = true;

            // Se o pixel estiver em uma das extremidades da imagem
            if (x == 0 || y == 0 || x == width - 1 || y == height - 1)
                touchesBorder = true;

            // Adiciona os pixels vizinhos à fila
            addNeighbors(queue, x, y);
        }

        return touchesBorder;
    }

    /**
     * Testa se o ponto está fora dos limites da imagem
     * 
     * @param x       Coordenada X do pixel
     * @param y       Coordenada Y do pixel
     * @param visited Matriz para marcar os pixels já visitados
     * @return True se o ponto está fora dos limites da imagem, false caso contrário
     */
    private boolean isOutOfBounds(int x, int y, boolean[][] visited) {
        return x < 0 || y < 0 || x >= visited.length || y >= visited[0].length;
    }

    /**
     * Adiciona os pixels vizinhos à fila
     * 
     * @param queue Fila da busca
     * @param x     Coordenada X do pixel
     * @param y     Coordenada Y do pixel
     */
    private void addNeighbors(Queue<Point> queue, int x, int y) {
        queue.add(new Point(x + 1, y));
        queue.add(new Point(x - 1, y));
        queue.add(new Point(x, y + 1));
        queue.add(new Point(x, y - 1));
    }

    /**
     * Conta o número de pixels pretos na região destacada
     * 
     * @param image  Imagem contendo a região a ser analisada
     * @param startX Coordenada X inicial da região
     * @param startY Coordenada Y inicial da região
     * @param endX   Coordenada X final da região
     * @param endY   Coordenada Y final da região
     * @return Quantidade de pixels pretos encontrados na região
     */
    private int countBlackPixelsInRegion(BufferedImage image, int startX, int startY, int endX, int endY) {
        startX = Math.max(0, startX);
        startY = Math.max(0, startY);

        endX = Math.min(image.getWidth(), endX);
        endY = Math.min(image.getHeight(), endY);

        int count = 0;

        for (int y = startY; y < endY; y++) {
            for (int x = startX; x < endX; x++) {
                if (isBlackPixel(image, x, y))
                    count++;
            }
        }

        return count;
    }

    /**
     * Calcula a projeção horizontal da região da imagem
     * 
     * @param image Imagem contendo a região a ser analisada
     * @return Vetor contendo a quantidade de pixels pretos por linha
     */
    private int[] horizontalProjection(BufferedImage image) {
        int[] projection = new int[image.getHeight()];

        for (int y = 0; y < image.getHeight(); y++) {
            int count = 0;
            for (int x = 0; x < image.getWidth(); x++) {
                if (isBlackPixel(image, x, y))
                    count++;
            }
            projection[y] = count;
        }

        return projection;
    }

    /**
     * Calcula a projeção vertical da região da imagem
     * 
     * @param image Imagem contendo a região a ser analisada
     * @return Vetor contendo a quantidade de pixels pretos por coluna
     */
    private int[] verticalProjection(BufferedImage image) {
        int[] projection = new int[image.getWidth()];

        for (int x = 0; x < image.getWidth(); x++) {
            int count = 0;
            for (int y = 0; y < image.getHeight(); y++) {
                if (isBlackPixel(image, x, y))
                    count++;
            }
            projection[x] = count;
        }

        return projection;
    }

    /**
     * Gera a matriz de pixels da imagem em texto
     *
     * @param image Imagem a ser impressa
     * @return Texto contendo a matriz
     */
    private String matrixToString(BufferedImage image) {
        StringBuilder matrix = new StringBuilder();

        // Percorre os pixels da imagem
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if (isBlackPixel(image, x, y)) {
                    matrix.append("1");
                } else {
                    matrix.append("0");
                }
            }
            matrix.append("\n");
        }

        // Exibe a matriz no console
        System.out.println(matrix.toString());

        return matrix.toString();

    }

    /**
     * Recorta uma região da imagem
     * 
     * @param image       Imagem a ser processada
     * @param imageRegion Objeto contendo os dados da região da imagem
     * @return Imagem recortada contendo apenas a região
     */
    private BufferedImage cropRegion(BufferedImage image, ImageRegion imageRegion) {
        // Define os valores mínimos da imagem a ser processada
        int minX = Math.max(0, imageRegion.minX);
        int minY = Math.max(0, imageRegion.minY);

        // Define os valores máximos da imagem a ser processada
        int maxX = Math.min(image.getWidth() - 1, imageRegion.maxX);
        int maxY = Math.min(image.getHeight() - 1, imageRegion.maxY);

        // Calcula as dimensões da nova imagem com base nos valores mínimos e máximos
        int width = maxX - minX + 1;
        int height = maxY - minY + 1;

        // Cria uma nova imagem para o recorte
        BufferedImage cropped = new BufferedImage(width, height, image.getType());

        // Percorre os pixels da região e copia para a nova imagem
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(minX + x, minY + y);
                cropped.setRGB(x, y, rgb);
            }
        }

        return cropped;
    }

    /**
     * Redimensiona a imagem
     * 
     * @param image     Imagem a ser redimensionada
     * @param newWidth  Largura da nova imagem
     * @param newHeight Altura da nova imagem
     * @return Imagem redimensionada
     */
    private BufferedImage resizeImage(BufferedImage image, int newWidth, int newHeight) {
        // Cria uma nova imagem para o redimensionamento
        BufferedImage resized = new BufferedImage(newWidth, newHeight, image.getType());

        // Percorre os pixels da região e copia para a nova imagem
        for (int y = 0; y < newHeight; y++) {
            for (int x = 0; x < newWidth; x++) {
                int originalX = x * image.getWidth() / newWidth;
                int originalY = y * image.getHeight() / newHeight;
                int rgb = image.getRGB(originalX, originalY);
                resized.setRGB(x, y, rgb);
            }
        }

        return resized;
    }

    /***********************************************************************************************
     * Funções gerais para cores
     ***********************************************************************************************/
    /**
     * Verifica se um pixel é vermelho
     * 
     * @param image Imagem com o pixel a ser testado
     * @param x     Coordenada X do pixel
     * @param y     Coordenada Y do pixel
     * @return True se o pixel é vermelho, false caso contrário
     */
    private boolean isRedPixel(BufferedImage image, int x, int y) {
        return isPixelColor(image, x, y, RED);
    }

    /**
     * Verifica se um pixel é branco
     * 
     * @param image Imagem com o pixel a ser testado
     * @param x     Coordenada X do pixel
     * @param y     Coordenada Y do pixel
     * @return True se o pixel é branco, false caso contrário
     */
    private boolean isWhitePixel(BufferedImage image, int x, int y) {
        return isPixelColor(image, x, y, WHITE);
    }

    /**
     * Verifica se um pixel é preto
     * 
     * @param image Imagem com o pixel a ser testado
     * @param x     Coordenada X do pixel
     * @param y     Coordenada Y do pixel
     * @return True se o pixel é preto, false caso contrário
     */
    private boolean isBlackPixel(BufferedImage image, int x, int y) {
        return isPixelColor(image, x, y, BLACK);
    }

    /**
     * Verifica se um pixel possui a cor informada
     * 
     * @param image         Imagem com o pixel a ser testado
     * @param x             Coordenada X do pixel
     * @param y             Coordenada Y do pixel
     * @param expectedColor Cor esperada para o pixel
     * @return True se o pixel possuir a cor informada, false caso contrário
     */
    private boolean isPixelColor(BufferedImage image, int x, int y, String expectedColor) {
        // Detecta a cor predominante no pixel
        String color = detectColor(image, x, y);

        // Se o pixel não for da cor esperada
        if (!expectedColor.equals(color))
            return false;

        return true;
    }

    /**
     * Detecta a cor predominante no pixel
     * 
     * @param image Imagem a ser processada
     * @param x     Coordenada X do pixel
     * @param y     Coordenada Y do pixel
     * @return String representando a cor detectada
     */
    private String detectColor(BufferedImage image, int x, int y) {
        // Encontra os valores RGB do pixel
        int rgb = image.getRGB(x, y);
        int r = imageLabFunctions.getR(rgb);
        int g = imageLabFunctions.getG(rgb);
        int b = imageLabFunctions.getB(rgb);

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

        // Cor preta
        if (r < 100 && g < 100 && b < 100)
            return BLACK;

        return null;
    }

    /***********************************************************************************************
     * Classes gerais internas
     ***********************************************************************************************/
    /**
     * Classe para armazenar dados de regiões da imagem
     */
    private static class ImageRegion {
        int minX;
        int minY;
        int maxX;
        int maxY;
        int size;

        private ImageRegion(int minX, int minY, int maxX, int maxY, int size) {
            this.minX = minX;
            this.minY = minY;
            this.maxX = maxX;
            this.maxY = maxY;
            this.size = size;
        }
    }

    /**
     * Classe para armazenar a pontuação de um caractere
     */
    private static class CharacterScore {
        char character;
        int score;

        private CharacterScore(char character) {
            this.character = character;
            this.score = 0;
        }
    }
}
