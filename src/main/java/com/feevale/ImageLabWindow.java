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
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;

import com.feevale.ui.GradientPanel;
import com.feevale.ui.ImagePanel;

public class ImageLabWindow extends JFrame {
    // Cor padrão de fundo da barra superior da janela
    private static final Color WINDOW_BAR_BACKGROUND_COLOR = Color.BLACK;
    // Cor padrão do texto da barra superior da janela
    private static final Color WINDOW_BAR_FOREGROUND_COLOR = Color.WHITE;
    // Cor 1 para o degradê
    private static final Color DEGRADE_COLOR_1 = Color.GRAY;
    // Cor 2 para o degradê
    private static final Color DEGRADE_COLOR_2 = Color.DARK_GRAY;

    // Painéis principais
    private JPanel originalImagePanel;
    private JPanel transformedImagePanel;
    private JPanel historyPanel;

    // Funções de manipulação de imagens
    private ImageLabFunctions imageLabFunctions;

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
    // Exibe a janela de manipulação de imagens
    public void showImageLabWindow() {
        // Configura a janela
        configureWindow();
        // Cria a barra superior da janela
        createWindowTopBar();
        // Cria o painel com nomes dos autores
        createAuthorsPanel();
        // Cria o painel das imagens
        createImagePanel();
        // Cria a barra inferior com histórico de imagens
        createHistoryPanel();
        // Torna a janela visível
        setVisible(true);
    }

    // Configura a janela
    private void configureWindow() {
        // Define o comportamento de encerrar o programa ao fechar a janela
        setDefaultCloseOperation(ImageLabWindow.EXIT_ON_CLOSE);
        // Define o título da janela
        setTitle("ImageLab - Processamento Digital de Imagens");
        // Indica que a janela é redimensionável
        setResizable(true);
        // Define um tamanho para a janela
        setSize(1200, 700);
        // Centraliza a janela na tela
        setLocationRelativeTo(null);
        // Define o painel principal da janela
        setContentPane(new GradientPanel(DEGRADE_COLOR_1, DEGRADE_COLOR_2));
        // Indica como os componentes serão organizados dentro da janela
        setLayout(new BorderLayout());
    }

    // Cria a barra superior da janela
    private void createWindowTopBar() {
        // Cria a barra de menu superior
        JMenuBar menuBar = createMenuBar();
        // Cria o menu 1 - Arquivo
        createMenu1(menuBar);
        // Cria o menu 2 - Transformações Geométricas
        createMenu2(menuBar);
        // Cria o menu 3 - Filtros
        createMenu3(menuBar);
        // Cria o menu 4 - Morfologia Matemática
        createMenu4(menuBar);
        // Cria o menu 5 - Extração de Características
        createMenu5(menuBar);
    }

    // Cria a barra de menu superior
    private JMenuBar createMenuBar() {
        // Cria a barra de menu superior
        JMenuBar menuBar = new JMenuBar();
        menuBar.setForeground(WINDOW_BAR_FOREGROUND_COLOR);
        menuBar.setBackground(WINDOW_BAR_BACKGROUND_COLOR);
        setJMenuBar(menuBar);
        return menuBar;
    }

    // Cria o menu 1 - Arquivo
    private void createMenu1(JMenuBar menuBar) {
        // Cria o menu 1
        JMenu menuFile = new JMenu("1-Arquivo");
        menuFile.setForeground(WINDOW_BAR_FOREGROUND_COLOR);
        menuFile.setBackground(WINDOW_BAR_BACKGROUND_COLOR);
        menuFile.setMnemonic(KeyEvent.VK_1);
        menuBar.add(menuFile);

        // Cria o submenu (item) 1 do menu 1
        JMenuItem itemOpen = new JMenuItem("1-Abrir imagem");
        itemOpen.setMnemonic(KeyEvent.VK_1);
        menuFile.add(itemOpen);
        // Cria o submenu (item) 2 do menu 1
        JMenuItem itemSave = new JMenuItem("2-Salvar imagem");
        itemSave.setMnemonic(KeyEvent.VK_2);
        menuFile.add(itemSave);
        // Cria o submenu (item) 3 do menu 1
        JMenuItem itemAbout = new JMenuItem("3-Sobre");
        itemAbout.setMnemonic(KeyEvent.VK_3);
        menuFile.addSeparator();
        menuFile.add(itemAbout);
        // Cria o submenu (item) 4 do menu 1
        JMenuItem itemExit = new JMenuItem("4-Sair");
        itemExit.setMnemonic(KeyEvent.VK_4);
        menuFile.addSeparator();
        menuFile.add(itemExit);

        // Define as ações para cada item do menu 1
        itemOpen.addActionListener(e -> setOriginalImage(imageLabFunctions.openImage()));
        itemSave.addActionListener(e -> imageLabFunctions.saveImage(transformedImage));
        itemAbout.addActionListener(e -> imageLabFunctions.about(originalImage));
        itemExit.addActionListener(e -> System.exit(0));
    }

