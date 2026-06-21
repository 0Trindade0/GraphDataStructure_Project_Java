import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

class PainelGrafo extends JPanel {
  private final List<No> nos = new ArrayList<>();
  private final List<Aresta> arestas = new ArrayList<>();

  public void adicionarNo(No no) {
    nos.add(no);
  }

  public void adicionarAresta(No o, No d) {
    arestas.add(new Aresta(o, d));
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    Graphics2D g2d = (Graphics2D) g;
    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    // Desenhar as Arestas primeiro (para ficarem por baixo dos nós)
    g2d.setColor(Color.BLACK);
    g2d.setStroke(new BasicStroke(2));
    for (Aresta aresta : arestas) {
      g2d.drawLine(aresta.origem.x, aresta.origem.y, aresta.destino.x, aresta.destino.y);
    }

    // Desenhar os Nós
    int raio = 30;
    for (No no : nos) {
      g2d.setColor(Color.CYAN);
      g2d.fillOval(no.x - raio / 2, no.y - raio / 2, raio, raio); // Círculo centralizado

      g2d.setColor(Color.BLACK);
      g2d.drawOval(no.x - raio / 2, no.y - raio / 2, raio, raio); // Borda

      // Desenhar o texto no centro
      g2d.drawString(no.id, no.x - 5, no.y + 5);
    }
  }
}
