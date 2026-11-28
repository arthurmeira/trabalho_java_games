package br.com.playnest.api.dto;
import io.swagger.v3.oas.annotations.media.Schema;
@Schema(description = "Texto gerado pela IA")
public record IATextoResponse(@Schema(example = "Explore, construa e sobreviva em um mundo aberto feito de blocos.") String texto) { }
