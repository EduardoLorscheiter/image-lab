/*
**===========================================================================
**  @file    ImageLabController.java
**  @author  Eduardo Lorscheiter
**  @class   Processamento Digital de Imagens
**  @date    Fevereiro/2026 a Junho/2026
**  @version 1.0
**  @brief   Trabalho 1 - Sistema de Processamento Digital de Imagens
**===========================================================================
*/

package com.feevale.app;

import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.event.ChangeListener;

import com.feevale.model.HistoryItem;
import com.feevale.ui.dialog.InputDialog;
import com.feevale.ui.dialog.SliderField;

public class ImageLabController {
    // Valores de escala para as funções
    private static final double SCALE_1 = 1.0;
    private static final double SCALE_01 = 0.1;
    private static final double SCALE_001 = 0.01;
    private static final double SCALE_00001 = 0.0001;

    // Referência para a janela principal
    private ImageLabWindow imageLabWindow;
    // Funções de manipulação de imagens
    private ImageLabFunctions imageLabFunctions;

    // Imagem original
    private BufferedImage originalImage;
    // Imagem transformada
    private BufferedImage transformedImage;

    // Lista com as imagens do histórico
    private List<HistoryItem> history = new ArrayList<>();
    // Índice da imagem atual no histórico
    private int historyIndex = -1;

    /**
     * Construtor da classe de controle do ImageLab
     * 
     * @param imageLabWindow Referência para a janela principal
     */
    public ImageLabController(ImageLabWindow imageLabWindow) {
        this.imageLabWindow = imageLabWindow;
        this.imageLabFunctions = new ImageLabFunctions(imageLabWindow);
        this.originalImage = null;
        this.transformedImage = null;
    }

    /***********************************************************************************************
     * Comportamentos para os itens do menu 1 - Arquivo
     ***********************************************************************************************/
    /**
     * Ao selecionar o menu "Abrir imagem"
     */
    public void selectedOpenItem() {
        // Seleciona a imagem original
        BufferedImage image = imageLabFunctions.openImage();

        if (image == null)
            return;

        // Limpa a área de trabalho, removendo as imagens e o histórico
        initialize(true);

        // Atualiza o painel da imagem original com a nova imagem carregada
        originalImage = image;
        imageLabWindow.setOriginalImage(originalImage);
        // Atualiza o painel da imagem transformada com a nova imagem carregada
        transformedImage = image;
        imageLabWindow.setTransformedImage(transformedImage);

        // Adiciona uma nova imagem ao histórico
        addToHistory(image, "Original");
    }

    /**
     * Ao selecionar o menu "Salvar imagem"
     */
    public void selectedSaveItem() {
        imageLabFunctions.saveImage(transformedImage);
    }

    /**
     * Ao selecionar o menu "Resetar"
     */
    public void selectedResetItem() {
        initialize(false);
    }

    /**
     * Ao selecionar o menu "Sobre"
     */
    public void selectedAboutItem() {
        imageLabFunctions.about();
    }

    /**
     * Ao selecionar o menu "Sair"
     */
    public void selectedExitItem() {
        System.exit(0);
    }

