# PixelLab CG

PixelLab CG é um aplicativo Android educacional criado em Kotlin e Jetpack Compose para demonstrar conceitos de Processamento Digital de Imagens e Computação Gráfica.

Projeto desenvolvido por **A. Ronaldo Filho** e **Alberto Gilson**, alunos da **Universidade Federal Rural da Amazônia (UFRA)**, no curso de **Sistemas de Informação** pelo programa **FormaPará**.

## Visão geral

O app funciona como um laboratório visual offline. Ele reúne filtros espaciais, histograma acumulado, transformações geométricas e rasterização de linhas com o algoritmo de Bresenham em telas interativas e prontas para apresentação acadêmica.

O projeto foi construído em prol de um trabalho avaliativo da disciplina de **Computação Gráfica**, ministrada pelo professor **Koiti Yasojima**.

## Objetivo acadêmico

O objetivo é transformar conceitos de Computação Gráfica e Processamento Digital de Imagens em experimentos visuais. O usuário pode selecionar imagens, aplicar filtros, observar histogramas, manipular formas no plano cartesiano e acompanhar decisões de rasterização passo a passo.

Como trabalho acadêmico, o aplicativo busca apresentar de forma prática e didática conteúdos estudados na disciplina, facilitando a visualização dos algoritmos e seus efeitos.

## Contexto acadêmico

- **Instituição:** Universidade Federal Rural da Amazônia (UFRA)
- **Curso:** Sistemas de Informação
- **Programa:** FormaPará
- **Disciplina:** Computação Gráfica
- **Professor:** Koiti Yasojima
- **Contato do professor:** koiti.yasojima@ufra.edu.br
- **Autores:** A. Ronaldo Filho e Alberto Gilson

## Funcionalidades

- Seleção de imagem da galeria com Activity Result API.
- Amostra interna sintética com gradientes, texturas, bordas e padrões finos para demonstração imediata.
- Conversão nativa de Bitmap para escala de cinza.
- Filtro passa-alto com matriz 3x3 e controle de intensidade.
- Filtro passa-baixo por média 3x3.
- Comparação visual entre imagem original e processada.
- Comparador antes/depois com slider horizontal interativo.
- Histograma acumulado desenhado com Canvas e animação.
- Exportação da imagem processada para a galeria.
- Transformações geométricas em tempo real: rotação, escala, translação e matriz homogênea 3x3.
- Tela teórica visual do algoritmo de Bresenham.
- Simulador Bresenham com animação, pausa, próximo passo e presets.
- Tema claro, tema escuro e opção de seguir o sistema.

## Tecnologias utilizadas

- Kotlin
- Jetpack Compose
- Material 3
- Navigation Compose
- Canvas API do Jetpack Compose
- Bitmap processing nativo do Android
- Activity Result API
- Android Studio

## Estrutura do projeto

```text
app/src/main/java/com/pixellabcg/
├── MainActivity.kt
├── navigation/
│   ├── AppNavigation.kt
│   └── Routes.kt
├── screens/
│   ├── HomeScreen.kt
│   ├── HighPassFilterScreen.kt
│   ├── FilterComparisonScreen.kt
│   ├── TransformationsScreen.kt
│   ├── BresenhamTheoryScreen.kt
│   ├── BresenhamSimulatorScreen.kt
│   ├── TheoryScreen.kt
│   └── AboutScreen.kt
├── components/
│   ├── GlassCard.kt
│   ├── AppTopBar.kt
│   ├── AppButton.kt
│   ├── SectionTitle.kt
│   ├── HistogramChart.kt
│   ├── BeforeAfterImageView.kt
│   ├── PixelGrid.kt
│   ├── TheoryCard.kt
│   └── ThemeToggle.kt
├── processing/
│   ├── ImageFilters.kt
│   ├── HistogramUtils.kt
│   ├── BitmapUtils.kt
│   ├── BresenhamAlgorithm.kt
│   └── GeometryUtils.kt
├── model/
│   ├── BresenhamStep.kt
│   ├── FilterResult.kt
│   └── TransformState.kt
├── ui/theme/
│   ├── Color.kt
│   ├── Theme.kt
│   └── Type.kt
└── utils/
    ├── ImageExporter.kt
    └── PermissionsUtils.kt
```

