# Apps Natula-ec (Android, iPhone e Windows)

Três apps para a loja **Natula-ec**, todas ligadas à mesma base de dados (Firebase):

| App | Para quem | O que faz |
|---|---|---|
| **Natula-ec Caixa** | colaboradores | abrir e fechar caixa, vender, anular com justificação, ponto de entrada e saída |
| **Natula-ec Admin** | administrador | tudo: caixas, balanço, vendas, anulações, stock, armazém, recursos humanos, mensagens |
| **Natula-ec Stock** | administrador | só stock/produtos e armazém (entradas e saídas) |
| **Natula-ec Loja** | clientes | ver os produtos por categoria e fazer o pedido pelo carrinho (WhatsApp) |

## Android: instalar

Descarregue no telemóvel a partir da página de [Releases](../../releases/latest):

- [Natula-ec-Caixa.apk](../../releases/latest/download/Natula-ec-Caixa.apk)
- [Natula-ec-Admin.apk](../../releases/latest/download/Natula-ec-Admin.apk)
- [Natula-ec-Stock.apk](../../releases/latest/download/Natula-ec-Stock.apk)
- [Natula-ec-Loja.apk](../../releases/latest/download/Natula-ec-Loja.apk) (clientes)

Ao abrir o ficheiro, o Android pede para permitir a instalação desta origem: aceite (Definições › Instalar apps desconhecidas › Chrome).
As versões novas instalam-se **por cima** das antigas, sem apagar nada. Dentro das apps, o botão **↻ Atualizar** avisa quando há versão nova.

Os instaladores são gerados automaticamente pelo GitHub (separador **Actions**) sempre que este repositório muda.

## Windows (PC): instalar

Descarregue o instalador no computador:

- [Natula-ec-Caixa-Setup.exe](../../releases/latest/download/Natula-ec-Caixa-Setup.exe)
- [Natula-ec-Admin-Setup.exe](../../releases/latest/download/Natula-ec-Admin-Setup.exe)
- [Natula-ec-Stock-Setup.exe](../../releases/latest/download/Natula-ec-Stock-Setup.exe)

Abra o ficheiro e siga os passos. Se o Windows mostrar "O Windows protegeu o PC", carregue em **Mais informações** › **Executar mesmo assim** (o instalador não tem assinatura digital paga).
A app fica no Menu Iniciar e no ambiente de trabalho. F5 recarrega, F11 põe em ecrã inteiro, Ctrl+P imprime.

Projeto: pasta `desktop/` (Electron).

## iPhone: instalar

No iPhone abra o link no **Safari**, carregue em **Partilhar** › **Adicionar ao ecrã principal**:

- Caixa: https://ffaustoforteskk.github.io/Natula-ec/caixa/
- Admin: https://ffaustoforteskk.github.io/Natula-ec/admin/
- Stock: https://ffaustoforteskk.github.io/Natula-ec/stock/
- Loja (clientes): https://ffaustoforteskk.github.io/Natula-ec/loja/

A app fica com ícone próprio e abre em ecrã inteiro, sem barra do navegador.
(Publicar na App Store exige uma conta Apple Developer paga e um Mac.)

## Como funciona

Cada app Android abre a sua parte do sistema publicado em `ffaustoforteskk.github.io/Natula-ec`.
Por isso, qualquer melhoria feita no site aparece logo nas apps, sem reinstalar.

- Projeto Android: `app/` (uma variante por app: `caixa`, `admin`, `stock`)
- Compilação: `.github/workflows/android.yml`
- A chave de assinatura `app/natula-ec.keystore` serve só para estas apps internas da loja.
