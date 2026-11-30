/* Dados de exemplo da pizzaria: um cardápio por estação do ano, cada um com as 4 pizzas clássicas
(que ficam o ano todo) e 3 pizzas temáticas da estação, sendo uma delas doce
Os ids das pizzas clássicas e do Huguinho Pato não mudaram porque os testes de integração usam esses dados */

-- Inserção dos clientes
INSERT INTO clientes (cpf, nome, celular, endereco, email) VALUES ('9001', 'Huguinho Pato', '51985744566', 'Rua das Flores, 100', 'huguinho.pato@email.com');
INSERT INTO clientes (cpf, nome, celular, endereco, email) VALUES ('9002', 'Luizinho Pato', '5199172079', 'Av. Central, 200', 'zezinho.pato@email.com');

-- Inserção dos ingredientes
-- Ingredientes da base e das pizzas clássicas
INSERT INTO ingredientes (id, descricao) VALUES (1, 'Disco de pizza');
INSERT INTO ingredientes (id, descricao) VALUES (2, 'Porção de tomate');
INSERT INTO ingredientes (id, descricao) VALUES (3, 'Porção de mussarela');
INSERT INTO ingredientes (id, descricao) VALUES (4, 'Porção de presunto');
INSERT INTO ingredientes (id, descricao) VALUES (5, 'Porção de calabresa');
INSERT INTO ingredientes (id, descricao) VALUES (6, 'Molho de tomate (200ml)');
INSERT INTO ingredientes (id, descricao) VALUES (7, 'Porção de azeitona');
INSERT INTO ingredientes (id, descricao) VALUES (8, 'Porção de orégano');
INSERT INTO ingredientes (id, descricao) VALUES (9, 'Porção de cebola');
INSERT INTO ingredientes (id, descricao) VALUES (10, 'Porção de manjericão');
INSERT INTO ingredientes (id, descricao) VALUES (11, 'Porção de frango desfiado');
INSERT INTO ingredientes (id, descricao) VALUES (12, 'Porção de catupiry');
-- Ingredientes da primavera
INSERT INTO ingredientes (id, descricao) VALUES (13, 'Porção de rúcula');
INSERT INTO ingredientes (id, descricao) VALUES (14, 'Porção de tomate seco');
INSERT INTO ingredientes (id, descricao) VALUES (15, 'Porção de palmito');
INSERT INTO ingredientes (id, descricao) VALUES (16, 'Porção de morango');
INSERT INTO ingredientes (id, descricao) VALUES (17, 'Porção de chocolate');
-- Ingredientes do verão
INSERT INTO ingredientes (id, descricao) VALUES (18, 'Porção de abacaxi');
INSERT INTO ingredientes (id, descricao) VALUES (19, 'Porção de camarão');
INSERT INTO ingredientes (id, descricao) VALUES (20, 'Porção de banana');
INSERT INTO ingredientes (id, descricao) VALUES (21, 'Porção de canela');
-- Ingredientes do outono
INSERT INTO ingredientes (id, descricao) VALUES (22, 'Porção de abóbora');
INSERT INTO ingredientes (id, descricao) VALUES (23, 'Porção de gorgonzola');
INSERT INTO ingredientes (id, descricao) VALUES (24, 'Porção de cogumelos');
INSERT INTO ingredientes (id, descricao) VALUES (25, 'Porção de goiabada');
-- Ingredientes do inverno
INSERT INTO ingredientes (id, descricao) VALUES (26, 'Porção de pinhão');
INSERT INTO ingredientes (id, descricao) VALUES (27, 'Porção de bacon');
INSERT INTO ingredientes (id, descricao) VALUES (28, 'Porção de queijo colonial');
INSERT INTO ingredientes (id, descricao) VALUES (29, 'Porção de doce de leite');

