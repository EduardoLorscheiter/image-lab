/*
**===========================================================================
**  @file    SliderField.java
**  @author  Eduardo Lorscheiter
**  @class   Processamento Digital de Imagens
**  @date    Fevereiro/2026 a Junho/2026
**  @version 1.0
**  @brief   Trabalho 1 - Sistema de Processamento Digital de Imagens
**===========================================================================
*/

package com.feevale.ui.dialog;

import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.event.ChangeListener;

public class SliderField {
    // Slider
    private JSlider slider;
    // Campo de texto associado ao slider
    private JTextField field;
    // Fator de escala para converter o valor do slider para um valor real
    private double scale;

    /**
     * Construtor para criar um SliderField
     * 
     * @param slider Slider
     * @param field  Campo de texto associado ao slider
     * @param scale  Fator de escala
     */
    public SliderField(JSlider slider, JTextField field, double scale) {
        this.slider = slider;
        this.field = field;
        this.scale = scale;
    }

    /**
     * Adiciona um ChangeListener ao slider
     * 
     * @param listener ChangeListener a ser adicionado
     */
    public void addChangeListener(ChangeListener listener) {
        slider.addChangeListener(listener);
    }

    /**
     * Obtém o valor do slider convertido para um valor real usando o fator de
     * escala
     * 
     * @return O valor real correspondente ao valor do slider
     */
    public double getDouble() {
        return slider.getValue() * scale;
    }

    /**
     * Obtém o valor do slider como um inteiro (sem aplicar o fator de escala)
     * 
     * @return O valor inteiro do slider
     */
    public int getInt() {
        return slider.getValue();
    }

    /**
     * Define o valor do slider usando um valor real, convertendo-o para o valor do
     * slider usando o fator de escala
     * 
     * @param value Valor real a ser definido no slider
     */
    public void setValue(double value) {
        slider.setValue((int) Math.round(value / scale));
    }

    /**
     * Habilita ou desabilita o slider e o campo de texto associado
     * 
     * @param enabled True para habilitar o slider, false para desabilitar
     */
    public void setEnabled(boolean enabled) {
        slider.setEnabled(enabled);
        field.setEnabled(enabled);
    }
}