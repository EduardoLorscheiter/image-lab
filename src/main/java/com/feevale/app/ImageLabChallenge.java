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

public class ImageLabChallenge {
    // Constantes para as cores
    private static final String RED = "RED";
    private static final String GREEN = "GREEN";
    private static final String BLUE = "BLUE";
    private static final String YELLOW = "YELLOW";
    private static final String WHITE = "WHITE";
    private static final String BLACK = "BLACK";

    // Tamanho da imagem com a letra encontrada
    private static final int LETTER_SIZE = 20;
    // Tamanho da imagem com a região da placa encontrada
    private static final int SIGN_SIZE = 60;

    // Pesos das características das letras
    private static final int WEAK_WEIGHT = 5;
    private static final int MEDIUM_WEIGHT = 10;
    private static final int STRONG_WEIGHT = 20;
    // Pesos para as penalidades
    private static final int LARGE_PENALTY = -15;

    // Funções de manipulação de imagens
    private ImageLabFunctions imageLabFunctions;

    // Indica se deve exibir o "debug"
    private static boolean showDebug = false;

    /**
     * Construtor da classe de funções do ImageLab
     * 
     * @param imageLabFunctions Referência para as funções do ImageLab
     */
    public ImageLabChallenge(ImageLabFunctions imageLabFunctions) {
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
    public String challenge1(BufferedImage originalImage) {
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
    public String challenge2(BufferedImage originalImage) {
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
                int size = floodFillObject(originalImage, visited, x, y, color);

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

        return redCount + " vermelho(s), " +
                blueCount + " azul(is), " +
                greenCount + " verde(s), " +
                yellowCount + " amarelo(s)";
    }

    /**
     * Realiza o preenchimento do objeto (flood fill) da imagem
     * 
     * @param image       Imagem a ser processada
     * @param visited     Matriz para marcar os pixels já visitados
     * @param startX      Coordenada X do pixel inicial
     * @param startY      Coordenada Y do pixel inicial
     * @param targetColor Cor alvo para o preenchimento
     * @return Tamanho do objeto preenchido
     */
    private int floodFillObject(BufferedImage image, boolean[][] visited, int startX, int startY, String targetColor) {
        // Dimensões da imagem
        int width = image.getWidth();
        int height = image.getHeight();

        // Fila do preenchimento
        Queue<Point> queue = new LinkedList<>();

        // Adiciona o pixel inicial à fila
        queue.add(new Point(startX, startY));

        // Contador para o tamanho do objeto
        int size = 0;

        // Enquanto a fila não estiver vazia
        while (!queue.isEmpty()) {
            // Remove o próximo ponto da fila, salvando suas coordenadas
            Point p = queue.poll();
            int x = p.x;
            int y = p.y;

            // Se as coordenadas estiverem fora dos limites da imagem, ignora o pixel
            if (isOutOfBounds(x, y, width, height))
                continue;

            // Se o pixel já foi visitado, ignora o pixel
            if (visited[x][y])
                continue;

            // Detecta a cor predominante no pixel
            String color = detectColor(image, x, y);

            // Se não for uma cor válida ou a cor alvo, ignora o pixel
            if (color == null || !color.equals(targetColor))
                continue;

            // Indica que o pixel foi visitado
            visited[x][y] = true;

            // Incrementa o contador para o tamanho do objeto
            size++;

            // Adiciona os pixels vizinhos à fila
            addNeighbors(queue, x, y);
        }

        return size;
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
    public String challenge3(BufferedImage originalImage) {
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

                // Recorta a letra da imagem
                BufferedImage cropped = cropRegion(originalImage, letterRegion);

                // Redimensiona a imagem contendo a letra
                BufferedImage normalized = resizeImage(cropped, LETTER_SIZE, LETTER_SIZE);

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
        // Dimensões da imagem
        int width = image.getWidth();
        int height = image.getHeight();

        // Fila do preenchimento
        Queue<Point> queue = new LinkedList<>();

        // Adiciona o pixel inicial à fila
        queue.add(new Point(startX, startY));

        // Valores mínimos e máximos do pixels da imagem
        int minX = startX;
        int minY = startY;
        int maxX = startX;
        int maxY = startY;

        // Contador para o tamanho da letra
        int size = 0;

        // Enquanto a fila não estiver vazia
        while (!queue.isEmpty()) {
            // Remove o próximo ponto da fila, salvando suas coordenadas
            Point p = queue.poll();
            int x = p.x;
            int y = p.y;

            // Se as coordenadas estiverem fora dos limites da imagem, ignora o pixel
            if (isOutOfBounds(x, y, width, height))
                continue;

            // Se o pixel já foi visitado, ignora o pixel
            if (visited[x][y])
                continue;

            // Se o pixel não for preto, ignora o pixel
            if (!isBlackPixel(image, x, y))
                continue;

            // Indica que o pixel foi visitado
            visited[x][y] = true;

            // Incrementa o contador para o tamanho da letra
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
        int holes = countHolesLetter(image);

        // Calcula a quantidade de pixels de regiões importantes
        int top = countBlackPixelsInRegion(image, 0, 0, width, 4);
        int middle = countBlackPixelsInRegion(image, 0, height / 2 - 2, width, height / 2 + 2);
        int bottom = countBlackPixelsInRegion(image, 0, height - 4, width, height);
        int center = countBlackPixelsInRegion(image, width / 3, height / 3, (width / 3) * 2, (height / 3) * 2);

        // Calcula a projeção (quantidade de pixels) de cada linha e coluna da imagem
        int[] horizontal = horizontalProjection(image);
        int[] vertical = verticalProjection(image);

        // Scores por letra
        LetterScore A = new LetterScore('A');
        LetterScore B = new LetterScore('B');
        LetterScore C = new LetterScore('C');
        LetterScore M = new LetterScore('M');
        LetterScore X = new LetterScore('X');
        LetterScore Y = new LetterScore('Y');
        LetterScore Z = new LetterScore('Z');

        // Letra A
        if (holes == 1)
            A.score += STRONG_WEIGHT;
        if (holes != 1)
            A.score += LARGE_PENALTY;
        if (top < middle && middle < bottom)
            A.score += MEDIUM_WEIGHT;
        if (horizontal[2] < horizontal[12])
            A.score += MEDIUM_WEIGHT;

        // Letra B
        if (holes >= 2)
            B.score += STRONG_WEIGHT;
        if (holes < 2)
            B.score += LARGE_PENALTY;
        if (vertical[2] > vertical[width - 3])
            B.score += WEAK_WEIGHT;

        // Letra C
        if (holes == 0)
            C.score += MEDIUM_WEIGHT;
        if (holes != 0)
            C.score += LARGE_PENALTY;
        if (middle < top && middle < bottom)
            C.score += MEDIUM_WEIGHT;
        if (center < 15)
            C.score += MEDIUM_WEIGHT;
        if (vertical[2] > 12 && vertical[width - 2] <= 10)
            C.score += STRONG_WEIGHT;

        // Letra M
        if (holes == 0)
            M.score += MEDIUM_WEIGHT;
        if (holes != 0)
            M.score += LARGE_PENALTY;
        if (center > 30)
            M.score += STRONG_WEIGHT;
        if (vertical[2] > 15 && vertical[width - 2] > 15)
            M.score += STRONG_WEIGHT;

        // Letra X
        if (holes == 0)
            X.score += MEDIUM_WEIGHT;
        if (holes != 0)
            X.score += LARGE_PENALTY;
        if (middle < top && middle < bottom)
            X.score += MEDIUM_WEIGHT;
        if (center > 30)
            X.score += STRONG_WEIGHT;
        if (horizontal[2] > horizontal[10] && horizontal[width - 2] > horizontal[10])
            X.score += MEDIUM_WEIGHT;

        // Letra Y
        if (holes == 0)
            Y.score += MEDIUM_WEIGHT;
        if (holes != 0)
            Y.score += LARGE_PENALTY;
        if (center > 30)
            Y.score += STRONG_WEIGHT;
        if (horizontal[2] > horizontal[10] && horizontal[10] > horizontal[18])
            Y.score += MEDIUM_WEIGHT;
        if (vertical[width / 2] > 10)
            Y.score += WEAK_WEIGHT;

        // Letra Z
        if (holes == 0)
            Z.score += MEDIUM_WEIGHT;
        if (holes != 0)
            Z.score += LARGE_PENALTY;
        if (middle < top && middle < bottom)
            Z.score += MEDIUM_WEIGHT;
        if (center > 25 && center < 30)
            Z.score += MEDIUM_WEIGHT;
        if (horizontal[1] > 15 && horizontal[10] < 10 && horizontal[18] > 15)
            Z.score += STRONG_WEIGHT;

        // Encontra a letra com o maior score
        LetterScore best = A;
        LetterScore[] scores = { B, C, M, X, Y, Z };
        for (LetterScore s : scores) {
            if (s.score > best.score)
                best = s;
        }

        // Se exibe informações de debug
        if (showDebug) {
            StringBuilder debug = new StringBuilder();
            debug.append(matrixToString(image));
            debug.append("-----------------------------------\n");
            debug.append("Score por letra:\n");
            debug.append("A: ").append(A.score).append("\n");
            debug.append("B: ").append(B.score).append("\n");
            debug.append("C: ").append(C.score).append("\n");
            debug.append("M: ").append(M.score).append("\n");
            debug.append("X: ").append(X.score).append("\n");
            debug.append("Y: ").append(Y.score).append("\n");
            debug.append("Z: ").append(Z.score).append("\n");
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

        return best.letter;
    }

    /**
     * Conta o número de buracos na letra
     * 
     * @param image Imagem contendo a letra a ser analisada
     * @return Número de buracos na letra
     */
    private int countHolesLetter(BufferedImage image) {
        // Dimensões da imagem
        int width = image.getWidth();
        int height = image.getHeight();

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
            if (isOutOfBounds(x, y, width, height))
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
     * Conta o número de pixels pretos na região destacada
     * 
     * @param image  Imagem contendo a letra a ser analisada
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
     * Calcula a projeção horizontal da imagem
     * 
     * @param image Imagem contendo a letra a ser analisada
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
     * Calcula a projeção vertical da imagem
     * 
     * @param image Imagem contendo a letra a ser analisada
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
        printMatrix(image);

        StringBuilder matrix = new StringBuilder();
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if (isBlackPixel(image, x, y))
                    matrix.append("1");
                else
                    matrix.append("0");
            }
            matrix.append("\n");
        }

        return matrix.toString();
    }

    /**
     * Imprime a matriz de pixels da imagem
     * 
     * @param image Imagem a ser impressa
     */
    private void printMatrix(BufferedImage image) {
        for (int y = 0; y < image.getHeight(); y++) {
            String line = "";
            for (int x = 0; x < image.getWidth(); x++) {
                if (isBlackPixel(image, x, y))
                    line += "1";
                else
                    line += "0";
            }
            System.out.println(line);
        }
        System.out.println("--------------------");
    }

    /**
     * Classe para armazenar a pontuação da letra
     */
    private class LetterScore {
        char letter;
        int score;

        private LetterScore(char letter) {
            this.letter = letter;
            this.score = 0;
        }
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
    public String challenge4(BufferedImage originalImage) {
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
                // vermelhas dentro dela.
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

                // Normaliza a imagem contendo a região da placa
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
        // Dimensões da imagem
        int width = image.getWidth();
        int height = image.getHeight();

        // Fila do preenchimento
        Queue<Point> queue = new LinkedList<>();

        // Adiciona o pixel inicial à fila
        queue.add(new Point(startX, startY));

        // Valores mínimos e máximos do pixels da imagem
        int minX = startX;
        int minY = startY;
        int maxX = startX;
        int maxY = startY;

        // Contador para o tamanho da placa
        int size = 0;

        // Enquanto a fila não estiver vazia
        while (!queue.isEmpty()) {
            // Remove o próximo ponto da fila, salvando suas coordenadas
            Point p = queue.poll();
            int x = p.x;
            int y = p.y;

            // Se as coordenadas estiverem fora dos limites da imagem, ignora o pixel
            if (isOutOfBounds(x, y, width, height))
                continue;

            // Se o pixel já foi visitado, ignora o pixel
            if (visited[x][y])
                continue;

            // Se o pixel não for vermelho, ignora o pixel
            // Obs.: flood fill cresce somente na borda da placa
            if (!isRedPixel(image, x, y))
                continue;

            // Indica que o pixel foi visitado
            visited[x][y] = true;

            // Incrementa o contador para o tamanho da letra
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
            signMatrixToString(image);
            StringBuilder debug = new StringBuilder();
            debug.append("Dados extraídos:\n");
            debug.append("Octagon: ").append(octagon).append("\n");
            debug.append("Diagonal: ").append(diagonal).append("\n");
            debug.append("VerticalBlackLine: ").append(verticalBlackLine).append("\n");
            imageLabFunctions.showMessage(debug.toString());
        }

        if (octagon && isPareSign(image))
            return "Pare";

        if (diagonal) {
            if (verticalBlackLine)
                return "Sentido proibido";
            return "Proibido estacionar";
        }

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

    private String signMatrixToString(BufferedImage image) {

        StringBuilder matrix = new StringBuilder();

        for (int y = 0; y < image.getHeight(); y++) {

            for (int x = 0; x < image.getWidth(); x++) {

                // Detecta a cor predominante no pixel
                String color = detectColor(image, x, y);

                if (RED.equals(color))
                    matrix.append("R");
                else if (WHITE.equals(color))
                    matrix.append("W");
                else if (BLACK.equals(color))
                    matrix.append("B");
                else
                    matrix.append("?");
            }

            matrix.append("\n");
        }

        matrix.append("-----------------------------------\n");

        return matrix.toString();
    }

    /**
     * Verifica se possui uma faixa diagonal vermelha
     */
    private boolean hasDiagonalStripe(BufferedImage image) {

        int consecutiveRed = 0;
        int maxConsecutiveRed = 0;

        int centerStartX = image.getWidth() / 4;
        int centerEndX = (image.getWidth() / 4) * 3;

        int centerStartY = image.getHeight() / 4;
        int centerEndY = (image.getHeight() / 4) * 3;

        for (int y = centerStartY; y < centerEndY; y++) {

            int x = (int) ((double) y / image.getHeight() * image.getWidth());

            // só considera se estiver no centro
            if (x < centerStartX || x > centerEndX)
                continue;

            boolean foundRed = false;

            for (int offset = -5; offset <= 5; offset++) {

                int px = x + offset;

                if (px < 0 || px >= image.getWidth())
                    continue;

                // Detecta a cor predominante no pixel
                String color = detectColor(image, px, y);

                if (RED.equals(color)) {
                    foundRed = true;
                    break;
                }
            }

            if (foundRed) {

                consecutiveRed++;

                if (consecutiveRed > maxConsecutiveRed)
                    maxConsecutiveRed = consecutiveRed;

            } else {

                consecutiveRed = 0;
            }
        }

        return maxConsecutiveRed > image.getHeight() * 0.20;
    }

    private boolean isPareSign(BufferedImage image) {

        int red = 0;
        int total = 0;

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {

                total++;

                // Detecta a cor predominante no pixel
                String color = detectColor(image, x, y);

                if (RED.equals(color))
                    red++;
            }
        }

        double redRatio = (double) red / total;

        return redRatio > 0.30
                && !isSpeedSign(image);
    }

    private boolean isSpeedSign(BufferedImage image) {

        int startX = image.getWidth() / 4;
        int endX = (image.getWidth() / 4) * 3;

        int startY = image.getHeight() / 4;
        int endY = (image.getHeight() / 4) * 3;

        int white = 0;
        int black = 0;
        int total = 0;

        for (int y = startY; y < endY; y++) {
            for (int x = startX; x < endX; x++) {

                total++;

                // Detecta a cor predominante no pixel
                String color = detectColor(image, x, y);

                if (WHITE.equals(color))
                    white++;

                if (isBlackPixel(image, x, y))
                    black++;
            }
        }

        double whiteRatio = (double) white / total;
        double blackRatio = (double) black / total;

        return whiteRatio > 0.55
                && blackRatio > 0.03;
    }

    private boolean hasVerticalBlackLine(BufferedImage image) {

        int maxBlackInColumn = 0;

        int startX = image.getWidth() / 3;
        int endX = image.getWidth() * 2 / 3;

        for (int x = startX; x < endX; x++) {

            int black = 0;

            for (int y = 0; y < image.getHeight(); y++) {

                if (isBlackPixel(image, x, y))
                    black++;
            }

            if (black > maxBlackInColumn)
                maxBlackInColumn = black;
        }

        return maxBlackInColumn > image.getHeight() * 0.40;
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
    public String challenge5(BufferedImage originalImage) {
        return "Desafio 5";
    }

    /***********************************************************************************************
     * Funções gerais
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

    /**
     * Testa se o ponto está fora dos limites da imagem
     * 
     * @param x      Coordenada X do pixel
     * @param y      Coordenada Y do pixel
     * @param width  Largura da imagem
     * @param height Altura da imagem
     * @return True se o ponto está fora dos limites da imagem, false caso contrário
     */
    private boolean isOutOfBounds(int x, int y, int width, int height) {
        return x < 0 || y < 0 || x >= width || y >= height;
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
        BufferedImage cropped = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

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
        BufferedImage resized = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);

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

    /**
     * Classe para armazenar dados de regiões da imagem
     */
    private class ImageRegion {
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
}
