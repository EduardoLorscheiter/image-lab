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
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import javax.swing.JFrame;

import com.feevale.util.DebugBuilder;
import com.feevale.util.Message;

public class ImageLabChallenge {
    // Referência para a janela principal
    private JFrame parent;

    // Funções de manipulação de imagens
    private ImageLabFunctions imageLabFunctions;

    // Tipos de cores
    private enum ColorType {
        RED,
        GREEN,
        BLUE,
        YELLOW,
        WHITE,
        BLACK
    }

    // Tamanho da imagem com o caractere encontrado
    private static final int CHARACTER_SIZE = 20;
    // Tamanho da imagem com a região da placa encontrada
    private static final int SIGN_SIZE = 50;

    // Tamanho mínimo do relógio
    private static final int MIN_CLOCK_SIZE = 100;
    // Tamanho mínimo do objeto
    private static final int MIN_OBJECT_SIZE = 20;
    // Tamanho mínimo do caractere
    private static final int MIN_CARACTERE_SIZE = 20;
    // Tamanho mínimo da placa
    private static final int MIN_SIGN_SIZE = 100;
    // Tamanho mínimo da barra do gráfico
    private static final int MIN_BAR_HEIGHT = 50;

    // Tamanho do raio de busca ao redor do centro do relógio
    private static final int HAND_CENTER_RADIUS = 20;

    // Distância para a busca de continuidade de pixels
    private static final int CONTINUITY_SEARCH_DISTANCE = 50;

    // Valor padrão para o ângulo dos ponteiros do relógio
    private static final double DEFAULT_ANGLE = 0.0;

    // Hora mínima e máxima
    private static final int MIN_HOUR = 0;
    private static final int MAX_HOUR = 12;
    // Minuto mínimo e máximo
    private static final int MIN_MINUTE = 0;
    private static final int MAX_MINUTE = 60;
    // Minutos entre marcas de hora
    private static final int MINUTES_BETWEEN_HOUR_MARKS = 5;

    // Circunferência completa
    private static final int FULL_CIRCLE_DEGREES = 360;
    // Meio círculo
    private static final int HALF_CIRCLE_DEGREES = 180;
    // Posição das 12 horas
    private static final int TWELVE_O_CLOCK_ANGLE = 90;
    // Graus entre horas consecutivas
    private static final int DEGREES_PER_HOUR = 30;
    // Graus entre minutos consecutivos
    private static final int DEGREES_PER_MINUTE = 6;

    // Proporção máxima para ser o centro do relógio (55%)
    private static final double MAX_CLOCK_CENTER_RATIO = 0.55;
    // Proporção mínima para ser um octógono (55%)
    private static final double MIN_OCTAGON_RATIO = 0.55;
    // Proporção mínima de vermelho para ser uma faixa diagonal vermelha (20%)
    private static final double MIN_DIAGONAL_STRIPE_RATIO = 0.20;
    // Proporção mínima de preto para ser uma linha vertical preta (40%)
    private static final double MIN_VERTICAL_STRIPE_RATIO = 0.40;

    // Proporção mínima de branco para ser uma placa de velocidade máxima (30%)
    private static final double MIN_STOP_RED_RATIO = 0.30;
    // Proporção mínima de branco para ser uma placa de velocidade máxima (55%)
    private static final double MIN_SPEED_SIGN_WHITE_RATIO = 0.55;
    // Proporção mínima de preto para ser uma placa de velocidade máxima (3%)
    private static final double MIN_SPEED_SIGN_BLACK_RATIO = 0.03;

    // Pesos das características dos caracteres
    private static final int WEAK_WEIGHT = 5;
    private static final int MEDIUM_WEIGHT = 10;
    private static final int STRONG_WEIGHT = 20;
    // Pesos para as penalidades
    private static final int LARGE_PENALTY = -15;

    // Indica se deve exibir o "debug"
    private static final boolean SHOW_DEBUG = false;

    /**
     * Construtor da classe de funções do ImageLab
     * 
     * @param parent            Referência para a janela principal
     * @param imageLabFunctions Referência para as funções do ImageLab
     */
    protected ImageLabChallenge(JFrame parent, ImageLabFunctions imageLabFunctions) {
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
     * @return Mensagem resultante do desafio
     */
    protected String challenge1(BufferedImage originalImage) {
        // Cria um DebugBuilder para armazenar informações de debug
        DebugBuilder debug = new DebugBuilder(parent, SHOW_DEBUG);

        // Cria uma imagem com as características de outra imagem aplicando um threshold
        BufferedImage thresholdImage = createThresholdImage(originalImage, 220);

        // Extrai a região do relógio da imagem
        ImageRegion clockRegion = findClock(thresholdImage, debug);
        if (clockRegion == null)
            return "Relógio não encontrado!";

        // Localiza regiões do centro da imagem candidatas a serem ponteiros do relógio
        List<ClockPoint> candidatesClockHands = findCandidatesClockHands(thresholdImage, clockRegion, debug);
        if (candidatesClockHands == null || candidatesClockHands.isEmpty())
            return "Centro dos ponteiros do relógio não encontrado!";

        // Localiza os principais ângulos candidatos a ponteiros do relógio
        List<HandAngle> mainAngles = findMainAngles(candidatesClockHands, debug);
        if (mainAngles.isEmpty() || mainAngles.size() > 2)
            return "Não foi possível detectar os ponteiros!";

        // Encontra os minutos e as horas do relógio
        ClockTime time = getTime(mainAngles, debug);

        // Exibe informações de debug
        debug.show();

        return String.format("%02d:%02d", time.hour, time.minutes);
    }

    /**
     * Realiza a busca do relógio (flood fill) na imagem
     * 
     * @param image Imagem a ser processada
     * @param debug DebugBuilder para armazenar informações de debug
     * @return Objeto contendo os dados do relógio
     */
    private ImageRegion findClock(BufferedImage image, DebugBuilder debug) {
        // Dimensões da imagem a ser processada
        int width = image.getWidth();
        int height = image.getHeight();

        // Matriz para marcar os pixels já visitados
        boolean[][] visited = new boolean[width][height];

        // Objeto para armazenar os dados do relógio encontrado
        ImageRegion clock = null;

        // Percorre os pixels da imagem
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // Se o pixel já foi visitado, ignora o pixel
                if (visited[x][y])
                    continue;

                // Se o pixel não for preto, ignora o pixel
                if (!isBlackPixel(image, x, y))
                    continue;

                // Extrai o objeto da imagem
                ImageRegion clockRegion = floodFillClock(image, visited, x, y);

                // Marca toda a bounding box da região extraída como visitada
                // Obs.: Já processou este relógio inteiro. Não precisa mais procurar regiões.
                for (int yy = clockRegion.minY; yy <= clockRegion.maxY; yy++) {
                    for (int xx = clockRegion.minX; xx <= clockRegion.maxX; xx++) {
                        visited[xx][yy] = true;
                    }
                }

                // Ignora ruído pequeno
                if (clockRegion.size < MIN_CLOCK_SIZE)
                    continue;

                // Salva o relógio encontrado, caso seja o primeiro ou seja maior
                if (clock == null || clockRegion.size > clock.size)
                    clock = clockRegion;
            }
        }