    // Cria o menu 2 - Transformações Geométricas
    private void createMenu2(JMenuBar menuBar) {
        // Cria o menu 2
        JMenu menuGeometric = new JMenu("2-Transformações Geométricas");
        menuGeometric.setForeground(WINDOW_BAR_FOREGROUND_COLOR);
        menuGeometric.setBackground(WINDOW_BAR_BACKGROUND_COLOR);
        menuGeometric.setMnemonic(KeyEvent.VK_2);
        menuBar.add(menuGeometric);

        // Cria o submenu (item) 1 do menu 2
        JMenuItem itemTranslate = new JMenuItem("1-Transladar");
        itemTranslate.setMnemonic(KeyEvent.VK_1);
        menuGeometric.add(itemTranslate);
        // Cria o submenu (item) 2 do menu 2
        JMenuItem itemRotate = new JMenuItem("2-Rotacionar");
        itemRotate.setMnemonic(KeyEvent.VK_2);
        menuGeometric.add(itemRotate);
        // Cria o submenu (item) 3 do menu 2
        JMenuItem itemMirror = new JMenuItem("3-Espelhar");
        itemMirror.setMnemonic(KeyEvent.VK_3);
        menuGeometric.add(itemMirror);
        // Cria o submenu (item) 4 do menu 2
        JMenuItem itemEnlarge = new JMenuItem("4-Aumentar");
        itemEnlarge.setMnemonic(KeyEvent.VK_4);
        menuGeometric.add(itemEnlarge);
        // Cria o submenu (item) 5 do menu 2
        JMenuItem itemReduce = new JMenuItem("5-Diminuir");
        itemReduce.setMnemonic(KeyEvent.VK_5);
        menuGeometric.add(itemReduce);

        // Define as ações para cada item do menu 2
        itemTranslate.addActionListener(e -> setTransformedImage(imageLabFunctions.translate(transformedImage)));
        itemRotate.addActionListener(e -> setTransformedImage(imageLabFunctions.rotate(transformedImage)));
        itemMirror.addActionListener(e -> setTransformedImage(imageLabFunctions.mirror(transformedImage)));
        itemEnlarge.addActionListener(e -> setTransformedImage(imageLabFunctions.enlarge(transformedImage)));
        itemReduce.addActionListener(e -> setTransformedImage(imageLabFunctions.reduce(transformedImage)));
    }

    // Cria o menu 3 - Filtros
    private void createMenu3(JMenuBar menuBar) {
        // Cria o menu 3
        JMenu menuFilters = new JMenu("3-Filtros");
        menuFilters.setForeground(WINDOW_BAR_FOREGROUND_COLOR);
        menuFilters.setBackground(WINDOW_BAR_BACKGROUND_COLOR);
        menuFilters.setMnemonic(KeyEvent.VK_3);
        menuBar.add(menuFilters);

        // Cria o submenu (item) 1 do menu 3
        JMenuItem itemGrayscale = new JMenuItem("1-Grayscale");
        itemGrayscale.setMnemonic(KeyEvent.VK_1);
        menuFilters.add(itemGrayscale);
        // Cria o submenu (item) 2 do menu 3
        JMenuItem itemPassLow = new JMenuItem("2-Passa Baixa");
        itemPassLow.setMnemonic(KeyEvent.VK_2);
        menuFilters.add(itemPassLow);
        // Cria o submenu (item) 3 do menu 3
        JMenuItem itemPassHigh = new JMenuItem("3-Passa Alta");
        itemPassHigh.setMnemonic(KeyEvent.VK_3);
        menuFilters.add(itemPassHigh);
        // Cria o submenu (item) 4 do menu 3
        JMenuItem itemThreshold = new JMenuItem("4-Threshold");
        itemThreshold.setMnemonic(KeyEvent.VK_4);
        menuFilters.add(itemThreshold);

        // Define as ações para cada item do menu 3
        itemGrayscale.addActionListener(e -> setTransformedImage(imageLabFunctions.grayscale(transformedImage)));
        itemPassLow.addActionListener(e -> setTransformedImage(imageLabFunctions.lowPass(transformedImage)));
        itemPassHigh.addActionListener(e -> setTransformedImage(imageLabFunctions.highPass(transformedImage)));
        itemThreshold.addActionListener(e -> setTransformedImage(imageLabFunctions.threshold(transformedImage)));
    }

