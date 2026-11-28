package br.com.playnest.api.service;
import br.com.playnest.api.dto.*; import br.com.playnest.api.entity.*; import br.com.playnest.api.exception.RecursoNaoEncontradoException; import br.com.playnest.api.repository.JogoRepository;
import jakarta.validation.ConstraintViolationException; import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.util.*;
@Service @RequiredArgsConstructor public class JogoService {
 private final JogoRepository repository; private final CategoriaService categoriaService; private final IAService iaService; private final Validator validator;
 /** Com autoDescricao=true a descrição é gerada pela IA antes de salvar; se a IA falhar, FalhaIAException (503) impede a gravação. */
 @Transactional public JogoResponse criar(JogoRequest r,boolean autoDescricao){if(!autoDescricao)exigirDescricao(r);Jogo j=novo(r);if(autoDescricao)j.setDescricao(iaService.gerarDescricao(r.titulo(),r.preco()));return resposta(repository.save(j));}
 @Transactional(readOnly=true) public List<JogoResponse> listar(){return repository.findAll().stream().map(this::resposta).toList();}
 @Transactional(readOnly=true) public JogoResponse buscar(Long id){return resposta(entidade(id));}
 @Transactional public JogoResponse atualizar(Long id,JogoRequest r){exigirDescricao(r);Jogo j=entidade(id); preencher(j,r);return resposta(repository.save(j));}
 @Transactional public void excluir(Long id){repository.delete(entidade(id));}
 private void exigirDescricao(JogoRequest r){var erros=validator.validate(r,JogoRequest.DescricaoObrigatoria.class);if(!erros.isEmpty())throw new ConstraintViolationException(erros);}
 private Jogo novo(JogoRequest r){Jogo j=new Jogo();preencher(j,r);return j;}
 private void preencher(Jogo j,JogoRequest r){j.setTitulo(r.titulo());j.setDescricao(r.descricao());j.setPreco(r.preco());j.setDataLancamento(r.dataLancamento());j.setAtivo(r.ativo()==null?true:r.ativo());Set<Categoria> categorias=new HashSet<>();if(r.categoriaIds()!=null)r.categoriaIds().forEach(id->categorias.add(categoriaService.entidade(id)));j.setCategorias(categorias);}
 public Jogo entidade(Long id){return repository.findById(id).orElseThrow(()->new RecursoNaoEncontradoException("Jogo não encontrado."));}
 private JogoResponse resposta(Jogo j){return new JogoResponse(j.getId(),j.getTitulo(),j.getDescricao(),j.getPreco(),j.getDataLancamento(),j.getAtivo(),j.getCategorias().stream().map(Categoria::getNome).collect(java.util.stream.Collectors.toSet()));}
}
