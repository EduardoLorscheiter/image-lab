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

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JSlider;
import javax.swing.JTextField;

import com.feevale.model.HistoryItem;
import com.feevale.ui.dialog.InputDialog;

public class ImageLabController {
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
        int width = baseImage.getWidth();
        int height = baseImage.getHeight();

        InputDialog translateDialog = new InputDialog(menuName);
        JSlider sliderX = translateDialog.addSlider("Deslocamento X", -width, width, 0);
        JSlider sliderY = translateDialog.addSlider("Deslocamento Y", -height, height, 0);
        sliderX.addChangeListener(e -> {
            double x = sliderX.getValue();
            double y = sliderY.getValue();
            BufferedImage preview = imageLabFunctions.translate(baseImage, y, x);
            imageLabWindow.setTransformedImage(preview);
        });
        sliderY.addChangeListener(e -> {
            double x = sliderX.getValue();
            double y = sliderY.getValue();
            BufferedImage preview = imageLabFunctions.translate(baseImage, y, x);
            imageLabWindow.setTransformedImage(preview);
        });
        String[] values = translateDialog.show();

        if (values == null) {
            imageLabWindow.setTransformedImage(baseImage);
            return;
        }

        double x = sliderX.getValue();
        double y = sliderY.getValue();

        applyOperation(imageLabFunctions.translate(baseImage, y, x), menuName);
    }

    /**
     * Ao selecionar o menu "Rotacionar"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedRotateItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog rotateDialog = new InputDialog(menuName);
        JSlider slider = rotateDialog.addSlider("Ângulo", 0, 360, 0);
        slider.addChangeListener(e -> {
            double angle = slider.getValue();
            BufferedImage preview = imageLabFunctions.rotate(baseImage, angle);
            imageLabWindow.setTransformedImage(preview);
        });
        String[] values = rotateDialog.show();

        if (values == null) {
            imageLabWindow.setTransformedImage(baseImage);
            return;
        }

        double angleFinal = slider.getValue();

        applyOperation(imageLabFunctions.rotate(baseImage, angleFinal), menuName);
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
        InputDialog scaleDialog = new InputDialog(menuName);
        scaleDialog.addField("Fator de largura", "0");
        scaleDialog.addField("Fator de altura", "0");
        String[] values = scaleDialog.show();

        if (values == null)
            return;

        double widthScale = values[0].isEmpty() ? 0 : Double.parseDouble(values[0]);
        double heightScale = values[1].isEmpty() ? 0 : Double.parseDouble(values[1]);

        applyOperation(imageLabFunctions.scale(transformedImage, widthScale, heightScale), menuName);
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
        InputDialog grayscaleDialog = new InputDialog(menuName);
        String[] options = { "1-Média", "2-Ponderado (Sistema)", "3-Personalizado" };
        JComboBox<String> method = grayscaleDialog.addCombo("Método", options);

        JTextField r = grayscaleDialog.addField("Peso R", "0.0");
        JTextField g = grayscaleDialog.addField("Peso G", "0.0");
        JTextField b = grayscaleDialog.addField("Peso B", "0.0");
        r.setEnabled(false);
        g.setEnabled(false);
        b.setEnabled(false);

        method.addActionListener(ev -> {
            switch (method.getSelectedIndex()) {
                case 0:
                    r.setEnabled(false);
                    g.setEnabled(false);
                    b.setEnabled(false);
                    r.setText("0.0");
                    g.setText("0.0");
                    b.setText("0.0");
                    break;
                case 1:
                    r.setEnabled(false);
                    g.setEnabled(false);
                    b.setEnabled(false);
                    r.setText("0.2125");
                    g.setText("0.7154");
                    b.setText("0.7154");
                    break;
                default:
                    r.setEnabled(true);
                    g.setEnabled(true);
                    b.setEnabled(true);
                    break;
            }
        });
        String[] values = grayscaleDialog.show();

        if (values == null)
            return;

        double weightR = values[0].isEmpty() ? 0 : Double.parseDouble(values[0]);
        double weightG = values[1].isEmpty() ? 0 : Double.parseDouble(values[1]);
        double weightB = values[2].isEmpty() ? 0 : Double.parseDouble(values[2]);

        applyOperation(imageLabFunctions.grayscale(transformedImage, weightR, weightG, weightB), menuName);
    }

    /**
     * Ao selecionar o menu "Brilho"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedBrightnessItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog dialog = new InputDialog(menuName);
        JSlider slider = dialog.addSlider("Brilho", -255, 255, 0);
        slider.addChangeListener(e -> {
            int brightness = slider.getValue();
            BufferedImage preview = imageLabFunctions.brightness(baseImage, brightness);
            imageLabWindow.setTransformedImage(preview);
        });
        String[] result = dialog.show();

        if (result == null) {
            imageLabWindow.setTransformedImage(baseImage);
            return;
        }

        int finalBrightness = slider.getValue();

        applyOperation(imageLabFunctions.brightness(baseImage, finalBrightness), menuName);
    }

    /**
     * Ao selecionar o menu "Contraste"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedContrastItem(String menuName) {
        BufferedImage baseImage = transformedImage;

        InputDialog dialog = new InputDialog(menuName);
        JSlider slider = dialog.addSlider("Contraste", 0, 300, 100);
        slider.addChangeListener(e -> {
            double contrast = slider.getValue() / 100.0;
            BufferedImage preview = imageLabFunctions.contrast(baseImage, contrast);
            imageLabWindow.setTransformedImage(preview);
        });
        String[] result = dialog.show();

        if (result == null) {
            imageLabWindow.setTransformedImage(baseImage);
            return;
        }

        double finalContrast = slider.getValue() / 100.0;

        applyOperation(imageLabFunctions.contrast(baseImage, finalContrast), menuName);
    }

    /**
     * Ao selecionar o menu "Passa Baixa"
     * 
     * @param menuName Nome do menu chamador
     */
    public void selectedPassLowItem(String menuName) {
        applyOperation(imageLabFunctions.lowPass(transformedImage), menuName);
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
        applyOperation(imageLabFunctions.threshold(transformedImage), menuName);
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

        // Habilita/Desabilita os itens de menu que dependem da existência de uma imagem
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
}