    // Cria o menu 4 - Morfologia Matemática
    private void createMenu4(JMenuBar menuBar) {
        // Cria o menu 4
        JMenu menuMathematicalMorphology = new JMenu("4-Morfologia Matemática");
        menuMathematicalMorphology.setForeground(WINDOW_BAR_FOREGROUND_COLOR);
        menuMathematicalMorphology.setBackground(WINDOW_BAR_BACKGROUND_COLOR);
        menuMathematicalMorphology.setMnemonic(KeyEvent.VK_4);
        menuBar.add(menuMathematicalMorphology);

        // Cria o submenu (item) 1 do menu 4
        JMenuItem itemDilation = new JMenuItem("1-Dilatação");
        itemDilation.setMnemonic(KeyEvent.VK_1);
        menuMathematicalMorphology.add(itemDilation);
        // Cria o submenu (item) 2 do menu 4
        JMenuItem itemErosion = new JMenuItem("2-Erosão");
        itemErosion.setMnemonic(KeyEvent.VK_2);
        menuMathematicalMorphology.add(itemErosion);
        // Cria o submenu (item) 3 do menu 4
        JMenuItem itemOpening = new JMenuItem("3-Abertura");
        itemOpening.setMnemonic(KeyEvent.VK_3);
        menuMathematicalMorphology.add(itemOpening);
        // Cria o submenu (item) 4 do menu 4
        JMenuItem itemClosing = new JMenuItem("4-Fechamento");
        itemClosing.setMnemonic(KeyEvent.VK_4);
        menuMathematicalMorphology.add(itemClosing);
        // Cria o submenu (item) 5 do menu 4
        JMenuItem itemThinning = new JMenuItem("5-Afinamento");
        itemThinning.setMnemonic(KeyEvent.VK_5);
        menuMathematicalMorphology.add(itemThinning);

        // Define as ações para cada item do menu 4
        itemDilation.addActionListener(e -> setTransformedImage(imageLabFunctions.dilation(transformedImage)));
        itemErosion.addActionListener(e -> setTransformedImage(imageLabFunctions.erosion(transformedImage)));
        itemOpening.addActionListener(e -> setTransformedImage(imageLabFunctions.opening(transformedImage)));
        itemClosing.addActionListener(e -> setTransformedImage(imageLabFunctions.closing(transformedImage)));
        itemThinning.addActionListener(e -> setTransformedImage(imageLabFunctions.thinning(transformedImage)));
    }

    // Cria o menu 5 - Extração de Características
    private void createMenu5(JMenuBar menuBar) {
        // Cria o menu 5
        JMenu menuFeatureExtraction = new JMenu("5-Extração de Características");
        menuFeatureExtraction.setForeground(WINDOW_BAR_FOREGROUND_COLOR);
        menuFeatureExtraction.setBackground(WINDOW_BAR_BACKGROUND_COLOR);
        menuFeatureExtraction.setMnemonic(KeyEvent.VK_5);
        menuBar.add(menuFeatureExtraction);

        // Cria o submenu (item) 1 do menu 5
        JMenuItem itemChallenge = new JMenuItem("1-Desafio");
        itemChallenge.setMnemonic(KeyEvent.VK_1);
        menuFeatureExtraction.add(itemChallenge);

        // Define as ações para cada item do menu 5
        itemChallenge.addActionListener(e -> setTransformedImage(imageLabFunctions.challenge(transformedImage)));
    }

    // Cria o painel com nomes dos autores
    private void createAuthorsPanel() {
        // Cria o painel para os autores
        JPanel authorsPanel = new GradientPanel(DEGRADE_COLOR_2, DEGRADE_COLOR_1);

        // Cria o rótulo com os nomes dos autores
        JLabel lblAuthors = new JLabel("Autor: Eduardo Lorscheiter (0401876)");
        lblAuthors.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblAuthors.setForeground(Color.WHITE);

        // Adiciona o rótulo ao painel dos autores e o painel à janela
        authorsPanel.add(lblAuthors);
        add(authorsPanel, BorderLayout.NORTH);
    }

    // Cria o painel das imagens
    private void createImagePanel() {
        // Define o raio de arredondamento dos cantos dos painéis de imagem
        final int IMAGE_PANEL_RADIUS = 20;

        // Container que vai conter os painéis de imagem original e transformada
        JPanel containerImagePanel = new JPanel(new GridLayout(1, 2, 10, 0));
        containerImagePanel.setOpaque(false);
        containerImagePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Cria e adiciona os dois painéis principais no container
        originalImagePanel = new ImagePanel("Imagem Original", IMAGE_PANEL_RADIUS);
        transformedImagePanel = new ImagePanel("Imagem Transformada", IMAGE_PANEL_RADIUS);
        containerImagePanel.add(originalImagePanel);
        containerImagePanel.add(transformedImagePanel);

        // Adiciona ao frame principal
        add(containerImagePanel, BorderLayout.CENTER);
    }

    // Cria a barra inferior com histórico de imagens
    private void createHistoryPanel() {
        historyPanel = new JPanel();
        historyPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        historyPanel.setBackground(new Color(40, 40, 40));

        javax.swing.JScrollPane scrollPane = new javax.swing.JScrollPane(historyPanel);
        scrollPane.setHorizontalScrollBarPolicy(javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        scrollPane.setVerticalScrollBarPolicy(javax.swing.JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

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
            JLabel arrow = new JLabel("  ➜  ");
            arrow.setForeground(Color.WHITE);
            arrow.setFont(new Font("SansSerif", Font.BOLD, 18));
            historyPanel.add(arrow);
        }

        Image scaledImage = image.getScaledInstance(120, 90, java.awt.Image.SCALE_SMOOTH);
        JLabel thumbnail = new JLabel(new ImageIcon(scaledImage));

        thumbnail.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        thumbnail.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        historyPanel.add(thumbnail);
        historyPanel.revalidate();
        historyPanel.repaint();
    }
}
