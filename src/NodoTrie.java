import java.util.HashMap;
import java.util.Map;

// Nodo de arbol de prefijos (Trie)
public class NodoTrie {
    Map<Character, NodoTrie> hijos = new HashMap<>();
    boolean finDePalabra;
}