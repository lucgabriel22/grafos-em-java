package br.com.unipe;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@Getter
@Setter
public class Vertice {
    private String nome;

    public int grauSaida(List<Aresta> arestas) {
        return (int) arestas.stream()
                .filter(a -> a.getVerticeOrigem().equals(this))
                .count();
    }

    public int grauEntrada(List<Aresta> arestas) {
        return (int) arestas.stream()
                .filter(a -> a.getVerticeDestino().equals(this))
                .count();
    }

    public int grau(List<Aresta> arestas) {
        return grauEntrada(arestas) + grauSaida(arestas);
    }

    public List<Vertice> adjacentes(List<Aresta> arestas) {
        return arestas.stream()
                .filter(a -> a.getVerticeOrigem().equals(this))
                .map(Aresta::getVerticeDestino)
                .collect(Collectors.toList());
    }

    public List<Vertice> adjacentesEntrada(List<Aresta> arestas) {
        return arestas.stream()
                .filter(a -> a.getVerticeDestino().equals(this))
                .map(Aresta::getVerticeOrigem)
                .collect(Collectors.toList());
    }

    @Override
    public String toString() {
        return nome;
    }
}
