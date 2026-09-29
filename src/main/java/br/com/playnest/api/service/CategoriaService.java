package br.com.playnest.api.service;
import br.com.playnest.api.dto.*; import br.com.playnest.api.entity.Categoria; import br.com.playnest.api.exception.*; import br.com.playnest.api.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.util.*;
@Service @RequiredArgsConstructor public class CategoriaService {
 private final CategoriaRepository repository;
 @Transactional public CategoriaResponse criar(CategoriaRequest r) { if(repository.existsByNomeIgnoreCase(r.nome())) throw new RegraDeNegocioException("Já existe categoria com este nome."); return resposta(repository.save(Categoria.builder().nome(r.nome()).descricao(r.descricao()).build())); }
 @Transactional(readOnly=true) public List<CategoriaResponse> listar(){return repository.findAll().stream().map(this::resposta).toList();}
 @Transactional(readOnly=true) public CategoriaResponse buscar(Long id){return resposta(entidade(id));}
 @Transactional public CategoriaResponse atualizar(Long id,CategoriaRequest r){Categoria c=entidade(id); if(!c.getNome().equalsIgnoreCase(r.nome())&&repository.existsByNomeIgnoreCase(r.nome()))throw new RegraDeNegocioException("Já existe categoria com este nome.");c.setNome(r.nome());c.setDescricao(r.descricao());return resposta(repository.save(c));}
 @Transactional public void excluir(Long id){repository.delete(entidade(id));}
 public Categoria entidade(Long id){return repository.findById(id).orElseThrow(()->new RecursoNaoEncontradoException("Categoria não encontrada."));}
 private CategoriaResponse resposta(Categoria c){return new CategoriaResponse(c.getId(),c.getNome(),c.getDescricao());}
}
