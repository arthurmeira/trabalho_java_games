package br.com.playnest.api.service;
import br.com.playnest.api.dto.*; import br.com.playnest.api.entity.*; import br.com.playnest.api.exception.*; import br.com.playnest.api.repository.*;
import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.time.LocalDateTime; import java.util.*;
@Service @RequiredArgsConstructor public class AvaliacaoService {
 private final AvaliacaoRepository repository; private final UsuarioRepository usuarioRepository; private final JogoService jogoService;
 @Transactional public AvaliacaoResponse criar(AvaliacaoRequest r){if(repository.existsByUsuarioIdAndJogoId(r.usuarioId(),r.jogoId()))throw new RegraDeNegocioException("O usuário já avaliou este jogo.");Usuario u=usuario(r.usuarioId());return resposta(repository.save(Avaliacao.builder().usuario(u).jogo(jogoService.entidade(r.jogoId())).nota(r.nota()).comentario(r.comentario()).dataAvaliacao(LocalDateTime.now()).build()));}
 @Transactional(readOnly=true) public List<AvaliacaoResponse> listar(){return repository.findAll().stream().map(this::resposta).toList();}
 @Transactional(readOnly=true) public List<AvaliacaoResponse> listarPorJogo(Long jogoId){jogoService.entidade(jogoId);return repository.findByJogoId(jogoId).stream().map(this::resposta).toList();}
 @Transactional(readOnly=true) public AvaliacaoResponse buscar(Long id){return resposta(entidade(id));}
 @Transactional public AvaliacaoResponse atualizar(Long id,AvaliacaoRequest r){Avaliacao a=entidade(id);if(!a.getUsuario().getId().equals(r.usuarioId())||!a.getJogo().getId().equals(r.jogoId()))throw new RegraDeNegocioException("Não é permitido alterar o usuário ou jogo de uma avaliação.");a.setNota(r.nota());a.setComentario(r.comentario());return resposta(repository.save(a));}
 @Transactional public void excluir(Long id){repository.delete(entidade(id));}
 private Usuario usuario(Long id){return usuarioRepository.findById(id).orElseThrow(()->new RecursoNaoEncontradoException("Usuário não encontrado."));}
 private Avaliacao entidade(Long id){return repository.findById(id).orElseThrow(()->new RecursoNaoEncontradoException("Avaliação não encontrada."));}
 private AvaliacaoResponse resposta(Avaliacao a){return new AvaliacaoResponse(a.getId(),a.getUsuario().getId(),a.getUsuario().getNome(),a.getJogo().getId(),a.getJogo().getTitulo(),a.getNota(),a.getComentario(),a.getDataAvaliacao());}
}