    /***********************************************************************************************
     * Comportamentos para os itens do menu 2 - Transformações Geométricas
     ***********************************************************************************************/
    /**
     * Ao selecionar o menu "Transladar"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedTranslateItem(String menuName) {
        BufferedImage baseImage = transformedImage;
        int height = baseImage.getHeight() * 10;
        int width = baseImage.getWidth() * 10;

        InputDialog translateDialog = new InputDialog(menuName);
        SliderField xSlider = translateDialog.addSliderField("Deslocamento X", -height, height, 0, SCALE_01);
        SliderField ySlider = translateDialog.addSliderField("Deslocamento Y", -width, width, 0, SCALE_01);
        ChangeListener preview = e -> {
            double displacementX = xSlider.getDouble();
            double displacementY = ySlider.getDouble();
            BufferedImage previewImg = imageLabFunctions.translate(baseImage, displacementX, displacementY);
            imageLabWindow.setTransformedImage(previewImg);
        };
        xSlider.addChangeListener(preview);
        ySlider.addChangeListener(preview);

        if (cancelled(translateDialog.show(), baseImage))
            return;

        double displacementX = xSlider.getDouble();
        double displacementY = ySlider.getDouble();
        applyOperation(imageLabFunctions.translate(baseImage, displacementX, displacementY), menuName);
    }

    /**
     * Ao selecionar o menu "Rotacionar"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedRotateItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog rotateDialog = new InputDialog(menuName);
        SliderField angleSlider = rotateDialog.addSliderField("Ângulo", 0, 3600, 0, SCALE_01);
        ChangeListener preview = e -> {
            double angle = angleSlider.getDouble();
            BufferedImage previewImg = imageLabFunctions.rotate(baseImage, angle);
            imageLabWindow.setTransformedImage(previewImg);
        };
        angleSlider.addChangeListener(preview);

        if (cancelled(rotateDialog.show(), baseImage))
            return;

        double angle = angleSlider.getDouble();
        applyOperation(imageLabFunctions.rotate(baseImage, angle), menuName);
    }

    /**
     * Ao selecionar o menu "Espelhar Horizontal"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedMirrorHorizontallyItem(String menuName) {
        applyOperation(imageLabFunctions.mirrorHorizontally(transformedImage), menuName);
    }

    /**
     * Ao selecionar o menu "Espelhar Vertical"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedMirrorVerticallyItem(String menuName) {
        applyOperation(imageLabFunctions.mirrorVertically(transformedImage), menuName);
    }

    /**
     * Ao selecionar o menu "Escalonamento"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedScaleItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog scaleDialog = new InputDialog(menuName);
        SliderField xSlider = scaleDialog.addSliderField("Fator de largura", 1, 500, 100, SCALE_001);
        SliderField ySlider = scaleDialog.addSliderField("Fator de altura", 1, 500, 100, SCALE_001);
        ChangeListener preview = e -> {
            double proportionX = xSlider.getDouble();
            double proportionY = ySlider.getDouble();
            BufferedImage previewImg = imageLabFunctions.scale(baseImage, proportionX, proportionY);
            imageLabWindow.setTransformedImage(previewImg);
        };
        xSlider.addChangeListener(preview);
        ySlider.addChangeListener(preview);

        if (cancelled(scaleDialog.show(), baseImage))
            return;

        double proportionX = xSlider.getDouble();
        double proportionY = ySlider.getDouble();
        applyOperation(imageLabFunctions.scale(baseImage, proportionX, proportionY), menuName);
    }

    /***********************************************************************************************
     * Comportamentos para os itens do menu 3 - Filtros
     ***********************************************************************************************/
    /**
     * Ao selecionar o menu "Grayscale"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedGrayscaleItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog grayscaleDialog = new InputDialog(menuName);
        String[] options = { "1-Média", "2-Ponderado (Sistema)", "3-Personalizado" };
        JComboBox<String> method = grayscaleDialog.addCombo("Método", options);
        SliderField rSlider = grayscaleDialog.addSliderField("Peso R", 0, 10000, 0, SCALE_00001);
        SliderField gSlider = grayscaleDialog.addSliderField("Peso G", 0, 10000, 0, SCALE_00001);
        SliderField bSlider = grayscaleDialog.addSliderField("Peso B", 0, 10000, 0, SCALE_00001);
        ChangeListener preview = e -> {
            double weightR = rSlider.getDouble();
            double weightG = gSlider.getDouble();
            double weightB = bSlider.getDouble();
            BufferedImage previewImg = imageLabFunctions.grayscale(baseImage, weightR, weightG, weightB);
            imageLabWindow.setTransformedImage(previewImg);
        };
        rSlider.addChangeListener(preview);
        gSlider.addChangeListener(preview);
        bSlider.addChangeListener(preview);

        setSlidersEnabled(false, rSlider, gSlider, bSlider);

        method.addActionListener(ev -> {
            switch (method.getSelectedIndex()) {
                case 0:
                    setSlidersEnabled(false, rSlider, gSlider, bSlider);
                    rSlider.setValue(0);
                    gSlider.setValue(0);
                    bSlider.setValue(0);
                    break;
                case 1:
                    setSlidersEnabled(false, rSlider, gSlider, bSlider);
                    rSlider.setValue(0.2125);
                    gSlider.setValue(0.7154);
                    bSlider.setValue(0.0721);
                    break;
                default:
                    setSlidersEnabled(true, rSlider, gSlider, bSlider);
                    break;
            }
        });

        preview.stateChanged(null);

        if (cancelled(grayscaleDialog.show(), baseImage))
            return;

        double weightR = rSlider.getDouble();
        double weightG = gSlider.getDouble();
        double weightB = bSlider.getDouble();
        applyOperation(imageLabFunctions.grayscale(baseImage, weightR, weightG, weightB), menuName);
    }

    /**
     * Ao selecionar o menu "Brilho"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedBrightnessItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog brightnessDialog = new InputDialog(menuName);
        SliderField brightnessSlider = brightnessDialog.addSliderField("Brilho", -255, 255, 0, SCALE_1);
        ChangeListener preview = e -> {
            int brightness = brightnessSlider.getInt();
            BufferedImage previewImg = imageLabFunctions.brightness(baseImage, brightness);
            imageLabWindow.setTransformedImage(previewImg);
        };
        brightnessSlider.addChangeListener(preview);

        if (cancelled(brightnessDialog.show(), baseImage))
            return;

        int brightness = brightnessSlider.getInt();
        applyOperation(imageLabFunctions.brightness(baseImage, brightness), menuName);
    }

    /**
     * Ao selecionar o menu "Contraste"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedContrastItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog contrastDialog = new InputDialog(menuName);
        SliderField contrastSlider = contrastDialog.addSliderField("Contraste", 0, 300, 100, SCALE_001);
        ChangeListener preview = e -> {
            double contrast = contrastSlider.getDouble();
            BufferedImage previewImg = imageLabFunctions.contrast(baseImage, contrast);
            imageLabWindow.setTransformedImage(previewImg);
        };
        contrastSlider.addChangeListener(preview);

        if (cancelled(contrastDialog.show(), baseImage))
            return;

        double contrast = contrastSlider.getDouble();
        applyOperation(imageLabFunctions.contrast(baseImage, contrast), menuName);
    }

    /**
     * Ao selecionar o menu "Passa Baixa"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedPassLowItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog passLowDialog = new InputDialog(menuName);
        String[] options = { "1-Média", "2-Moda", "3-Mediana", "4-Gaussiano" };
        JComboBox<String> filter = passLowDialog.addCombo("Filtro", options);
        ActionListener preview = e -> {
            int option = filter.getSelectedIndex();
            BufferedImage previewImg = imageLabFunctions.lowPass(baseImage, option);
            imageLabWindow.setTransformedImage(previewImg);
        };
        filter.addActionListener(preview);
        filter.setSelectedIndex(0);

        preview.actionPerformed(null);

        if (cancelled(passLowDialog.show(), baseImage))
            return;

        int option = filter.getSelectedIndex();
        applyOperation(imageLabFunctions.lowPass(baseImage, option), menuName);
    }

    /**
     * Ao selecionar o menu "Passa Alta"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedPassHighItem(String menuName) {
        applyOperation(imageLabFunctions.highPass(transformedImage), menuName);
    }

    /**
     * Ao selecionar o menu "Threshold"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedThresholdItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog thresholdDialog = new InputDialog(menuName);
        SliderField thresholdSlider = thresholdDialog.addSliderField("Limiar", 0, 255, 128, SCALE_1);
        ChangeListener preview = e -> {
            int threshold = thresholdSlider.getInt();
            BufferedImage previewImg = imageLabFunctions.threshold(baseImage, threshold);
            imageLabWindow.setTransformedImage(previewImg);
        };
        thresholdSlider.addChangeListener(preview);

        if (cancelled(thresholdDialog.show(), baseImage))
            return;

        int threshold = thresholdSlider.getInt();
        applyOperation(imageLabFunctions.threshold(baseImage, threshold), menuName);
    }

    /***********************************************************************************************
     * Comportamentos para os itens do menu 4 - Morfologia Matemática
     ***********************************************************************************************/
    /**
     * Ao selecionar o menu "Dilatação"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedDilationItem(String menuName) {
        applyOperation(imageLabFunctions.dilation(transformedImage), menuName);
    }

    /**
     * Ao selecionar o menu "Erosão"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedErosionItem(String menuName) {
        applyOperation(imageLabFunctions.erosion(transformedImage), menuName);
    }

    /**
     * Ao selecionar o menu "Abertura"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedOpeningItem(String menuName) {
        applyOperation(imageLabFunctions.opening(transformedImage), menuName);
    }

    /**
     * Ao selecionar o menu "Fechamento"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedClosingItem(String menuName) {
        applyOperation(imageLabFunctions.closing(transformedImage), menuName);
    }

    /**
     * Ao selecionar o menu "Afinamento"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedThinningItem(String menuName) {
        applyOperation(imageLabFunctions.thinning(transformedImage), menuName);
    }

    /***********************************************************************************************
     * Comportamentos para os itens do menu 5 - Extração de Características
     ***********************************************************************************************/
    /**
     * Ao selecionar o menu "Desafio"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedChallengeItem(String menuName) {
        applyOperation(imageLabFunctions.challenge(transformedImage), menuName);
    }

    /***********************************************************************************************
     * Sub-rotinas
     ***********************************************************************************************/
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
        transformedImage = image;
        imageLabWindow.setTransformedImage(transformedImage);