-- Inserção dos itens de estoque
-- Ingredientes usados em quase todas as pizzas têm mais porções e os ingredientes das pizzas temáticas têm menos
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (1, 30, 1);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (2, 30, 2);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (3, 40, 3);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (4, 30, 4);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (5, 30, 5);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (6, 40, 6);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (7, 30, 7);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (8, 30, 8);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (9, 30, 9);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (10, 30, 10);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (11, 30, 11);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (12, 30, 12);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (13, 15, 13);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (14, 15, 14);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (15, 15, 15);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (16, 15, 16);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (17, 20, 17);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (18, 15, 18);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (19, 10, 19);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (20, 15, 20);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (21, 15, 21);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (22, 15, 22);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (23, 15, 23);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (24, 15, 24);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (25, 15, 25);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (26, 15, 26);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (27, 20, 27);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (28, 15, 28);
INSERT INTO itensEstoque (id, quantidade, ingrediente_id) VALUES (29, 15, 29);

-- Inserção das receitas
-- Pizzas clássicas, que estão em todos os cardápios
INSERT INTO receitas (id, titulo) VALUES (1, 'Pizza calabresa');
INSERT INTO receitas (id, titulo) VALUES (2, 'Pizza queijo e presunto');
INSERT INTO receitas (id, titulo) VALUES (3, 'Pizza margherita');
INSERT INTO receitas (id, titulo) VALUES (4, 'Pizza frango com catupiry');
-- Pizzas da primavera
INSERT INTO receitas (id, titulo) VALUES (5, 'Pizza primavera');
INSERT INTO receitas (id, titulo) VALUES (6, 'Pizza de palmito');
INSERT INTO receitas (id, titulo) VALUES (7, 'Pizza doce de morango com chocolate');
-- Pizzas do verão
INSERT INTO receitas (id, titulo) VALUES (8, 'Pizza tropical');
INSERT INTO receitas (id, titulo) VALUES (9, 'Pizza de camarão');
INSERT INTO receitas (id, titulo) VALUES (10, 'Pizza doce de banana com canela');
-- Pizzas do outono
INSERT INTO receitas (id, titulo) VALUES (11, 'Pizza de abóbora com gorgonzola');
INSERT INTO receitas (id, titulo) VALUES (12, 'Pizza funghi');
INSERT INTO receitas (id, titulo) VALUES (13, 'Pizza doce Romeu e Julieta');
-- Pizzas do inverno
INSERT INTO receitas (id, titulo) VALUES (14, 'Pizza de pinhão com bacon');
INSERT INTO receitas (id, titulo) VALUES (15, 'Pizza serrana');
INSERT INTO receitas (id, titulo) VALUES (16, 'Pizza doce de chocolate com doce de leite');

