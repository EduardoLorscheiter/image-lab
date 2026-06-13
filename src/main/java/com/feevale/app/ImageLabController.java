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

import com.feevale.app.ImageLabFunctions.HighPassFilterType;
import com.feevale.app.ImageLabFunctions.LowPassFilterType;
import com.feevale.app.ImageLabFunctions.MirrorType;
import com.feevale.app.ImageLabFunctions.ThinningType;
import com.feevale.model.HistoryItem;
import com.feevale.ui.dialog.InputDialog;
import com.feevale.ui.dialog.SliderField;
import com.feevale.util.Constant;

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
        addToHistory(image, "Original", null);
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

        InputDialog translateDialog = new InputDialog(imageLabWindow, menuName);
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
        String detail = String.format("X: %.2f, Y: %.2f", displacementX, displacementY);
        applyOperation(imageLabFunctions.translate(baseImage, displacementX, displacementY), menuName, detail);
    }

    /**
     * Ao selecionar o menu "Rotacionar"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedRotateItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog rotateDialog = new InputDialog(imageLabWindow, menuName);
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
        String detail = String.format("Ângulo: %.2f°", angle);
        applyOperation(imageLabFunctions.rotate(baseImage, angle), menuName, detail);
    }

    /**
     * Ao selecionar o menu "Espelhar"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedMirrorItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog mirrorDialog = new InputDialog(imageLabWindow, menuName);
        String[] options = { "Horizontal", "Vertical" };
        JComboBox<String> mirror = mirrorDialog.addCombo("Espelhamento", options);
        ActionListener preview = e -> {
            MirrorType type = MirrorType.values()[mirror.getSelectedIndex()];
            BufferedImage previewImg = imageLabFunctions.mirror(baseImage, type);
            imageLabWindow.setTransformedImage(previewImg);
        };
        mirror.addActionListener(preview);
        mirror.setSelectedIndex(0);

        preview.actionPerformed(null);

        if (cancelled(mirrorDialog.show(), baseImage))
            return;

        MirrorType type = MirrorType.values()[mirror.getSelectedIndex()];
        String detail = "Tipo: " + options[mirror.getSelectedIndex()];
        applyOperation(imageLabFunctions.mirror(baseImage, type), menuName, detail);
    }

    /**
     * Ao selecionar o menu "Escalonar"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedScaleItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog scaleDialog = new InputDialog(imageLabWindow, menuName);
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
        String detail = String.format("X: %.2f, Y: %.2f", proportionX, proportionY);
        applyOperation(imageLabFunctions.scale(baseImage, proportionX, proportionY), menuName, detail);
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

        InputDialog grayscaleDialog = new InputDialog(imageLabWindow, menuName);
        String[] options = { "Média", "Ponderado (Sistema)", "Personalizado" };
        JComboBox<String> method = grayscaleDialog.addCombo("Método", options);
        SliderField rSlider = grayscaleDialog.addSliderField("Peso R", 0, 10000, 10000, SCALE_00001);
        SliderField gSlider = grayscaleDialog.addSliderField("Peso G", 0, 10000, 10000, SCALE_00001);
        SliderField bSlider = grayscaleDialog.addSliderField("Peso B", 0, 10000, 10000, SCALE_00001);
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
                    rSlider.setValue(1.0000);
                    gSlider.setValue(1.0000);
                    bSlider.setValue(1.0000);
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
        String detail = String.format("p.R: %.4f, p.G: %.4f, p.B: %.4f", weightR, weightG, weightB);
        applyOperation(imageLabFunctions.grayscale(baseImage, weightR, weightG, weightB), menuName, detail);
    }

    /**
     * Ao selecionar o menu "Brilho"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedBrightnessItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog brightnessDialog = new InputDialog(imageLabWindow, menuName);
        SliderField brightnessSlider = brightnessDialog.addSliderField("Brilho", -Constant.MAX_PIXEL_VALUE,
                Constant.MAX_PIXEL_VALUE, Constant.MIN_PIXEL_VALUE, SCALE_1);
        ChangeListener preview = e -> {
            int brightness = brightnessSlider.getInt();
            BufferedImage previewImg = imageLabFunctions.brightness(baseImage, brightness);
            imageLabWindow.setTransformedImage(previewImg);
        };
        brightnessSlider.addChangeListener(preview);

        if (cancelled(brightnessDialog.show(), baseImage))
            return;

        int brightness = brightnessSlider.getInt();
        String detail = String.format("Valor: %d", brightness);
        applyOperation(imageLabFunctions.brightness(baseImage, brightness), menuName, detail);
    }

    /**
     * Ao selecionar o menu "Contraste"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedContrastItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog contrastDialog = new InputDialog(imageLabWindow, menuName);
        SliderField contrastSlider = contrastDialog.addSliderField("Contraste", 0, 1000, 100, SCALE_001);
        ChangeListener preview = e -> {
            double contrast = contrastSlider.getDouble();
            BufferedImage previewImg = imageLabFunctions.contrast(baseImage, contrast);
            imageLabWindow.setTransformedImage(previewImg);
        };
        contrastSlider.addChangeListener(preview);

        if (cancelled(contrastDialog.show(), baseImage))
            return;

        double contrast = contrastSlider.getDouble();
        String detail = String.format("Valor: %.2f", contrast);
        applyOperation(imageLabFunctions.contrast(baseImage, contrast), menuName, detail);
    }

    /**
     * Ao selecionar o menu "Passa Baixa"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedPassLowItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog passLowDialog = new InputDialog(imageLabWindow, menuName);
        String[] options = { "Média", "Moda", "Mediana", "Gaussiano" };
        JComboBox<String> filter = passLowDialog.addCombo("Filtro", options);
        ActionListener preview = e -> {
            LowPassFilterType type = LowPassFilterType.values()[filter.getSelectedIndex()];
            BufferedImage previewImg = imageLabFunctions.lowPass(baseImage, type);
            imageLabWindow.setTransformedImage(previewImg);
        };
        filter.addActionListener(preview);
        filter.setSelectedIndex(0);

        preview.actionPerformed(null);

        if (cancelled(passLowDialog.show(), baseImage))
            return;

        LowPassFilterType type = LowPassFilterType.values()[filter.getSelectedIndex()];
        String detail = "Filtro: " + options[filter.getSelectedIndex()];
        applyOperation(imageLabFunctions.lowPass(baseImage, type), menuName, detail);
    }

    /**
     * Ao selecionar o menu "Passa Alta"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedPassHighItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog passHighDialog = new InputDialog(imageLabWindow, menuName);
        String[] options = { "Roberts", "Sobel", "Kirsch", "Robinson", "Marr & Hildreth", "Canny" };
        JComboBox<String> filter = passHighDialog.addCombo("Filtro", options);
        SliderField thresholdSlider = passHighDialog.addSliderField("Limiar", Constant.MIN_PIXEL_VALUE,
                Constant.MAX_PIXEL_VALUE, Constant.MID_PIXEL_VALUE, SCALE_1);
        ActionListener previewOptions = e -> {
            HighPassFilterType type = HighPassFilterType.values()[filter.getSelectedIndex()];
            int threshold = thresholdSlider.getInt();
            BufferedImage previewImg = imageLabFunctions.highPass(baseImage, type, threshold);
            imageLabWindow.setTransformedImage(previewImg);
        };
        ChangeListener previewThreshold = e -> {
            HighPassFilterType type = HighPassFilterType.values()[filter.getSelectedIndex()];
            int threshold = thresholdSlider.getInt();
            BufferedImage previewImg = imageLabFunctions.highPass(baseImage, type, threshold);
            imageLabWindow.setTransformedImage(previewImg);
        };
        filter.addActionListener(previewOptions);
        filter.setSelectedIndex(0);
        thresholdSlider.addChangeListener(previewThreshold);

        previewThreshold.stateChanged(null);
        previewOptions.actionPerformed(null);

        if (cancelled(passHighDialog.show(), baseImage))
            return;

        HighPassFilterType type = HighPassFilterType.values()[filter.getSelectedIndex()];
        int threshold = thresholdSlider.getInt();
        String detail = "Filtro: " + options[filter.getSelectedIndex()];
        applyOperation(imageLabFunctions.highPass(baseImage, type, threshold), menuName, detail);
    }

    /**
     * Ao selecionar o menu "Threshold"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedThresholdItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog thresholdDialog = new InputDialog(imageLabWindow, menuName);
        SliderField thresholdSlider = thresholdDialog.addSliderField("Limiar", Constant.MIN_PIXEL_VALUE,
                Constant.MAX_PIXEL_VALUE, Constant.MID_PIXEL_VALUE, SCALE_1);
        ChangeListener preview = e -> {
            int threshold = thresholdSlider.getInt();
            BufferedImage previewImg = imageLabFunctions.threshold(baseImage, threshold);
            imageLabWindow.setTransformedImage(previewImg);
        };
        thresholdSlider.addChangeListener(preview);

        if (cancelled(thresholdDialog.show(), baseImage))
            return;

        int threshold = thresholdSlider.getInt();
        String detail = String.format("Valor: %d", threshold);
        applyOperation(imageLabFunctions.threshold(baseImage, threshold), menuName, detail);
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
        BufferedImage baseImage = transformedImage;

        InputDialog dilationDialog = new InputDialog(imageLabWindow, menuName);
        String[] options = { "Dilatação" };
        JComboBox<String> dilation = dilationDialog.addCombo("Morfologia", options);
        ActionListener preview = e -> {
            BufferedImage previewImg = imageLabFunctions.dilation(baseImage);
            imageLabWindow.setTransformedImage(previewImg);
        };
        dilation.addActionListener(preview);
        dilation.setSelectedIndex(0);
        dilation.setEnabled(false);

        preview.actionPerformed(null);

        if (cancelled(dilationDialog.show(), baseImage))
            return;

        applyOperation(imageLabFunctions.dilation(baseImage), menuName, null);
    }

    /**
     * Ao selecionar o menu "Erosão"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedErosionItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog erosionDialog = new InputDialog(imageLabWindow, menuName);
        String[] options = { "Erosão" };
        JComboBox<String> erosion = erosionDialog.addCombo("Morfologia", options);
        ActionListener preview = e -> {
            BufferedImage previewImg = imageLabFunctions.erosion(baseImage);
            imageLabWindow.setTransformedImage(previewImg);
        };
        erosion.addActionListener(preview);
        erosion.setSelectedIndex(0);
        erosion.setEnabled(false);

        preview.actionPerformed(null);

        if (cancelled(erosionDialog.show(), baseImage))
            return;

        applyOperation(imageLabFunctions.erosion(baseImage), menuName, null);
    }

    /**
     * Ao selecionar o menu "Abertura"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedOpeningItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog openingDialog = new InputDialog(imageLabWindow, menuName);
        String[] options = { "Abertura" };
        JComboBox<String> opening = openingDialog.addCombo("Morfologia", options);
        ActionListener preview = e -> {
            BufferedImage previewImg = imageLabFunctions.opening(baseImage);
            imageLabWindow.setTransformedImage(previewImg);
        };
        opening.addActionListener(preview);
        opening.setSelectedIndex(0);
        opening.setEnabled(false);

        preview.actionPerformed(null);

        if (cancelled(openingDialog.show(), baseImage))
            return;

        applyOperation(imageLabFunctions.opening(baseImage), menuName, null);
    }

    /**
     * Ao selecionar o menu "Fechamento"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedClosingItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog closingDialog = new InputDialog(imageLabWindow, menuName);
        String[] options = { "Fechamento" };
        JComboBox<String> closing = closingDialog.addCombo("Morfologia", options);
        ActionListener preview = e -> {
            BufferedImage previewImg = imageLabFunctions.closing(baseImage);
            imageLabWindow.setTransformedImage(previewImg);
        };
        closing.addActionListener(preview);
        closing.setSelectedIndex(0);
        closing.setEnabled(false);

        preview.actionPerformed(null);

        if (cancelled(closingDialog.show(), baseImage))
            return;

        applyOperation(imageLabFunctions.closing(baseImage), menuName, null);
    }

    /**
     * Ao selecionar o menu "Afinamento"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedThinningItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog thinningDialog = new InputDialog(imageLabWindow, menuName);
        String[] options = { "Holt", "Stentiford", "Zhang-Suen" };
        JComboBox<String> thinning = thinningDialog.addCombo("Afinamento", options);
        ActionListener previewOptions = e -> {
            ThinningType type = ThinningType.values()[thinning.getSelectedIndex()];
            BufferedImage previewImg = imageLabFunctions.thinning(baseImage, type);
            imageLabWindow.setTransformedImage(previewImg);
        };
        thinning.addActionListener(previewOptions);
        thinning.setSelectedIndex(0);

        previewOptions.actionPerformed(null);

        if (cancelled(thinningDialog.show(), baseImage))
            return;

        ThinningType type = ThinningType.values()[thinning.getSelectedIndex()];
        String detail = "Afinamento: " + options[thinning.getSelectedIndex()];
        applyOperation(imageLabFunctions.thinning(baseImage, type), menuName, detail);
    }

    /***********************************************************************************************
     * Comportamentos para os itens do menu 5 - Extração de Características
     ***********************************************************************************************/
    /**
     * Ao selecionar o menu "Desafio 1"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedChallenge1Item(String menuName) {
        imageLabFunctions.challenge1(transformedImage);
    }

    /**
     * Ao selecionar o menu "Desafio 2"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedChallenge2Item(String menuName) {
        imageLabFunctions.challenge2(transformedImage);
    }

    /**
     * Ao selecionar o menu "Desafio 3"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedChallenge3Item(String menuName) {
        imageLabFunctions.challenge3(transformedImage);
    }

    /**
     * Ao selecionar o menu "Desafio 4"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedChallenge4Item(String menuName) {
        imageLabFunctions.challenge4(transformedImage);
    }

    /**
     * Ao selecionar o menu "Desafio 5"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedChallenge5Item(String menuName) {
        imageLabFunctions.challenge5(transformedImage);
    }

    /***********************************************************************************************
     * Sub-rotinas
     ***********************************************************************************************/
    /**
     * Limpa a área de trabalho, removendo as imagens e o histórico
     * 
     * @param resetMenuState True para habilitar os itens de menu, false para
     *                       desabilitar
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

        // Habilita ou desabilita os itens de menu que dependem de uma imagem
        imageLabWindow.updateMenuState(resetMenuState);
    }

    /**
     * Aplica uma operação na imagem atual e registra no histórico
     *
     * @param image     Nova imagem gerada
     * @param operation Nome da operação aplicada
     * @param detail    Detalhes da operação
     */
    private void applyOperation(BufferedImage image, String operation, String detail) {
        if (image == null)
            return;

        // Atualiza o painel da imagem transformada com a nova imagem carregada
        transformedImage = image;
        imageLabWindow.setTransformedImage(transformedImage);

        // Adiciona uma nova imagem ao histórico de processamento
        addToHistory(image, operation, detail);
    }

    /**
     * Adiciona uma nova imagem ao histórico
     * 
     * Obs.: Caso se tenha voltado a um ponto anterior do histórico, os itens
     * posteriores são removidos antes da inserção
     *
     * @param image     Imagem gerada após a operação
     * @param operation Nome da operação aplicada
     * @param detail    Detalhes da operação
     */
    private void addToHistory(BufferedImage image, String operation, String detail) {
        if (image == null)
            return;

        // Remove tudo que está após o índice atual
        history.subList(historyIndex + 1, history.size()).clear();

        // Adiciona uma nova imagem ao histórico
        history.add(new HistoryItem(image, operation, detail));

        // Atualiza o índice
        historyIndex = history.size() - 1;

        // Reconstrói visualmente o histórico de imagens
        imageLabWindow.rebuildHistoryPanel(history);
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
    private boolean cancelled(Boolean confirmed, BufferedImage baseImage) {
        if (!confirmed) {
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