        // Adiciona uma nova imagem ao histórico de processamento
        addToHistory(image, operation);
    }

    /**
     * Adiciona uma nova imagem ao histórico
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
        history.subList(historyIndex + 1, history.size()).clear();

        // Adiciona uma nova imagem ao histórico
        history.add(new HistoryItem(image, operation));

        // Atualiza o índice
        historyIndex = history.size() - 1;

        // Reconstrói visualmente o histórico de imagens
        imageLabWindow.rebuildHistoryPanel(history);
    }

    /**
     * Limpa a área de trabalho, removendo as imagens e o histórico
     */
    public void initialize(boolean resetMenuState) {
        // Limpa as imagens original e transformada armazenadas
        originalImage = null;
        transformedImage = null;

        // Limpa a lista de imagens do histórico e reseta o índice
        history.clear();
        historyIndex = -1;

        // Limpa a área de trabalho, removendo as imagens e o histórico
        imageLabWindow.clearWorkspace();

        // Habilita ou desabilita os itens de menu que dependem da existência de uma imagem
        imageLabWindow.updateMenuState(resetMenuState);
    }

    /**
     * Abre a imagem do histórico
     * 
     * @param index índice da imagem selecionada no histórico
     */
    public void openHistoryImage(int index) {
        transformedImage = history.get(index).getImage();
        imageLabWindow.setTransformedImage(transformedImage);
        historyIndex = index;
        while (history.size() > index + 1) {
            history.remove(history.size() - 1);
        }
        imageLabWindow.rebuildHistoryPanel(history);
    }

    /**
     * Salva a imagem do histórico
     * 
     * @param image Imagem do histórico a ser salva
     */
    public void saveHistoryImage(BufferedImage image) {
        imageLabFunctions.saveImage(image);
    }

    /**
     * Verifica se o diálogo foi cancelado e restaura a imagem original, caso
     * necessário
     * 
     * @param values    Valores retornados pelo diálogo
     * @param baseImage Imagem original que deve ser restaurada em caso de
     *                  cancelamento
     * @return True se o diálogo foi cancelado e a imagem foi restaurada, false caso
     *         contrário
     */
    private boolean cancelled(String[] values, BufferedImage baseImage) {
        if (values == null) {
            imageLabWindow.setTransformedImage(baseImage);
            return true;
        }
        return false;
    }

    /**
     * Habilita ou desabilita sliders
     * 
     * @param enabled True para habilitar os sliders, false para desabilitar
     * @param sliders Sliders a serem habilitados/desabilitados
     */
    private void setSlidersEnabled(boolean enabled, SliderField... sliders) {
        for (SliderField s : sliders) {
            s.setEnabled(enabled);
        }
    }
}