-- Associação dos ingredientes à receita Pizza calabresa
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (1, 1); -- Disco de pizza
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (1, 6); -- Molho de tomate (200ml)
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (1, 3); -- Porção de mussarela
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (1, 5); -- Porção de calabresa
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (1, 9); -- Porção de cebola
-- Associação dos ingredientes à receita Pizza queijo e presunto
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (2, 1); -- Disco de pizza
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (2, 6); -- Molho de tomate (200ml)
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (2, 3); -- Porção de mussarela
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (2, 4); -- Porção de presunto
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (2, 8); -- Porção de orégano
-- Associação dos ingredientes à receita Pizza margherita
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (3, 1); -- Disco de pizza
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (3, 6); -- Molho de tomate (200ml)
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (3, 3); -- Porção de mussarela
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (3, 2); -- Porção de tomate
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (3, 10); -- Porção de manjericão
-- Associação dos ingredientes à receita Pizza frango com catupiry
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (4, 1); -- Disco de pizza
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (4, 6); -- Molho de tomate (200ml)
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (4, 3); -- Porção de mussarela
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (4, 11); -- Porção de frango desfiado
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (4, 12); -- Porção de catupiry
-- Associação dos ingredientes à receita Pizza primavera
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (5, 1); -- Disco de pizza
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (5, 6); -- Molho de tomate (200ml)
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (5, 3); -- Porção de mussarela
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (5, 13); -- Porção de rúcula
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (5, 14); -- Porção de tomate seco
-- Associação dos ingredientes à receita Pizza de palmito
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (6, 1); -- Disco de pizza
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (6, 6); -- Molho de tomate (200ml)
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (6, 3); -- Porção de mussarela
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (6, 15); -- Porção de palmito
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (6, 7); -- Porção de azeitona
-- Associação dos ingredientes à receita Pizza doce de morango com chocolate
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (7, 1); -- Disco de pizza
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (7, 17); -- Porção de chocolate
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (7, 16); -- Porção de morango
-- Associação dos ingredientes à receita Pizza tropical
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (8, 1); -- Disco de pizza
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (8, 6); -- Molho de tomate (200ml)
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (8, 3); -- Porção de mussarela
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (8, 4); -- Porção de presunto
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (8, 18); -- Porção de abacaxi
-- Associação dos ingredientes à receita Pizza de camarão
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (9, 1); -- Disco de pizza
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (9, 6); -- Molho de tomate (200ml)
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (9, 3); -- Porção de mussarela
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (9, 19); -- Porção de camarão
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (9, 12); -- Porção de catupiry
-- Associação dos ingredientes à receita Pizza doce de banana com canela
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (10, 1); -- Disco de pizza
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (10, 3); -- Porção de mussarela
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (10, 20); -- Porção de banana
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (10, 21); -- Porção de canela
-- Associação dos ingredientes à receita Pizza de abóbora com gorgonzola
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (11, 1); -- Disco de pizza
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (11, 3); -- Porção de mussarela
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (11, 22); -- Porção de abóbora
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (11, 23); -- Porção de gorgonzola
-- Associação dos ingredientes à receita Pizza funghi
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (12, 1); -- Disco de pizza
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (12, 6); -- Molho de tomate (200ml)
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (12, 3); -- Porção de mussarela
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (12, 24); -- Porção de cogumelos
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (12, 8); -- Porção de orégano
-- Associação dos ingredientes à receita Pizza doce Romeu e Julieta
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (13, 1); -- Disco de pizza
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (13, 3); -- Porção de mussarela
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (13, 25); -- Porção de goiabada
-- Associação dos ingredientes à receita Pizza de pinhão com bacon
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (14, 1); -- Disco de pizza
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (14, 6); -- Molho de tomate (200ml)
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (14, 3); -- Porção de mussarela
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (14, 26); -- Porção de pinhão
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (14, 27); -- Porção de bacon
-- Associação dos ingredientes à receita Pizza serrana
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (15, 1); -- Disco de pizza
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (15, 6); -- Molho de tomate (200ml)
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (15, 28); -- Porção de queijo colonial
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (15, 27); -- Porção de bacon
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (15, 9); -- Porção de cebola
-- Associação dos ingredientes à receita Pizza doce de chocolate com doce de leite
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (16, 1); -- Disco de pizza
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (16, 17); -- Porção de chocolate
INSERT INTO receita_ingrediente (receita_id, ingrediente_id) VALUES (16, 29); -- Porção de doce de leite

