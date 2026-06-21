import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;
import org.graphstream.ui.swing_viewer.SwingViewer;
import org.graphstream.ui.swing_viewer.ViewPanel;
import org.graphstream.ui.view.Viewer;
import org.graphstream.ui.view.ViewerListener;
import org.graphstream.ui.view.ViewerPipe;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.Map;

public class TelaRede extends JFrame implements ViewerListener {

  private final GrafoRede rede;

  /** Timer usado para animar BFS/DFS passo a passo. Mantido como campo
   *  para poder ser interrompido se uma nova busca for iniciada antes do fim. */
  private Timer timerAnimacao;

  // GraphStream
  private Graph     grafoVisual;
  private Viewer    viewer;
  private ViewerPipe pipe;

  // Painel lateral — estatísticas
  private JLabel lblTamanhoRede;
  private JLabel lblServidoresConectados;
  private JLabel lblServidoresAtivos;
  private JLabel lblServidoresInativos;

  // Painel lateral — dados do servidor selecionado
  private JLabel lblCodigo;
  private JLabel lblNome;
  private JLabel lblStatus;
  private JLabel lblConexoes;

  // -----------------------------------------------------------------------
  // CONSTRUTOR
  // -----------------------------------------------------------------------
  public TelaRede(GrafoRede rede) {
    this.rede = rede;

    // 1) Cria o grafo visual (deve vir ANTES do viewer)
    inicializarGrafo();

    // 2) Cria o viewer com o grafo já existente
    System.setProperty("org.graphstream.ui", "swing");
    viewer = new SwingViewer(grafoVisual, Viewer.ThreadingModel.GRAPH_IN_GUI_THREAD);
    viewer.enableAutoLayout();
    ViewPanel painelGrafo = (ViewPanel) viewer.addDefaultView(false);

    // 3) Monta a janela
    inicializarJanela(painelGrafo);

    // 4) Popula o grafo visual com os dados já presentes na rede
    atualizarVisualizacao();

    // 5) Inicia o pipe de eventos do GraphStream
    iniciarEventosGraphStream();
  }

  // -----------------------------------------------------------------------
  // INICIALIZAÇÃO
  // -----------------------------------------------------------------------

  /** Cria o SingleGraph e configura o CSS. */
  private void inicializarGrafo() {
    grafoVisual = new SingleGraph("Rede");
    configurarEstilo();
  }

  /** Monta o layout da janela conforme o wireframe. */
  private void inicializarJanela(ViewPanel painelGrafo) {
    setTitle("Tela Grafo");
    setSize(1200, 700);
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setLayout(new BorderLayout());

    // Painel central = grafo
    add(painelGrafo, BorderLayout.CENTER);

    // Painel lateral esquerdo = botões + estatísticas
    add(criarPainelLateral(), BorderLayout.WEST);
  }

