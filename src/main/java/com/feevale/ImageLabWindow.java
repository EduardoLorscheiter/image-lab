/*
**===========================================================================
**  @file    ImageLabWindow.java
**  @author  Eduardo Lorscheiter
**  @class   Processamento Digital de Imagens
**  @date    Fevereiro/2026
**  @version 1.0
**  @brief   Trabalho 1 - Sistema de Processamento Digital de Imagens
**===========================================================================
*/

package com.feevale;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.border.CompoundBorder;

import com.feevale.ui.GradientPanel;
import com.feevale.ui.ImagePanel;

public class ImageLabWindow extends JFrame {
    // Altura/Largura padrão da janela
    private static final int WINDOW_HEIGHT = 1200;
    private static final int WINDOW_WIDTH = 700;
    // Altura/Largura padrão da miniatura do histórico
    private static final int THUMB_HEIGHT = 90;
    private static final int THUMB_WIDTH = 120;
    // Margem para as miniaturas do histórico
    private static final int THUMB_MARGIN = 5;
    // Margem para os painéis de imagem e histórico
    private static final int PANEL_MARGIN = 15;
    // Raio de arredondamento dos cantos dos painéis de imagem
    private static final int IMAGE_PANEL_RADIUS = 20;

    // Cores padrão para degradê
    private static final Color DEGRADE_1_COLOR = new Color(64, 64, 64);
    private static final Color DEGRADE_2_COLOR = new Color(32, 32, 32);
    // Cor padrão de texto
    private static final Color FOREGROUND_COLOR = Color.WHITE;
    // Cores padrão para a barra superior da janela
    private static final Color WINDOW_BAR_FOREGROUND_COLOR = Color.WHITE;
    private static final Color WINDOW_BAR_BACKGROUND_COLOR = Color.BLACK;
    // Cor padrão de fundo do painel de histórico
    private static final Color HISTORY_BACKGROUND_COLOR = new Color(40, 40, 40);
    // Cores padrão para as bordas das miniaturas do histórico
    private static final Color THUMB_EXITED_COLOR = Color.GRAY;
    private static final Color THUMB_ENTERED_COLOR = Color.WHITE;

    // Lista de itens de menu que dependem da existência de uma imagem
    private List<JMenuItem> imageDependentItems = new ArrayList<>();

    // Funções de manipulação de imagens
    private ImageLabFunctions imageLabFunctions;

    // Painéis principais
    private JPanel originalImagePanel;
    private JPanel transformedImagePanel;
    private JPanel historyPanel;

    // Imagem original
    private BufferedImage originalImage;
    // Imagem transformada
    private BufferedImage transformedImage;

    // Método construtor
    public ImageLabWindow() {
        this.imageLabFunctions = new ImageLabFunctions(ImageLabWindow.this);
        this.originalImage = null;
        this.transformedImage = null;
    }

    /***********************************************************************************************
     * Criação e configuração da janela
     ***********************************************************************************************/
    /**
     * Cria, configura e exibe a janela de manipulação de imagens
     */
    public void showImageLabWindow() {
        configureWindow();
        createWindowTopBar();
        createAuthorsPanel();
        createImagePanel();
        createHistoryPanel();
        setVisible(true);
    }

    /**
     * Configura propriedades principais da janela
     */
    private void configureWindow() {
        setDefaultCloseOperation(ImageLabWindow.EXIT_ON_CLOSE);
        setTitle("ImageLab - Processamento Digital de Imagens");
        setResizable(true);
        pack();
        setMinimumSize(new Dimension(WINDOW_HEIGHT, WINDOW_WIDTH));
        setLocationRelativeTo(null);
        setContentPane(new GradientPanel(DEGRADE_1_COLOR, DEGRADE_2_COLOR));
        setLayout(new BorderLayout());
    }

    /**
     * Cria e configura a barra superior, adicionando todos os menus disponíveis
     */
    private void createWindowTopBar() {
        JMenuBar menuBar = createMenuBar();
        createFileMenu(menuBar);
        createGeometricTransformationsMenu(menuBar);
        createFiltersMenu(menuBar);
        createMathematicalMorphologyMenu(menuBar);
        createFeatureExtractionMenu(menuBar);
        updateMenuState(false);
    }

