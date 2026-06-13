/*
**===========================================================================
**  @file    ImageLabAbout.java
**  @author  Eduardo Lorscheiter
**  @class   Processamento Digital de Imagens
**  @date    Fevereiro/2026 a Junho/2026
**  @version 1.0
**  @brief   Trabalho 1 - Sistema de Processamento Digital de Imagens
**===========================================================================
*/

package com.feevale.app;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import javax.swing.JTextPane;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;

import com.feevale.util.Constant;

public class ImageLabAbout extends JDialog {
        public ImageLabAbout(JFrame parent) {
                super(parent, Constant.SYSTEM_NAME + " - Sobre", true);
                setIconImage(Constant.SYSTEM_ICON);
                setLocationRelativeTo(parent);
                setLayout(new BorderLayout(10, 10));
                getContentPane().setBackground(Constant.BACKGROUND_COLOR);

                // Painel principal
                JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
                mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                mainPanel.setBackground(Constant.BACKGROUND_COLOR);

                // Imagem do sistema
                JLabel imageLabel = new JLabel();
                if (Constant.SYSTEM_ICON != null) {
                        imageLabel.setIcon(new ImageIcon(
                                        Constant.SYSTEM_ICON.getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                }
                imageLabel.setHorizontalAlignment(JLabel.CENTER);
                imageLabel.setVerticalAlignment(JLabel.CENTER);
                imageLabel.setBackground(Constant.BACKGROUND_COLOR);
                imageLabel.setOpaque(true);

                mainPanel.add(imageLabel, BorderLayout.WEST);

                // Texto
                JTextPane textPane = new JTextPane();
                textPane.setEditable(false);
                textPane.setBackground(Constant.BACKGROUND_COLOR);
                textPane.setPreferredSize(new Dimension(550, 250));

                StyledDocument doc = textPane.getStyledDocument();

                Style normal = textPane.addStyle("normal", null);
                StyleConstants.setForeground(normal, Constant.FOREGROUND_COLOR);
                StyleConstants.setFontSize(normal, 13);

                Style bold = textPane.addStyle("bold", null);
                StyleConstants.setBold(bold, true);
                StyleConstants.setForeground(bold, Constant.FOREGROUND_COLOR);
                StyleConstants.setFontSize(bold, 13);

                try {
                        doc.insertString(doc.getLength(),
                                Constant.SYSTEM_NAME + " - Sistema de Processamento Digital de Imagens\n\n", bold);
                        doc.insertString(doc.getLength(),
                                "Este sistema foi desenvolvido com o objetivo de aplicar, na prática, " +
                                "conceitos de Processamento Digital de Imagens (PDI), permitindo a manipulação " +
                                "e análise de imagens através de uma interface gráfica interativa.\n\n", normal);
                        doc.insertString(doc.getLength(),
                                "O sistema oferece funcionalidades como transformações geométricas, " +
                                "aplicação de filtros, operações de morfologia matemática e extração de " +
                                "características (desafio).\n\n", normal);
                        doc.insertString(doc.getLength(),
                                "Além disso, conta com um histórico de processamento, permitindo " +
                                "acompanhar cada etapa aplicada à imagem.\n\n", normal);
                        doc.insertString(doc.getLength(), Constant.AUTHOR_NAME, bold);
                } catch (Exception e) {
                        e.printStackTrace();
                }

                mainPanel.add(textPane, BorderLayout.CENTER);

                // Rodapé do diálogo
                JLabel systemName = new JLabel(Constant.SYSTEM_NAME, JLabel.CENTER);
                systemName.setForeground(Constant.FOREGROUND_COLOR);
                systemName.setBackground(Constant.BACKGROUND_COLOR);
                systemName.setOpaque(true);
                systemName.setFont(new Font("SansSerif", Font.BOLD, 16));

                add(mainPanel, BorderLayout.CENTER);
                add(systemName, BorderLayout.SOUTH);

                pack();
                setResizable(false);
                setLocationRelativeTo(parent);
        }
}