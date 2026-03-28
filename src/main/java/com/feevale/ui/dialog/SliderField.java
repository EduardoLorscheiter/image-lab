package com.feevale.ui.dialog;

import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.event.ChangeListener;

public class SliderField {
    private JSlider slider;
    private JTextField field;
    private double scale;

    public SliderField(JSlider slider, JTextField field, double scale) {
        this.slider = slider;
        this.field = field;
        this.scale = scale;
    }

    public void addChangeListener(ChangeListener listener) {
        slider.addChangeListener(listener);
    }

    public double getDouble() {
        return slider.getValue() * scale;
    }

    public int getInt() {
        return slider.getValue();
    }

    public void setValue(double value) {
        slider.setValue((int) Math.round(value / scale));
    }

    public void setEnabled(boolean enabled) {
        slider.setEnabled(enabled);
        field.setEnabled(enabled);
    }
}