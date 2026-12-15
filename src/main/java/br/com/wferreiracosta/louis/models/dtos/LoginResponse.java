package br.com.wferreiracosta.louis.models.dtos;

public record LoginResponse(String token, long expiresIn) {
}
