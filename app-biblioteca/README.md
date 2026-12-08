# Minha Estante · Android

Projeto didático em Kotlin e XML. A biblioteca é inicializada com oito livros, exibidos em uma `RecyclerView`. O usuário pode filtrar por categoria, buscar por título ou autor, consultar a sinopse, favoritar e cadastrar ou editar livros.

## Executar

Abra a pasta `app-biblioteca` no Android Studio. Use JDK 17 ou superior, Android SDK 35 e Build-Tools 35.0.0. Após sincronizar o Gradle, selecione um aparelho ou emulador com Android 6.0 (API 23) ou superior e clique em **Run**.

Para compilar pelo terminal, execute `./gradlew assembleDebug` no Linux/macOS ou `.\gradlew.bat assembleDebug` no Windows. O APK é gerado em `app/build/outputs/apk/debug/app-debug.apk`.

## Aula 1 · Layout, Activity e lista
 
A barra inferior tem três destinos com ícones. **Início** mostra quatro livros em destaque, **Catálogo** mostra a lista completa e **Favoritos** reúne os livros marcados.

1. Em `AndroidManifest.xml`, localize a declaração da `MainActivity` e o filtro `MAIN/LAUNCHER`. Veja também as declarações das atividades de detalhes e cadastro.
2. Em `res/layout/activity_main.xml`, identifique o `ConstraintLayout`, a busca, o filtro e a lista. Abra `item_livro.xml` para entender como a capa, o título, o autor, o ano e o coração são organizados em cada linha.
3. Em `MainActivity.kt`, acompanhe a chamada de `setContentView()` e o uso de `findViewById()` em `onCreate()`. O `GridLayoutManager` organiza os cartões em colunas e o `LivrosAdapter` associa cada `Livro` ao layout do item.
4. Abra `assets/livros.json`, altere um título e teste em uma instalação com dados limpos. Em seguida, busque por “julio verne” e observe que o filtro encontra “Júlio Verne”.

## Aula 2 · Modelo, navegação e persistência

1. Abra `Livro.kt`. Identifique título, autor, ano, categoria, sinopse, capa e favorito. A classe `Catalogo` lê os dados iniciais e usa `SharedPreferences` para guardar as mudanças em JSON.
2. Toque em um cartão e acompanhe como o ID é enviado por `Intent` à `DetalhesActivity`. Toque em **Ouvir dados** para narrar título, autor, ano, categoria e sinopse com o sintetizador do Android. Use **Parar áudio** para interromper a leitura. Marque o livro como favorito e confira a aba **Favoritos**.
3. Toque em **Novo livro**. Experimente salvar um formulário vazio e um ano futuro. Preencha título, autor, ano e categoria, escolha uma foto opcional e salve.
4. Abra o novo livro, use **Editar livro** para alterar um campo e reinicie o app. Confira se o cadastro, a edição e o favorito continuam salvos.
5. Como extensão, inclua ordenação por autor ou ano e discuta quando migrar o catálogo para Room.

As capas iniciais são ilustrativas. Para a capa de um cadastro, o Android usa o seletor de imagens do sistema. Os dados ficam no aparelho e são independentes dos dados da versão web.

A narração usa a voz em português configurada no dispositivo e é gerada a partir dos dados atuais de cada livro.
