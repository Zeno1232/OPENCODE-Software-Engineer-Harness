# eclipse-temurin é uma alternativa ao openjdk (deprecated)
# 21 é a versão do java
# jammy ao invés de alpine pois é mais compatível e testado para java
FROM eclipse-temurin:21-jdk-jammy

# define uma variável de ambiente, garantindo que o gestor de pacotes (apt-get) corre
# de forma automática (nunca para à espera de interação humana)
ENV DEBIAN_FRONTEND=noninteractive

# update vai internet e atualiza pacotes disponíveis
# install instala os programas indicados e -y é flag que diz yes (logo dá respota 
# essa resposta de forma automática ao prompt)
# \ é mudança de linha
# limpa a cache dos pacotes apt-get
RUN apt-get update && apt-get install -y \
    git \
    maven \
    curl \
    && curl -fsSL https://deb.nodesource.com/setup_20.x | bash - \
    && apt-get install -y nodejs \
    && rm -rf /var/lib/apt/lists/*

# ao adicionar um user não estamos a trabalhar com as permissões
# de um root (que são todas), o que torna muito mais seguro
# --disabled-password torna automático (não fica à espera de pass)
# --gecos ignora recolha de dados adicionais
# --uid 10001 atribui um id fixo (10001) o que evita conflitos de permissões
RUN adduser --disabled-password --gecos "" --uid 10001 harnessuser

# cria as pastas enquanto tem permissões root
# dá permissão total ao harnessuser relativamente à pasta project
# -R signfica recursivo logo o comando aplica-se a tudo o que está dentro da pasta
RUN mkdir -p /project /opt/opencode \
    && chown -R harnessuser:harnessuser /project /opt/opencode

# muda para este user
USER harnessuser
WORKDIR /home/harnessuser

#i nstala opencode dentro do harnessuser
RUN curl -fsSL https://opencode.ai/install | OPENCODE_INSTALL_DIR=/opt/opencode bash

# adiciona essa pasta exata ao PATH para ter sempre acesso onde quer que ele seja instalado
ENV PATH="/opt/opencode:/home/harnessuser/.opencode/bin:$PATH"

# configura o git para o harnessuser
RUN git config --global user.name "OpenCode Agent" \
    && git config --global user.email "opencode@harness.local"

# muda para a pasta que já existe e pertence ao harnessuser
WORKDIR /project

# quando o container inicia corre este comando
# tail -f fica a vigiar um ficheiro à espera que seja atualizado
# /dev/null é um ficheiro especial que elimina tudo o que é enviado para ele e mão
# devolve nada (é tipo um buraco negro infinito). logo este comando serve para o
# docker ficar em modo de espera contínua à espera de ordens (não consome recursos
# no processador)
CMD ["tail", "-f", "/dev/null"]