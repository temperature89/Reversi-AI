# Reversi AI

プログラミング2(java)の講義で作成したJava と Processing で動作するリバーシアプリです。対局前に黒・白それぞれのプレイヤー（人間またはAI）を選択できます。
MyAI.javaは私が作成したAIです。

## 必要な環境

- Java 17 以降
- 初回起動時に依存ライブラリをダウンロードできるインターネット接続

Maven は不要です。リポジトリに含まれる Maven Wrapper が使用します。

## 起動

まずリポジトリをクローンして移動します。

```sh
git clone <repository-url>
cd Reversi-AI
```

macOS / Linux:

```sh
./mvnw compile exec:java
```

Windows:

```bat
mvnw.cmd compile exec:java
```

初回は Maven と Processing のライブラリが自動でダウンロードされます。次回以降はローカルに保存されたものが使われます。

## 操作

- `r`: 対局をリセット
- `s`: 画面を `Reversi.png` に保存

コンパイルのみ行う場合は `./mvnw compile`（Windows は `mvnw.cmd compile`）を実行してください。`javac *.java` では依存ライブラリが読み込まれないため、Maven Wrapper を使用してください。
