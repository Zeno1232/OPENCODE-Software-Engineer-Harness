# eclipse-temurin é uma alternativa ao openjdk (deprecated)
# 21 é a versão do java
# jammy ao invés de alpine pois é mais compatível e testado para java
FROM eclipse-temurin:21-jdk-jammy

# define uma variável de ambiente, garantindo que o gestor de pacotes (apt-get) corre
# de forma automática (nunca para à espera de interação humana)
ENV DEBIAN_FRONTEND=noninteractive

# update vai internet e atualiza pacotes disponíveis
# install instala os programas indicados e -y é flag que diz yes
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

# garante que o home e o PATH do harnessuser estão definidos mesmo em shells
# não interativos (docker run <image> opencode ...)
USER harnessuser
ENV HOME=/home/harnessuser
ENV PATH="/home/harnessuser/.opencode/bin:/opt/opencode:${PATH}"
WORKDIR /home/harnessuser

# descarrega as dependências Maven DURANTE o build para o cache do harnessuser
# flag -B significa batch mode = modo não iterativo
COPY --chown=harnessuser:harnessuser pom.xml ./pom.xml
RUN mvn -B dependency:go-offline

# instala opencode no home do harnessuser e confirma que o binário foi criado
RUN curl -fsSL https://opencode.ai/install | bash \
    && /home/harnessuser/.opencode/bin/opencode --version

# expõe o binário no /usr/local/bin para funcionar em qualquer PATH não interativo
USER root
RUN mkdir -p /project \
    && chown -R harnessuser:harnessuser /project \
    && ln -sf /home/harnessuser/.opencode/bin/opencode /usr/local/bin/opencode \
    && test -x /usr/local/bin/opencode

# volta ao utilizador não-root
USER harnessuser

# configura o git para o harnessuser
RUN git config --global user.name "OpenCode Agent" \
    && git config --global user.email "opencode@harness.local"

# permite que qualquer UID mapeado use o home e o cache Maven do harnessuser
USER root
RUN chmod -R a+rwX /home/harnessuser
USER harnessuser

WORKDIR /project

# quando o container inicia corre este comando
# tail -f fica a vigiar um ficheiro à espera que seja atualizado
# /dev/null é um ficheiro especial que elimina tudo o que é enviado para ele
# e não devolve nada (é tipo um buraco negro infinito). logo este comando serve para o
# docker ficar em modo de espera contínua à espera de ordens (não consome recursos
# no processador)
CMD ["tail", "-f", "/dev/null"]