  /** Painel lateral esquerdo com botões no topo e estatísticas embaixo. */
  private JPanel criarPainelLateral() {
    JPanel painelRaiz = new JPanel(new BorderLayout());
    painelRaiz.setPreferredSize(new Dimension(220, 0));
    painelRaiz.setBorder(new EmptyBorder(8, 8, 8, 8));

    // --- bloco de botões ---
    JPanel painelBotoes = new JPanel(new GridLayout(0, 1, 4, 4));

    JButton btnAdicionar   = new JButton("Adicionar");
    JButton btnRemover     = new JButton("Remover");
    JButton btnConectar    = new JButton("Conectar");
    JButton btnDesconectar = new JButton("Desconectar");
    JButton btnBFS         = new JButton("BuscaLargura");
    JButton btnDFS         = new JButton("BuscaProfundidade");
    JButton btnDijkstra    = new JButton("Dijkistra");   // mantendo grafia do wireframe
    JButton btnLimpar      = new JButton("LimparDestaque");

    btnAdicionar  .addActionListener(e -> adicionarServidor());
    btnRemover    .addActionListener(e -> removerServidor());
    btnConectar   .addActionListener(e -> conectarServidores());
    btnDesconectar.addActionListener(e -> desconectarServidores());
    btnBFS        .addActionListener(e -> executarBFS());
    btnDFS        .addActionListener(e -> executarDFS());
    btnDijkstra   .addActionListener(e -> executarDijkstra());
    btnLimpar     .addActionListener(e -> limparDestaques());

    painelBotoes.add(btnAdicionar);
    painelBotoes.add(btnRemover);
    painelBotoes.add(btnConectar);
    painelBotoes.add(btnDesconectar);
    painelBotoes.add(new JLabel()); // espaçador visual
    painelBotoes.add(btnBFS);
    painelBotoes.add(btnDFS);
    painelBotoes.add(btnDijkstra);
    painelBotoes.add(btnLimpar);

    // --- bloco de estatísticas ---
    JPanel painelEstatisticas = new JPanel();
    painelEstatisticas.setLayout(new BoxLayout(painelEstatisticas, BoxLayout.Y_AXIS));
    painelEstatisticas.setBorder(new TitledBorder(
        "Estatísticas do grafo e do vértice\nselecionado (clique do mouse)"));

    lblTamanhoRede          = new JLabel("Tamanho da rede: —");
    lblServidoresConectados = new JLabel("Servidores conectados: —");
    lblServidoresAtivos     = new JLabel("Servidores ativos: —");
    lblServidoresInativos   = new JLabel("Servidores inativos: —");

    JLabel lblSeparador = new JLabel(" ");

    JLabel lblTituloDados = new JLabel("Dados do Servidor");
    lblTituloDados.setFont(lblTituloDados.getFont().deriveFont(Font.BOLD));

    lblCodigo  = new JLabel("Código: —");
    lblNome    = new JLabel("Nome: —");
    lblStatus  = new JLabel("Status: —");
    lblConexoes= new JLabel("Conexões: —");

    for (JLabel l : new JLabel[]{
        lblTamanhoRede, lblServidoresConectados,
        lblServidoresAtivos, lblServidoresInativos,
        lblSeparador, lblTituloDados,
        lblCodigo, lblNome, lblStatus, lblConexoes}) {

      l.setAlignmentX(Component.LEFT_ALIGNMENT);
      l.setBorder(new EmptyBorder(2, 4, 2, 4));
      painelEstatisticas.add(l);
    }

    // Monta painel raiz: botões em cima, estatísticas embaixo
    painelRaiz.add(painelBotoes,       BorderLayout.CENTER);
    painelRaiz.add(painelEstatisticas, BorderLayout.SOUTH);

    return painelRaiz;
  }

  private void configurarEstilo() {
    String css =
        "node {" +
            "  fill-color: #4CAF50;" +
            "  size: 28px;" +
            "  text-size: 13;" +
            "  text-color: #ffffff;" +
            "  text-style: bold;" +
            "  stroke-mode: plain;" +
            "  stroke-color: #2e7d32;" +
            "  stroke-width: 2px;" +
            "}" +
            "node.desativado {" +
            "  fill-color: #9E9E9E;" +
            "  stroke-color: #616161;" +
            "}" +
            "node.descoberto {" +
            "  fill-color: #FF9800;" + // laranja — na fila/pilha
            "  stroke-color: #E65100;" +
            "}" +
            "node.visitado {" +
            "  fill-color: #E53935;" + // vermelho — processado (estado final)
            "  stroke-color: #B71C1C;" +
            "}" +
            "node.caminho {" +
            "  fill-color: #1565C0;" +
            "  stroke-color: #0D47A1;" +
            "}" +
            "edge {" +
            "  fill-color: #555555;" +
            "  size: 2px;" +
            "  text-size: 12;" +
            "  text-color: #333333;" +
            "  text-background-mode: rounded-box;" +
            "  text-background-color: #ffffffcc;" +
            "  text-padding: 2px, 1px;" +
            "}" +
            "edge.caminho {" +
            "  fill-color: #1565C0;" +
            "  size: 4px;" +
            "}" +
            "edge.percorrida {" +
            "  fill-color: #E53935;" +
            "  size: 3px;" +
            "}";

    grafoVisual.setAttribute("ui.stylesheet", css);
  }

  // -----------------------------------------------------------------------
  // ATUALIZAÇÃO DA VISUALIZAÇÃO
  // -----------------------------------------------------------------------

