package com.turingoven.Adaptadores.Dados;

import org.springframework.data.jpa.repository.JpaRepository;

/* JPA: NEW — Interface que o Spring implementa sozinho: JpaRepository já traz save, findById e findAll, 
e os métodos declarados aqui têm o SQL gerado a partir do nome */

public interface ItemEstoqueJPA_ItfRep extends JpaRepository<ItemEstoqueJPA, Long> { // <classe da tabela, tipo da chave primária>

    // findBy + Ingrediente + Id → SELECT ... WHERE ingrediente_id = ? (null se não encontrar)
    ItemEstoqueJPA findByIngredienteId(long idIngrediente);
}