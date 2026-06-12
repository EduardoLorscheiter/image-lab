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

package com.feevale.app;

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
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.border.CompoundBorder;

import com.feevale.model.HistoryItem;
import com.feevale.ui.panel.GradientPanel;
import com.feevale.ui.panel.ImagePanel;
import com.feevale.util.Constant;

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

    // Cores para degradê
    private static final Color DEGRADE_1_COLOR = new Color(64, 64, 64);
    private static final Color DEGRADE_2_COLOR = new Color(32, 32, 32);
    // Cor de texto
    private static final Color FOREGROUND_COLOR = Color.WHITE;
    // Cores para a barra superior da janela
    private static final Color WINDOW_BAR_FOREGROUND_COLOR = Color.WHITE;
    private static final Color WINDOW_BAR_BACKGROUND_COLOR = Color.BLACK;
    // Cor de fundo do painel de histórico
    private static final Color HISTORY_BACKGROUND_COLOR = new Color(40, 40, 40);
    // Cores para as bordas das miniaturas do histórico
    private static final Color THUMB_EXITED_COLOR = Color.GRAY;
    private static final Color THUMB_ENTERED_COLOR = Color.WHITE;

    // Controlador das funções de manipulação de imagens
    private ImageLabController imageLabController;

    // Lista de itens de menu que dependem da existência de uma imagem
    private List<JMenuItem> imageDependentItems = new ArrayList<>();

    // Painéis principais
    private JPanel originalImagePanel;
    private JPanel transformedImagePanel;
    private JPanel historyPanel;

    /**
     * Construtor da janela
     */
    public ImageLabWindow() {
        this.imageLabController = new ImageLabController(ImageLabWindow.this);
    }

    /***********************************************************************************************
     * Criação e configuração da janela
     ***********************************************************************************************/
    /**
     * Aceita (cria, configura e exibe) a janela
     */
    public void accept() {
        configureWindow();
        createWindowTopBar();
        createAuthorsPanel();
        createImagePanel();
        createHistoryPanel();
        setVisible(true);
    }

    /**
     * Configura as propriedades principais
     */
    private void configureWindow() {
        setDefaultCloseOperation(ImageLabWindow.EXIT_ON_CLOSE);
        setTitle(Constant.SYSTEM_NAME + " - Sistema de Processamento Digital de Imagens");
        setIconImage(Constant.SYSTEM_ICON);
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
     * Cria o menu "Arquivo"
     * 
     * @param menuBar Referência para a barra de menu
     */
    private void createFileMenu(JMenuBar menuBar) {
        JMenu fileMenu = new JMenu("Arquivo");
        fileMenu.setForeground(WINDOW_BAR_FOREGROUND_COLOR);
        fileMenu.setBackground(WINDOW_BAR_BACKGROUND_COLOR);
        fileMenu.setMnemonic(KeyEvent.VK_A);
        menuBar.add(fileMenu);

        JMenuItem openItem = new JMenuItem("Abrir imagem");
        JMenuItem saveItem = new JMenuItem("Salvar imagem");
        JMenuItem resetItem = new JMenuItem("Resetar");
        JMenuItem aboutItem = new JMenuItem("Sobre");
        JMenuItem exitItem = new JMenuItem("Sair");

        openItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, KeyEvent.CTRL_DOWN_MASK));
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK));
        exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, KeyEvent.CTRL_DOWN_MASK));

        imageDependentItems.add(saveItem);
        imageDependentItems.add(resetItem);

        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.add(resetItem);
        fileMenu.addSeparator();
        fileMenu.add(aboutItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        openItem.addActionListener(e -> imageLabController.selectedOpenItem());
        saveItem.addActionListener(e -> imageLabController.selectedSaveItem());
        resetItem.addActionListener(e -> imageLabController.selectedResetItem());
        aboutItem.addActionListener(e -> imageLabController.selectedAboutItem());
        exitItem.addActionListener(e -> imageLabController.selectedExitItem());
    }

    /**
     * Cria o menu "Transformações Geométricas"
     * 
     * @param menuBar Referência para a barra de menu
     */
    private void createGeometricTransformationsMenu(JMenuBar menuBar) {
        JMenu geometricTransformationsMenu = new JMenu("Transformações Geométricas");
        geometricTransformationsMenu.setForeground(WINDOW_BAR_FOREGROUND_COLOR);
        geometricTransformationsMenu.setBackground(WINDOW_BAR_BACKGROUND_COLOR);
        geometricTransformationsMenu.setMnemonic(KeyEvent.VK_T);
        menuBar.add(geometricTransformationsMenu);

        JMenuItem translateItem = new JMenuItem("Transladar");
        JMenuItem rotateItem = new JMenuItem("Rotacionar");
        JMenuItem mirrorItem = new JMenuItem("Espelhar");
        JMenuItem scaleItem = new JMenuItem("Escalonar");

        imageDependentItems.add(translateItem);
        imageDependentItems.add(rotateItem);
        imageDependentItems.add(mirrorItem);
        imageDependentItems.add(scaleItem);

        geometricTransformationsMenu.add(translateItem);
        geometricTransformationsMenu.add(rotateItem);
        geometricTransformationsMenu.add(mirrorItem);
        geometricTransformationsMenu.add(scaleItem);

        translateItem.addActionListener(e -> imageLabController.selectedTranslateItem(translateItem.getText()));
        rotateItem.addActionListener(e -> imageLabController.selectedRotateItem(rotateItem.getText()));
        mirrorItem.addActionListener(e -> imageLabController.selectedMirrorItem(mirrorItem.getText()));
        scaleItem.addActionListener(e -> imageLabController.selectedScaleItem(scaleItem.getText()));
    }

    /**
     * Cria o menu "Filtros"
     * 
     * @param menuBar Referência para a barra de menu
     */
    private void createFiltersMenu(JMenuBar menuBar) {
        JMenu filtersMenu = new JMenu("Filtros");
        filtersMenu.setForeground(WINDOW_BAR_FOREGROUND_COLOR);
        filtersMenu.setBackground(WINDOW_BAR_BACKGROUND_COLOR);
        filtersMenu.setMnemonic(KeyEvent.VK_F);
        menuBar.add(filtersMenu);

        JMenuItem grayscaleItem = new JMenuItem("Grayscale");
        JMenuItem brightnessItem = new JMenuItem("Brilho");
        JMenuItem contrastItem = new JMenuItem("Contraste");
        JMenuItem passLowItem = new JMenuItem("Passa Baixa");
        JMenuItem passHighItem = new JMenuItem("Passa Alta");
        JMenuItem thresholdItem = new JMenuItem("Threshold");

        imageDependentItems.add(grayscaleItem);
        imageDependentItems.add(brightnessItem);
        imageDependentItems.add(contrastItem);
        imageDependentItems.add(passLowItem);
        imageDependentItems.add(passHighItem);
        imageDependentItems.add(thresholdItem);

        filtersMenu.add(grayscaleItem);
        filtersMenu.add(brightnessItem);
        filtersMenu.add(contrastItem);
        filtersMenu.addSeparator();
        filtersMenu.add(passLowItem);
        filtersMenu.add(passHighItem);
        filtersMenu.addSeparator();
        filtersMenu.add(thresholdItem);

        grayscaleItem.addActionListener(e -> imageLabController.selectedGrayscaleItem(grayscaleItem.getText()));
        brightnessItem.addActionListener(e -> imageLabController.selectedBrightnessItem(brightnessItem.getText()));
        contrastItem.addActionListener(e -> imageLabController.selectedContrastItem(contrastItem.getText()));
        passLowItem.addActionListener(e -> imageLabController.selectedPassLowItem(passLowItem.getText()));
        passHighItem.addActionListener(e -> imageLabController.selectedPassHighItem(passHighItem.getText()));
        thresholdItem.addActionListener(e -> imageLabController.selectedThresholdItem(thresholdItem.getText()));
    }

    /**
     * Cria o menu "Morfologia Matemática"
     * 
     * @param menuBar Referência para a barra de menu
     */
    private void createMathematicalMorphologyMenu(JMenuBar menuBar) {
        JMenu mathematicalMorphologyMenu = new JMenu("Morfologia Matemática");
        mathematicalMorphologyMenu.setForeground(WINDOW_BAR_FOREGROUND_COLOR);
        mathematicalMorphologyMenu.setBackground(WINDOW_BAR_BACKGROUND_COLOR);
        mathematicalMorphologyMenu.setMnemonic(KeyEvent.VK_M);
        menuBar.add(mathematicalMorphologyMenu);

        JMenuItem dilationItem = new JMenuItem("Dilatação");
        JMenuItem erosionItem = new JMenuItem("Erosão");
        JMenuItem openingItem = new JMenuItem("Abertura");
        JMenuItem closingItem = new JMenuItem("Fechamento");
        JMenuItem thinningItem = new JMenuItem("Afinamento");

        imageDependentItems.add(dilationItem);
        imageDependentItems.add(erosionItem);
        imageDependentItems.add(openingItem);
        imageDependentItems.add(closingItem);
        imageDependentItems.add(thinningItem);

        mathematicalMorphologyMenu.add(dilationItem);
        mathematicalMorphologyMenu.add(erosionItem);
        mathematicalMorphologyMenu.add(openingItem);
        mathematicalMorphologyMenu.add(closingItem);
        mathematicalMorphologyMenu.add(thinningItem);

        dilationItem.addActionListener(e -> imageLabController.selectedDilationItem(dilationItem.getText()));
        erosionItem.addActionListener(e -> imageLabController.selectedErosionItem(erosionItem.getText()));
        openingItem.addActionListener(e -> imageLabController.selectedOpeningItem(openingItem.getText()));
        closingItem.addActionListener(e -> imageLabController.selectedClosingItem(closingItem.getText()));
        thinningItem.addActionListener(e -> imageLabController.selectedThinningItem(thinningItem.getText()));
    }

    /**
     * Cria o menu "Extração de Características"
     * 
     * @param menuBar Referência para a barra de menu
     */
    private void createFeatureExtractionMenu(JMenuBar menuBar) {
        JMenu featureExtractionMenu = new JMenu("Extração de Características");
        featureExtractionMenu.setForeground(WINDOW_BAR_FOREGROUND_COLOR);
        featureExtractionMenu.setBackground(WINDOW_BAR_BACKGROUND_COLOR);
        featureExtractionMenu.setMnemonic(KeyEvent.VK_E);
        menuBar.add(featureExtractionMenu);

        JMenuItem challenge1Item = new JMenuItem("Desafio 1");
        JMenuItem challenge2Item = new JMenuItem("Desafio 2");
        JMenuItem challenge3Item = new JMenuItem("Desafio 3");
        JMenuItem challenge4Item = new JMenuItem("Desafio 4");
        JMenuItem challenge5Item = new JMenuItem("Desafio 5");

        imageDependentItems.add(challenge1Item);
        imageDependentItems.add(challenge2Item);
        imageDependentItems.add(challenge3Item);
        imageDependentItems.add(challenge4Item);
        imageDependentItems.add(challenge5Item);

        featureExtractionMenu.add(challenge1Item);
        featureExtractionMenu.add(challenge2Item);
        featureExtractionMenu.add(challenge3Item);
        featureExtractionMenu.add(challenge4Item);
        featureExtractionMenu.add(challenge5Item);

        challenge1Item.addActionListener(e -> imageLabController.selectedChallenge1Item(challenge1Item.getText()));
        challenge2Item.addActionListener(e -> imageLabController.selectedChallenge2Item(challenge2Item.getText()));
        challenge3Item.addActionListener(e -> imageLabController.selectedChallenge3Item(challenge3Item.getText()));
        challenge4Item.addActionListener(e -> imageLabController.selectedChallenge4Item(challenge4Item.getText()));
        challenge5Item.addActionListener(e -> imageLabController.selectedChallenge5Item(challenge5Item.getText()));
    }

    /**
     * Cria o painel com nomes dos autores
     */
    private void createAuthorsPanel() {
        JPanel authorsPanel = new GradientPanel(DEGRADE_2_COLOR, DEGRADE_1_COLOR);
        authorsPanel.add(createStyledLabel(Constant.AUTHOR_NAME, 14));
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
     * Cria o painel de histórico das imagens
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
     * Limpa a área de trabalho, removendo as imagens e o histórico
     */
    public void clearWorkspace() {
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
    }

    /**
     * Habilita ou desabilita os itens de menu que dependem de uma imagem
     * 
     * @param enabled True para habilitar os itens de menu, false para desabilitar
     */
    public void updateMenuState(boolean enabled) {
        for (JMenuItem item : imageDependentItems) {
            item.setEnabled(enabled);
        }
    }

    /**
     * Atualiza o painel da imagem original com a nova imagem carregada
     * 
     * @param image Imagem a ser exibida no painel da imagem original
     */
    public void setOriginalImage(BufferedImage image) {
        if (image == null)
            return;

        JLabel originalImageLabel = new JLabel(resizeToFit(image, originalImagePanel));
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
    public void setTransformedImage(BufferedImage image) {
        if (image == null)
            return;

        JLabel transformedImageLabel = new JLabel(resizeToFit(image, transformedImagePanel));
        transformedImagePanel.removeAll();
        transformedImagePanel.add(transformedImageLabel, BorderLayout.CENTER);
        transformedImagePanel.revalidate();
        transformedImagePanel.repaint();
    }

    /**
     * Redimensiona uma imagem para que ela se ajuste ao tamanho disponível de um
     * painel, mantendo a proporção original
     *
     * @param image Imagem original que será redimensionada
     * @param panel Painel que define os limites máximos de exibição
     * @return ImageIcon contendo a imagem redimensionada proporcionalmente
     */
    private ImageIcon resizeToFit(BufferedImage image, JPanel panel) {
        // Dimensões da imagem
        int imageWidth = image.getWidth();
        int imageHeight = image.getHeight();

        // Dimensões do painel
        int panelWidth = panel.getWidth();
        int panelHeight = panel.getHeight();

        // Se a imagem já cabe no painel, não redimensiona
        if (imageWidth <= panelWidth && imageHeight <= panelHeight) {
            return new ImageIcon(image);
        }

        // Calcula o fator de escala horizontal e vertical
        double scaleX = (double) panelWidth / imageWidth;
        double scaleY = (double) panelHeight / imageHeight;
        // Escolhe o menor fator para manter a proporção e evitar corte
        double scale = Math.min(scaleX, scaleY);

        // Calcula novas dimensões mantendo proporção
        int newWidth = (int) (imageWidth * scale);
        int newHeight = (int) (imageHeight * scale);

        // Redimensiona a imagem com suavização para melhor qualidade visual
        Image scaled = image.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);

        return new ImageIcon(scaled);
    }

    /**
     * Reconstrói visualmente o histórico de imagens
     */
    public void rebuildHistoryPanel(List<HistoryItem> history) {
        // Limpa o painel de histórico para reconstruí-lo
        historyPanel.removeAll();

        // Percorre a lista de imagens do histórico para criar as miniaturas
        for (int i = 0; i < history.size(); i++) {
            HistoryItem item = history.get(i);
            BufferedImage image = item.getImage();
            String operation = item.getOperation();
            String formattedOperation = formatOperation(item.getOperation(), item.getDetail());

            // Se já existe alguma imagem no histórico
            if (i > 0) {
                historyPanel.add(createStyledLabel("  ➜  ", 18));
            }

            // Cria a miniatura da imagem para exibir no histórico
            Image scaledImage = image.getScaledInstance(THUMB_WIDTH, THUMB_HEIGHT, Image.SCALE_SMOOTH);
            JLabel thumbnail = new JLabel(new ImageIcon(scaledImage));
            thumbnail.setBorder(createThumbBorder(THUMB_EXITED_COLOR));
            thumbnail.setCursor(new Cursor(Cursor.HAND_CURSOR));
            thumbnail.setToolTipText(
                    "<html>" +
                            "<b>" + formattedOperation + "</b><br>" +
                            "Dimensões: " + image.getWidth() + "x" + image.getHeight() +
                            "</html>");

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
                    switch (e.getButton()) {
                        case MouseEvent.BUTTON1:
                            imageLabController.openHistoryImage(index);
                            break;
                        case MouseEvent.BUTTON3:
                            JPopupMenu popup = new JPopupMenu();
                            JMenuItem loadItem = new JMenuItem("Carregar imagem...");
                            loadItem.addActionListener(ev -> {
                                imageLabController.openHistoryImage(index);
                            });
                            JMenuItem saveItem = new JMenuItem("Salvar imagem...");
                            saveItem.addActionListener(ev -> {
                                BufferedImage image = history.get(index).getImage();
                                imageLabController.saveHistoryImage(image);
                            });
                            popup.add(loadItem);
                            popup.add(saveItem);
                            popup.show(thumbnail, e.getX(), e.getY());
                            break;
                        default:
                            break;
                    }
                }
            });

            // Container para miniatura + nome da operação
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
     * Formata o nome da operação para exibição no histórico
     * 
     * @param operation Nome da operação aplicada
     * @param detail    Detalhes da operação
     * @return Nome da operação formatado
     */
    private String formatOperation(String operation, String detail) {
        if (detail == null || detail.isEmpty()) {
            return operation;
        }
        return operation + " (" + detail + ")";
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