  /** Reconstrói o grafo visual a partir do estado atual da rede. */
  private void atualizarVisualizacao() {
    grafoVisual.clear();
    configurarEstilo(); // css é removido com clear()

    // Adiciona nós
    for (Servidor servidor : rede.getMapaServidores().values()) {
      String id = String.valueOf(servidor.getCodigo());
      Node no = grafoVisual.addNode(id);
      no.setAttribute("ui.label", servidor.getNome());
      if (!servidor.getEstado()) {
        no.setAttribute("ui.class", "desativado");
      }
    }

    // Adiciona arestas (evita duplicatas — grafo não-dirigido)
    for (Map.Entry<Integer, java.util.List<Aresta>> entrada
        : rede.getListasAdjacencias().entrySet()) {

      int origem = entrada.getKey();

      for (Aresta aresta : entrada.getValue()) {
        int destino = aresta.getIdDestino();

        if (origem > destino) continue; // cada aresta só uma vez

        String edgeId = origem + "-" + destino;
        if (grafoVisual.getEdge(edgeId) == null) {
          Edge edge = grafoVisual.addEdge(
              edgeId,
              String.valueOf(origem),
              String.valueOf(destino)
          );
          // Exibe o peso (latência) na aresta
          edge.setAttribute("ui.label", aresta.getCusto() + " ms");
        }
      }
    }

    atualizarEstatisticas();
  }

  /** Atualiza os labels de estatísticas da rede. */
  private void atualizarEstatisticas() {
    int total    = rede.getMapaServidores().size();
    int ativos   = 0;
    int inativos = 0;
    int conexoes = 0;

    for (Servidor s : rede.getMapaServidores().values()) {
      if (s.getEstado()) ativos++; else inativos++;
    }
    for (java.util.List<Aresta> lista : rede.getListasAdjacencias().values()) {
      conexoes += lista.size();
    }
    conexoes /= 2; // cada aresta aparece duas vezes nas listas

    lblTamanhoRede         .setText("Tamanho da rede: "          + total);
    lblServidoresConectados.setText("Servidores conectados: "    + conexoes);
    lblServidoresAtivos    .setText("Servidores ativos: "        + ativos);
    lblServidoresInativos  .setText("Servidores inativos: "      + inativos);
  }

  /** Exibe os dados de um servidor no painel de estatísticas. */
  private void exibirDadosServidor(Servidor servidor) {
    int conexoes = rede.getListasAdjacencias()
        .get(servidor.getCodigo()).size();

    lblCodigo  .setText("Código: "   + servidor.getCodigo());
    lblNome    .setText("Nome: "     + servidor.getNome());
    lblStatus  .setText("Status: "   + (servidor.getEstado() ? "Ativo" : "Inativo"));
    lblConexoes.setText("Conexões: " + conexoes);
  }

  // -----------------------------------------------------------------------
  // AÇÕES DOS BOTÕES
  // -----------------------------------------------------------------------

  private void adicionarServidor() {
    try {
      String codigoStr = JOptionPane.showInputDialog(this, "Código do servidor:");
      if (codigoStr == null) return;
      String nome = JOptionPane.showInputDialog(this, "Nome do servidor:");
      if (nome == null) return;

      int codigo = Integer.parseInt(codigoStr.trim());
      rede.adicionarServidor(new Servidor(codigo, nome.trim()));
      atualizarVisualizacao();
    } catch (NumberFormatException e) {
      JOptionPane.showMessageDialog(this, "Código inválido. Digite um número inteiro.");
    }
  }

  private void removerServidor() {
    try {
      String codigoStr = JOptionPane.showInputDialog(this, "Código do servidor a remover:");
      if (codigoStr == null) return;
      rede.removerServidor(Integer.parseInt(codigoStr.trim()));
      atualizarVisualizacao();
    } catch (NumberFormatException e) {
      JOptionPane.showMessageDialog(this, "Código inválido.");
    }
  }

