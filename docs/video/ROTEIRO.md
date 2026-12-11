# Roteiro do vídeo de demonstração

**Vídeo:** [demonstracao.mp4](demonstracao.mp4) · 1min39s · 1280×720, sem áudio.
**Como usar:** grave a narração lendo a coluna "Fala" no ritmo dos tempos. Cada fala cabe no tempo da cena, falando com calma, cerca de 2,5 palavras por segundo. Depois junte a voz com o vídeo num editor (CapCut, Clipchamp ou o próprio Canva). Se preferir, apresente ao vivo dando play e falando por cima.

| Tempo | Na tela | Fala |
|---|---|---|
| 0:00 – 0:09 | Capa: "Sistema de Empréstimo de Equipamentos", depois o Swagger | Olá! Este é o Sistema de Empréstimo de Equipamentos, uma API REST que fiz com Java 21 e Spring Boot. Ao abrir o site, a raiz já mostra a documentação no Swagger. |
| 0:09 – 0:19 | **1.** POST `/equipamentos` → **201** | Começo cadastrando um notebook com o patrimônio PAT-0001. A API responde 201, criado, e repare: o equipamento já nasce disponível. Essa é a regra dois. |
| 0:19 – 0:25 | **2.** Mesmo patrimônio → **409** | Se eu tento cadastrar outro com o mesmo patrimônio, a API recusa com 409, conflito. Regra um. |
| 0:25 – 0:32 | **3.** Sem nome e sem tipo → **400** | E se faltar informação, a validação devolve 400 e diz exatamente quais campos estão faltando. |
| 0:32 – 0:41 | **4.** POST `/colaboradores` → **201** | Agora cadastro uma colaboradora, a Ana. O e-mail é único: não dá para ter duas pessoas com o mesmo e-mail. |
| 0:41 – 0:51 | **5.** POST `/emprestimos` → **201** | Empresto o notebook para a Ana. O sistema registra a data de hoje e calcula sozinho o prazo de devolução: catorze dias depois. |
| 0:51 – 0:57 | **6.** Mesmo empréstimo de novo → **409** | Tentando emprestar o mesmo notebook de novo: 409. Ele está indisponível. |
| 0:57 – 1:05 | **7.** PUT `/emprestimos/1/devolucao` → **200** | Na devolução, a API grava a data em que o equipamento voltou e libera o notebook para outro empréstimo. |
| 1:05 – 1:11 | **8.** Devolver de novo → **409** | Devolver duas vezes o mesmo empréstimo também não é permitido. |
| 1:11 – 1:19 | **9.** DELETE `/equipamentos/1` → **409** | E um equipamento que já teve empréstimo não pode ser apagado, para não perder o histórico. |
| 1:19 – 1:27 | **10.** GET `/emprestimos?atrasados=true` → **200** | Por fim, a lista de atrasados. Hoje está vazia, mas quem atrasa a devolução fica bloqueado para novos empréstimos. |
| 1:27 – 1:39 | Capa final: números, link do deploy e do GitHub | São dez regras de negócio, dezessete testes automatizados rodando no GitHub Actions, e a API está publicada no Render. O link está na tela. Obrigada! |

## Se precisar encurtar

As cenas 3 (validação) e 8 (devolução dupla) podem sair sem prejuízo. Cortando as duas, o vídeo cai para cerca de 1min25s.

## Como o vídeo foi gerado

O vídeo foi gravado automaticamente: a API rodou localmente a partir da branch `main` e um script com Playwright clicou no Swagger, cena por cena, com as legendas por cima. Todos os dados mostrados são fictícios (PAT-0001, "Ana Exemplo", `ana@empresa.com`).
