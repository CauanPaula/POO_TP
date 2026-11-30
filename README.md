POO_TP — Bullets Bugs

Trabalho Prático da disciplina de Programação Orientada a Objetos (POO), desenvolvido em Java.

Os pacotes de distribuição foram gerados com o jpackage, já contendo o Java Runtime (JRE) embutido. Portanto, não é necessário ter o Java instalado para executar o jogo.

Como Executar no Windows

Baixe o arquivo POO_TP_windows.zip.

Clique com o botão direito sobre o arquivo e selecione Extrair Tudo... (não execute o .exe diretamente de dentro do .zip, pois ele precisa acessar as pastas de recursos e do runtime ao lado dele).

Abra a pasta extraída POO_TP.

Dê um clique duplo no arquivo POO_TP.exe.

Nota: Caso o Windows Defender SmartScreen exiba um aviso de aplicativo desconhecido, clique em Mais informações e, em seguida, em Executar assim mesmo.




Como Executar no Linux

Baixe o arquivo POO_TP_linux.tar.gz.

Abra o terminal na pasta onde o arquivo foi salvo e extraia o conteúdo:

tar -xzf POO_TP_linux.tar.gz


Entre na pasta extraída e execute o binário do jogo:

cd POO_TP
./bin/POO_TP


Dica: Caso o sistema informe falta de permissão de execução, rode chmod +x bin/POO_TP dentro da pasta POO_TP e tente novamente.





Compilando a partir do Código-Fonte (Opcional)

Caso deseje compilar e executar o projeto manualmente a partir dos arquivos .java (requer JDK instalado):

Linux

mkdir -p out
javac -d out $(find entidades gui interfaces motor tipos -name "*.java")
java -cp out gui.Cenario


Windows (PowerShell)

mkdir out -Force
javac -d out (Get-ChildItem -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp out gui.Cenario


Estrutura do Projeto

POO_TP/
├── entidades/    # Classes das entidades do jogo (ex: Tiro)
├── gui/          # Interface gráfica, menu e cenário principal (gui.Cenario)
├── imagens/      # Sprites e recursos visuais
├── interfaces/   # Interfaces Java do projeto
├── motor/        # Lógica do jogo, colisões, som, tiros e pontuação
├── sons/         # Efeitos sonoros e áudio
└── tipos/        # Enums e tipos (TipoDeBuff, TipoDeNave)