  private void conectarServidores() {
    try {
      String origemStr  = JOptionPane.showInputDialog(this, "Código do servidor de origem:");
      if (origemStr == null) return;
      String destinoStr = JOptionPane.showInputDialog(this, "Código do servidor de destino:");
      if (destinoStr == null) return;
      String custoStr   = JOptionPane.showInputDialog(this, "Latência / custo (ms):");
      if (custoStr == null) return;

      rede.conectarServidores(
          Integer.parseInt(origemStr.trim()),
          Integer.parseInt(destinoStr.trim()),
          Integer.parseInt(custoStr.trim())
      );
      atualizarVisualizacao();
    } catch (NumberFormatException e) {
      JOptionPane.showMessageDialog(this, "Valores inválidos.");
    }
  }

  private void desconectarServidores() {
    try {
      String origemStr  = JOptionPane.showInputDialog(this, "Código do servidor de origem:");
      if (origemStr == null) return;
      String destinoStr = JOptionPane.showInputDialog(this, "Código do servidor de destino:");
      if (destinoStr == null) return;

      rede.desconectarServidores(
          Integer.parseInt(origemStr.trim()),
          Integer.parseInt(destinoStr.trim())
      );
      atualizarVisualizacao();
    } catch (NumberFormatException e) {
      JOptionPane.showMessageDialog(this, "Valores inválidos.");
    }
  }

  private void executarBFS() {
    try {
      String input = JOptionPane.showInputDialog(this, "Código do servidor inicial:");
      if (input == null) return;
      int codigo = Integer.parseInt(input.trim());

      limparDestaques();
      List<GrafoRede.EventoBusca> eventos = rede.buscaLarguraAnimada(codigo);

      if (eventos.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Servidor não encontrado.");
        return;
      }

      mostrarMensagem("Executando BFS...");
      animarBusca(eventos, "BFS");

    } catch (NumberFormatException e) {
      JOptionPane.showMessageDialog(this, "Código inválido.");
    }
  }

  private void executarDFS() {
    try {
      String input = JOptionPane.showInputDialog(this, "Código do servidor inicial:");
      if (input == null) return;
      int codigo = Integer.parseInt(input.trim());

      limparDestaques();
      List<GrafoRede.EventoBusca> eventos = rede.buscaProfundidadeAnimada(codigo);

      if (eventos.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Servidor não encontrado.");
        return;
      }

      mostrarMensagem("Executando DFS...");
      animarBusca(eventos, "DFS");

    } catch (NumberFormatException e) {
      JOptionPane.showMessageDialog(this, "Código inválido.");
    }
  }

  /**
   * Consome a lista de eventos gerada pelo GrafoRede e anima a interface
   * gráfica usando um Timer com delay fixo de 600ms entre cada passo.
   *
   * Verde (sem classe) -> Laranja (descoberto, na fila/pilha) -> Vermelho (visitado, cor final)
   */
  private void animarBusca(List<GrafoRede.EventoBusca> eventos, String nomeAlgoritmo) {
    // interrompe uma animação anterior, se ainda estiver rodando
    if (timerAnimacao != null && timerAnimacao.isRunning()) {
      timerAnimacao.stop();
    }

    final int[] indice = {0};
    final int[] totalVisitados = {0};

    timerAnimacao = new Timer(600, null);
    timerAnimacao.addActionListener(e -> {
      if (indice[0] >= eventos.size()) {
        timerAnimacao.stop();
        mostrarMensagem(nomeAlgoritmo + " concluído — " + totalVisitados[0] + " servidor(es) visitado(s).");
        return;
      }

      GrafoRede.EventoBusca evento = eventos.get(indice[0]);
      Node no = grafoVisual.getNode(String.valueOf(evento.servidor().getCodigo()));

      if (no != null) {
        if (evento.tipo() == GrafoRede.TipoEventoBusca.DESCOBERTO) {
          no.setAttribute("ui.class", "descoberto"); // laranja

          // destaca a aresta usada para descobrir este nó
          if (evento.origemAresta() != null) {
            int origem  = evento.origemAresta().getCodigo();
            int destino = evento.servidor().getCodigo();
            Edge aresta = grafoVisual.getEdge(origem + "-" + destino);
            if (aresta == null) aresta = grafoVisual.getEdge(destino + "-" + origem);
            if (aresta != null) aresta.setAttribute("ui.class", "percorrida");
          }
        } else { // VISITADO
          no.setAttribute("ui.class", "visitado"); // vermelho — estado final
          totalVisitados[0]++;
        }
      }

      indice[0]++;
    });

    timerAnimacao.start();
  }

