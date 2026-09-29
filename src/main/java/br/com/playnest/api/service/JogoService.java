package br.com.playnest.api.service;
import br.com.playnest.api.dto.*; import br.com.playnest.api.entity.*; import br.com.playnest.api.exception.RecursoNaoEncontradoException; import br.com.playnest.api.repository.JogoRepository;
import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.util.*;
@Service @RequiredArgsConstructor public class JogoService {
 private final JogoRepository repository; private final CategoriaService categoriaService;
 @Transactional public JogoResponse criar(JogoRequest r){return resposta(repository.save(novo(r)));}
 @Transactional(readOnly=true) public List<JogoResponse> listar(){return repository.findAll().stream().map(this::resposta).toList();}
 @Transactional(readOnly=true) public JogoResponse buscar(Long id){return resposta(entidade(id));}
 @Transactional public JogoResponse atualizar(Long id,JogoRequest r){Jogo j=entidade(id); preencher(j,r);return resposta(repository.save(j));}
 @Transactional public void excluir(Long id){repository.delete(entidade(id));}
 private Jogo novo(JogoRequest r){Jogo j=new Jogo();preencher(j,r);return j;}
 private void preencher(Jogo j,JogoRequest r){j.setTitulo(r.titulo());j.setDescricao(r.descricao());j.setPreco(r.preco());j.setDataLancamento(r.dataLancamento());j.setAtivo(r.ativo()==null?true:r.ativo());Set<Categoria> categorias=new HashSet<>();if(r.categoriaIds()!=null)r.categoriaIds().forEach(id->categorias.add(categoriaService.entidade(id)));j.setCategorias(categorias);}
 public Jogo entidade(Long id){return repository.findById(id).orElseThrow(()->new RecursoNaoEncontradoException("Jogo não encontrado."));}
 private JogoResponse resposta(Jogo j){return new JogoResponse(j.getId(),j.getTitulo(),j.getDescricao(),j.getPreco(),j.getDataLancamento(),j.getAtivo(),j.getCategorias().stream().map(Categoria::getNome).collect(java.util.stream.Collectors.toSet()));}
}