    // Cria a barra de menu superior
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setForeground(WINDOW_BAR_FOREGROUND_COLOR);
        menuBar.setBackground(WINDOW_BAR_BACKGROUND_COLOR);
        setJMenuBar(menuBar);
        return menuBar;
    }

    /**
     * Cria o menu "Arquivo" com as operações:
     * abrir, salvar, informações e encerramento da aplicação.
     */
    private void createFileMenu(JMenuBar menuBar) {
        JMenu fileMenu = new JMenu("Arquivo");
        fileMenu.setForeground(WINDOW_BAR_FOREGROUND_COLOR);
        fileMenu.setBackground(WINDOW_BAR_BACKGROUND_COLOR);
        fileMenu.setMnemonic(KeyEvent.VK_A);
        menuBar.add(fileMenu);

        JMenuItem itemOpen = new JMenuItem("Abrir imagem");
        JMenuItem itemSave = new JMenuItem("Salvar imagem");
        JMenuItem itemAbout = new JMenuItem("Sobre");
        JMenuItem itemExit = new JMenuItem("Sair");

        itemOpen.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, KeyEvent.CTRL_DOWN_MASK));
        itemSave.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK));
        itemExit.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, KeyEvent.CTRL_DOWN_MASK));

        fileMenu.add(itemOpen);
        fileMenu.add(itemSave);
        fileMenu.addSeparator();
        fileMenu.add(itemAbout);
        fileMenu.addSeparator();
        fileMenu.add(itemExit);

        configureFileMenuActions(itemOpen, itemSave, itemAbout, itemExit);
    }

    private void configureFileMenuActions(
            JMenuItem itemOpen,
            JMenuItem itemSave,
            JMenuItem itemAbout,
            JMenuItem itemExit) {
        itemOpen.addActionListener(e -> setOriginalImage(imageLabFunctions.openImage()));
        itemSave.addActionListener(e -> imageLabFunctions.saveImage(transformedImage));
        itemAbout.addActionListener(e -> imageLabFunctions.about(originalImage));
        itemExit.addActionListener(e -> System.exit(0));
    }

    /**
     * Cria o menu "Transformações Geométricas" com as operações:
     * transladar, rotacionar, espelhar, aumentar e diminuir a imagem
     */
    private void createGeometricTransformationsMenu(JMenuBar menuBar) {
        JMenu geometricTransformationsMenu = new JMenu("Transformações Geométricas");
        geometricTransformationsMenu.setForeground(WINDOW_BAR_FOREGROUND_COLOR);
        geometricTransformationsMenu.setBackground(WINDOW_BAR_BACKGROUND_COLOR);
        geometricTransformationsMenu.setMnemonic(KeyEvent.VK_T);
        menuBar.add(geometricTransformationsMenu);

        JMenuItem itemTranslate = new JMenuItem("Transladar");
        JMenuItem itemRotate = new JMenuItem("Rotacionar");
        JMenuItem itemMirror = new JMenuItem("Espelhar");
        JMenuItem itemEnlarge = new JMenuItem("Aumentar");
        JMenuItem itemReduce = new JMenuItem("Diminuir");

        imageDependentItems.add(itemTranslate);
        imageDependentItems.add(itemRotate);
        imageDependentItems.add(itemMirror);
        imageDependentItems.add(itemEnlarge);
        imageDependentItems.add(itemReduce);

        geometricTransformationsMenu.add(itemTranslate);
        geometricTransformationsMenu.add(itemRotate);
        geometricTransformationsMenu.add(itemMirror);
        geometricTransformationsMenu.add(itemEnlarge);
        geometricTransformationsMenu.add(itemReduce);

        configureGeometricTransformationsMenuActions(itemTranslate, itemRotate, itemMirror, itemEnlarge, itemReduce);
    }

    private void configureGeometricTransformationsMenuActions(
            JMenuItem itemTranslate,
            JMenuItem itemRotate,
            JMenuItem itemMirror,
            JMenuItem itemEnlarge,
            JMenuItem itemReduce) {
        itemTranslate.addActionListener(e -> setTransformedImage(imageLabFunctions.translate(transformedImage)));
        itemRotate.addActionListener(e -> setTransformedImage(imageLabFunctions.rotate(transformedImage)));
        itemMirror.addActionListener(e -> setTransformedImage(imageLabFunctions.mirror(transformedImage)));
        itemEnlarge.addActionListener(e -> setTransformedImage(imageLabFunctions.enlarge(transformedImage)));
        itemReduce.addActionListener(e -> setTransformedImage(imageLabFunctions.reduce(transformedImage)));
    }

    /**
     * Cria o menu "Filtros" com as operações:
     * grayscale, passa baixa, passa alta e threshold
     */
    private void createFiltersMenu(JMenuBar menuBar) {
        JMenu filtersMenu = new JMenu("Filtros");
        filtersMenu.setForeground(WINDOW_BAR_FOREGROUND_COLOR);
        filtersMenu.setBackground(WINDOW_BAR_BACKGROUND_COLOR);
        filtersMenu.setMnemonic(KeyEvent.VK_F);
        menuBar.add(filtersMenu);

        JMenuItem itemGrayscale = new JMenuItem("Grayscale");
        JMenuItem itemPassLow = new JMenuItem("Passa Baixa");
        JMenuItem itemPassHigh = new JMenuItem("Passa Alta");
        JMenuItem itemThreshold = new JMenuItem("Threshold");

        imageDependentItems.add(itemGrayscale);
        imageDependentItems.add(itemPassLow);
        imageDependentItems.add(itemPassHigh);
        imageDependentItems.add(itemThreshold);

        filtersMenu.add(itemGrayscale);
        filtersMenu.add(itemPassLow);
        filtersMenu.add(itemPassHigh);
        filtersMenu.add(itemThreshold);

        configureFiltersMenuActions(itemGrayscale, itemPassLow, itemPassHigh, itemThreshold);
    }

    private void configureFiltersMenuActions(
            JMenuItem itemGrayscale,
            JMenuItem itemPassLow,
            JMenuItem itemPassHigh,
            JMenuItem itemThreshold) {
        itemGrayscale.addActionListener(e -> setTransformedImage(imageLabFunctions.grayscale(transformedImage)));
        itemPassLow.addActionListener(e -> setTransformedImage(imageLabFunctions.lowPass(transformedImage)));
        itemPassHigh.addActionListener(e -> setTransformedImage(imageLabFunctions.highPass(transformedImage)));
        itemThreshold.addActionListener(e -> setTransformedImage(imageLabFunctions.threshold(transformedImage)));
    }

    /**
     * Cria o menu "Morfologia Matemática" com as operações:
     * dilatação, erosão, abertura, fechamento e afinamento
     */
    private void createMathematicalMorphologyMenu(JMenuBar menuBar) {
        JMenu mathematicalMorphologyMenu = new JMenu("Morfologia Matemática");
        mathematicalMorphologyMenu.setForeground(WINDOW_BAR_FOREGROUND_COLOR);
        mathematicalMorphologyMenu.setBackground(WINDOW_BAR_BACKGROUND_COLOR);
        mathematicalMorphologyMenu.setMnemonic(KeyEvent.VK_M);
        menuBar.add(mathematicalMorphologyMenu);

        JMenuItem itemDilation = new JMenuItem("Dilatação");
        JMenuItem itemErosion = new JMenuItem("Erosão");
        JMenuItem itemOpening = new JMenuItem("Abertura");
        JMenuItem itemClosing = new JMenuItem("Fechamento");
        JMenuItem itemThinning = new JMenuItem("Afinamento");

        imageDependentItems.add(itemDilation);
        imageDependentItems.add(itemErosion);
        imageDependentItems.add(itemOpening);
        imageDependentItems.add(itemClosing);
        imageDependentItems.add(itemThinning);

        mathematicalMorphologyMenu.add(itemDilation);
        mathematicalMorphologyMenu.add(itemErosion);
        mathematicalMorphologyMenu.add(itemOpening);
        mathematicalMorphologyMenu.add(itemClosing);
        mathematicalMorphologyMenu.add(itemThinning);

        configureMathematicalMorphologyMenuActions(itemDilation, itemErosion, itemOpening, itemClosing, itemThinning);
    }

    private void configureMathematicalMorphologyMenuActions(
            JMenuItem itemDilation,
            JMenuItem itemErosion,
            JMenuItem itemOpening,
            JMenuItem itemClosing,
            JMenuItem itemThinning) {
        itemDilation.addActionListener(e -> setTransformedImage(imageLabFunctions.dilation(transformedImage)));
        itemErosion.addActionListener(e -> setTransformedImage(imageLabFunctions.erosion(transformedImage)));
        itemOpening.addActionListener(e -> setTransformedImage(imageLabFunctions.opening(transformedImage)));
        itemClosing.addActionListener(e -> setTransformedImage(imageLabFunctions.closing(transformedImage)));
        itemThinning.addActionListener(e -> setTransformedImage(imageLabFunctions.thinning(transformedImage)));
    }

    /**
     * Cria o menu "Extração de Características" com as operações:
     * desafio
     */
    private void createFeatureExtractionMenu(JMenuBar menuBar) {
        JMenu featureExtractionMenu = new JMenu("Extração de Características");
        featureExtractionMenu.setForeground(WINDOW_BAR_FOREGROUND_COLOR);
        featureExtractionMenu.setBackground(WINDOW_BAR_BACKGROUND_COLOR);
        featureExtractionMenu.setMnemonic(KeyEvent.VK_E);
        menuBar.add(featureExtractionMenu);

        JMenuItem itemChallenge = new JMenuItem("Desafio");

        imageDependentItems.add(itemChallenge);

        featureExtractionMenu.add(itemChallenge);

        itemChallenge.addActionListener(e -> setTransformedImage(imageLabFunctions.challenge(transformedImage)));
    }

    // Cria o painel com nomes dos autores
    private void createAuthorsPanel() {
        JPanel authorsPanel = new GradientPanel(DEGRADE_2_COLOR, DEGRADE_1_COLOR);
        authorsPanel.add(createStyledLabel("Autor: Eduardo Lorscheiter (0401876)", 14));
        add(authorsPanel, BorderLayout.NORTH);
    }

    // Cria o painel das imagens
    private void createImagePanel() {
        // Container que vai conter os painéis de imagem original e transformada
        JPanel containerImagePanel = new JPanel(new GridLayout(1, 2, 10, 0));
        containerImagePanel.setOpaque(false);
        containerImagePanel
                .setBorder(BorderFactory.createEmptyBorder(PANEL_MARGIN, PANEL_MARGIN, PANEL_MARGIN, PANEL_MARGIN));

        // Cria e adiciona os dois painéis principais no container
        originalImagePanel = new ImagePanel("Imagem Original", IMAGE_PANEL_RADIUS);
        transformedImagePanel = new ImagePanel("Imagem Transformada", IMAGE_PANEL_RADIUS);
        containerImagePanel.add(originalImagePanel);
        containerImagePanel.add(transformedImagePanel);
        add(containerImagePanel, BorderLayout.CENTER);
    }

    // Cria a barra inferior com histórico de imagens
    private void createHistoryPanel() {
        // Cria o painel de histórico
        historyPanel = new JPanel();
        historyPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        historyPanel.setBackground(HISTORY_BACKGROUND_COLOR);

        javax.swing.JScrollPane scrollPane = new javax.swing.JScrollPane(historyPanel);
        scrollPane.setHorizontalScrollBarPolicy(javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        scrollPane.setVerticalScrollBarPolicy(javax.swing.JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(PANEL_MARGIN, PANEL_MARGIN, PANEL_MARGIN, PANEL_MARGIN));
        add(scrollPane, BorderLayout.SOUTH);
    }

    /***********************************************************************************************
     * Tratamentos das ações dos menus
     ***********************************************************************************************/
    // Atualiza o painel da imagem original com a nova imagem carregada
    private void setOriginalImage(BufferedImage image) {
        // Se não carregou nenhuma imagem
        if (image == null)
            return;

        // Limpa a área de trabalho, removendo as imagens e o histórico
        resetWorkspace();

        // Salva a imagem original
        this.originalImage = image;
        // Atualiza o painel da imagem com a imagem carregada
        setImagePanel(image, originalImagePanel);
        // Atualiza o painel da imagem transformada com a nova imagem carregada
        setTransformedImage(image);

        // Habilita os itens de menu que dependem da existência de uma imagem
        updateMenuState(true);
    }

    // Limpa a área de trabalho, removendo as imagens e o histórico
    private void resetWorkspace() {
        // Limpa imagem original armazenada
        originalImage = null;
        transformedImage = null;

        // Limpa painel original
        originalImagePanel.removeAll();
        originalImagePanel.revalidate();
        originalImagePanel.repaint();

        // Limpa painel transformado
        transformedImagePanel.removeAll();
        transformedImagePanel.revalidate();
        transformedImagePanel.repaint();

        // Limpa histórico
        historyPanel.removeAll();
        historyPanel.revalidate();
        historyPanel.repaint();
    }

    // Habilita/Desabilita os itens de menu que dependem da existência de uma imagem
    private void updateMenuState(boolean enabled) {
        for (JMenuItem item : imageDependentItems) {
            item.setEnabled(enabled);
        }
    }

    // Atualiza o painel da imagem transformada com a nova imagem carregada
    private void setTransformedImage(BufferedImage image) {
        // Se não carregou nenhuma imagem
        if (image == null)
            return;

        // Salva a imagem transformada
        this.transformedImage = image;
        // Atualiza o painel da imagem com a imagem carregada
        setImagePanel(image, transformedImagePanel);
        // Adiciona a imagem ao histórico
        addImageToHistory(image);
    }

    // Atualiza o painel da imagem com a imagem carregada
    private void setImagePanel(BufferedImage image, JPanel panel) {
        JLabel label = new JLabel(new ImageIcon(image));
        panel.removeAll();
        panel.add(label);
        panel.revalidate();
        panel.repaint();
    }

    // Adiciona uma imagem ao histórico
    private void addImageToHistory(BufferedImage image) {
        // Se não carregou nenhuma imagem
        if (image == null)
            return;

        // Se já existe alguma imagem no histórico
        if (historyPanel.getComponentCount() > 0) {
            historyPanel.add(createStyledLabel("  ➜  ", 18));
        }

        // Cria a miniatura da imagem para exibir no histórico
        Image scaledImage = image.getScaledInstance(THUMB_WIDTH, THUMB_HEIGHT, java.awt.Image.SCALE_SMOOTH);
        JLabel thumbnail = new JLabel(new ImageIcon(scaledImage));
        thumbnail.setBorder(createThumbBorder(THUMB_EXITED_COLOR));
        thumbnail.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        thumbnail.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                thumbnail.setBorder(createThumbBorder(THUMB_ENTERED_COLOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                thumbnail.setBorder(createThumbBorder(THUMB_EXITED_COLOR));
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                setTransformedImage(image);
            }
        });

        // Adiciona a miniatura ao histórico
        historyPanel.add(thumbnail);
        historyPanel.revalidate();
        historyPanel.repaint();
    }

    /**
     * Cria um CompoundBorder para as miniaturas do histórico,
     * combinando uma borda de linha com uma borda vazia para criar uma margem
     * interna
     * 
     * @param color Cor da borda de linha
     * @return CompoundBorder combinando a borda de linha e a borda vazia
     */
    private CompoundBorder createThumbBorder(Color color) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 1),
                BorderFactory.createEmptyBorder(THUMB_MARGIN, THUMB_MARGIN, THUMB_MARGIN, THUMB_MARGIN));
    }

    /**
     * Retorna um JLabel estilizado com o texto e tamanho de fonte especificados
     * 
     * @param text     Texto a ser exibido no JLabel
     * @param fontSize Tamanho da fonte do texto
     * @return JLabel estilizado com o texto e tamanho de fonte especificados
     */
    private JLabel createStyledLabel(String text, int fontSize) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        label.setForeground(FOREGROUND_COLOR);
        return label;
    }
}
