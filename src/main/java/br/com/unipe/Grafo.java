package br.com.unipe;

import java.util.*;

public class Grafo {
    private final List<Aresta> arestas;
    private final List<Vertice> vertices;
    private boolean eDirigido;

    public Grafo() {
        this(false);
    }

    public Grafo(boolean eDirigido) {
        this.eDirigido = eDirigido;
        arestas = new ArrayList<>();
        vertices = new ArrayList<>();
    }

    public void adicionaVertices(String... nomes) {
        for (String nome : nomes) {
            vertices.add(new Vertice(nome));
        }
    }

    public int ordem() { return vertices.size(); }
    public int tamanho() { return arestas.size(); }
    public List<Aresta> getArestas() { return Collections.unmodifiableList(arestas); }

    public void addAresta(String nomeVertice1, String nomeVertice2) {
        arestas.add(criaAresta("", nomeVertice1, nomeVertice2));
    }

    public void addAresta(String nomeAresta, String nomeVertice1, String nomeVertice2) {
        arestas.add(criaAresta(nomeAresta, nomeVertice1, nomeVertice2));
    }

    private Aresta criaAresta(String nomeAresta, String nomeVertice1, String nomeVertice2) {
        Vertice v1 = encontraVertice(nomeVertice1)
                .orElseThrow(() -> new IllegalArgumentException("Vertice " + nomeVertice1 + " não encontrado."));
        Vertice v2 = encontraVertice(nomeVertice2)
                .orElseThrow(() -> new IllegalArgumentException("Vertice " + nomeVertice2 + " não encontrado."));
        infereSeGrafoEDirecionado(v1, v2);
        return nomeAresta.isEmpty() ? new Aresta(v1, v2) : new Aresta(nomeAresta, v1, v2);
    }

    private void infereSeGrafoEDirecionado(Vertice v1, Vertice v2) {
        if (!eDirigido) {
            if (eSelfLoop(v1, v2)) {
                eDirigido = true;
            } else {
                for (Aresta aresta : arestas) {
                    if (eViaMaoDupla(v1, v2, aresta) || eArestaDuplicada(v1, v2, aresta)) {
                        eDirigido = true;
                        break;
                    }
                }
            }
        }
    }

    private static boolean eArestaDuplicada(Vertice v1, Vertice v2, Aresta a) {
        return a.getVerticeOrigem().equals(v1) && a.getVerticeDestino().equals(v2);
    }

    private static boolean eViaMaoDupla(Vertice v1, Vertice v2, Aresta a) {
        return a.getVerticeOrigem().equals(v2) && a.getVerticeDestino().equals(v1);
    }

    private static boolean eSelfLoop(Vertice v1, Vertice v2) {
        return v1.getNome().equals(v2.getNome());
    }

    public Optional<Vertice> encontraVertice(String nome) {
        for (Vertice v : vertices) {
            if (v.getNome().equalsIgnoreCase(nome)) return Optional.of(v);
        }
        return Optional.empty();
    }

    // Retorna vizinhos respeitando se é dígrafo ou não
    private List<Vertice> vizinhos(Vertice v) {
        List<Vertice> result = new ArrayList<>();
        for (Aresta a : arestas) {
            if (a.getVerticeOrigem().equals(v))
                result.add(a.getVerticeDestino());
            else if (!eDirigido && a.getVerticeDestino().equals(v))
                result.add(a.getVerticeOrigem());
        }
        return result;
    }

    // Retorna a aresta entre dois vértices (considerando direção)
    private Optional<Aresta> encontraAresta(Vertice origem, Vertice destino) {
        for (Aresta a : arestas) {
            if (a.getVerticeOrigem().equals(origem) && a.getVerticeDestino().equals(destino))
                return Optional.of(a);
            if (!eDirigido && a.getVerticeDestino().equals(origem) && a.getVerticeOrigem().equals(destino))
                return Optional.of(a);
        }
        return Optional.empty();
    }

    /**
     * Verifica se existe caminho simples de origem até destino.
     * DFS com controle de visitados para não repetir vértices.
     */
    public boolean existeCaminho(String nomeOrigem, String nomeDestino) {
        Vertice origem = encontraVertice(nomeOrigem).orElseThrow();
        Vertice destino = encontraVertice(nomeDestino).orElseThrow();
        return dfs(origem, destino, new HashSet<>());
    }

    private boolean dfs(Vertice atual, Vertice destino, Set<Vertice> visitados) {
        if (atual.equals(destino)) return true;
        visitados.add(atual);
        for (Vertice vizinho : vizinhos(atual)) {
            if (!visitados.contains(vizinho) && dfs(vizinho, destino, visitados))
                return true;
        }
        return false;
    }

    /**
     * Calcula o comprimento do caminho de origem até destino.
     * - Não ponderado: conta arestas
     * - Ponderado: soma os pesos
     * Retorna -1 se não houver caminho.
     */
    public double comprimentoCaminho(String nomeOrigem, String nomeDestino) {
        Vertice origem = encontraVertice(nomeOrigem).orElseThrow();
        Vertice destino = encontraVertice(nomeDestino).orElseThrow();
        boolean ponderado = arestas.stream().anyMatch(a -> a.getPeso() != null);
        return dfsCusto(origem, destino, new HashSet<>(), ponderado);
    }

    private double dfsCusto(Vertice atual, Vertice destino, Set<Vertice> visitados, boolean ponderado) {
        if (atual.equals(destino)) return 0;
        visitados.add(atual);
        for (Vertice vizinho : vizinhos(atual)) {
            if (!visitados.contains(vizinho)) {
                double resto = dfsCusto(vizinho, destino, visitados, ponderado);
                if (resto >= 0) {
                    Aresta a = encontraAresta(atual, vizinho).orElseThrow();
                    double custo = ponderado && a.getPeso() != null ? a.getPeso() : 1.0;
                    return custo + resto;
                }
            }
        }
        return -1;
    }

    @Override
    public String toString() {
        return """
                Grafo{
                   direcionado = %s,
                   ordem = %d,
                   tamanho = %d,
                   vertices = %s,
                   arestas = %s
                }""".formatted(eDirigido ? "sim" : "não", ordem(), tamanho(), vertices, arestas);
    }
}
