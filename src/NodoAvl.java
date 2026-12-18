// Nodo de arbol AVL con altura
public class NodoAvl {
    int codigo;
    int altura;
    NodoAvl izquierdo;
    NodoAvl derecho;

    public NodoAvl(int codigo) {
        this.codigo = codigo;
        this.altura = 1;
    }
}