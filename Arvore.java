import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.List;

public class Arvore extends Canvas {
    private final Morse morse;
    private List<Node> highlightPath = java.util.Collections.emptyList();
    private double levelGap = 72.0;
    private double topMargin = 40.0;
    private double nodeRadius = 14.0;

    public Arvore(Morse morse, double width, double height) {
        super(width, height);
        this.morse = morse;
        widthProperty().addListener((o, a, b) -> redraw());
        heightProperty().addListener((o, a, b) -> redraw());
        redraw();
    }

    public void setHighlightPath(List<Node> path) {
        this.highlightPath = (path != null) ? path : java.util.Collections.emptyList();
        redraw();
    }

    public void clearHighlight() {
        this.highlightPath = java.util.Collections.emptyList();
        redraw();
    }

    @Override
    public double prefWidth(double height) { return getWidth(); }
    @Override
    public double prefHeight(double width) { return getHeight(); }

    public void redraw() {
        GraphicsContext gc = getGraphicsContext2D();
        double w = getWidth(), h = getHeight();
        gc.clearRect(0, 0, w, h);
        gc.setLineWidth(1.5);
        drawRec(gc, morse.getRoot(), 0, 0);
        if (!highlightPath.isEmpty()) drawHighlight(gc, highlightPath);
    }

    private double xFor(int depth, int slot) {
        double w = getWidth();
        double nodesAtDepth = Math.pow(2, depth);
        return w * (slot + 0.5) / nodesAtDepth;
    }

    private double yFor(int depth) {
        return topMargin + depth * levelGap;
    }

    private void drawRec(GraphicsContext gc, Node node, int depth, int slot) {
        if (node == null) return;
        double x = xFor(depth, slot);
        double y = yFor(depth);
        if (node.left != null) {
            double lx = xFor(depth + 1, slot * 2);
            double ly = yFor(depth + 1);
            gc.setStroke(Color.GRAY);
            gc.strokeLine(x, y + nodeRadius, lx, ly - nodeRadius);
            drawRec(gc, node.left, depth + 1, slot * 2);
        }
        if (node.right != null) {
            double rx = xFor(depth + 1, slot * 2 + 1);
            double ry = yFor(depth + 1);
            gc.setStroke(Color.GRAY);
            gc.strokeLine(x, y + nodeRadius, rx, ry - nodeRadius);
            drawRec(gc, node.right, depth + 1, slot * 2 + 1);
        }
        boolean hasChildren = (node.left != null) || (node.right != null);
        boolean hasLetter = node.letter != '\0';
        if (!hasLetter && !hasChildren) return;
        if (!hasLetter && hasChildren) {
            gc.setStroke(Color.DARKGRAY);
            gc.strokeOval(x - (nodeRadius - 2), y - (nodeRadius - 2), (nodeRadius - 2) * 2, (nodeRadius - 2) * 2);
            return;
        }
        gc.setStroke(Color.BLACK);
        gc.strokeOval(x - nodeRadius, y - nodeRadius, nodeRadius * 2, nodeRadius * 2);
        gc.setFill(Color.BLACK);
        String txt = String.valueOf(node.letter);
        gc.fillText(txt, x - 4, y + 4);
    }

    private void drawHighlight(GraphicsContext gc, List<Node> path) {
        gc.setStroke(Color.RED);
        gc.setLineWidth(3);
        for (int i = 0; i + 1 < path.size(); i++) {
            Node a = path.get(i);
            Node b = path.get(i + 1);
            int depthA = depthOf(a);
            int depthB = depthA + 1;
            int slotA = slotOf(a);
            int slotB = slotOf(b);
            double ax = xFor(depthA, slotA);
            double ay = yFor(depthA);
            double bx = xFor(depthB, slotB);
            double by = yFor(depthB);
            gc.strokeLine(ax, ay + nodeRadius, bx, by - nodeRadius);
        }
        gc.setLineWidth(2.5);
        for (Node n : path) {
            int depth = depthOf(n);
            int slot = slotOf(n);
            double x = xFor(depth, slot);
            double y = yFor(depth);
            gc.setStroke(Color.RED);
            gc.strokeOval(x - (nodeRadius + 2), y - (nodeRadius + 2), (nodeRadius + 2) * 2, (nodeRadius + 2) * 2);
        }
    }

    private int depthOf(Node target) {
        return depthOfRec(morse.getRoot(), target, 0);
    }

    private int depthOfRec(Node cur, Node target, int d) {
        if (cur == null) return -1;
        if (cur == target) return d;
        int l = depthOfRec(cur.left, target, d + 1);
        if (l != -1) return l;
        return depthOfRec(cur.right, target, d + 1);
    }

    private int slotOf(Node target) {
        return slotOfRec(morse.getRoot(), target, 0, 0);
    }

    private int slotOfRec(Node cur, Node target, int depth, int slot) {
        if (cur == null) return -1;
        if (cur == target) return slot;
        int l = slotOfRec(cur.left, target, depth + 1, slot * 2);
        if (l != -1) return l;
        return slotOfRec(cur.right, target, depth + 1, slot * 2 + 1);
    }
}
