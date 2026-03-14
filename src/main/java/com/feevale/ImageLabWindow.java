/*
**===========================================================================
**  @file    ImageLabWindow.java
**  @author  Eduardo Lorscheiter
**  @class   Processamento Digital de Imagens
**  @date    Fevereiro/2026 a Junho/2026
**  @version 1.0
**  @brief   Trabalho 1 - Sistema de Processamento Digital de Imagens
**===========================================================================
*/

package com.feevale;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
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
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.border.CompoundBorder;

import com.feevale.ui.GradientPanel;
import com.feevale.ui.ImagePanel;
import com.feevale.ui.InputDialog;

public class ImageLabWindow extends JFrame {
    // Dimensões da janela
    private static final int WINDOW_WIDTH = 1400;
    private static final int WINDOW_HEIGHT = 800;
    // Dimensões da miniatura do histórico
    private static final int THUMB_WIDTH = 120;
    private static final int THUMB_HEIGHT = 90;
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
    // Lista com as imagens do histórico
    private List<HistoryItem> historyImages = new ArrayList<>();

    // Índice da imagem atual no histórico
    private int historyIndex = -1;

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

    /**
     * Construtor da janela
     */
    public ImageLabWindow() {
        this.imageLabFunctions = new ImageLabFunctions(ImageLabWindow.this);
        this.originalImage = null;
        this.transformedImage = null;
    }

