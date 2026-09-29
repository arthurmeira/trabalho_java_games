package br.com.playnest.api.service;
import br.com.playnest.api.dto.*; import br.com.playnest.api.entity.*; import br.com.playnest.api.exception.*; import br.com.playnest.api.repository.*;
import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.time.LocalDateTime; import java.util.*;
@Service @RequiredArgsConstructor public class BibliotecaService {
 private final BibliotecaRepository bibliotecaRepository; private final BibliotecaJogoRepository bibliotecaJogoRepository; private final JogoService jogoService;
 @Transactional(readOnly=true) public BibliotecaResponse buscarPorUsuario(Long usuarioId){return resposta(bibliotecaRepository.findByUsuarioId(usuarioId).orElseThrow(()->new RecursoNaoEncontradoException("Biblioteca não encontrada para este usuário.")));}
 @Transactional(readOnly=true) public List<BibliotecaResponse> listar(){return bibliotecaRepository.findAll().stream().map(this::resposta).toList();}
 @Transactional public BibliotecaJogoResponse adicionarJogo(Long usuarioId,BibliotecaJogoRequest r){Biblioteca b=bibliotecaRepository.findByUsuarioId(usuarioId).orElseThrow(()->new RecursoNaoEncontradoException("Biblioteca não encontrada para este usuário."));if(bibliotecaJogoRepository.existsByBibliotecaIdAndJogoId(b.getId(),r.jogoId()))throw new RegraDeNegocioException("Este jogo já está na biblioteca do usuário.");BibliotecaJogo bj=bibliotecaJogoRepository.save(BibliotecaJogo.builder().biblioteca(b).jogo(jogoService.entidade(r.jogoId())).status(r.status()==null?StatusJogoBiblioteca.NAO_INICIADO:r.status()).dataAdicao(LocalDateTime.now()).build());return resposta(bj);}
 @Transactional public BibliotecaJogoResponse atualizarStatus(Long vinculoId,StatusJogoBiblioteca status){BibliotecaJogo bj=vinculo(vinculoId);bj.setStatus(status);return resposta(bibliotecaJogoRepository.save(bj));}
 @Transactional public void removerJogo(Long vinculoId){bibliotecaJogoRepository.delete(vinculo(vinculoId));}
 private BibliotecaJogo vinculo(Long id){return bibliotecaJogoRepository.findById(id).orElseThrow(()->new RecursoNaoEncontradoException("Jogo não encontrado na biblioteca."));}
 private BibliotecaResponse resposta(Biblioteca b){return new BibliotecaResponse(b.getId(),b.getUsuario().getId(),bibliotecaJogoRepository.findByBibliotecaId(b.getId()).stream().map(this::resposta).toList());}
 private BibliotecaJogoResponse resposta(BibliotecaJogo bj){return new BibliotecaJogoResponse(bj.getId(),bj.getJogo().getId(),bj.getJogo().getTitulo(),bj.getStatus(),bj.getDataAdicao());}
}
