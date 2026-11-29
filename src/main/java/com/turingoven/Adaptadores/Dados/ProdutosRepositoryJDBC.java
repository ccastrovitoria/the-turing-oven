package com.turingoven.Adaptadores.Dados;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.turingoven.Dominio.Dados.ProdutosRepository;
import com.turingoven.Dominio.Dados.ReceitasRepository;
import com.turingoven.Dominio.Entidades.Ingrediente;
import com.turingoven.Dominio.Entidades.Produto;
import com.turingoven.Dominio.Entidades.Receita;

@Component
public class ProdutosRepositoryJDBC implements ProdutosRepository {
    private JdbcTemplate jdbcTemplate;
    private ReceitasRepository receitasRepository;

    @Autowired
    public ProdutosRepositoryJDBC(JdbcTemplate jdbcTemplate,ReceitasRepository receitasRepository){
        this.jdbcTemplate = jdbcTemplate;
        this.receitasRepository = receitasRepository;
    }

    @Override
    public List<Produto> recuperaProdutosCardapio(long id) {
        String sql = "SELECT p.id, p.descricao, p.preco, pr.receita_id " +
                    "FROM produtos p " +
                    "JOIN cardapio_produto cp ON p.id = cp.produto_id " +
                    "JOIN produto_receita pr ON p.id = pr.produto_id " +
                    "WHERE cp.cardapio_id = ?";
        List<Produto> produtos = this.jdbcTemplate.query(
            sql,
            ps -> ps.setLong(1, id),
            (rs, rowNum) -> {
                long produtoId = rs.getLong("id");
                String descricao = rs.getString("descricao");
                int preco = rs.getInt("preco");
                long receitaId = rs.getLong("receita_id");
                Receita receita = receitasRepository.recuperaReceita(receitaId);
                return new Produto(produtoId, descricao, receita, preco);
            }
        );
        return produtos;
    }

    @Override
    public Produto recuperaProdutoPorid(long id) {
        String sql = "SELECT p.id, p.descricao, p.preco, pr.receita_id " +
                    "FROM produtos p " +
                    "JOIN produto_receita pr ON p.id = pr.produto_id " +
                    "WHERE p.id = ?";
        List<Produto> produtos = this.jdbcTemplate.query(
            sql,
            ps -> ps.setLong(1, id),
            (rs, rowNum) -> {
                long produtoId = rs.getLong("id");
                String descricao = rs.getString("descricao");
                int preco = rs.getInt("preco");
                long receitaId = rs.getLong("receita_id");
                Receita receita = receitasRepository.recuperaReceita(receitaId);
                return new Produto(produtoId, descricao, receita, preco);
            }
        );
        return produtos.isEmpty() ? null : produtos.getFirst();        
    }

    /* UC6: Altera no banco de dados o produto informado para indisponível, para que ele não possa ser 
    pedido enquanto faltarem ingredientes no estoque */

    @Override
    public void marcaIndisponivel(long id) {
        jdbcTemplate.update(
            "UPDATE produtos SET disponivel = false WHERE id = ?",
            id // Substitui o ? pelo ID do produto
        );
    }

    // Altera no banco o produto informado para disponível
    @Override
    public void marcaDisponivel(long id) {
        jdbcTemplate.update(
            "UPDATE produtos SET disponivel = true WHERE id = ?",
            id
        );
    }

    // Busca os IDs dos produtos indisponíveis e monta cada produto completo com recuperaProdutoPorid
    @Override
    public List<Produto> recuperaIndisponiveis() {
        List<Long> ids = jdbcTemplate.queryForList(
            "SELECT id FROM produtos WHERE disponivel = false",
            Long.class // Cada linha vira um número (o ID do produto)
        );
        return ids.stream()
            .map(id -> recuperaProdutoPorid(id))
            .toList();
    }
    
}
