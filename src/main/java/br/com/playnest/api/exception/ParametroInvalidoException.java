package br.com.playnest.api.exception;

/** Parâmetro de requisição inválido. Resulta em HTTP 400 no formato {"status":400,"erros":{campo: mensagem}}. */
public class ParametroInvalidoException extends RuntimeException {
    private final String campo;
    public ParametroInvalidoException(String campo, String mensagem) { super(mensagem); this.campo = campo; }
    public String getCampo() { return campo; }
}
