# Apps Natula-ec (Android e iPhone)

Três apps para a loja **Natula-ec**, todas ligadas à mesma base de dados (Firebase):

| App | Para quem | O que faz |
|---|---|---|
| **Natula-ec Caixa** | colaboradores | abrir e fechar caixa, vender, anular com justificação, ponto de entrada e saída |
| **Natula-ec Admin** | administrador | tudo: caixas, balanço, vendas, anulações, stock, armazém, recursos humanos, mensagens |
| **Natula-ec Stock** | administrador | só stock/produtos e armazém (entradas e saídas) |

## Android: instalar

Descarregue no telemóvel a partir da página de [Releases](../../releases/latest):

- [Natula-ec-Caixa.apk](../../releases/latest/download/Natula-ec-Caixa.apk)
- [Natula-ec-Admin.apk](../../releases/latest/download/Natula-ec-Admin.apk)
- [Natula-ec-Stock.apk](../../releases/latest/download/Natula-ec-Stock.apk)

Ao abrir o ficheiro, o Android pede para permitir a instalação desta origem: aceite (Definições › Instalar apps desconhecidas › Chrome).
As versões novas instalam-se por cima das antigas.

Os instaladores são gerados automaticamente pelo GitHub (separador **Actions**) sempre que este repositório muda.

## iPhone: instalar

No iPhone abra o link no **Safari**, carregue em **Partilhar** › **Adicionar ao ecrã principal**:

- Caixa: https://ffaustoforteskk.github.io/Natula-ec/caixa/
- Admin: https://ffaustoforteskk.github.io/Natula-ec/admin/
- Stock: https://ffaustoforteskk.github.io/Natula-ec/stock/

A app fica com ícone próprio e abre em ecrã inteiro, sem barra do navegador.
(Publicar na App Store exige uma conta Apple Developer paga e um Mac.)

## Como funciona

Cada app Android abre a sua parte do sistema publicado em `ffaustoforteskk.github.io/Natula-ec`.
Por isso, qualquer melhoria feita no site aparece logo nas apps, sem reinstalar.

- Projeto Android: `app/` (uma variante por app: `caixa`, `admin`, `stock`)
- Compilação: `.github/workflows/android.yml`
- A chave de assinatura `app/natula-ec.keystore` serve só para estas apps internas da loja.
