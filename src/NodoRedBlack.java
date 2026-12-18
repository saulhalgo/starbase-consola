// Nodo de arbol Rojo-Negro (Red-Black)
public class NodoRedBlack {
    public static final boolean ROJO = true;
    public static final boolean NEGRO = false;

    int codigo;
    boolean color;
    NodoRedBlack izquierdo;
    NodoRedBlack derecho;

    public NodoRedBlack(int codigo, boolean color) {
        this.codigo = codigo;
        this.color = color;
    }
}