## Como executar

1. Abra o Android Studio.
2. Selecione **Open** e escolha a pasta do projeto.
3. Aguarde a sincronização do Gradle.
4. Conecte um dispositivo Android ou inicie um emulador.
5. Clique em **Run**.

## Como gerar o APK

No Android Studio:

1. Abra o projeto.
2. Vá em **Build**.
3. Selecione **Build Bundle(s) / APK(s)**.
4. Clique em **Build APK(s)**.
5. Aguarde a geração e abra o local indicado pelo Android Studio.

## Download da APK

A APK estará disponível na aba Releases deste repositório após a geração da primeira versão estável.

## GitHub Releases

Para publicar uma versão:

1. Crie uma tag de versão, por exemplo `v1.0.0`.
2. Acesse a aba **Releases** no GitHub.
3. Clique em **Create a new release**.
4. Envie o APK gerado.
5. Escreva as notas da versão.

## Screenshots

Crie a pasta `screenshots/` no repositório e coloque os prints usando os nomes abaixo:

![Home](screenshots/home.png)
![Filtro Passa-Alto](screenshots/high-pass-filter.png)
![Histograma](screenshots/histogram.png)
![Transformações](screenshots/transformations.png)
![Bresenham](screenshots/bresenham.png)

## Explicação dos módulos

### Filtro Passa-Alto

Permite usar uma amostra interna avançada ou selecionar uma imagem da galeria, converter para escala de cinza e aplicar uma máscara passa-alto:

```text
[-1, -1, -1]
[-1,  8, -1]
[-1, -1, -1]
```

O slider controla a intensidade do realce. A tela também possui um comparador antes/depois com controle horizontal e o resultado pode ser exportado para a galeria.

### Passa-Alto vs Passa-Baixo

Compara o realce de detalhes do passa-alto com a suavização do passa-baixo. O app inclui uma imagem de exemplo gerada internamente com gradientes, regiões de alto contraste, padrões repetidos e textura fina, além de permitir escolher uma imagem da galeria.

### Histograma acumulado

Mostra a soma progressiva das frequências de intensidade de 0 a 255. O gráfico é desenhado com Canvas e animado sempre que um novo processamento é feito.

### Transformações Geométricas

Demonstra translação, escala e rotação sobre quadrado, triângulo ou círculo. O Canvas mostra grade, eixos, forma original em traço fantasma e forma transformada em destaque. A tela também exibe a matriz homogênea 3x3 equivalente aos controles atuais.

### Bresenham

Explica e simula o algoritmo de Bresenham para linhas em qualquer direção. A simulação exibe pixel atual, erro, `dx`, `dy` e decisão tomada.

## Possíveis melhorias futuras

- Exportação de gráficos de histograma
- Mais filtros de imagem
- Filtro Sobel
- Filtro Laplaciano
- Detecção de bordas Canny
- Transformações com matriz 3x3 homogênea
- Simulador de circunferência com Bresenham
- Suporte a salvar imagens no histórico
- Compartilhamento da imagem processada

## Autores

- **A. Ronaldo Filho**  
  GitHub: [antonio-ronaldo-dev](https://github.com/antonio-ronaldo-dev)

- **Alberto Gilson**  
  GitHub: [AlbertoDev-br](https://github.com/AlbertoDev-br)

## Licença

Projeto desenvolvido para fins acadêmicos como trabalho avaliativo da disciplina de Computação Gráfica. Caso seja publicado para uso aberto, recomenda-se adicionar uma licença formal ao repositório.
