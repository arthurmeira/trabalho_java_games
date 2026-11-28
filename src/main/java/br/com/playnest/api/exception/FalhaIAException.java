package br.com.playnest.api.exception;

/** Falha ao usar o serviço de IA (chave ausente, cota, timeout, resposta inválida etc.). Resulta em HTTP 503. */
public class FalhaIAException extends RuntimeException { public FalhaIAException(String mensagem) { super(mensagem); } }