-- Inserção dos produtos (preço em centavos)
INSERT INTO produtos (id, descricao, preco) VALUES (1, 'Pizza calabresa', 5500);
INSERT INTO produtos (id, descricao, preco) VALUES (2, 'Pizza queijo e presunto', 6000);
INSERT INTO produtos (id, descricao, preco) VALUES (3, 'Pizza margherita', 4000);
INSERT INTO produtos (id, descricao, preco) VALUES (4, 'Pizza frango com catupiry', 6500);
INSERT INTO produtos (id, descricao, preco) VALUES (5, 'Pizza primavera', 6200);
INSERT INTO produtos (id, descricao, preco) VALUES (6, 'Pizza de palmito', 6300);
INSERT INTO produtos (id, descricao, preco) VALUES (7, 'Pizza doce de morango com chocolate', 4800);
INSERT INTO produtos (id, descricao, preco) VALUES (8, 'Pizza tropical', 6200);
INSERT INTO produtos (id, descricao, preco) VALUES (9, 'Pizza de camarão', 8500);
INSERT INTO produtos (id, descricao, preco) VALUES (10, 'Pizza doce de banana com canela', 4500);
INSERT INTO produtos (id, descricao, preco) VALUES (11, 'Pizza de abóbora com gorgonzola', 6800);
INSERT INTO produtos (id, descricao, preco) VALUES (12, 'Pizza funghi', 6900);
INSERT INTO produtos (id, descricao, preco) VALUES (13, 'Pizza doce Romeu e Julieta', 4600);
INSERT INTO produtos (id, descricao, preco) VALUES (14, 'Pizza de pinhão com bacon', 7200);
INSERT INTO produtos (id, descricao, preco) VALUES (15, 'Pizza serrana', 7000);
INSERT INTO produtos (id, descricao, preco) VALUES (16, 'Pizza doce de chocolate com doce de leite', 5000);

-- Associação dos produtos com as receitas, cada produto tem a receita com o mesmo id
INSERT INTO produto_receita (produto_id, receita_id) VALUES (1, 1);
INSERT INTO produto_receita (produto_id, receita_id) VALUES (2, 2);
INSERT INTO produto_receita (produto_id, receita_id) VALUES (3, 3);
INSERT INTO produto_receita (produto_id, receita_id) VALUES (4, 4);
INSERT INTO produto_receita (produto_id, receita_id) VALUES (5, 5);
INSERT INTO produto_receita (produto_id, receita_id) VALUES (6, 6);
INSERT INTO produto_receita (produto_id, receita_id) VALUES (7, 7);
INSERT INTO produto_receita (produto_id, receita_id) VALUES (8, 8);
INSERT INTO produto_receita (produto_id, receita_id) VALUES (9, 9);
INSERT INTO produto_receita (produto_id, receita_id) VALUES (10, 10);
INSERT INTO produto_receita (produto_id, receita_id) VALUES (11, 11);
INSERT INTO produto_receita (produto_id, receita_id) VALUES (12, 12);
INSERT INTO produto_receita (produto_id, receita_id) VALUES (13, 13);
INSERT INTO produto_receita (produto_id, receita_id) VALUES (14, 14);
INSERT INTO produto_receita (produto_id, receita_id) VALUES (15, 15);
INSERT INTO produto_receita (produto_id, receita_id) VALUES (16, 16);

-- Inserção dos cardápios, um por estação, nenhum começa como atual porque quem escolhe é o administrador (UC2)
INSERT INTO cardapios (id, titulo) VALUES (1, 'Cardápio de Primavera');
INSERT INTO cardapios (id, titulo) VALUES (2, 'Cardápio de Verão');
INSERT INTO cardapios (id, titulo) VALUES (3, 'Cardápio de Outono');
INSERT INTO cardapios (id, titulo) VALUES (4, 'Cardápio de Inverno');

-- Associação dos cardápios com os produtos
-- Cardápio de Primavera: clássicas + primavera, palmito e morango com chocolate
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (1, 1);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (1, 2);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (1, 3);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (1, 4);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (1, 5);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (1, 6);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (1, 7);
-- Cardápio de Verão: clássicas + tropical, camarão e banana com canela
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (2, 1);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (2, 2);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (2, 3);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (2, 4);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (2, 8);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (2, 9);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (2, 10);
-- Cardápio de Outono: clássicas + abóbora com gorgonzola, funghi e Romeu e Julieta
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (3, 1);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (3, 2);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (3, 3);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (3, 4);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (3, 11);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (3, 12);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (3, 13);
-- Cardápio de Inverno: clássicas + pinhão com bacon, serrana e chocolate com doce de leite
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (4, 1);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (4, 2);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (4, 3);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (4, 4);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (4, 14);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (4, 15);
INSERT INTO cardapio_produto (cardapio_id, produto_id) VALUES (4, 16);