  private void executarDijkstra() {
    try {
      String origemStr  = JOptionPane.showInputDialog(this, "Código de origem:");
      if (origemStr == null) return;
      String destinoStr = JOptionPane.showInputDialog(this, "Código de destino:");
      if (destinoStr == null) return;

      int origem  = Integer.parseInt(origemStr.trim());
      int destino = Integer.parseInt(destinoStr.trim());

      limparDestaques();
      GrafoRede.ResultadoDijkstra resultado = rede.buscaDijkstra(origem, destino);

      if (!resultado.encontrado()) {
        JOptionPane.showMessageDialog(this, "Não existe caminho entre os servidores.");
        return;
      }

      for (Servidor servidor : resultado.caminho()) {
        Node no = grafoVisual.getNode(String.valueOf(servidor.getCodigo()));
        if (no != null) no.setAttribute("ui.class", "caminho");
      }

      destacarArestas(resultado.caminho());

      mostrarMensagem(
          "Dijkstra — menor custo: " + resultado.custoTotal() + " ms  |  " +
          "Caminho: " + caminhoParaString(resultado.caminho())
      );

    } catch (NumberFormatException e) {
      JOptionPane.showMessageDialog(this, "Dados inválidos.");
    }
  }

  private void limparDestaques() {
    if (timerAnimacao != null && timerAnimacao.isRunning()) {
      timerAnimacao.stop();
    }
    for (Node no : grafoVisual) {
      String classe = (String) no.getAttribute("ui.class");
      if (classe != null && !classe.equals("desativado")) {
        no.removeAttribute("ui.class");
      }
    }
    grafoVisual.edges().forEach(e -> e.removeAttribute("ui.class"));
  }

  // -----------------------------------------------------------------------
  // AUXILIARES
  // -----------------------------------------------------------------------

  private void destacarArestas(List<Servidor> caminho) {
    for (int i = 0; i < caminho.size() - 1; i++) {
      int orig = caminho.get(i).getCodigo();
      int dest = caminho.get(i + 1).getCodigo();

      // tenta as duas combinações de id (origem-destino ou destino-origem)
      Edge edge = grafoVisual.getEdge(orig + "-" + dest);
      if (edge == null) edge = grafoVisual.getEdge(dest + "-" + orig);
      if (edge != null) edge.setAttribute("ui.class", "caminho");
    }
  }

  private String caminhoParaString(List<Servidor> caminho) {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < caminho.size(); i++) {
      if (i > 0) sb.append(" → ");
      sb.append(caminho.get(i).getNome());
    }
    return sb.toString();
  }

  private void mostrarMensagem(String msg) {
    lblCodigo  .setText(msg);
    lblNome    .setText("");
    lblStatus  .setText("");
    lblConexoes.setText("");
  }

  // -----------------------------------------------------------------------
  // EVENTOS DO GRAPHSTREAM (clique no nó)
  // -----------------------------------------------------------------------

  /**
   * Bombeia os eventos do GraphStream (cliques, etc.) periodicamente.
   * Como o viewer usa o modelo GRAPH_IN_GUI_THREAD, o pump() precisa
   * rodar na própria EDT — por isso usamos um javax.swing.Timer em vez
   * de uma Thread separada.
   */
  private void iniciarEventosGraphStream() {
    pipe = viewer.newViewerPipe();
    pipe.addViewerListener(this);

    Timer timerEventos = new Timer(30, e -> pipe.pump());
    timerEventos.start();
  }

  /** Clique em um nó: alterna estado ativo/inativo e exibe dados no painel. */
  @Override
  public void buttonPushed(String idNo) {
    try {
      Servidor servidor = rede.getServidor(Integer.parseInt(idNo));
      if (servidor == null) return;

      servidor.setEstado(!servidor.getEstado());
      atualizarVisualizacao();
      exibirDadosServidor(servidor);

    } catch (NumberFormatException ignored) {}
  }

  @Override public void buttonReleased(String id)   {}
  @Override public void mouseOver(String id)         {}
  @Override public void mouseLeft(String id)         {}
  @Override public void viewClosed(String viewName)  {}
}
