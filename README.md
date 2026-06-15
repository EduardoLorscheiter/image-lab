# ImageLab® - Sistema de Processamento Digital de Imagens

Este sistema foi desenvolvido com o objetivo de aplicar, na prática, conceitos de **Processamento Digital de Imagens (PDI)**, permitindo a manipulação e análise de imagens através de uma interface gráfica interativa.

O sistema oferece funcionalidades como transformações geométricas, aplicação de filtros, operações de morfologia matemática e extração de características (desafio).

Além disso, conta com um histórico de processamento, permitindo acompanhar cada etapa aplicada à imagem.

**Autor:** Eduardo Lorscheiter

---

## Estrutura do projeto:
```
📂 image-lab/
 │
 ├── 📂images/
 │
 ├── 📂src/main/java/com/feevale/
 │    ├── 📂app/
 |    |    ├── 📄ImageLabAbout.java
 |    |    ├── 📄ImageLabApp.java
 |    |    ├── 📄ImageLabChallenge.java
 |    |    ├── 📄ImageLabController.java
 |    |    ├── 📄ImageLabFunctions.java
 │    │    └── 📄ImageLabWindow.java
 │    ├── 📂model/
 │    │    └── 📄HistoryItem.java
 │    ├── 📂ui/
 │    |    ├── 📂border/
 │    │    |    └── 📄RoundedBorder.java
 │    |    ├── 📂dialog/
 │    │    |    ├── 📄InputDialog.java
 │    │    |    └── 📄SliderField.java
 │    |    └── 📂panel/
 │    │         ├── 📄GradientPanel.java
 │    │         ├── 📄ImagePanel.java
 │    │         └── 📄RoundedPanel.java
 │    └── 📂util/
 |         ├── 📄Constant.java
 |         ├── 📄DebugBuilder.java
 |         ├── 📄DialogUtils.java
 |         ├── 📄Message.java
 │         └── 📄NumericFilter.java
 │
 ├── 📄pom.xml
 └── 📄README.md
```
