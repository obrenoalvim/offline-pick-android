<div align="center">

<img src=".github/logo.svg" alt="Logo do Offline Pick" width="120" height="120">

# Offline Pick

**Escolha quais apps do Android ficam sem internet. Os outros continuam funcionando.**<br>
Uma VPN local, sem servidor, sem root e sem permissão de internet.

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![GitHub stars](https://img.shields.io/github/stars/obrenoalvim/offline-pick-android?style=flat&logo=github&color=3b82f6)](https://github.com/obrenoalvim/offline-pick-android/stargazers)
[![Android 12+](https://img.shields.io/badge/Android-12%2B-3DDC84?logo=android&logoColor=white)](#instalar)
[![Kotlin](https://img.shields.io/badge/Kotlin-Compose-7F52FF?logo=kotlin&logoColor=white)](app/src/main/java/com/offlinepick)

[English](README.md) · **Português**

[O que faz](#o-que-faz) · [Instalar](#instalar) · [Depois de reiniciar](#depois-de-reiniciar) · [Como funciona](#como-funciona) · [Limites](#limites) · [Perguntas frequentes](#perguntas-frequentes)

<img src=".github/social-preview.png" alt="offline-pick-android: You pick the apps. They go offline." width="860">

</div>

---

Abra o app, marque um jogo ou qualquer outro app, e ele perde o acesso ao Wi-Fi e aos dados móveis.

## O que faz

| Você | O app |
|---|---|
| Marca um app | Corta a internet dele na hora |
| Desmarca um app | Devolve a internet dele |
| Desliga a chave do topo | Para de bloquear e guarda os apps marcados |
| Digita em **Buscar app** | Filtra a lista pelo nome |

A lista mostra os apps que têm ícone no celular e usam a internet. Os marcados aparecem primeiro na próxima vez que você abrir.

## Instalar

### 1. Instale o APK

1. No celular, baixe o arquivo `.apk` da [última versão](https://github.com/obrenoalvim/offline-pick-android/releases/latest).
2. Abra o arquivo. Na primeira vez, o Android pede para você permitir instalações pelo navegador.
3. Aceite o aviso sobre app de fora da loja e toque em **Instalar**.

**Já tem uma versão que você compilou?** Desinstale antes, porque o Android só atualiza um app assinado com a mesma chave. Você vai precisar refazer as suas opções.

### 2. Escolha os apps

1. Abra o **Offline Pick** e marque um app.
2. Aceite o pedido de VPN. O Android pede uma vez.
3. O título muda para **Bloqueio ligado** e o ícone de VPN aparece na barra de status.

## Depois de reiniciar

O Android pode religar o bloqueio quando o celular reinicia:

1. Toque no cartão **Ligar junto com o celular**.
2. Abra as configurações do **Offline Pick** e ligue **VPN sempre ativa**.
3. Deixe **Bloquear conexões sem VPN** desligado. Com essa opção ligada, os apps que você não marcou também ficam sem internet.

Instalar uma versão nova do app desliga o bloqueio. Abra o app e ligue a chave de novo.

## Como funciona

O Android deixa um app criar uma VPN e dizer quais apps passam por ela. O Offline Pick coloca só os marcados e nunca lê o que eles mandam, então os pacotes não chegam a lugar nenhum. Os outros apps ficam fora da VPN e usam a rede normalmente.

A VPN também aponta para um endereço de DNS que não existe, o que impede os apps marcados de procurar nomes de sites. O código está em [`Bloqueio.kt`](app/src/main/java/com/offlinepick/Bloqueio.kt).

## Compilar por conta própria

Você precisa do JDK 17, do Android SDK (plataforma 37) e de um cabo USB.

### Prepare o celular

1. Abra **Configurações > Sobre o telefone** e toque 7 vezes no número da versão. Em Xiaomi, Redmi e POCO, toque em **Versão do OS**.
2. Abra as **Opções do desenvolvedor** e ligue **Depuração USB**.
3. Em Xiaomi, Redmi e POCO, ligue também **Instalar via USB** na mesma tela.
4. Conecte o cabo e aceite no celular o aviso "Permitir depuração USB?".

### Compile e instale

```bash
git clone https://github.com/obrenoalvim/offline-pick-android
cd offline-pick-android
./gradlew :app:installDebug
```

O Gradle acha o SDK pela variável `ANDROID_HOME` ou por um arquivo `local.properties` com `sdk.dir=/caminho/do/sdk`.

Deixe o celular desbloqueado. Os Xiaomi pedem para você confirmar a instalação e cancelam em poucos segundos. Se aparecer `INSTALL_FAILED_USER_RESTRICTED`, rode o comando de novo e aceite o aviso.

Agora pode desligar a depuração USB e a **Instalar via USB**. O app não precisa delas para rodar.

## Limites

- O Android usa uma VPN por vez. Ligar outra desliga esta.
- Notificações de um app bloqueado ainda podem chegar, porque quem entrega é o Google Play Services.
- Alguns jogos não abrem sem internet. O Claw Master parou na tela de carregamento no meu teste.
- Testei em um celular, um POCO X7 Pro com Android 15. O jogo bloqueado recebeu 0 bytes enquanto o navegador continuava abrindo páginas. A volta depois de reiniciar não foi testada.

Para conferir no seu celular, abra um app bloqueado e procure o uid dele em uma linha `type=17`. O `rb`, que são os bytes recebidos, deve ser 0:

```bash
adb shell dumpsys netstats detail
```

Para ver o bloqueio ligar e desligar, rode `adb logcat -s OfflinePick`.

---

## Perguntas frequentes

**Ele pode ver ou mandar meus dados?**
O app nunca lê o tráfego e não tem permissão de internet. Ele guarda só a lista de apps marcados, no celular.

**Deixa os outros apps mais lentos?**
O tráfego deles não passa pela VPN.

**Precisa de root?**
Não.

## Mais ferramentas do mesmo autor

- [**feed-exit-android**](https://github.com/obrenoalvim/feed-exit-android): sai do Reels e do Shorts assim que eles abrem.
- [**smartPomodoro**](https://github.com/obrenoalvim/smartPomodoro): um Pomodoro que percebe quando você está trabalhando.

## Como contribuir

Achou um bug ou teve uma ideia? Abra uma issue ou um PR. Veja o [CONTRIBUTING.pt-BR.md](CONTRIBUTING.pt-BR.md) e o [changelog](CHANGELOG.md).

## Licença

[MIT](LICENSE)

---

<div align="center">

Se ele calou um app barulhento, uma ⭐ ajuda outras pessoas a encontrar o projeto.

<sub>**Topics:** android · kotlin · jetpack-compose · vpnservice · firewall · no-root · block-internet · app-blocker · offline · privacy · digital-wellbeing</sub>

</div>