    /***********************************************************************************************
     * Criação e configuração da janela
     ***********************************************************************************************/
    /**
     * Cria, configura e exibe a janela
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
     * Configura propriedades principais
     */
    private void configureWindow() {
        setDefaultCloseOperation(ImageLabWindow.EXIT_ON_CLOSE);
        setTitle("ImageLab - Processamento Digital de Imagens");
        setResizable(true);
        pack();
        setMinimumSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));
        setLocationRelativeTo(null);
        setContentPane(new GradientPanel(DEGRADE_1_COLOR, DEGRADE_2_COLOR));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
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

    /**
     * Cria a barra de menu superior, configurando as cores e adicionando-a à janela
     * 
     * @return Referência para a barra de menu criada
     */
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setForeground(WINDOW_BAR_FOREGROUND_COLOR);
        menuBar.setBackground(WINDOW_BAR_BACKGROUND_COLOR);
        setJMenuBar(menuBar);
        return menuBar;
    }

    /**
     * Cria o menu "Arquivo" com as operações:
     * "Abrir", "Salvar", "Sobre" e "Sair"
     * 
     * @param menuBar Referência para a barra de menu
     */
    private void createFileMenu(JMenuBar menuBar) {
        JMenu fileMenu = new JMenu("Arquivo");
        fileMenu.setForeground(WINDOW_BAR_FOREGROUND_COLOR);
        fileMenu.setBackground(WINDOW_BAR_BACKGROUND_COLOR);
        fileMenu.setMnemonic(KeyEvent.VK_A);
        menuBar.add(fileMenu);

        JMenuItem itemOpen = new JMenuItem("Abrir imagem");
        JMenuItem itemSave = new JMenuItem("Salvar imagem");
        JMenuItem itemReset = new JMenuItem("Resetar imagem");
        JMenuItem itemAbout = new JMenuItem("Sobre");
        JMenuItem itemExit = new JMenuItem("Sair");

        itemOpen.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, KeyEvent.CTRL_DOWN_MASK));
        itemSave.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK));
        itemExit.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, KeyEvent.CTRL_DOWN_MASK));

        imageDependentItems.add(itemSave);
        imageDependentItems.add(itemReset);
        imageDependentItems.add(itemAbout);

        fileMenu.add(itemOpen);
        fileMenu.add(itemSave);
        fileMenu.add(itemReset);
        fileMenu.addSeparator();
        fileMenu.add(itemAbout);
        fileMenu.addSeparator();
        fileMenu.add(itemExit);

        itemOpen.addActionListener(
                e -> updateImageLabWindow(imageLabFunctions.openImage()));
        itemSave.addActionListener(
                e -> imageLabFunctions.saveImage(transformedImage));
        itemReset.addActionListener(
                e -> resetWorkspace(false));
        itemAbout.addActionListener(
                e -> imageLabFunctions.about(originalImage));
        itemExit.addActionListener(
                e -> System.exit(0));
    }

    /**
     * Cria o menu "Transformações Geométricas" com as operações:
     * "Transladar", "Rotacionar", "Espelhar", "Aumentar" e "Diminuir"
     * 
     * @param menuBar Referência para a barra de menu
     */
    private void createGeometricTransformationsMenu(JMenuBar menuBar) {
        JMenu geometricTransformationsMenu = new JMenu("Transformações Geométricas");
        geometricTransformationsMenu.setForeground(WINDOW_BAR_FOREGROUND_COLOR);
        geometricTransformationsMenu.setBackground(WINDOW_BAR_BACKGROUND_COLOR);
        geometricTransformationsMenu.setMnemonic(KeyEvent.VK_T);
        menuBar.add(geometricTransformationsMenu);

        JMenuItem itemTranslate = new JMenuItem("Transladar");
        JMenuItem itemRotate = new JMenuItem("Rotacionar");
        JMenu itemMirror = new JMenu("Espelhar");
        JMenuItem itemMirrorHorizontally = new JMenuItem("Horizontal");
        JMenuItem itemMirrorVertically = new JMenuItem("Vertical");
        JMenuItem itemScale = new JMenuItem("Escalonamento");

        itemMirror.add(itemMirrorHorizontally);
        itemMirror.add(itemMirrorVertically);

        imageDependentItems.add(itemTranslate);
        imageDependentItems.add(itemRotate);
        imageDependentItems.add(itemMirror);
        imageDependentItems.add(itemScale);

        geometricTransformationsMenu.add(itemTranslate);
        geometricTransformationsMenu.add(itemRotate);
        geometricTransformationsMenu.add(itemMirror);
        geometricTransformationsMenu.add(itemScale);

        itemTranslate.addActionListener(e -> {
            String[] values = InputDialog.show(
                    itemTranslate.getText(),
                    "Deslocamento no eixo X:", "Deslocamento no eixo Y:");

            if (values == null)
                return;

            double x = values[0].isEmpty() ? 0 : Double.parseDouble(values[0]);
            double y = values[1].isEmpty() ? 0 : Double.parseDouble(values[1]);

            applyOperation(
                    imageLabFunctions.translate(transformedImage, y, x),
                    itemTranslate.getText());
        });
        itemRotate.addActionListener(e -> {
            String[] values = InputDialog.show(
                    itemRotate.getText(),
                    "Ângulo:");

            if (values == null)
                return;

            double angle = values[0].isEmpty() ? 0 : Double.parseDouble(values[0]);

            applyOperation(
                    imageLabFunctions.rotate(transformedImage, angle),
                    itemRotate.getText());
        });
        itemMirrorHorizontally.addActionListener(
                e -> applyOperation(
                        imageLabFunctions.mirrorHorizontally(transformedImage),
                        itemMirror.getText() + " " + itemMirrorHorizontally.getText()));

        itemMirrorVertically.addActionListener(
                e -> applyOperation(
                        imageLabFunctions.mirrorVertically(transformedImage),
                        itemMirror.getText() + " " + itemMirrorVertically.getText()));
        itemScale.addActionListener(e -> {
            String[] values = InputDialog.show(
                    itemScale.getText(),
                    "Fator de largura:", "Fator de altura:");

            if (values == null)
                return;

            double widthScale = values[0].isEmpty() ? 0 : Double.parseDouble(values[0]);
            double heightScale = values[1].isEmpty() ? 0 : Double.parseDouble(values[1]);

            applyOperation(
                    imageLabFunctions.scale(transformedImage, widthScale, heightScale),
                    itemScale.getText());
        });
    }

    /**
     * Cria o menu "Filtros" com as operações:
     * "Grayscale", "Passa Baixa", "Passa Alta" e "Threshold"
     * 
     * @param menuBar Referência para a barra de menu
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

        itemGrayscale.addActionListener(
                e -> applyOperation(imageLabFunctions.grayscale(transformedImage), itemGrayscale.getText()));
        itemPassLow.addActionListener(
                e -> applyOperation(imageLabFunctions.lowPass(transformedImage), itemPassLow.getText()));
        itemPassHigh.addActionListener(
                e -> applyOperation(imageLabFunctions.highPass(transformedImage), itemPassHigh.getText()));
        itemThreshold.addActionListener(
                e -> applyOperation(imageLabFunctions.threshold(transformedImage), itemThreshold.getText()));
    }

    /**
     * Cria o menu "Morfologia Matemática" com as operações:
     * "Dilatação", "Erosão", "Abertura", "Fechamento" e "Afinamento"
     * 
     * @param menuBar Referência para a barra de menu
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

        itemDilation.addActionListener(
                e -> applyOperation(imageLabFunctions.dilation(transformedImage), itemDilation.getText()));
        itemErosion.addActionListener(
                e -> applyOperation(imageLabFunctions.erosion(transformedImage), itemErosion.getText()));
        itemOpening.addActionListener(
                e -> applyOperation(imageLabFunctions.opening(transformedImage), itemOpening.getText()));
        itemClosing.addActionListener(
                e -> applyOperation(imageLabFunctions.closing(transformedImage), itemClosing.getText()));
        itemThinning.addActionListener(
                e -> applyOperation(imageLabFunctions.thinning(transformedImage), itemThinning.getText()));
    }

    /**
     * Cria o menu "Extração de Características" com as operações:
     * "Desafio"
     * 
     * @param menuBar Referência para a barra de menu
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

        itemChallenge.addActionListener(
                e -> applyOperation(imageLabFunctions.challenge(transformedImage), itemChallenge.getText()));
    }

    /**
     * Cria o painel com nomes dos autores
     */
    private void createAuthorsPanel() {
        JPanel authorsPanel = new GradientPanel(DEGRADE_2_COLOR, DEGRADE_1_COLOR);
        authorsPanel.add(createStyledLabel("Autor: Eduardo Lorscheiter (0401876)", 14));
        add(authorsPanel, BorderLayout.NORTH);
    }

    /**
     * Cria o painel das imagens
     */
    private void createImagePanel() {
        JPanel containerImagePanel = new JPanel(new GridLayout(1, 2, 10, 0));
        containerImagePanel.setOpaque(false);
        containerImagePanel
                .setBorder(BorderFactory.createEmptyBorder(PANEL_MARGIN, PANEL_MARGIN, PANEL_MARGIN, PANEL_MARGIN));

        originalImagePanel = new ImagePanel("Imagem Original", IMAGE_PANEL_RADIUS);
        transformedImagePanel = new ImagePanel("Imagem Transformada", IMAGE_PANEL_RADIUS);
        containerImagePanel.add(originalImagePanel);
        containerImagePanel.add(transformedImagePanel);
        add(containerImagePanel, BorderLayout.CENTER);
    }

    /**
     * Cria o painel de histórico de imagens
     */
    private void createHistoryPanel() {
        historyPanel = new JPanel();
        historyPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        historyPanel.setBackground(HISTORY_BACKGROUND_COLOR);

        JScrollPane scrollPane = new JScrollPane(historyPanel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(PANEL_MARGIN, PANEL_MARGIN, PANEL_MARGIN, PANEL_MARGIN));
        add(scrollPane, BorderLayout.SOUTH);
    }

    /***********************************************************************************************
     * Tratamentos das ações dos menus
     ***********************************************************************************************/
    /**
     * Atualiza a janela
     * 
     * @param image Imagem a ser exibida nos painéis
     */
    private void updateImageLabWindow(BufferedImage image) {
        if (image == null)
            return;

        // Limpa a área de trabalho, removendo as imagens e o histórico
        resetWorkspace(true);

        // Atualiza o painel da imagem original com a nova imagem carregada
        setOriginalImage(image);
        // Atualiza o painel da imagem transformada com a nova imagem carregada
        setTransformedImage(image);

        // Adiciona uma nova imagem ao histórico de processamento
        addToHistory(image, "Original");

        // Reconstrói visualmente o histórico de imagens
        rebuildHistoryPanel();
    }

    /**
     * Limpa a área de trabalho, removendo as imagens e o histórico
     */
    private void resetWorkspace(boolean resetMenuState) {
        // Limpa as imagens original e transformada armazenadas
        originalImage = null;
        transformedImage = null;

        // Limpa o painel original
        originalImagePanel.removeAll();
        originalImagePanel.revalidate();
        originalImagePanel.repaint();

        // Limpa o painel transformado
        transformedImagePanel.removeAll();
        transformedImagePanel.revalidate();
        transformedImagePanel.repaint();

        // Limpa o histórico
        historyPanel.removeAll();
        historyPanel.revalidate();
        historyPanel.repaint();

        // Limpa a lista de imagens do histórico e reseta o índice
        historyImages.clear();
        historyIndex = -1;

        // Habilita/Desabilita os itens de menu que dependem da existência de uma imagem
        updateMenuState(resetMenuState);
    }

    /**
     * Habilita/Desabilita os itens de menu que dependem da existência de uma imagem
     * 
     * @param enabled true para habilitar os itens de menu, false para desabilitar
     */
    private void updateMenuState(boolean enabled) {
        for (JMenuItem item : imageDependentItems) {
            item.setEnabled(enabled);
        }
    }

    /**
     * Aplica uma operação na imagem atual e registra no histórico
     *
     * @param image     Nova imagem gerada
     * @param operation Nome da operação aplicada
     */
    private void applyOperation(BufferedImage image, String operation) {
        if (image == null)
            return;

        // Atualiza o painel da imagem transformada com a nova imagem carregada
        setTransformedImage(image);

        // Adiciona uma nova imagem ao histórico de processamento
        addToHistory(image, operation);

        // Reconstrói visualmente o histórico de imagens
        rebuildHistoryPanel();
    }

    /**
     * Atualiza o painel da imagem original com a nova imagem carregada
     * 
     * @param image Imagem a ser exibida no painel da imagem original
     */
    private void setOriginalImage(BufferedImage image) {
        if (image == null)
            return;

        this.originalImage = image;
        JLabel originalImageLabel = new JLabel(new ImageIcon(image));
        originalImagePanel.removeAll();
        originalImagePanel.add(originalImageLabel, BorderLayout.CENTER);
        originalImagePanel.revalidate();
        originalImagePanel.repaint();
    }

    /**
     * Atualiza o painel da imagem transformada com a nova imagem carregada
     * 
     * @param image Imagem a ser exibida no painel da imagem transformada
     */
    private void setTransformedImage(BufferedImage image) {
        if (image == null)
            return;

        this.transformedImage = image;
        JLabel transformedImageLabel = new JLabel(new ImageIcon(image));
        transformedImagePanel.removeAll();
        transformedImagePanel.add(transformedImageLabel, BorderLayout.CENTER);
        transformedImagePanel.revalidate();
        transformedImagePanel.repaint();
    }

    /**
     * Adiciona uma nova imagem ao histórico de processamento
     * Caso se tenha voltado a um ponto anterior do histórico,
     * os itens posteriores são removidos antes da inserção
     *
     * @param image     Imagem gerada após a operação
     * @param operation Nome da operação aplicada
     */
    private void addToHistory(BufferedImage image, String operation) {
        if (image == null)
            return;

        // Remove tudo que está após o índice atual
        historyImages.subList(historyIndex + 1, historyImages.size()).clear();

        // Adiciona uma nova imagem ao histórico
        historyImages.add(new HistoryItem(image, operation));

        // Atualiza o índice
        historyIndex = historyImages.size() - 1;
    }

    /**
     * Reconstrói visualmente o histórico de imagens
     */
    private void rebuildHistoryPanel() {
        // Limpa o painel de histórico para reconstruí-lo
        historyPanel.removeAll();

        // Percorre a lista de imagens do histórico para criar as miniaturas e
        // adicioná-las ao painel
        for (int i = 0; i < historyImages.size(); i++) {
            HistoryItem item = historyImages.get(i);
            BufferedImage image = item.getImage();
            String operation = item.getOperation();

            // Se está existe alguma imagem no histórico, adiciona seta entre as imagens
            if (i > 0) {
                historyPanel.add(createStyledLabel("  ➜  ", 18));
            }

            // Cria a miniatura da imagem para exibir no histórico
            Image scaledImage = image.getScaledInstance(THUMB_WIDTH, THUMB_HEIGHT, Image.SCALE_SMOOTH);
            JLabel thumbnail = new JLabel(new ImageIcon(scaledImage));
            thumbnail.setBorder(createThumbBorder(THUMB_EXITED_COLOR));
            thumbnail.setCursor(new Cursor(Cursor.HAND_CURSOR));

            int index = i;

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
                    setTransformedImage(historyImages.get(index).getImage());
                    historyIndex = index;
                    trimHistory(index);
                    rebuildHistoryPanel();
                }
            });

            // container para miniatura + nome da operação
            JPanel thumbContainer = new JPanel(new BorderLayout());
            thumbContainer.setOpaque(false);

            thumbContainer.add(thumbnail, BorderLayout.CENTER);
            JLabel label = createStyledLabel(operation, 11);
            label.setHorizontalAlignment(JLabel.CENTER);
            thumbContainer.add(label, BorderLayout.SOUTH);

            // Adiciona a miniatura ao histórico
            historyPanel.add(thumbContainer);
        }

        // Redesenha o histórico
        historyPanel.revalidate();
        historyPanel.repaint();
    }

    /**
     * Remove do histórico todas as operações após o índice selecionado
     * 
     * @param index índice da imagem selecionada no histórico
     */
    private void trimHistory(int index) {
        while (historyImages.size() > index + 1) {
            historyImages.remove(historyImages.size() - 1);
        }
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