        // Adiciona informações de debug sobre o relógio encontrado
        debug.append("Centro geométrico (x,y) = (");
        debug.append(clock.getCenterX());
        debug.append(",");
        debug.append(clock.getCenterY());
        debug.appendLine(")");

        return clock;
    }

    /**
     * Realiza o preenchimento do relógio (flood fill) na imagem
     * 
     * @param image   Imagem a ser processada
     * @param visited Matriz para marcar os pixels já visitados
     * @param startX  Coordenada X do pixel inicial
     * @param startY  Coordenada Y do pixel inicial
     * @return Objeto contendo os dados da região do relógio
     */
    private ImageRegion floodFillClock(BufferedImage image, boolean[][] visited, int startX, int startY) {
        return floodFillColor(image, visited, startX, startY, ColorType.BLACK);
    }

    /**
     * Localiza regiões do centro da imagem candidatas a serem ponteiros do relógio
     * 
     * @param image       Imagem a ser processada
     * @param clockRegion Região do relógio
     * @param debug       DebugBuilder para armazenar informações de debug
     * @return Lista de objetos candidatos a serem os ponteiros do relógio
     */
    private List<ClockPoint> findCandidatesClockHands(BufferedImage image, ImageRegion clockRegion,
            DebugBuilder debug) {

        // Localiza o centro real dos ponteiros
        Point centerClock = findCenterClockHands(image, clockRegion, debug);
        if (centerClock == null)
            return null;

        // Lista de objetos candidatos a serem os ponteiros do relógio
        List<ClockPoint> candidatesHands = findCandidatesHands(image, clockRegion, centerClock, debug);

        return candidatesHands;
    }

    /**
     * Localiza o centro real dos ponteiros
     *
     * @param image       Imagem a ser processada
     * @param clockRegion Região do relógio
     * @param debug       DebugBuilder para armazenar informações de debug
     * @return Ponto central dos ponteiros
     */
    private Point findCenterClockHands(BufferedImage image, ImageRegion clockRegion, DebugBuilder debug) {
        // Calcula o centro geométrico da região do relógio
        int centerX = clockRegion.getCenterX();
        int centerY = clockRegion.getCenterY();

        // Inicializa o melhor ponto encontrado como o centro geométrico
        Point bestPoint = new Point(centerX, centerY);

        // Melhor pontuação encontrada até o momento
        double bestScore = -1;

        // Percorre uma janela quadrada ao redor do centro geométrico
        for (int y = centerY - HAND_CENTER_RADIUS; y <= centerY + HAND_CENTER_RADIUS; y++) {
            for (int x = centerX - HAND_CENTER_RADIUS; x <= centerX + HAND_CENTER_RADIUS; x++) {
                // Se o pixel não for preto, ignora o pixel
                if (!isBlackPixel(image, x, y))
                    continue;

                // Calcula o grau de conectividade direcional do pixel
                int directions = directionalScore(image, x, y);

                // Calcula a distância do ponto ao centro geométrico
                double distanceToCenter = Math.sqrt(Math.pow(x - centerX, 2) + Math.pow(y - centerY, 2));

                // Combina conectividade com penalização por distância
                double score = directions * 100 - distanceToCenter;

                // Atualiza o melhor ponto encontrado
                if (score > bestScore) {
                    bestScore = score;
                    bestPoint = new Point(x, y);
                }
            }
        }

        // Adiciona informações de debug sobre os ponteiros encontrados
        debug.append("Centro refinado (x,y) = (");
        debug.append(bestPoint.x);
        debug.append(",");
        debug.append(bestPoint.y);
        debug.appendLine(")");
        debug.appendLine("Raio ≈ " + clockRegion.getWidth() / 2);
        debug.appendLine("clock.minX: " + clockRegion.minX);
        debug.appendLine("clock.maxX: " + clockRegion.maxX);
        debug.appendLine("clock.minY: " + clockRegion.minY);
        debug.appendLine("clock.maxY: " + clockRegion.maxY);
        debug.appendLine("clock.size: " + clockRegion.size);
        debug.separator();

        return bestPoint;
    }

    /**
     * Calcula um "score direcional" para um pixel preto, verificando se ele possui
     * continuidade em diferentes direções (horizontal e vertical)
     *
     * @param image Imagem a ser processada
     * @param x     Coordenada X do pixel
     * @param y     Coordenada Y do pixel
     * @return Valor de 0 a 4 indicando conectividade direcional
     */
    private int directionalScore(BufferedImage image, int x, int y) {
        int score = 0;

        // Verifica a continuidade para a direita
        if (hasBlack(image, x, y, 1, 0))
            score++;

        // Verifica a continuidade para a esquerda
        if (hasBlack(image, x, y, -1, 0))
            score++;

        // Verifica a continuidade para baixo
        if (hasBlack(image, x, y, 0, 1))
            score++;

        // Verifica a continuidade para cima
        if (hasBlack(image, x, y, 0, -1))
            score++;

        return score;
    }

    /**
     * Verifica se existe continuidade de pixels pretos a partir de um ponto em uma
     * determinada direção
     *
     * @param image Imagem a ser processada
     * @param x     Coordenada X do pixel
     * @param y     Coordenada Y do pixel
     * @param dx    Direção no eixo X
     * @param dy    Direção no eixo Y
     * @return True se houver um pixel preto na direção analisada, false caso
     *         contrário
     */
    private boolean hasBlack(BufferedImage image, int x, int y, int dx, int dy) {
        // Dimensões da imagem a ser processada
        int width = image.getWidth();
        int height = image.getHeight();

        // Percorre um determinado número de pixels na direção informada
        for (int i = 1; i <= CONTINUITY_SEARCH_DISTANCE; i++) {
            int xx = x + dx * i;
            int yy = y + dy * i;

            // Interrompe se sair dos limites horizontais da imagem
            if (xx < 0 || xx >= width)
                break;

            // Interrompe se sair dos limites verticais da imagem
            if (yy < 0 || yy >= height)
                break;

            // Se o pixel for preto, confirma continuidade
            if (isBlackPixel(image, xx, yy))
                return true;
        }

        return false;
    }

    /**
     * Localiza pixels candidatos a pertencerem aos ponteiros do relógio
     *
     * @param image       Imagem a ser processada
     * @param clockRegion Região do relógio
     * @param center      Centro dos ponteiros
     * @param debug       DebugBuilder para armazenar informações de debug
     * @return Lista de pontos candidatos contendo distância e ângulo.
     */
    private List<ClockPoint> findCandidatesHands(BufferedImage image, ImageRegion clockRegion, Point center,
            DebugBuilder debug) {
        // Lista que armazenará os candidatos encontrados
        List<ClockPoint> points = new ArrayList<>();

        // Calcula aproximadamente o raio do relógio
        int radiusClock = clockRegion.getWidth() / 2;

        // Percorre toda a região delimitada do relógio
        for (int y = clockRegion.minY; y <= clockRegion.maxY; y++) {
            for (int x = clockRegion.minX; x <= clockRegion.maxX; x++) {
                // Se o pixel não for preto, ignora o pixel
                if (!isBlackPixel(image, x, y))
                    continue;

                // Calcula a diferença horizontal em relação ao centro
                double dx = x - center.x;

                // Calcula a diferença vertical em relação ao centro
                double dy = center.y - y;

                // Calcula a distância euclidiana ao centro
                double distance = Math.sqrt(dx * dx + dy * dy);

                // Ignora pixels muito próximos do centro
                // Obs.: Evita ruídos na região de fixação dos ponteiros
                if (distance < HAND_CENTER_RADIUS)
                    continue;

                // Ignora pixels próximos da borda do relógio
                // Obs.: Evita números e marcações das horas
                if (distance > radiusClock * MAX_CLOCK_CENTER_RATIO)
                    continue;

                // Calcula o ângulo polar do ponto em relação ao centro
                double angle = Math.toDegrees(Math.atan2(dy, dx));

                // Ajusta ângulos negativos para o intervalo [0, 360]
                angle = normalizeAngle(angle);

                // Armazena o candidato encontrado
                points.add(new ClockPoint(distance, angle));
            }
        }

        // Adiciona informações de debug sobre a lista de objetos candidatos
        debug.appendLine("Pixels candidatos: " + points.size());
        debug.separator();

        return points;
    }

    /**
     * Localiza os principais ângulos candidatos a ponteiros do relógio
     * 
     * @param candidates Lista de pontos candidatos contendo distância e ângulo
     * @param debug      DebugBuilder para armazenar informações de debug
     * @return Lista contendo os principais ângulos detectados
     */
    private List<HandAngle> findMainAngles(List<ClockPoint> candidates, DebugBuilder debug) {
        // Ordena os candidatos pela distância ao centro (maior primeiro)
        candidates.sort((a, b) -> Double.compare(b.distance, a.distance));

        // Limita apenas os 25% candidatos mais distantes
        int limit = Math.max(1, candidates.size() / 4);

        // Extrai a sublista dos candidatos mais relevantes
        List<ClockPoint> farPoints = candidates.subList(0, limit);

        // Mapa contendo:
        // Chave = ângulo
        // Valor = maior distância encontrada para aquele ângulo
        Map<Integer, Double> angleMaxDistance = new HashMap<>();

        // Percorre os candidatos selecionados
        for (ClockPoint point : farPoints) {
            // Arredonda o ângulo para facilitar o agrupamento
            int angle = (int) Math.round(point.angle);

            // Obtém a maior distância já registrada para o ângulo
            double current = angleMaxDistance.getOrDefault(angle, DEFAULT_ANGLE);

            // Mantém apenas o ponto mais distante daquele ângulo
            if (point.distance > current)
                angleMaxDistance.put(angle, point.distance);
        }

        // Adiciona ao debug os ângulos encontrados
        debug.appendLine("Ângulos:");
        for (Map.Entry<Integer, Double> entry : angleMaxDistance.entrySet()) {
            if (entry.getValue() > 20) {
                debug.append("Ângulo ");
                debug.append(entry.getKey());
                debug.append(" -> ");
                debug.appendLine(String.format("%.2f", entry.getValue()));
            }
        }
        debug.separator();

        return selectMainAngles(angleMaxDistance, debug);
    }

    /**
     * Seleciona os principais ângulos candidatos a ponteiros do relógio
     * 
     * @param angleDistances Mapa contendo os ângulos detectados e suas respectivas
     *                       distâncias máximas ao centro do relógio
     * @param debug          DebugBuilder para armazenar informações de debug
     * @return Lista contendo os dois principais ângulos detectados
     */
    private List<HandAngle> selectMainAngles(Map<Integer, Double> angleDistances, DebugBuilder debug) {
        // Lista que armazenará os candidatos convertidos para objetos HandAngle
        List<HandAngle> result = new ArrayList<>();

        // Converte o mapa de ângulos em uma lista de candidatos
        for (Map.Entry<Integer, Double> entry : angleDistances.entrySet()) {
            result.add(new HandAngle(entry.getKey(), entry.getValue()));
        }

        // Ordena os candidatos pela maior distância ao centro
        result.sort((a, b) -> Double.compare(b.maxDistance, a.maxDistance));

        // Lista contendo os ângulos efetivamente selecionados
        List<HandAngle> selectedAngles = new ArrayList<>();

        // Percorre os candidatos ordenados
        for (HandAngle candidate : result) {
            // Indica se já existe um ângulo semelhante selecionado
            boolean nearExisting = false;
            // Compara com os ângulos já escolhidos
            for (HandAngle existing : selectedAngles) {
                // Considera duplicado caso a diferença angular seja inferior a 10 graus
                if (angleDifference(existing.angle, candidate.angle) < 10) {
                    nearExisting = true;
                    break;
                }
            }

            // Adiciona apenas candidatos suficientemente diferentes
            if (!nearExisting)
                selectedAngles.add(candidate);

            // Interrompe a busca após encontrar dois ângulos principais
            if (selectedAngles.size() == 2)
                break;
        }

        // Adiciona ao debug a quantidade de ângulos selecionados
        debug.appendLine("Ângulos principais = " + selectedAngles.size());
        debug.separator();

        return selectedAngles;
    }

    /**
     * Encontra o horário (minutos e horas) do relógio
     * 
     * @param angles Lista contendo os candidatos de ponteiros detectados
     * @param debug  DebugBuilder para armazenar informações de debug
     * @return Objeto ClockTime contendo o horário do relógio
     */
    private ClockTime getTime(List<HandAngle> angles, DebugBuilder debug) {
        switch (angles.size()) {
            case 1:
                // Encontra os minutos e as horas
                int minutes = angleToMinutes(angles.get(0).angle);
                int hour = minutes / MINUTES_BETWEEN_HOUR_MARKS;

                if (hour == MIN_HOUR)
                    hour = MAX_HOUR;

                return new ClockTime(hour, minutes);
            case 2:
                // Seleciona o ponteiro dos minutos e das horas
                HandAngle minuteHand = selectMinuteHand(angles, debug);
                HandAngle hourHand = selectHourHand(angles, debug);

                // Encontra os minutos e as horas
                minutes = angleToMinutes(minuteHand.angle);
                hour = angleToHour(hourHand.angle, minutes);

                return new ClockTime(hour, minutes);
            default:
                return new ClockTime(MIN_HOUR, MIN_MINUTE);
        }
    }

    /**
     * Seleciona o ponteiro dos minutos a partir dos ângulos detectados
     * 
     * @param angles Lista contendo os candidatos de ponteiros detectados
     * @param debug  DebugBuilder para armazenar informações de debug
     * @return Objeto HandAngle correspondente ao ponteiro dos minutos
     */
    private HandAngle selectMinuteHand(List<HandAngle> angles, DebugBuilder debug) {
        // O ponteiro dos minutos é considerado o de maior extensão (maxDistance)
        HandAngle minuteHand = angles.get(0).maxDistance > angles.get(1).maxDistance
                ? angles.get(0)
                : angles.get(1);

        // Adiciona ao debug as informações do ponteiro selecionado
        debug.appendLine("Ponteiro dos minutos:");
        debug.appendLine("Ângulo = " + minuteHand.angle);
        debug.appendLine("Distância = " + (int) minuteHand.maxDistance);
        debug.separator();

        return minuteHand;
    }

    /**
     * Seleciona o ponteiro das horas a partir dos ângulos detectados
     * 
     * @param angles Lista contendo os candidatos de ponteiros detectados
     * @param debug  DebugBuilder para armazenar informações de debug
     * @return Objeto HandAngle correspondente ao ponteiro das horas
     */
    private HandAngle selectHourHand(List<HandAngle> angles, DebugBuilder debug) {
        // O ponteiro das horas é considerado o de menor extensão (maxDistance)
        HandAngle hourHand = angles.get(0).maxDistance > angles.get(1).maxDistance
                ? angles.get(1)
                : angles.get(0);

        // Adiciona ao debug as informações do ponteiro selecionado
        debug.appendLine("Ponteiro das horas:");
        debug.appendLine("Ângulo = " + hourHand.angle);
        debug.appendLine("Distância = " + (int) hourHand.maxDistance);
        debug.separator();

        return hourHand;
    }

    /**
     * Converte o ângulo do ponteiro dos minutos para o minuto mais provável
     *
     * @param angle Ângulo detectado para o ponteiro dos minutos
     * @return Minuto correspondente ao ângulo informado
     */
    private int angleToMinutes(int angle) {
        // Melhor minuto encontrado
        int bestMinutes = MIN_MINUTE;

        // Menor diferença angular encontrada
        int bestDiff = Integer.MAX_VALUE;

        // Percorre todas as posições válidas de minuto
        for (int minute = MIN_MINUTE; minute < MAX_MINUTE; minute += MINUTES_BETWEEN_HOUR_MARKS) {
            // Calcula o ângulo correspondente ao minuto atual
            int minuteAngle = TWELVE_O_CLOCK_ANGLE - (minute * DEGREES_PER_MINUTE);

            // Ajusta ângulos negativos para o intervalo [0, 360]
            minuteAngle = normalizeAngle(minuteAngle);

            // Calcula a diferença angular para o ângulo informado
            int diff = Math.abs(minuteAngle - angle);

            // Considera a menor distância angular possível
            if (diff > HALF_CIRCLE_DEGREES)
                diff = FULL_CIRCLE_DEGREES - diff;

            // Atualiza o melhor minuto encontrado
            if (diff < bestDiff) {
                bestDiff = diff;
                bestMinutes = minute;
            }
        }

        return bestMinutes;
    }

    /**
     * Converte o ângulo do ponteiro das horas para a hora mais provável
     *
     * @param angle   Ângulo detectado para o ponteiro das horas
     * @param minutes Minutos previamente identificados
     * @return Hora correspondente ao ângulo informado
     */
    private int angleToHour(int angle, int minutes) {
        // Melhor hora encontrada
        int bestHour = MAX_HOUR;

        // Menor diferença angular encontrada
        int bestDiff = Integer.MAX_VALUE;

        // Percorre todas as posições válidas de hora
        for (int hour = 1; hour <= MAX_HOUR; hour++) {
            // Converte uma hora para o ângulo correspondente em um relógio analógico
            int hourAngle = hourToAngle(hour);

            // Calcula a diferença angular para o ângulo informado
            int diff = Math.abs(hourAngle - angle);

            // Considera a menor distância angular possível
            if (diff > HALF_CIRCLE_DEGREES)
                diff = FULL_CIRCLE_DEGREES - diff;

            // Atualiza a melhor hora encontrada
            if (diff < bestDiff) {
                bestDiff = diff;
                bestHour = hour;
            }
        }

        return resolveHour(angle, bestHour, minutes);
    }

    /**
     * Ajusta a hora detectada considerando a posição dos minutos
     *
     * @param hourHandAngle Ângulo detectado para o ponteiro das horas
     * @param hour          Hora inicialmente detectada
     * @param minutes       Minutos identificados
     * @return Hora ajustada
     */
    private int resolveHour(int hourHandAngle, int hour, int minutes) {
        // Antes da metade da hora, mantém a hora encontrada
        if (minutes < MAX_MINUTE / 2)
            return hour;

        // Determina a próxima hora
        int nextHour = hour == MAX_HOUR ? 1 : hour + 1;

        // Calcula a diferença angular para a hora atual
        int diffCurrentHour = angleDifference(hourHandAngle, hourToAngle(hour));

        // Calcula a diferença angular para a próxima hora
        int diffNextHour = angleDifference(hourHandAngle, hourToAngle(nextHour));

        return diffNextHour < diffCurrentHour ? nextHour : hour;
    }

    /**
     * Calcula a menor diferença angular entre dois ângulos.
     *
     * @param angleA Primeiro ângulo
     * @param angleB Segundo ângulo
     * @return Menor diferença angular entre os ângulos.
     */
    private int angleDifference(int angleA, int angleB) {
        // Calcula a diferença absoluta entre os ângulos
        int diff = Math.abs(angleA - angleB);

        return Math.min(diff, FULL_CIRCLE_DEGREES - diff);
    }

    /**
     * Converte uma hora para o ângulo correspondente em um relógio analógico
     *
     * @param hour Hora a ser convertida
     * @return Ângulo correspondente à hora informada
     */
    private int hourToAngle(int hour) {
        // Calcula o ângulo correspondente à hora
        int angle = TWELVE_O_CLOCK_ANGLE - (hour % MAX_HOUR) * DEGREES_PER_HOUR;

        // Ajusta ângulos negativos para o intervalo [0, 360]
        angle = normalizeAngle(angle);

        return angle;
    }

    /**
     * Ajusta ângulos negativos para o intervalo [0, 360]
     * 
     * @param angle Ângulo a ser ajustado
     * @return Ângulo ajustado
     */
    private double normalizeAngle(double angle) {
        return angle < 0 ? angle += FULL_CIRCLE_DEGREES : angle;
    }

    /**
     * Ajusta ângulos negativos para o intervalo [0, 360]
     * 
     * @param angle Ângulo a ser ajustado
     * @return Ângulo ajustado
     */
    private int normalizeAngle(int angle) {
        return angle < 0 ? angle += FULL_CIRCLE_DEGREES : angle;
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
                ColorType color = detectColor(originalImage, x, y);

                // Se não for uma cor válida, ignora o pixel
                if (color == null)
                    continue;

                // Extrai o objeto da imagem
                ImageRegion objectRegion = floodFillObject(originalImage, visited, x, y, color);

                // Ignora ruído pequeno
                if (objectRegion.size < MIN_OBJECT_SIZE)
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
                    default:
                        break;
                }
            }
        }

        StringBuilder result = new StringBuilder();

        addColor(result, redCount, "vermelho(s)");
        addColor(result, blueCount, "azul(is)");
        addColor(result, greenCount, "verde(s)");
        addColor(result, yellowCount, "amarelo(s)");

        if (result.isEmpty())
            return "Nenhuma cor válida foi detectada!";

        return result.toString();
    }

    /**
     * Adiciona a contagem de uma cor ao resultado
     * 
     * @param result    StringBuilder para armazenar o resultado
     * @param count     Quantidade de objetos da cor
     * @param colorName Nome da cor a ser adicionada ao resultado
     */
    private void addColor(StringBuilder result, int count, String colorName) {
        if (count <= 0)
            return;

        if (result.length() > 0)
            result.append(", ");

        result.append(count).append(" ").append(colorName);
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

                // Ignora ruído pequeno
                if (letterRegion.size < MIN_CARACTERE_SIZE)
                    continue;

                // Recorta a região da letra da imagem
                BufferedImage croppedLetter = cropRegion(originalImage, letterRegion);

                // Redimensiona a imagem contendo a letra
                BufferedImage normalized = resizeImage(croppedLetter, CHARACTER_SIZE, CHARACTER_SIZE);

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
        return floodFillColor(image, visited, startX, startY, ColorType.BLACK);
    }

    /**
     * Reconhece a letra presente na imagem
     * 
     * @param image Imagem contendo a letra a ser reconhecida
     * @return Letra reconhecida
     */
    private char recognizeLetter(BufferedImage image) {
        // Extrai características da letra
        CharacterFeatures letter = extractCharacterFeatures(image);

        // Scores por letra
        CharacterScore letA = new CharacterScore('A');
        CharacterScore letB = new CharacterScore('B');
        CharacterScore letC = new CharacterScore('C');
        CharacterScore letM = new CharacterScore('M');
        CharacterScore letX = new CharacterScore('X');
        CharacterScore letY = new CharacterScore('Y');
        CharacterScore letZ = new CharacterScore('Z');

        // Dimensões da imagem com a letra
        int width = image.getWidth();

        // Letra A
        if (letter.holes == 1)
            letA.add(STRONG_WEIGHT);
        if (letter.holes != 1)
            letA.add(LARGE_PENALTY);
        if (letter.top < letter.middle && letter.middle < letter.bottom)
            letA.add(MEDIUM_WEIGHT);
        if (letter.horizontal[2] < letter.horizontal[12])
            letA.add(MEDIUM_WEIGHT);

        // Letra B
        if (letter.holes >= 2)
            letB.add(STRONG_WEIGHT);
        if (letter.holes < 2)
            letB.add(LARGE_PENALTY);
        if (letter.vertical[2] > letter.vertical[width - 3])
            letB.add(WEAK_WEIGHT);

        // Letra C
        if (letter.holes == 0)
            letC.add(MEDIUM_WEIGHT);
        if (letter.holes != 0)
            letC.add(LARGE_PENALTY);
        if (letter.middle < letter.top && letter.middle < letter.bottom)
            letC.add(MEDIUM_WEIGHT);
        if (letter.center < 15)
            letC.add(MEDIUM_WEIGHT);
        if (letter.vertical[2] > 12 && letter.vertical[width - 2] <= 10)
            letC.add(STRONG_WEIGHT);

        // Letra M
        if (letter.holes == 0)
            letM.add(MEDIUM_WEIGHT);
        if (letter.holes != 0)
            letM.add(LARGE_PENALTY);
        if (letter.center > 30)
            letM.add(STRONG_WEIGHT);
        if (letter.vertical[2] > 15 && letter.vertical[width - 2] > 15)
            letM.add(STRONG_WEIGHT);

        // Letra X
        if (letter.holes == 0)
            letX.add(MEDIUM_WEIGHT);
        if (letter.holes != 0)
            letX.add(LARGE_PENALTY);
        if (letter.middle < letter.top && letter.middle < letter.bottom)
            letX.add(MEDIUM_WEIGHT);
        if (letter.center > 30)
            letX.add(STRONG_WEIGHT);
        if (letter.horizontal[2] > letter.horizontal[10] && letter.horizontal[width - 2] > letter.horizontal[10])
            letX.add(MEDIUM_WEIGHT);

        // Letra Y
        if (letter.holes == 0)
            letY.add(MEDIUM_WEIGHT);
        if (letter.holes != 0)
            letY.add(LARGE_PENALTY);
        if (letter.center > 30)
            letY.add(STRONG_WEIGHT);
        if (letter.horizontal[2] > letter.horizontal[10] && letter.horizontal[10] > letter.horizontal[18])
            letY.add(MEDIUM_WEIGHT);
        if (letter.vertical[width / 2] > 10)
            letY.add(WEAK_WEIGHT);

        // Letra Z
        if (letter.holes == 0)
            letZ.add(MEDIUM_WEIGHT);
        if (letter.holes != 0)
            letZ.add(LARGE_PENALTY);
        if (letter.middle < letter.top && letter.middle < letter.bottom)
            letZ.add(MEDIUM_WEIGHT);
        if (letter.center > 25 && letter.center < 30)
            letZ.add(MEDIUM_WEIGHT);
        if (letter.horizontal[1] > 15 && letter.horizontal[10] < 10 && letter.horizontal[18] > 15)
            letZ.add(STRONG_WEIGHT);

        // Encontra a letra com o maior score
        CharacterScore best = letA;
        CharacterScore[] scores = { letB, letC, letM, letX, letY, letZ };
        for (CharacterScore score : scores) {
            if (score.score > best.score)
                best = score;
        }

        // Se exibe informações de debug
        if (SHOW_DEBUG) {
            DebugBuilder debug = new DebugBuilder(parent, SHOW_DEBUG);
            debug.append(matrixBitToString(image));
            debug.separator();
            debug.appendLine("Score por letra:");
            debug.appendLine("A: " + letA.score);
            debug.appendLine("B: " + letB.score);
            debug.appendLine("C: " + letC.score);
            debug.appendLine("M: " + letM.score);
            debug.appendLine("X: " + letX.score);
            debug.appendLine("Y: " + letY.score);
            debug.appendLine("Z: " + letZ.score);
            debug.appendLine("Best Score: " + best.character + " (" + best.score + ")");
            debug.separator();
            debug.appendLine("Dados extraídos:");
            debug.appendLine("Holes: " + letter.holes);
            debug.appendLine("Top: " + letter.top);
            debug.appendLine("Middle: " + letter.middle);
            debug.appendLine("Bottom: " + letter.bottom);
            debug.appendLine("Center: " + letter.center);
            debug.separator();
            debug.show();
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

                // Ignora ruído pequeno
                if (signRegion.size < MIN_SIGN_SIZE)
                    continue;

                // Recorta a região placa da imagem
                BufferedImage croppedSign = cropRegion(originalImage, signRegion);

                // Redimensiona a imagem contendo a região da placa
                BufferedImage normalized = resizeImage(croppedSign, SIGN_SIZE, SIGN_SIZE);

                // Reconhece a placa
                String sign = recognizeSign(normalized);

                // Adiciona ao resultado
                if (sign != null) {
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
        return floodFillColor(image, visited, startX, startY, ColorType.RED);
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
        if (SHOW_DEBUG) {
            DebugBuilder debug = new DebugBuilder(parent, SHOW_DEBUG);
            debug.append(matrixColorToString(image));
            debug.separator();
            debug.append("Dados extraídos:\n");
            debug.appendLine("Octagon: " + octagon);
            debug.appendLine("Diagonal: " + diagonal);
            debug.appendLine("VerticalBlackLine: " + verticalBlackLine);
            debug.separator();
            debug.show();
        }

        // Placa de "Pare"
        if (octagon && isStopSign(image))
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
        // Dimensões da imagem da placa
        int width = image.getWidth();
        int height = image.getHeight();

        // Linhas localizadas próximas ao topo e à base da placa
        int yTop = height / 6;
        int yBottom = height * 5 / 6;

        // Maior sequência contínua de pixels vermelhos na região superior e inferior
        int topRun = longestHorizontalRedRun(image, yTop);
        int bottomRun = longestHorizontalRedRun(image, yBottom);

        // Converte os comprimentos para porcentagem da largura total da imagem
        double topRatio = (double) topRun / width;
        double bottomRatio = (double) bottomRun / width;

        // Considera que é um octógono se o topo e a base da placa ocupar um percentual
        // considerável das linhas próximas ao topo e à base da imagem
        return topRatio > MIN_OCTAGON_RATIO && bottomRatio > MIN_OCTAGON_RATIO;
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
        // Dimensões da imagem da placa
        int width = image.getWidth();

        // Maior sequência encontrada
        int longest = 0;

        // Sequência atual em andamento
        int current = 0;

        // Percorre todos os pixels da linha horizontal
        for (int x = 0; x < width; x++) {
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
        // Dimensões da imagem da placa
        int width = image.getWidth();
        int height = image.getHeight();

        // Define a região central da imagem no eixo X (25% a 75%)
        int centerStartX = width / 4;
        int centerEndX = width / 4 * 3;

        // Define a região central da imagem no eixo Y (25% a 75%)
        int centerStartY = height / 4;
        int centerEndY = height / 4 * 3;

        // Contador da sequência atual de linhas contendo vermelho
        int consecutiveRed = 0;

        // Maior sequência contínua de vermelho encontrada
        int maxConsecutiveRed = 0;

        // Percorre apenas as linhas centrais da imagem
        for (int y = centerStartY; y < centerEndY; y++) {
            // Calcula a posição X correspondente à diagonal principal
            int x = (int) ((double) y / height * width);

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
                if (px < 0 || px >= width)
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
        // um certo percentual da altura da imagem
        return maxConsecutiveRed > height * MIN_DIAGONAL_STRIPE_RATIO;
    }

    /**
     * Verifica se há uma linha vertical preta na placa
     * 
     * @param image Imagem da placa normalizada
     * @return True se há uma linha vertical preta na placa, false caso contrário
     */
    private boolean hasVerticalBlackLine(BufferedImage image) {
        // Dimensões da imagem da placa
        int width = image.getWidth();
        int height = image.getHeight();

        // Define a região central da imagem no eixo X (33% a 66%)
        int centerStartX = width / 3;
        int centerEndX = width * 2 / 3;

        // Maior quantidade de pixels pretos encontrada em uma coluna
        int maxBlackInColumn = 0;

        // Percorre apenas as colunas centrais da imagem
        for (int x = centerStartX; x < centerEndX; x++) {
            // Contador de pixels pretos da coluna atual
            int black = 0;

            // Percorre todos os pixels da coluna
            for (int y = 0; y < height; y++) {
                // Se o pixel for preto
                if (isBlackPixel(image, x, y))
                    black++;
            }

            // Atualiza o maior valor encontrado entre todas as colunas
            if (black > maxBlackInColumn)
                maxBlackInColumn = black;
        }

        // Considera que existe uma linha vertical se alguma coluna possuir um certo
        // percentual da altura da imagem composta por pixels pretos
        return maxBlackInColumn > height * MIN_VERTICAL_STRIPE_RATIO;
    }

    /**
     * Verifica se a placa se parece com uma placa de "Pare"
     * 
     * @param image Imagem da placa normalizada
     * @return True se a placa se parece com uma placa de "Pare", false caso
     *         contrário
     */
    private boolean isStopSign(BufferedImage image) {
        // Dimensões da imagem da placa
        int width = image.getWidth();
        int height = image.getHeight();

        // Quantidade de pixels encontrados
        int red = 0;
        int total = 0;

        // Percorre toda a imagem
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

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
        return redRatio > MIN_STOP_RED_RATIO && !isSpeedSign(image);
    }

    /**
     * Verifica se a placa se parece com uma placa de "Velocidade máxima"
     * 
     * @param image Imagem da placa normalizada
     * @return True se a placa se parece com uma placa de "Velocidade máxima", false
     *         caso contrário
     */
    private boolean isSpeedSign(BufferedImage image) {
        // Dimensões da imagem da placa
        int width = image.getWidth();
        int height = image.getHeight();

        // Define a região central da imagem no eixo X (25% a 75%)
        int centerStartX = width / 4;
        int centerEndX = width / 4 * 3;

        // Define a região central da imagem no eixo Y (25% a 75%)
        int centerStartY = height / 4;
        int centerEndY = height / 4 * 3;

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
        // - Há predominância de branco no centro
        // - Existe uma quantidade mínima de preto,
        // correspondente aos números da placa
        return whiteRatio > MIN_SPEED_SIGN_WHITE_RATIO && blackRatio > MIN_SPEED_SIGN_BLACK_RATIO;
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
        // Cria um DebugBuilder para armazenar informações de debug
        DebugBuilder debug = new DebugBuilder(parent, SHOW_DEBUG);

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

        // Exibe informações de debug
        debug.show();

        return "Maior = " + maxValue + " | Menor = " + minValue;
    }

    /**
     * Extrai os valores dos eixos da imagem
     * 
     * @param image Imagem a ser processada
     * @param debug DebugBuilder para armazenar informações de debug
     * @return Lista de objetos contendo os valores dos eixos e suas posições Y na
     *         imagem
     */
    private List<AxisValue> extractAxisValues(BufferedImage image, DebugBuilder debug) {
        // Extrai a região de todos os números da imagem
        List<ImageRegion> numbers = findNumbers(image);

        // Adiciona ao debug as regiões encontradas
        debug.appendLine("Regiões encontradas: " + numbers.size());
        for (ImageRegion number : numbers) {
            debug.appendLine("X=" + number.minX +
                    " Y=" + number.minY +
                    " W=" + number.getWidth() +
                    " H=" + number.getHeight());
        }
        debug.separator();

        // Agrupa os números por linha da imagem
        // Ex.: Se houver números em várias linhas, cada linha será uma lista
        List<List<ImageRegion>> rows = groupByRow(numbers);

        // Adiciona ao debug as linhas encontradas
        debug.appendLine("Linhas: " + rows.size());
        for (List<ImageRegion> row : rows) {
            debug.appendLine("Linha com " + row.size() + " dígitos");
        }
        debug.separator();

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
                BufferedImage cropDigit = cropRegion(image, region);

                // Redimensiona a imagem contendo a região do número
                BufferedImage normalized = resizeImage(cropDigit, CHARACTER_SIZE, CHARACTER_SIZE);

                // Reconhece o número
                char recognized = recognizeNumber(normalized);

                // Concatena o dígito reconhecido ao número da linha
                number.append(recognized);

                avgY += region.getCenterY();
            }

            avgY /= row.size();

            int value = 0;
            try {
                value = Integer.parseInt(number.toString());
            } catch (Exception e) {
                Message.showError(parent, null, e.toString());
            }

            axisValues.add(new AxisValue(value, avgY));
        }

        // Adiciona ao debug os valores extraídos
        for (AxisValue axis : axisValues) {
            debug.appendLine("Valor " + axis.value + " -> Y=" + axis.y);
        }
        debug.separator();

        return axisValues;
    }

    /**
     * Realiza a busca dos números (flood fill) na imagem
     * 
     * @param image Imagem a ser processada
     * @return Lista de objeto contendo os dados dos números
     */
    private List<ImageRegion> findNumbers(BufferedImage image) {
        // Dimensões da imagem a ser processada
        int width = image.getWidth();
        int height = image.getHeight();

        // Largura do eixo
        int axisWidth = width / 5;

        // Matriz para marcar os pixels já visitados
        boolean[][] visited = new boolean[axisWidth][height];

        // Lista de objeto contendo os dados dos números
        List<ImageRegion> numbers = new ArrayList<>();

        // Percorre os pixels da imagem
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < axisWidth; x++) {
                // Se o pixel já foi visitado, ignora o pixel
                if (visited[x][y])
                    continue;

                // Se o pixel não for preto, ignora o pixel
                if (!isBlackPixel(image, x, y))
                    continue;

                // Extrai a região do número da imagem
                ImageRegion regionNumber = floodFillNumber(image, visited, x, y);

                // Ignora ruído pequeno
                if (regionNumber.size < MIN_CARACTERE_SIZE)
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
        return floodFillColor(image, visited, startX, startY, ColorType.BLACK);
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
        // Extrai características do número
        CharacterFeatures number = extractCharacterFeatures(image);

        // Scores por número
        CharacterScore num0 = new CharacterScore('0');
        CharacterScore num1 = new CharacterScore('1');
        CharacterScore num2 = new CharacterScore('2');
        CharacterScore num5 = new CharacterScore('5');
        CharacterScore num7 = new CharacterScore('7');

        // Dimensões da imagem com o número
        int width = image.getWidth();

        // Número 0
        if (number.holes == 1)
            num0.add(STRONG_WEIGHT);
        if (number.holes != 1)
            num0.add(LARGE_PENALTY);
        if (number.center == 0)
            num0.add(STRONG_WEIGHT);
        if (number.horizontal[2] > number.horizontal[10])
            num0.add(MEDIUM_WEIGHT);

        // Número 1
        if (number.holes == 0)
            num1.add(MEDIUM_WEIGHT);
        if (number.holes != 0)
            num1.add(LARGE_PENALTY);
        if (number.middle < number.top && number.middle < number.bottom)
            num1.add(MEDIUM_WEIGHT);
        if (number.vertical[10] > 15 && number.vertical[12] > 15)
            num1.add(MEDIUM_WEIGHT);

        // Número 2
        if (number.holes == 0)
            num2.add(MEDIUM_WEIGHT);
        if (number.holes != 0)
            num2.add(LARGE_PENALTY);
        if (number.middle < number.top && number.middle < number.bottom)
            num2.add(MEDIUM_WEIGHT);
        if (number.center < 15)
            num2.add(MEDIUM_WEIGHT);

        // Número 5
        if (number.holes == 0)
            num5.add(MEDIUM_WEIGHT);
        if (number.holes != 0)
            num5.add(LARGE_PENALTY);
        if (number.top > 30 && number.middle > 30 && number.bottom > 30)
            num5.add(STRONG_WEIGHT);
        if (number.horizontal[2] < 5 && number.horizontal[width - 3] < 5)
            num5.add(MEDIUM_WEIGHT);

        // Número 7
        if (number.holes == 0)
            num7.add(MEDIUM_WEIGHT);
        if (number.holes != 0)
            num7.add(LARGE_PENALTY);
        if (number.top > number.middle && number.top > number.bottom)
            num7.add(MEDIUM_WEIGHT);
        if (number.center < 10)
            num7.add(MEDIUM_WEIGHT);
        if (number.horizontal[0] == number.horizontal[1])
            num7.add(STRONG_WEIGHT);

        // Encontra o número com o maior score
        CharacterScore best = num0;
        CharacterScore[] scores = { num1, num2, num5, num7 };
        for (CharacterScore score : scores) {
            if (score.score > best.score)
                best = score;
        }

        // Se exibe informações de debug
        if (SHOW_DEBUG) {
            DebugBuilder debug = new DebugBuilder(parent, SHOW_DEBUG);
            debug.append(matrixBitToString(image));
            debug.separator();
            debug.appendLine("Score por número:");
            debug.appendLine("0: " + num0.score);
            debug.appendLine("1: " + num1.score);
            debug.appendLine("2: " + num2.score);
            debug.appendLine("5: " + num5.score);
            debug.appendLine("7: " + num7.score);
            debug.appendLine("Best Score: " + best.character + " (" + best.score + ")");
            debug.separator();
            debug.appendLine("Dados extraídos:");
            debug.appendLine("Holes: " + number.holes);
            debug.appendLine("Top: " + number.top);
            debug.appendLine("Middle: " + number.middle);
            debug.appendLine("Bottom: " + number.bottom);
            debug.appendLine("Center: " + number.center);
            debug.separator();
            debug.show();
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
     * @param debug DebugBuilder para armazenar informações de debug
     * @return Lista de objeto contendo os dados das barras
     */
    private List<ImageRegion> findBars(BufferedImage image, DebugBuilder debug) {
        // Dimensões da imagem a ser processada
        int width = image.getWidth();
        int height = image.getHeight();

        // Cria uma imagem com as características de outra imagem aplicando um threshold
        BufferedImage thresholdImage = createThresholdImage(image, 180);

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
                ColorType color = detectColor(thresholdImage, x, y);

                // Extrai o objeto da imagem
                ImageRegion objectRegion = floodFillObject(thresholdImage, visited, x, y, color);

                // Ignora ruído pequeno
                if (objectRegion.size < MIN_OBJECT_SIZE)
                    continue;

                // Se a região não for suficientemente alta, ignora a região (não é uma barra)
                if (objectRegion.getHeight() < MIN_BAR_HEIGHT)
                    continue;

                bars.add(objectRegion);
            }
        }

        // Adiciona ao debug as barras encontradas
        for (ImageRegion bar : bars) {
            debug.append("Barra:");
            debug.append(" top=" + bar.minY);
            debug.append(" bottom=" + bar.maxY);
            debug.appendLine(" height=" + bar.getHeight());
        }
        debug.separator();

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
            // Se for a primeira barra ou a barra possui altura superior à atual maior barra
            if (tallest == null || bar.getHeight() > tallest.getHeight())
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
            // Se for a primeira barra ou a barra possui altura inferior à atual menor barra
            if (shortest == null || bar.getHeight() < shortest.getHeight())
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

    /***********************************************************************************************
     * Funções gerais
     ***********************************************************************************************/
    /**
     * Cria uma imagem com as características de outra imagem aplicando um threshold
     * 
     * @param image     Imagem usada como referência para criar a nova imagem
     * @param threshold Valor de threshold (0 a 255)
     * @return Nova imagem com threshold aplicado
     */
    private BufferedImage createThresholdImage(BufferedImage image, int threshold) {
        // Cria uma imagem com as características da imagem original
        BufferedImage thresholdImage = imageLabFunctions.createImage(image);

        // Aplica um threshold na imagem
        thresholdImage = imageLabFunctions.threshold(image, threshold);

        return thresholdImage;
    }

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
            ColorType color) {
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
    private ImageRegion floodFillColor(BufferedImage image, boolean[][] visited, int startX, int startY,
            ColorType color) {
        // Fila do preenchimento
        Queue<Point> queue = new ArrayDeque<>();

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
     * Extrai as características de um caractere
     *
     * @param image Imagem contendo o caractere
     * @return Objeto contendo as características extraídas
     */
    private CharacterFeatures extractCharacterFeatures(BufferedImage image) {
        // Características extraídas do caractere
        CharacterFeatures character = new CharacterFeatures();

        // Dimensões da imagem com o caractere
        int width = image.getWidth();
        int height = image.getHeight();

        // Conta o número de buracos no caractere
        character.holes = countHolesCharacter(image);

        // Calcula a quantidade de pixels de regiões importantes
        character.top = countBlackPixelsInRegion(image, 0, 0, width, 4);
        character.middle = countBlackPixelsInRegion(image, 0, height / 2 - 2, width, height / 2 + 2);
        character.bottom = countBlackPixelsInRegion(image, 0, height - 4, width, height);
        character.center = countBlackPixelsInRegion(image, width / 3, height / 3, (width / 3) * 2, (height / 3) * 2);

        // Calcula a projeção (quantidade de pixels) de cada linha e coluna da imagem
        character.horizontal = getHorizontalProjection(image);
        character.vertical = getVerticalProjection(image);

        return character;
    }

    /**
     * Conta o número de buracos em um caractere
     * 
     * @param image Imagem contendo um caractere a ser analisada
     * @return Número de buracos em um caractere
     */
    private int countHolesCharacter(BufferedImage image) {
        // Dimensões da imagem do caractere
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
        // Dimensões da imagem a ser processada
        int width = image.getWidth();
        int height = image.getHeight();

        // Fila do preenchimento
        Queue<Point> queue = new ArrayDeque<>();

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
    private int[] getHorizontalProjection(BufferedImage image) {
        // Dimensões da imagem a ser processada
        int width = image.getWidth();
        int height = image.getHeight();

        int[] horizontalProjection = new int[height];

        for (int y = 0; y < height; y++) {
            int count = 0;
            for (int x = 0; x < width; x++) {
                if (isBlackPixel(image, x, y))
                    count++;
            }
            horizontalProjection[y] = count;
        }

        return horizontalProjection;
    }

    /**
     * Calcula a projeção vertical da região da imagem
     * 
     * @param image Imagem contendo a região a ser analisada
     * @return Vetor contendo a quantidade de pixels pretos por coluna
     */
    private int[] getVerticalProjection(BufferedImage image) {
        // Dimensões da imagem a ser processada
        int width = image.getWidth();
        int height = image.getHeight();

        int[] verticalProjection = new int[width];

        for (int x = 0; x < width; x++) {
            int count = 0;
            for (int y = 0; y < height; y++) {
                if (isBlackPixel(image, x, y))
                    count++;
            }
            verticalProjection[x] = count;
        }

        return verticalProjection;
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
        BufferedImage croppedImage = new BufferedImage(width, height, image.getType());

        // Percorre os pixels da região e copia para a nova imagem
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(minX + x, minY + y);
                croppedImage.setRGB(x, y, rgb);
            }
        }

        return croppedImage;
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
        // Dimensões da imagem a ser redimensionada
        int width = image.getWidth();
        int height = image.getHeight();

        // Cria uma nova imagem para o redimensionamento
        BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, image.getType());

        // Percorre os pixels da região e copia para a nova imagem
        for (int y = 0; y < newHeight; y++) {
            for (int x = 0; x < newWidth; x++) {
                int originalX = x * width / newWidth;
                int originalY = y * height / newHeight;
                int rgb = image.getRGB(originalX, originalY);
                resizedImage.setRGB(x, y, rgb);
            }
        }

        return resizedImage;
    }

    /***********************************************************************************************
     * Funções de geração de matriz
     ***********************************************************************************************/
    /**
     * Gera a matriz de pixels da imagem em texto
     *
     * @param image Imagem a ser impressa
     * @return Texto contendo a matriz
     */
    private String matrixBitToString(BufferedImage image) {
        // Dimensões da imagem a ser adicionada no debug
        int width = image.getWidth();
        int height = image.getHeight();

        // Matriz para impressão
        StringBuilder matrix = new StringBuilder();

        // Percorre os pixels da imagem
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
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
     * Gera a matriz de pixels da imagem em texto
     *
     * @param image Imagem a ser impressa
     * @return Texto contendo a matriz
     */
    private String matrixColorToString(BufferedImage image) {
        // Dimensões da imagem a ser adicionada no debug
        int width = image.getWidth();
        int height = image.getHeight();

        // Matriz para impressão
        StringBuilder matrix = new StringBuilder();

        // Percorre os pixels da imagem
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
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

        return matrix.toString();
    }

    /***********************************************************************************************
     * Funções para cores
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
        return isPixelColor(image, x, y, ColorType.RED);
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
        return isPixelColor(image, x, y, ColorType.WHITE);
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
        return isPixelColor(image, x, y, ColorType.BLACK);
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
    private boolean isPixelColor(BufferedImage image, int x, int y, ColorType expectedColor) {
        return expectedColor == detectColor(image, x, y);
    }

    /**
     * Detecta a cor predominante no pixel
     * 
     * @param image Imagem a ser processada
     * @param x     Coordenada X do pixel
     * @param y     Coordenada Y do pixel
     * @return String representando a cor detectada
     */
    private ColorType detectColor(BufferedImage image, int x, int y) {
        // Encontra os valores RGB do pixel
        int rgb = image.getRGB(x, y);
        int r = imageLabFunctions.getR(rgb);
        int g = imageLabFunctions.getG(rgb);
        int b = imageLabFunctions.getB(rgb);

        // Cor vermelha
        if (r > 150 && g < 100 && b < 100)
            return ColorType.RED;

        // Cor verde
        if (g > 120 && r < 120 && b < 120)
            return ColorType.GREEN;

        // Cor azul
        if (b > 150 && r < 120 && g < 120)
            return ColorType.BLUE;

        // Cor amarela
        if (r > 150 && g > 150 && b < 120)
            return ColorType.YELLOW;

        // Cor branca
        if (r > 240 && g > 240 && b > 240)
            return ColorType.WHITE;

        // Cor preta
        if (r < 100 && g < 100 && b < 100)
            return ColorType.BLACK;

        return null;
    }

    /***********************************************************************************************
     * Classes internas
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

        private int getWidth() {
            return maxX - minX + 1;
        }

        private int getHeight() {
            return maxY - minY + 1;
        }

        private int getCenterX() {
            return (minX + maxX) / 2;
        }

        private int getCenterY() {
            return (minY + maxY) / 2;
        }
    }

    /**
     * Classe para armazenar os possíveis ponteiros do relógio
     */
    private static class ClockPoint {
        double distance;
        double angle;

        private ClockPoint(double distance, double angle) {
            this.distance = distance;
            this.angle = angle;
        }
    }

    /**
     * Classe para armazenar os dados de um ponteiro do relógio
     */
    private static class HandAngle {
        int angle;
        double maxDistance;

        private HandAngle(int angle, double maxDistance) {
            this.angle = angle;
            this.maxDistance = maxDistance;
        }
    }

    /**
     * Classe para armazenar o horário de um relógio
     */
    private static class ClockTime {
        int hour;
        int minutes;

        private ClockTime(int hour, int minutes) {
            this.hour = hour;
            this.minutes = minutes;
        }
    }

    /**
     * Classe para armazenar as características extraídas de um caractere
     */
    private static class CharacterFeatures {
        int holes;

        int top;
        int middle;
        int bottom;
        int center;

        int[] horizontal;
        int[] vertical;

        private CharacterFeatures() {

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

        private void add(int value) {
            score += value;
        }
    }

    /**
     * Classe para representar uma marcação no eixo Y de um gráfico
     */
    private static class AxisValue {
        int value;
        int y;

        private AxisValue(int value, int y) {
            this.value = value;
            this.y = y;
        }
    }
}
