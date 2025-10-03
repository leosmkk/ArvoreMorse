import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Morse {
    private final Node root = new Node('\0');

    public Node getRoot() { return root; }

    public Morse() {
        insert('A', ".-");  insert('B', "-..."); insert('C', "-.-.");
        insert('D', "-.."); insert('E', ".");    insert('F', "..-.");
        insert('G', "--."); insert('H', "...."); insert('I', "..");
        insert('J', ".---");insert('K', "-.-");  insert('L', ".-..");
        insert('M', "--");  insert('N', "-.");   insert('O', "---");
        insert('P', ".--.");insert('Q', "--.-"); insert('R', ".-.");
        insert('S', "..."); insert('T', "-");    insert('U', "..-");
        insert('V', "...-");insert('W', ".--");  insert('X', "-..-");
        insert('Y', "-.--");insert('Z', "--..");
    }

    public void insert(char letter, String morseCode) {
        insertRec(root, letter, morseCode, 0);
    }

    private void insertRec(Node node, char letter, String code, int idx) {
        if (idx == code.length()) {
            node.letter = letter;
            return;
        }
        char c = code.charAt(idx);
        if (c == '.') {
            if (node.left == null) node.left = new Node('\0');
            insertRec(node.left, letter, code, idx + 1);
        } else if (c == '-') {
            if (node.right == null) node.right = new Node('\0');
            insertRec(node.right, letter, code, idx + 1);
        } else {
            throw new IllegalArgumentException("Símbolo inválido no código Morse: " + c);
        }
    }

    public String decode(String morse) {
        StringBuilder out = new StringBuilder();
        String[] tokens = morse.trim().split("\\s+");
        for (String t : tokens) {
            if (t.equals("/")) {
                out.append(' ');
            } else {
                out.append(decodeTokenRec(root, t, 0));
            }
        }
        return out.toString();
    }

    private char decodeTokenRec(Node node, String token, int idx) {
        if (node == null) return '?';
        if (idx == token.length()) {
            return (node.letter == '\0') ? '?' : node.letter;
        }
        char c = token.charAt(idx);
        if (c == '.') return decodeTokenRec(node.left, token, idx + 1);
        if (c == '-') return decodeTokenRec(node.right, token, idx + 1);
        return '?';
    }

    public String encode(String text) {
        StringBuilder sb = new StringBuilder();
        for (char ch : text.toCharArray()) {
            if (ch == ' ') {
                sb.append("/ ");
            } else {
                char up = Character.toUpperCase(ch);
                StringBuilder path = new StringBuilder();
                boolean found = findPathDFS(root, up, path);
                sb.append(found ? path : "?").append(' ');
            }
        }
        return sb.toString().trim();
    }

    private boolean findPathDFS(Node node, char target, StringBuilder pathOut) {
        if (node == null) return false;
        if (node.letter == target) return true;
        if (findPathDFS(node.left, target, pathOut)) {
            pathOut.insert(0, '.');
            return true;
        }
        if (findPathDFS(node.right, target, pathOut)) {
            pathOut.insert(0, '-');
            return true;
        }
        return false;
    }

    public List<String> listCodesDFS() {
        List<String> acc = new ArrayList<>();
        listCodesDFSRec(root, new StringBuilder(), acc);
        return acc;
    }

    private void listCodesDFSRec(Node node, StringBuilder path, List<String> acc) {
        if (node == null) return;
        if (node.letter != '\0') acc.add(node.letter + " : " + path);
        path.append('.');
        listCodesDFSRec(node.left, path, acc);
        path.deleteCharAt(path.length() - 1);
        path.append('-');
        listCodesDFSRec(node.right, path, acc);
        path.deleteCharAt(path.length() - 1);
    }

    public int getHeight() { return getHeightRec(root); }

    private int getHeightRec(Node n) {
        if (n == null) return 0;
        return 1 + Math.max(getHeightRec(n.left), getHeightRec(n.right));
    }

    public List<Node> pathForToken(String token) {
        List<Node> path = new ArrayList<>();
        Node cur = root;
        path.add(cur);
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if (c == '.') cur = (cur != null) ? cur.left : null;
            else if (c == '-') cur = (cur != null) ? cur.right : null;
            else return path;
            if (cur == null) break;
            path.add(cur);
        }
        return path;
    }

    public List<Node> pathForChar(char ch) {
        char up = Character.toUpperCase(ch);
        List<Node> acc = new ArrayList<>();
        if (pathForCharRec(root, up, acc)) return acc;
        return Collections.singletonList(root);
    }

    private boolean pathForCharRec(Node node, char target, List<Node> acc) {
        if (node == null) return false;
        if (node.letter == target) {
            acc.add(0, node);
            return true;
        }
        if (pathForCharRec(node.left, target, acc)) {
            acc.add(0, node);
            return true;
        }
        if (pathForCharRec(node.right, target, acc)) {
            acc.add(0, node);
            return true;
        }
        return false;
    }
}
